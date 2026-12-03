package com.rplfeliciano.impressiona3d.models

/**
 * Geometria triangular personalizada armazenada junto de uma peça.
 *
 * As posições são mantidas em coordenadas normalizadas. As dimensões
 * da Peca3D determinam o tamanho físico em milímetros.
 */
data class DadosMalha3D(
    val vertices: List<Float>,
    val indices: List<Int>,
    /** Intensidade de proteção por vértice (0..1). Vazio em projetos antigos. */
    val mascara: List<Float> = emptyList()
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
        if (mascara.isNotEmpty() && mascara.size != quantidadeVertices) {
            problemas.add("A máscara deve possuir exatamente um valor por vértice.")
        }
        if (mascara.any { !it.isFinite() || it !in 0f..1f }) {
            problemas.add("A máscara contém valores inválidos; use valores entre 0 e 1.")
        }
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
            if (!areaDuplaAoQuadrado.isFinite() || areaDuplaAoQuadrado <= 1e-12f) degenerados++
        }
        if (degenerados > 0) problemas.add("$degenerados triângulo(s) possuem área nula ou vértices repetidos.")
        return problemas.distinct()
    }

    /**
     * Verifica a incidência e a orientação das arestas.
     * Uma malha fechada/manifold normalmente possui cada aresta em exatamente
     * dois triângulos, com sentidos opostos. O método é diagnóstico e não
     * altera a malha nem impede a visualização de superfícies abertas.
     */
    fun diagnosticarTopologia(): List<String> {
        val problemasBasicos = diagnosticar()
        if (problemasBasicos.isNotEmpty()) return problemasBasicos
        data class Aresta(var ocorrencias: Int = 0, var orientacao: Int = 0)
        val arestas = HashMap<Long, Aresta>()
        fun registrarAresta(inicio: Int, fim: Int) {
            val menor = minOf(inicio, fim)
            val maior = maxOf(inicio, fim)
            val chave = (menor.toLong() shl 32) or (maior.toLong() and 0xFFFFFFFFL)
            val aresta = arestas.getOrPut(chave) { Aresta() }
            aresta.ocorrencias++
            aresta.orientacao += if (inicio < fim) 1 else -1
        }
        for (i in indices.indices step 3) {
            val a = indices[i]
            val b = indices[i + 1]
            val c = indices[i + 2]
            registrarAresta(a, b)
            registrarAresta(b, c)
            registrarAresta(c, a)
        }
        val abertas = arestas.values.count { it.ocorrencias == 1 }
        val naoManifold = arestas.values.count { it.ocorrencias > 2 }
        val orientacaoInconsistente = arestas.values.count { it.ocorrencias == 2 && it.orientacao != 0 }
        return buildList {
            if (abertas > 0) add(if (abertas == 1) "1 aresta aberta: a superfície pode não estar fechada." else "$abertas arestas abertas: a superfície pode não estar fechada.")
            if (naoManifold > 0) add(if (naoManifold == 1) "1 aresta compartilhada por mais de dois triângulos." else "$naoManifold arestas compartilhadas por mais de dois triângulos.")
            if (orientacaoInconsistente > 0) add(if (orientacaoInconsistente == 1) "1 aresta possui orientação inconsistente entre faces." else "$orientacaoInconsistente arestas possuem orientação inconsistente entre faces.")
            if (isEmpty()) add("A incidência das arestas é compatível com uma superfície fechada e orientada. Isso não substitui a validação do fatiador.")
        }
    }

    fun validar(): Boolean = diagnosticar().isEmpty()
}
