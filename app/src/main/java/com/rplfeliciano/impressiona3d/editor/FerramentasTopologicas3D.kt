package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.sqrt

/**
 * Ferramentas de edição não destrutivas em relação à malha de entrada:
 * cada operação devolve uma nova Malha3D.
 *
 * Unidades de raio e deslocamento são as mesmas usadas pela geometria recebida.
 */
object FerramentasTopologicas3D {

    data class Aresta(val inicio: Int, val fim: Int) {
        init { require(inicio != fim) }
        fun chave(): Pair<Int, Int> = minOf(inicio, fim) to maxOf(inicio, fim)
    }

    data class Selecao(
        val vertices: Set<Int> = emptySet(),
        val arestas: Set<Pair<Int, Int>> = emptySet(),
        val faces: Set<Int> = emptySet()
    )

    enum class Pincel { MOVER, EMPURRAR, PUXAR, SUAVIZAR, INFLAR, ACHATAR }

    fun arestasDaMalha(malha: Malha3D): List<Aresta> {
        val unicas = linkedMapOf<Pair<Int, Int>, Aresta>()
        malha.faces.forEach { face ->
            listOf(face.a to face.b, face.b to face.c, face.c to face.a).forEach { (a, b) ->
                if (a in malha.vertices.indices && b in malha.vertices.indices && a != b) {
                    val chave = minOf(a, b) to maxOf(a, b)
                    unicas.putIfAbsent(chave, Aresta(chave.first, chave.second))
                }
            }
        }
        return unicas.values.toList()
    }


    /**
     * Divide a malha em shells independentes conectados por arestas.
     * Cada resultado recebe índices locais compactados e mantém a geometria.
     */
    fun separarComponentesConectados(malha: Malha3D): List<Malha3D> {
        require(malha.faces.all { f ->
            listOf(f.a, f.b, f.c).all { it in malha.vertices.indices } &&
                setOf(f.a, f.b, f.c).size == 3
        }) { "A malha contém faces inválidas." }
        if (malha.faces.isEmpty()) return listOf(malha)
        val facesPorAresta = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        malha.faces.forEachIndexed { indice, face ->
            listOf(face.a to face.b, face.b to face.c, face.c to face.a).forEach { (a, b) ->
                val chave = minOf(a, b) to maxOf(a, b)
                facesPorAresta.getOrPut(chave) { mutableListOf() }.add(indice)
            }
        }
        val adjacencias = Array(malha.faces.size) { linkedSetOf<Int>() }
        facesPorAresta.values.forEach { incidentes ->
            incidentes.forEach { a -> incidentes.forEach { b -> if (a != b) adjacencias[a].add(b) } }
        }
        val visitadas = BooleanArray(malha.faces.size)
        val componentes = mutableListOf<Malha3D>()
        for (inicio in malha.faces.indices) {
            if (visitadas[inicio]) continue
            val fila = ArrayDeque<Int>()
            val facesComponente = mutableListOf<Int>()
            fila.add(inicio)
            visitadas[inicio] = true
            while (fila.isNotEmpty()) {
                val atual = fila.removeFirst()
                facesComponente += atual
                adjacencias[atual].forEach { vizinha ->
                    if (!visitadas[vizinha]) {
                        visitadas[vizinha] = true
                        fila.add(vizinha)
                    }
                }
            }
            val indicesAntigos = facesComponente
                .flatMap { indice -> val f = malha.faces[indice]; listOf(f.a, f.b, f.c) }
                .distinct()
                .sorted()
            val remapeamento = indicesAntigos.withIndex().associate { it.value to it.index }
            val vertices = indicesAntigos.map { malha.vertices[it] }
            val faces = facesComponente.map { indice ->
                val f = malha.faces[indice]
                Face3D(remapeamento.getValue(f.a), remapeamento.getValue(f.b), remapeamento.getValue(f.c))
            }
            componentes += Malha3D(
                nome = if (componentes.isEmpty()) malha.nome else "${malha.nome} - Parte ${componentes.size + 1}",
                vertices = vertices,
                faces = faces
            )
        }
        return componentes
    }

    fun selecionarShell(malha: Malha3D, faceInicial: Int): Selecao {
        require(faceInicial in malha.faces.indices) { "Face não encontrada." }
        val adjacencias = Array(malha.faces.size) { mutableSetOf<Int>() }
        val facesPorAresta = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        malha.faces.forEachIndexed { i, f ->
            listOf(f.a to f.b, f.b to f.c, f.c to f.a).forEach { (a, b) ->
                val key = minOf(a, b) to maxOf(a, b)
                facesPorAresta.getOrPut(key) { mutableListOf() }.add(i)
            }
        }
        facesPorAresta.values.forEach { faces ->
            faces.forEach { a -> faces.forEach { b -> if (a != b) adjacencias[a].add(b) } }
        }
        val visitadas = linkedSetOf<Int>()
        val fila = ArrayDeque<Int>()
        fila.add(faceInicial)
        while (fila.isNotEmpty()) {
            val atual = fila.removeFirst()
            if (!visitadas.add(atual)) continue
            adjacencias[atual].forEach { if (it !in visitadas) fila.add(it) }
        }
        val vertices = visitadas.flatMap { f -> listOf(malha.faces[f].a, malha.faces[f].b, malha.faces[f].c) }.toSet()
        val arestas = visitadas.flatMap { i ->
            val f = malha.faces[i]
            listOf(f.a to f.b, f.b to f.c, f.c to f.a).map { minOf(it.first, it.second) to maxOf(it.first, it.second) }
        }.toSet()
        return Selecao(vertices, arestas, visitadas)
    }

    /** Clona a face e seus três vértices, mantendo a face original intacta. */
    fun clonarFace(malha: Malha3D, indiceFace: Int): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        val f = malha.faces[indiceFace]
        require(listOf(f.a, f.b, f.c).all { it in malha.vertices.indices }) { "A face possui índices inválidos." }
        val novos = malha.vertices.toMutableList()
        val a = novos.size; novos.add(malha.vertices[f.a])
        val b = novos.size; novos.add(malha.vertices[f.b])
        val c = novos.size; novos.add(malha.vertices[f.c])
        return malha.copy(vertices = novos, faces = malha.faces + Face3D(a, b, c))
    }

    /** Separa a face duplicando seus vértices e substituindo somente a face escolhida. */
    fun destacarFace(malha: Malha3D, indiceFace: Int): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        val faces = malha.faces.toMutableList()
        val vertices = malha.vertices.toMutableList()
        val f = faces[indiceFace]
        val a = vertices.size; vertices.add(vertices[f.a])
        val b = vertices.size; vertices.add(vertices[f.b])
        val c = vertices.size; vertices.add(vertices[f.c])
        faces[indiceFace] = Face3D(a, b, c)
        return malha.copy(vertices = vertices, faces = faces)
    }

    fun inverterFace(malha: Malha3D, indiceFace: Int): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        return malha.copy(faces = malha.faces.toMutableList().also {
            val f = it[indiceFace]
            it[indiceFace] = Face3D(f.a, f.c, f.b)
        })
    }

    /**
     * Subdivide a face selecionada em quatro triângulos e divide também
     * as faces vizinhas que compartilham suas arestas. Isso evita T-junctions
     * e mantém a conectividade da superfície.
     */
    fun subdividirFace(malha: Malha3D, indiceFace: Int): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        val face = malha.faces[indiceFace]
        require(listOf(face.a, face.b, face.c).all { it in malha.vertices.indices }) {
            "A face possui índices inválidos."
        }
        var resultado = malha
        listOf(face.a to face.b, face.b to face.c, face.c to face.a).forEach { aresta ->
            resultado = OperacoesMalha3D.dividirAresta(resultado, aresta)
        }
        return resultado
    }

    /** Suavização Laplaciana simples; vértices sem vizinhos permanecem inalterados. */
    fun suavizar(malha: Malha3D, iteracoes: Int = 1, intensidade: Float = 0.5f): Malha3D {
        require(iteracoes in 1..20) { "Use entre 1 e 20 iterações." }
        require(intensidade in 0f..1f) { "A intensidade deve estar entre 0 e 1." }
        val vizinhos = Array(malha.vertices.size) { linkedSetOf<Int>() }
        malha.faces.forEach { f ->
            if (f.a in vizinhos.indices && f.b in vizinhos.indices && f.c in vizinhos.indices) {
                vizinhos[f.a].addAll(listOf(f.b, f.c))
                vizinhos[f.b].addAll(listOf(f.a, f.c))
                vizinhos[f.c].addAll(listOf(f.a, f.b))
            }
        }
        var atual = malha.vertices
        repeat(iteracoes) {
            atual = atual.mapIndexed { i, v ->
                val adj = vizinhos[i]
                if (adj.isEmpty()) v else {
                    val media = adj.map { atual[it] }
                    val mx = media.sumOf { it.x.toDouble() }.toFloat() / media.size
                    val my = media.sumOf { it.y.toDouble() }.toFloat() / media.size
                    val mz = media.sumOf { it.z.toDouble() }.toFloat() / media.size
                    Vertice3D(v.x + (mx-v.x)*intensidade, v.y + (my-v.y)*intensidade, v.z + (mz-v.z)*intensidade)
                }
            }
        }
        return malha.copy(vertices = atual)
    }

    /** Aplica pincel esférico com queda linear de influência até o raio. */
    fun aplicarPincel(
        malha: Malha3D,
        centro: Vertice3D,
        raio: Float,
        intensidade: Float,
        pincel: Pincel,
        deslocamento: Vertice3D = Vertice3D(0f, 0f, 0f)
    ): Malha3D {
        require(raio > 0f && raio.isFinite()) { "O raio deve ser positivo." }
        require(intensidade in 0f..1f && intensidade.isFinite()) { "A intensidade deve estar entre 0 e 1." }
        val normais = normaisPorVertice(malha)
        val vizinhos = Array(malha.vertices.size) { linkedSetOf<Int>() }
        malha.faces.forEach { f ->
            if (f.a in vizinhos.indices && f.b in vizinhos.indices && f.c in vizinhos.indices) {
                vizinhos[f.a].addAll(listOf(f.b, f.c))
                vizinhos[f.b].addAll(listOf(f.a, f.c))
                vizinhos[f.c].addAll(listOf(f.a, f.b))
            }
        }
        val indiceCentro = malha.vertices.indices.minByOrNull { indice ->
            val v = malha.vertices[indice]
            val dx = v.x - centro.x
            val dy = v.y - centro.y
            val dz = v.z - centro.z
            dx * dx + dy * dy + dz * dz
        }
        val normalCentro = indiceCentro?.let { normais[it] } ?: Vertice3D(0f, 1f, 0f)
        val raio2 = raio * raio
        val vertices = malha.vertices.mapIndexed { i, v ->
            val dx = v.x-centro.x; val dy = v.y-centro.y; val dz = v.z-centro.z
            val dist2 = dx*dx+dy*dy+dz*dz
            if (dist2 >= raio2) return@mapIndexed v
            val influencia = (1f - sqrt(dist2)/raio) * intensidade
            when (pincel) {
                Pincel.MOVER -> Vertice3D(v.x+deslocamento.x*influencia, v.y+deslocamento.y*influencia, v.z+deslocamento.z*influencia)
                Pincel.EMPURRAR, Pincel.PUXAR -> {
                    val sinal = if (pincel == Pincel.EMPURRAR) 1f else -1f
                    val n = normais[i]
                    Vertice3D(v.x+n.x*influencia*sinal, v.y+n.y*influencia*sinal, v.z+n.z*influencia*sinal)
                }
                Pincel.SUAVIZAR -> {
                    val adj = vizinhos[i]
                    if (adj.isEmpty()) v else {
                        val media = adj.map { malha.vertices[it] }
                        Vertice3D(
                            v.x+(media.map { it.x }.average().toFloat()-v.x)*influencia,
                            v.y+(media.map { it.y }.average().toFloat()-v.y)*influencia,
                            v.z+(media.map { it.z }.average().toFloat()-v.z)*influencia
                        )
                    }
                }
                Pincel.INFLAR -> Vertice3D(
                    v.x + normais[i].x * influencia,
                    v.y + normais[i].y * influencia,
                    v.z + normais[i].z * influencia
                )
                Pincel.ACHATAR -> {
                    val distanciaPlano =
                        (v.x - centro.x) * normalCentro.x +
                        (v.y - centro.y) * normalCentro.y +
                        (v.z - centro.z) * normalCentro.z
                    Vertice3D(
                        v.x - normalCentro.x * distanciaPlano * influencia,
                        v.y - normalCentro.y * distanciaPlano * influencia,
                        v.z - normalCentro.z * distanciaPlano * influencia
                    )
                }
            }
        }
        return malha.copy(vertices = vertices)
    }

    private fun normaisPorVertice(malha: Malha3D): List<Vertice3D> {
        val acumuladas = MutableList(malha.vertices.size) { Vertice3D(0f,0f,0f) }
        malha.faces.forEach { f ->
            if (f.a !in acumuladas.indices || f.b !in acumuladas.indices || f.c !in acumuladas.indices) return@forEach
            val a=malha.vertices[f.a]; val b=malha.vertices[f.b]; val c=malha.vertices[f.c]
            val ux=b.x-a.x; val uy=b.y-a.y; val uz=b.z-a.z
            val vx=c.x-a.x; val vy=c.y-a.y; val vz=c.z-a.z
            val n=Vertice3D(uy*vz-uz*vy, uz*vx-ux*vz, ux*vy-uy*vx)
            listOf(f.a,f.b,f.c).forEach { i ->
                val old=acumuladas[i]
                acumuladas[i]=Vertice3D(old.x+n.x,old.y+n.y,old.z+n.z)
            }
        }
        return acumuladas.map { n ->
            val len=sqrt(n.x*n.x+n.y*n.y+n.z*n.z)
            if (len <= 1e-8f) Vertice3D(0f,1f,0f) else Vertice3D(n.x/len,n.y/len,n.z/len)
        }
    }
}
