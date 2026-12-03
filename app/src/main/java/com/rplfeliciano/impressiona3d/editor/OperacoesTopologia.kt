package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.SculptMesh
import kotlin.math.max

/**
 * Operações topológicas seguras para a malha triangular do editor.
 * A seleção de faces usa índices de triângulos, mantendo o formato STL.
 */
object OperacoesTopologia {

    fun extrudarFaces(malha: SculptMesh, faces: Set<Int>, distancia: Float): SculptMesh? {
        val selecionadas = faces.filter { it in 0 until malha.triangleCount }.toSet()
        if (selecionadas.isEmpty() || distancia == 0f) return null

        val verticesSelecionados = selecionadas.flatMap { t ->
            listOf(malha.indices[t * 3], malha.indices[t * 3 + 1], malha.indices[t * 3 + 2])
        }.toSet()
        val deslocamento = FloatArray(malha.vertices.size)
        for (v in verticesSelecionados) {
            val o = v * 3
            deslocamento[o] = malha.normals[o] * distancia
            deslocamento[o + 1] = malha.normals[o + 1] * distancia
            deslocamento[o + 2] = malha.normals[o + 2] * distancia
        }

        val mapa = HashMap<Int, Int>()
        val vertices = malha.vertices.toMutableList()
        val cores = malha.colors?.toMutableList() ?: MutableList(malha.vertices.size) { 1f }
        val mascaras = malha.masks?.toMutableList() ?: MutableList(malha.vertexCount) { 0f }
        for (v in verticesSelecionados.sorted()) {
            val novo = vertices.size / 3
            mapa[v] = novo
            val o = v * 3
            vertices.add(malha.vertices[o] + deslocamento[o])
            vertices.add(malha.vertices[o + 1] + deslocamento[o + 1])
            vertices.add(malha.vertices[o + 2] + deslocamento[o + 2])
            cores.add(malha.colors?.get(o) ?: 1f)
            cores.add(malha.colors?.get(o + 1) ?: 1f)
            cores.add(malha.colors?.get(o + 2) ?: 1f)
            mascaras.add(malha.masks?.get(v) ?: 0f)
        }

        val indices = ArrayList<Int>()
        val arestas = HashMap<Long, Pair<Int, Int>>()
        val contagens = HashMap<Long, Int>()
        fun registrarAresta(a: Int, b: Int) {
            val lo = minOf(a, b); val hi = maxOf(a, b)
            val chave = (lo.toLong() shl 32) or (hi.toLong() and 0xffffffffL)
            arestas[chave] = a to b
            contagens[chave] = (contagens[chave] ?: 0) + 1
        }
        for (t in 0 until malha.triangleCount) {
            val o = t * 3
            val a = malha.indices[o]; val b = malha.indices[o + 1]; val c = malha.indices[o + 2]
            if (t in selecionadas) {
                indices.addAll(listOf(mapa.getValue(a), mapa.getValue(b), mapa.getValue(c)))
                registrarAresta(a, b); registrarAresta(b, c); registrarAresta(c, a)
            } else indices.addAll(listOf(a, b, c))
        }
        for ((chave, quantidade) in contagens) {
            if (quantidade != 1) continue
            val (a, b) = arestas.getValue(chave)
            val na = mapa.getValue(a); val nb = mapa.getValue(b)
            indices.addAll(listOf(a, b, nb, a, nb, na))
        }
        return SculptMesh(vertices.toFloatArray(), indices.toIntArray(), cores.toFloatArray(), mascaras.toFloatArray())
    }

    /**
     * Chanfro/inset de face triangular: cria uma borda inclinada e uma face interna.
     * A largura é limitada para não colapsar triângulos pequenos.
     */
    fun chanfrarFaces(malha: SculptMesh, faces: Set<Int>, largura: Float): SculptMesh? {
        val selecionadas = faces.filter { it in 0 until malha.triangleCount }.toSet()
        if (selecionadas.isEmpty() || largura <= 0f) return null
        val vertices = malha.vertices.toMutableList()
        val cores = malha.colors?.toMutableList() ?: MutableList(malha.vertices.size) { 1f }
        val mascaras = malha.masks?.toMutableList() ?: MutableList(malha.vertexCount) { 0f }
        val indices = ArrayList<Int>()
        for (t in 0 until malha.triangleCount) {
            val o = t * 3
            val a = malha.indices[o]; val b = malha.indices[o + 1]; val c = malha.indices[o + 2]
            if (t !in selecionadas) {
                indices.addAll(listOf(a, b, c)); continue
            }
            val centroX = (malha.vertices[a*3] + malha.vertices[b*3] + malha.vertices[c*3]) / 3f
            val centroY = (malha.vertices[a*3+1] + malha.vertices[b*3+1] + malha.vertices[c*3+1]) / 3f
            val centroZ = (malha.vertices[a*3+2] + malha.vertices[b*3+2] + malha.vertices[c*3+2]) / 3f
            val novos = intArrayOf(a, b, c).map { v ->
                val off = v * 3
                val dx = centroX - malha.vertices[off]
                val dy = centroY - malha.vertices[off + 1]
                val dz = centroZ - malha.vertices[off + 2]
                val comprimento = kotlin.math.sqrt(dx*dx + dy*dy + dz*dz).coerceAtLeast(0.0001f)
                val fator = (largura / comprimento).coerceIn(0.02f, 0.45f)
                val nx = malha.vertices[off] + dx * fator - malha.normals[off] * largura * 0.35f
                val ny = malha.vertices[off+1] + dy * fator - malha.normals[off+1] * largura * 0.35f
                val nz = malha.vertices[off+2] + dz * fator - malha.normals[off+2] * largura * 0.35f
                val id = vertices.size / 3
                vertices.add(nx); vertices.add(ny); vertices.add(nz)
                cores.add(malha.colors?.get(off) ?: 1f)
                cores.add(malha.colors?.get(off+1) ?: 1f)
                cores.add(malha.colors?.get(off+2) ?: 1f)
                mascaras.add(malha.masks?.get(v) ?: 0f)
                id
            }
            val i0 = novos[0]; val i1 = novos[1]; val i2 = novos[2]
            indices.addAll(listOf(i0, i1, i2))
            indices.addAll(listOf(a, b, i1, a, i1, i0))
            indices.addAll(listOf(b, c, i2, b, i2, i1))
            indices.addAll(listOf(c, a, i0, c, i0, i2))
        }
        return SculptMesh(vertices.toFloatArray(), indices.toIntArray(), cores.toFloatArray(), mascaras.toFloatArray())
    }
}
