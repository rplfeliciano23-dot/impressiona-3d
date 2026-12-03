package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.SculptMesh

/**
 * Operações não destrutivas de máscara por vértice.
 *
 * Os valores variam de 0 (livre) a 1 (totalmente protegido).
 * Cada método devolve um novo array e não altera a malha recebida.
 */
object OperacoesMascaraEscultura {

    fun inverter(mascara: FloatArray): FloatArray =
        FloatArray(mascara.size) { i -> 1f - mascara[i].coerceIn(0f, 1f) }

    fun limpar(quantidadeVertices: Int): FloatArray =
        FloatArray(quantidadeVertices.coerceAtLeast(0))

    /** Dilata a máscara para os vizinhos topológicos dos vértices já protegidos. */
    fun expandir(malha: SculptMesh, mascara: FloatArray, intensidade: Float = 1f): FloatArray {
        require(mascara.size == malha.vertexCount) { "A máscara deve ter um valor por vértice." }
        val fator = intensidade.coerceIn(0f, 1f)
        val resultado = mascara.clone()
        for (v in 0 until malha.vertexCount) {
            var maiorVizinho = 0f
            for (vizinho in malha.neighbors[v]) {
                maiorVizinho = maxOf(maiorVizinho, mascara[vizinho].coerceIn(0f, 1f))
            }
            resultado[v] = maxOf(mascara[v].coerceIn(0f, 1f), maiorVizinho * fator)
        }
        return resultado
    }

    /** Contrai a máscara: regiões de borda perdem proteção conforme os vizinhos livres. */
    fun contrair(malha: SculptMesh, mascara: FloatArray, intensidade: Float = 1f): FloatArray {
        require(mascara.size == malha.vertexCount) { "A máscara deve ter um valor por vértice." }
        val fator = intensidade.coerceIn(0f, 1f)
        return FloatArray(malha.vertexCount) { v ->
            val atual = mascara[v].coerceIn(0f, 1f)
            val vizinhos = malha.neighbors[v]
            if (vizinhos.isEmpty()) atual
            else {
                val menorVizinho = vizinhos.minOf { mascara[it].coerceIn(0f, 1f) }
                (atual + (minOf(atual, menorVizinho) - atual) * fator).coerceIn(0f, 1f)
            }
        }
    }

    /** Suaviza a transição da máscara usando a média dos vizinhos. */
    fun suavizar(malha: SculptMesh, mascara: FloatArray, intensidade: Float = 0.5f): FloatArray {
        require(mascara.size == malha.vertexCount) { "A máscara deve ter um valor por vértice." }
        val fator = intensidade.coerceIn(0f, 1f)
        return FloatArray(malha.vertexCount) { v ->
            val vizinhos = malha.neighbors[v]
            if (vizinhos.isEmpty()) mascara[v].coerceIn(0f, 1f)
            else {
                val media = vizinhos.map { mascara[it].coerceIn(0f, 1f) }.average().toFloat()
                (mascara[v].coerceIn(0f, 1f) * (1f - fator) + media * fator).coerceIn(0f, 1f)
            }
        }
    }

    /** Converte a seleção de faces em máscara totalmente protegida por vértice. */
    fun aPartirDeFaces(malha: SculptMesh, faces: Set<Int>): FloatArray {
        val resultado = FloatArray(malha.vertexCount)
        faces.forEach { face ->
            if (face in 0 until malha.triangleCount) {
                for (k in 0..2) resultado[malha.indices[face * 3 + k]] = 1f
            }
        }
        return resultado
    }
}
