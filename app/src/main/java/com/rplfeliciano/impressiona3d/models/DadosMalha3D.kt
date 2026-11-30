package com.rplfeliciano.impressiona3d.models

/**
 * Geometria triangular personalizada armazenada junto de uma peça.
 *
 * As posições são mantidas em coordenadas normalizadas. As dimensões
 * da Peca3D determinam o tamanho físico em milímetros.
 */
data class DadosMalha3D(
    val vertices: List<Float>,
    val indices: List<Int>
) {
    fun validar(): Boolean {
        if (vertices.isEmpty() || vertices.size % 3 != 0) return false
        if (indices.isEmpty() || indices.size % 3 != 0) return false
        val quantidadeVertices = vertices.size / 3
        return indices.all { it in 0 until quantidadeVertices } &&
            vertices.all { it.isFinite() }
    }
}
