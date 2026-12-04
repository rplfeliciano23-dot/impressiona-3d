package com.rplfeliciano.impressiona3d.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FabricaMalhasEsculturaTest {

    private fun limites(malha: SculptMesh, eixo: Int): Pair<Float, Float> {
        val valores = (0 until malha.vertexCount).map { malha.vertices[it * 3 + eixo] }
        return valores.minOrNull()!! to valores.maxOrNull()!!
    }

    @Test
    fun cuboSelecionadoMantemFormaEProporcoesAoEntrarNaEscultura() {
        val peca = Peca3D(
            nome = "Cubo retangular",
            tipo = "Cubo",
            largura = 10f,
            profundidade = 30f,
            altura = 20f
        )

        val malha = FabricaMalhasEscultura.criarParaPeca(peca)

        assertEquals(-1f / 3f, limites(malha, 0).first, 0.0001f)
        assertEquals(1f / 3f, limites(malha, 0).second, 0.0001f)
        assertEquals(-2f / 3f, limites(malha, 1).first, 0.0001f)
        assertEquals(2f / 3f, limites(malha, 1).second, 0.0001f)
        assertEquals(-1f, limites(malha, 2).first, 0.0001f)
        assertEquals(1f, limites(malha, 2).second, 0.0001f)
    }

    @Test
    fun cilindroSelecionadoGeraMalhaCilindricaComProporcoesCorretas() {
        val peca = Peca3D(
            nome = "Pino",
            tipo = "Cilindro",
            largura = 12f,
            profundidade = 12f,
            altura = 30f
        )

        val malha = FabricaMalhasEscultura.criarParaPeca(peca)

        assertEquals(-0.4f, limites(malha, 0).first, 0.0001f)
        assertEquals(0.4f, limites(malha, 0).second, 0.0001f)
        assertEquals(-1f, limites(malha, 1).first, 0.0001f)
        assertEquals(1f, limites(malha, 1).second, 0.0001f)
        assertEquals(-0.4f, limites(malha, 2).first, 0.0001f)
        assertEquals(0.4f, limites(malha, 2).second, 0.0001f)
        assertTrue(malha.indices.all { it in 0 until malha.vertexCount })
    }

    @Test
    fun novaEsculturaDeCilindroTemTampasEIndicesValidos() {
        val malha = FabricaMalhasEscultura.criarCilindroSubdividido(segmentos = 24)

        assertTrue(malha.vertexCount > 24)
        assertTrue(malha.triangleCount == 24 * 4)
        assertTrue(malha.indices.all { it in 0 until malha.vertexCount })
    }
}
