package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ponte entre as peças do editor (coordenadas normalizadas) e as operações
 * topológicas. A malha personalizada continua armazenada na própria peça.
 */
object MalhaPecaEditor {

    fun obterMalha(peca: Peca3D): Malha3D {
        val dados = peca.malhaPersonalizada
        if (dados != null) {
            val errosEstruturais = mutableListOf<String>()
            if (dados.vertices.isEmpty()) errosEstruturais += "A malha não possui vértices."
            if (dados.vertices.size % 3 != 0) errosEstruturais += "A lista de vértices não forma coordenadas XYZ completas."
            if (dados.vertices.any { !it.isFinite() }) errosEstruturais += "A malha contém coordenadas não finitas."
            if (dados.indices.size % 3 != 0) errosEstruturais += "A lista de índices não forma triângulos completos."
            val quantidadeVertices = dados.vertices.size / 3
            if (dados.indices.any { it !in 0 until quantidadeVertices }) {
                errosEstruturais += "A malha referencia vértices inexistentes."
            }
            if (dados.indices.isNotEmpty()) errosEstruturais += dados.diagnosticar()
            require(errosEstruturais.distinct().isEmpty()) {
                "A malha personalizada de ${peca.nome} está inválida: ${errosEstruturais.distinct().joinToString(" ")}"
            }
            // Uma malha sem faces ainda pode ser um conjunto válido de vértices em edição.
            return Malha3D(
                nome = peca.nome,
                vertices = dados.vertices.chunked(3).map { Vertice3D(it[0], it[1], it[2]) },
                faces = dados.indices.chunked(3).map { Face3D(it[0], it[1], it[2]) }
            )
        }
        if (peca.tipo == "Cilindro") return criarCilindro(peca.nome)
        return FabricaMalhas3D.criarCubo(
            nome = peca.nome,
            largura = 2f,
            altura = 2f,
            profundidade = 2f
        )
    }

    private fun criarCilindro(nome: String): Malha3D {
        val vertices = mutableListOf<Vertice3D>()
        val faces = mutableListOf<Face3D>()
        val segmentos = 48
        fun triangulo(a: Vertice3D, b: Vertice3D, c: Vertice3D) {
            val inicio = vertices.size
            vertices += a
            vertices += b
            vertices += c
            faces += Face3D(inicio, inicio + 1, inicio + 2)
        }
        for (i in 0 until segmentos) {
            val a1 = (2.0 * Math.PI * i / segmentos).toFloat()
            val a2 = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()
            val x1 = cos(a1)
            val z1 = sin(a1)
            val x2 = cos(a2)
            val z2 = sin(a2)
            val base1 = Vertice3D(x1, -1f, z1)
            val base2 = Vertice3D(x2, -1f, z2)
            val topo1 = Vertice3D(x1, 1f, z1)
            val topo2 = Vertice3D(x2, 1f, z2)
            triangulo(base1, topo1, topo2)
            triangulo(base1, topo2, base2)
            triangulo(Vertice3D(0f, 1f, 0f), topo2, topo1)
            triangulo(Vertice3D(0f, -1f, 0f), base1, base2)
        }
        return Malha3D(nome = nome, vertices = vertices, faces = faces)
    }

    fun salvarNaPeca(peca: Peca3D, malha: Malha3D): Peca3D {
        val dados = DadosMalha3D(
            vertices = malha.vertices.flatMap { listOf(it.x, it.y, it.z) },
            indices = malha.faces.flatMap { listOf(it.a, it.b, it.c) }
        )
        return peca.copy(malhaPersonalizada = dados)
    }

    /** Subdivide todos os triângulos compartilhando um único ponto médio por aresta. */
    fun subdividirTodas(malha: Malha3D): Malha3D {
        val vertices = malha.vertices.toMutableList()
        val meios = HashMap<Pair<Int, Int>, Int>()

        fun meio(a: Int, b: Int): Int {
            require(a in malha.vertices.indices && b in malha.vertices.indices) {
                "A malha possui uma aresta com índice inválido."
            }
            val chave = minOf(a, b) to maxOf(a, b)
            return meios.getOrPut(chave) {
                val va = malha.vertices[a]
                val vb = malha.vertices[b]
                vertices.add(
                    Vertice3D(
                        (va.x + vb.x) / 2f,
                        (va.y + vb.y) / 2f,
                        (va.z + vb.z) / 2f
                    )
                )
                vertices.lastIndex
            }
        }

        val faces = mutableListOf<Face3D>()
        malha.faces.forEach { face ->
            require(face.a in malha.vertices.indices && face.b in malha.vertices.indices && face.c in malha.vertices.indices) {
                "A malha possui uma face com índices inválidos."
            }
            val ab = meio(face.a, face.b)
            val bc = meio(face.b, face.c)
            val ca = meio(face.c, face.a)
            faces += Face3D(face.a, ab, ca)
            faces += Face3D(ab, face.b, bc)
            faces += Face3D(ca, bc, face.c)
            faces += Face3D(ab, bc, ca)
        }
        return malha.copy(vertices = vertices, faces = faces)
    }

    fun suavizar(malha: Malha3D): Malha3D =
        FerramentasTopologicas3D.suavizar(malha, iteracoes = 1, intensidade = 0.25f)

    fun inverterNormais(malha: Malha3D): Malha3D =
        malha.copy(faces = malha.faces.map { Face3D(it.a, it.c, it.b) })

    /**
     * Corrige a orientação global somente quando a malha é fechada,
     * manifold e possui orientação consistente. Retorna null quando não
     * há base geométrica segura para decidir.
     */
    fun corrigirOrientacaoGlobal(malha: Malha3D): Malha3D? {
        val dados = DadosMalha3D(
            vertices = malha.vertices.flatMap { listOf(it.x, it.y, it.z) },
            indices = malha.faces.flatMap { listOf(it.a, it.b, it.c) }
        )
        if (dados.diagnosticar().isNotEmpty()) return null

        val problemasTopologicos = dados.diagnosticarTopologia()
        val superficieFechadaOrientada = problemasTopologicos.none {
            it.contains("aresta aberta", ignoreCase = true) ||
                it.contains("arestas abertas", ignoreCase = true) ||
                it.contains("compartilhada por mais", ignoreCase = true) ||
                it.contains("orientação inconsistente", ignoreCase = true)
        }
        if (!superficieFechadaOrientada) return null

        val volume = AnaliseAvancadaMalha.calcularVolumeAssinado(malha)
        if (!volume.isFinite() || kotlin.math.abs(volume) < 1e-9) return null

        return if (volume < 0.0) {
            malha.copy(faces = malha.faces.map { Face3D(it.a, it.c, it.b) })
        } else {
            malha
        }
    }

    /**
     * Produz um diagnóstico legível para o painel do editor.
     * Os indicadores são geométricos/topológicos e não substituem um fatiador.
     */
    fun diagnosticar(malha: Malha3D): List<String> {
        val dados = DadosMalha3D(
            vertices = malha.vertices.flatMap { listOf(it.x, it.y, it.z) },
            indices = malha.faces.flatMap { listOf(it.a, it.b, it.c) }
        )
        val basicos = dados.diagnosticar()
        if (basicos.isNotEmpty()) return basicos

        val arestas = FerramentasTopologicas3D.arestasDaMalha(malha)
        val verticesUsados = malha.faces
            .flatMap { listOf(it.a, it.b, it.c) }
            .toSet()
        val verticesIsolados = malha.vertices.indices.count { it !in verticesUsados }
        val facesDuplicadas = malha.faces
            .map { listOf(it.a, it.b, it.c).sorted() }
            .groupingBy { it }
            .eachCount()
            .values
            .sumOf { (it - 1).coerceAtLeast(0) }

        return buildList {
            add("Resumo: ${malha.vertices.size} vértice(s), ${arestas.size} aresta(s) única(s) e ${malha.faces.size} face(s).")
            if (verticesIsolados > 0) {
                add(if (verticesIsolados == 1) "1 vértice não está conectado a nenhuma face." else "$verticesIsolados vértices não estão conectados a nenhuma face.")
            }
            if (facesDuplicadas > 0) {
                add(if (facesDuplicadas == 1) "1 face duplicada foi encontrada." else "$facesDuplicadas faces duplicadas foram encontradas.")
            }
            addAll(AnaliseAvancadaMalha.analisar(malha))
            if (isEmpty()) {
                add("Nenhum problema básico foi identificado. Faça também a validação final no fatiador.")
            }
        }.distinct()
    }
}
