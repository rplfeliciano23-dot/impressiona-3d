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
    /**
     * Retorna problemas estruturais e geométricos básicos da malha.
     * Não substitui uma análise topológica completa de malha fechada.
     */
    fun diagnosticar(): List<String> {
        val problemas = mutableListOf<String>()
        if (vertices.isEmpty()) problemas.add("A malha não possui vértices.")
        if (vertices.size % 3 != 0) problemas.add("A lista de vértices não forma coordenadas XYZ completas.")
        if (indices.isEmpty()) problemas.add("A malha não possui triângulos.")
        if (indices.size % 3 != 0) problemas.add("A lista de índices não forma triângulos completos.")
        if (vertices.any { !it.isFinite() }) problemas.add("A malha contém coordenadas não finitas.")
        if (vertices.isEmpty() || vertices.size % 3 != 0 || indices.isEmpty() || indices.size % 3 != 0) {
            return problemas.distinct()
        }

        val quantidadeVertices = vertices.size / 3
        indices.forEachIndexed { indice, valor ->
            if (valor !in 0 until quantidadeVertices) {
                problemas.add("O índice $indice referencia um vértice inexistente.")
            }
        }
        if (problemas.isNotEmpty()) return problemas.distinct()

        var degenerados = 0
        for (i in indices.indices step 3) {
            val ia = indices[i]
            val ib = indices[i + 1]
            val ic = indices[i + 2]
            if (ia == ib || ib == ic || ia == ic) {
                degenerados++
                continue
            }

            val ax = vertices[ia * 3]
            val ay = vertices[ia * 3 + 1]
            val az = vertices[ia * 3 + 2]
            val bx = vertices[ib * 3]
            val by = vertices[ib * 3 + 1]
            val bz = vertices[ib * 3 + 2]
            val cx = vertices[ic * 3]
            val cy = vertices[ic * 3 + 1]
            val cz = vertices[ic * 3 + 2]

            val ux = bx - ax
            val uy = by - ay
            val uz = bz - az
            val vx = cx - ax
            val vy = cy - ay
            val vz = cz - az
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            val areaDuplaAoQuadrado = nx * nx + ny * ny + nz * nz
            if (!areaDuplaAoQuadrado.isFinite() || areaDuplaAoQuadrado <= 1e-12f) {
                degenerados++
            }
        }
        if (degenerados > 0) {
            problemas.add("$degenerados triângulo(s) possuem área nula ou vértices repetidos.")
        }
        return problemas.distinct()
    }

    fun validar(): Boolean = diagnosticar().isEmpty()
}
