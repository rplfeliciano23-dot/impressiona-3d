package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import kotlin.math.abs

/**
 * Ferramentas de construção de superfície para edição manual de malhas.
 * Os índices recebidos representam a ordem do contorno, não uma seleção arbitrária.
 */
object FerramentasConstrucaoMalha {

    private data class Ponto2(val x: Double, val y: Double)

    /**
     * Cria uma superfície a partir de um contorno ordenado de vértices.
     * Usa ear clipping em projeção 2D, preservando a orientação do contorno.
     */
    fun criarFacePorVertices(malha: Malha3D, contorno: List<Int>): Malha3D {
        require(contorno.size >= 3) { "Selecione pelo menos três vértices." }
        require(contorno.distinct().size == contorno.size) { "O contorno não pode repetir vértices." }
        require(contorno.all { it in malha.vertices.indices }) { "O contorno referencia vértices inexistentes." }

        val pontos3D = contorno.map { malha.vertices[it] }
        require(pontos3D.all { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }) {
            "O contorno contém coordenadas inválidas."
        }
        val normal = normalNewell(pontos3D)
        val comprimento = kotlin.math.sqrt(normal.first * normal.first + normal.second * normal.second + normal.third * normal.third)
        require(comprimento > 1e-8) { "Os vértices estão colineares ou formam uma área nula." }

        val eixo = when {
            abs(normal.first) >= abs(normal.second) && abs(normal.first) >= abs(normal.third) -> 0
            abs(normal.second) >= abs(normal.third) -> 1
            else -> 2
        }
        val projetados = pontos3D.map { p ->
            when (eixo) {
                0 -> Ponto2(p.y.toDouble(), p.z.toDouble())
                1 -> Ponto2(p.x.toDouble(), p.z.toDouble())
                else -> Ponto2(p.x.toDouble(), p.y.toDouble())
            }
        }
        validarContornoSimples(projetados)
        val area = areaAssinada(projetados)
        require(abs(area) > 1e-10) { "O contorno não possui área suficiente." }
        val sentido = if (area > 0.0) 1.0 else -1.0
        val restantes = projetados.indices.toMutableList()
        val triangulos = mutableListOf<Face3D>()
        var tentativas = 0
        while (restantes.size > 3) {
            var cortou = false
            for (posicao in restantes.indices) {
                val anterior = restantes[(posicao - 1 + restantes.size) % restantes.size]
                val atual = restantes[posicao]
                val proximo = restantes[(posicao + 1) % restantes.size]
                if (orientacao(projetados[anterior], projetados[atual], projetados[proximo]) * sentido <= 1e-10) continue
                val contemOutro = restantes.any { candidato ->
                    candidato != anterior && candidato != atual && candidato != proximo &&
                        pontoDentroTriangulo(projetados[candidato], projetados[anterior], projetados[atual], projetados[proximo], sentido)
                }
                if (contemOutro) continue
                triangulos += Face3D(contorno[anterior], contorno[atual], contorno[proximo])
                restantes.removeAt(posicao)
                cortou = true
                break
            }
            require(cortou && tentativas++ < contorno.size * contorno.size) {
                "Não foi possível triangular o contorno. Verifique se ele é plano e não cruza a si próprio."
            }
        }
        triangulos += Face3D(contorno[restantes[0]], contorno[restantes[1]], contorno[restantes[2]])
        return malha.copy(faces = malha.faces + triangulos)
    }

    /**
     * Localiza uma única borda aberta fechada (cada vértice tem grau 2) e preenche-a.
     * Recusa malhas com várias bordas ou ramificações para não fechar a região errada.
     */
    fun preencherBuraco(malha: Malha3D): Malha3D {
        val contagens = linkedMapOf<Pair<Int, Int>, Int>()
        malha.faces.forEach { face ->
            val indices = listOf(face.a, face.b, face.c)
            require(indices.all { it in malha.vertices.indices }) { "A malha contém índices de face inválidos." }
            listOf(face.a to face.b, face.b to face.c, face.c to face.a).forEach { (a, b) ->
                val chave = minOf(a, b) to maxOf(a, b)
                contagens[chave] = (contagens[chave] ?: 0) + 1
            }
        }
        val bordas = contagens.filterValues { it == 1 }.keys
        require(bordas.size >= 3) { "Não foi encontrada uma borda aberta para preencher." }
        require(contagens.values.none { it > 2 }) { "A malha possui arestas não manifold." }
        val vizinhos = mutableMapOf<Int, MutableList<Int>>()
        bordas.forEach { (a, b) ->
            vizinhos.getOrPut(a) { mutableListOf() }.add(b)
            vizinhos.getOrPut(b) { mutableListOf() }.add(a)
        }
        require(vizinhos.values.all { it.size == 2 }) {
            "A borda aberta possui ramificações ou extremidades. Selecione uma borda fechada."
        }
        val inicio = bordas.first().first
        val contorno = mutableListOf(inicio)
        var anterior = -1
        var atual = inicio
        do {
            val proximo = vizinhos.getValue(atual).first { it != anterior }
            if (proximo == inicio) break
            require(proximo !in contorno) { "A borda contém mais de um ciclo." }
            contorno += proximo
            anterior = atual
            atual = proximo
        } while (contorno.size <= bordas.size)
        require(contorno.size == bordas.size && vizinhos.getValue(atual).contains(inicio)) {
            "A malha possui mais de uma borda aberta. Feche uma região por vez."
        }
        return criarFacePorVertices(malha, contorno)
    }

    /**
     * Corrige a consistência local da orientação das faces em cada componente.
     * Não presume qual lado é o exterior; apenas garante que faces vizinhas
     * percorram cada aresta compartilhada em sentidos opostos.
     */
    fun reorientarFaces(malha: Malha3D): Malha3D {
        data class UsoAresta(val face: Int, val sentido: Int)
        val usos = linkedMapOf<Pair<Int, Int>, MutableList<UsoAresta>>()
        malha.faces.forEachIndexed { indice, face ->
            require(listOf(face.a, face.b, face.c).all { it in malha.vertices.indices }) {
                "A face $indice referencia vértices inexistentes."
            }
            require(setOf(face.a, face.b, face.c).size == 3) {
                "A face $indice possui vértices repetidos."
            }
            listOf(face.a to face.b, face.b to face.c, face.c to face.a).forEach { (a, b) ->
                val chave = minOf(a, b) to maxOf(a, b)
                val sentido = if (a < b) 1 else -1
                usos.getOrPut(chave) { mutableListOf() }.add(UsoAresta(indice, sentido))
            }
        }
        require(usos.values.all { it.size <= 2 }) {
            "A malha contém arestas compartilhadas por mais de duas faces; não é possível orientar essa topologia com segurança."
        }
        val adjacencias = Array(malha.faces.size) { mutableListOf<Pair<Int, Boolean>>() }
        usos.values.filter { it.size == 2 }.forEach { par ->
            val a = par[0]; val b = par[1]
            // Mesmo sentido original exige inverter exatamente uma das faces.
            val precisamOrientacoesDiferentes = a.sentido == b.sentido
            adjacencias[a.face].add(b.face to precisamOrientacoesDiferentes)
            adjacencias[b.face].add(a.face to precisamOrientacoesDiferentes)
        }
        val invertidas = arrayOfNulls<Boolean>(malha.faces.size)
        for (inicio in malha.faces.indices) {
            if (invertidas[inicio] != null) continue
            invertidas[inicio] = false
            val fila = ArrayDeque<Int>()
            fila.add(inicio)
            while (fila.isNotEmpty()) {
                val atual = fila.removeFirst()
                val valorAtual = invertidas[atual] ?: false
                adjacencias[atual].forEach { (vizinha, inverterDiferente) ->
                    val esperado = valorAtual xor inverterDiferente
                    val existente = invertidas[vizinha]
                    if (existente == null) {
                        invertidas[vizinha] = esperado
                        fila.add(vizinha)
                    } else {
                        require(existente == esperado) {
                            "A malha possui orientação contraditória ou não orientável."
                        }
                    }
                }
            }
        }
        return malha.copy(faces = malha.faces.mapIndexed { indice, face ->
            if (invertidas[indice] == true) Face3D(face.a, face.c, face.b) else face
        })
    }

    private fun normalNewell(pontos: List<com.rplfeliciano.impressiona3d.models.Vertice3D>): Triple<Double, Double, Double> {
        var x = 0.0; var y = 0.0; var z = 0.0
        pontos.indices.forEach { i ->
            val a = pontos[i]; val b = pontos[(i + 1) % pontos.size]
            x += (a.y - b.y).toDouble() * (a.z + b.z)
            y += (a.z - b.z).toDouble() * (a.x + b.x)
            z += (a.x - b.x).toDouble() * (a.y + b.y)
        }
        return Triple(x, y, z)
    }

    private fun areaAssinada(p: List<Ponto2>): Double =
        p.indices.sumOf { i ->
            val a = p[i]; val b = p[(i + 1) % p.size]
            a.x * b.y - b.x * a.y
        } * 0.5

    private fun orientacao(a: Ponto2, b: Ponto2, c: Ponto2): Double =
        (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)

    private fun pontoDentroTriangulo(p: Ponto2, a: Ponto2, b: Ponto2, c: Ponto2, sentido: Double): Boolean {
        val e = 1e-10
        return orientacao(a, b, p) * sentido >= -e &&
            orientacao(b, c, p) * sentido >= -e &&
            orientacao(c, a, p) * sentido >= -e
    }

    private fun validarContornoSimples(p: List<Ponto2>) {
        for (i in p.indices) {
            val a = p[i]; val b = p[(i + 1) % p.size]
            require(kotlin.math.hypot(a.x - b.x, a.y - b.y) > 1e-10) {
                "O contorno possui arestas de comprimento zero."
            }
            for (j in i + 1 until p.size) {
                val adjacente = j == i || j == (i + 1) % p.size || (j + 1) % p.size == i
                if (adjacente) continue
                val c = p[j]; val d = p[(j + 1) % p.size]
                require(!segmentosSeCruzam(a, b, c, d)) { "O contorno cruza a si próprio." }
            }
        }
    }

    private fun segmentosSeCruzam(a: Ponto2, b: Ponto2, c: Ponto2, d: Ponto2): Boolean {
        val o1 = orientacao(a, b, c); val o2 = orientacao(a, b, d)
        val o3 = orientacao(c, d, a); val o4 = orientacao(c, d, b)
        val e = 1e-10
        return (o1 > e && o2 < -e || o1 < -e && o2 > e) &&
            (o3 > e && o4 < -e || o3 < -e && o4 > e)
    }
}
