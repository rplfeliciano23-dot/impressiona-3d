package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.SculptMesh

/**
 * Operações topológicas de seleção para vértices e faces.
 * São puras: recebem uma seleção e devolvem outra, sem alterar a malha.
 */
object OperacoesSelecaoMalha {

    fun inverterVertices(malha: SculptMesh, selecao: Set<Int>): Set<Int> =
        (0 until malha.vertexCount).filterTo(linkedSetOf()) { it !in selecao }

    fun crescerVertices(malha: SculptMesh, selecao: Set<Int>): Set<Int> {
        val resultado = selecao.filterTo(linkedSetOf()) { it in 0 until malha.vertexCount }
        selecao.forEach { vertice ->
            if (vertice in malha.neighbors.indices) {
                malha.neighbors[vertice].forEach { resultado.add(it) }
            }
        }
        return resultado
    }

    /** Remove a borda da seleção: um vértice só permanece se todos os vizinhos também estiverem selecionados. */
    fun reduzirVertices(malha: SculptMesh, selecao: Set<Int>): Set<Int> =
        selecao.filterTo(linkedSetOf()) { vertice ->
            vertice in malha.neighbors.indices &&
                malha.neighbors[vertice].isNotEmpty() &&
                malha.neighbors[vertice].all { it in selecao }
        }

    fun inverterFaces(malha: SculptMesh, selecao: Set<Int>): Set<Int> =
        (0 until malha.triangleCount).filterTo(linkedSetOf()) { it !in selecao }

    fun crescerFaces(malha: SculptMesh, selecao: Set<Int>): Set<Int> {
        val resultado = selecao.filterTo(linkedSetOf()) { it in 0 until malha.triangleCount }
        val facesPorAresta = construirFacesPorAresta(malha)
        selecao.forEach { face ->
            if (face !in 0 until malha.triangleCount) return@forEach
            val a = malha.indices[face * 3]
            val b = malha.indices[face * 3 + 1]
            val c = malha.indices[face * 3 + 2]
            listOf(chave(a, b), chave(b, c), chave(c, a)).forEach { aresta ->
                facesPorAresta[aresta].orEmpty().forEach { resultado.add(it) }
            }
        }
        return resultado
    }

    /** Remove faces de contorno que compartilham uma aresta com uma face não selecionada. */
    fun reduzirFaces(malha: SculptMesh, selecao: Set<Int>): Set<Int> {
        if (selecao.isEmpty()) return emptySet()
        val facesPorAresta = construirFacesPorAresta(malha)
        return selecao.filterTo(linkedSetOf()) { face ->
            if (face !in 0 until malha.triangleCount) return@filterTo false
            val a = malha.indices[face * 3]
            val b = malha.indices[face * 3 + 1]
            val c = malha.indices[face * 3 + 2]
            listOf(chave(a, b), chave(b, c), chave(c, a)).all { aresta ->
                facesPorAresta[aresta].orEmpty().all { it in selecao }
            }
        }
    }

    private fun construirFacesPorAresta(malha: SculptMesh): Map<Long, List<Int>> {
        val mapa = HashMap<Long, MutableList<Int>>()
        for (face in 0 until malha.triangleCount) {
            val a = malha.indices[face * 3]
            val b = malha.indices[face * 3 + 1]
            val c = malha.indices[face * 3 + 2]
            listOf(chave(a, b), chave(b, c), chave(c, a)).forEach { chave ->
                mapa.getOrPut(chave) { mutableListOf() }.add(face)
            }
        }
        return mapa
    }

    private fun chave(a: Int, b: Int): Long {
        val menor = minOf(a, b)
        val maior = maxOf(a, b)
        return (menor.toLong() shl 32) or (maior.toLong() and 0xFFFFFFFFL)
    }
}
