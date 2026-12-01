package com.rplfeliciano.impressiona3d.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReconstrutorCascaVisualTest {

    private fun silhuetaCheia(n: Int) = SilhuetaBinaria(
        largura = n,
        altura = n,
        pixels = BooleanArray(n * n) { true }
    )

    @Test
    fun tresSilhuetasCheiasGeramVolumeFechado() {
        val n = 8
        val resultado = ReconstrutorCascaVisual.reconstruir(
            frente = silhuetaCheia(n),
            lateral = silhuetaCheia(n),
            superior = silhuetaCheia(n),
            resolucao = n
        )

        assertEquals(n * n * n, resultado.voxelsOcupados)
        assertTrue(resultado.malha.validar())
        assertTrue(resultado.malha.diagnosticarTopologia().none {
            it.contains("aresta aberta") || it.contains("mais de dois triângulos") ||
                it.contains("orientação inconsistente")
        })
    }

    @Test
    fun intersecaoDeSilhuetasRestringeVolume() {
        val n = 8
        val pixels = BooleanArray(n * n)
        for (y in 2..5) {
            for (x in 2..5) pixels[y * n + x] = true
        }
        val quadrado = SilhuetaBinaria(n, n, pixels)

        val resultado = ReconstrutorCascaVisual.reconstruir(
            frente = quadrado,
            lateral = quadrado,
            superior = quadrado,
            resolucao = n
        )

        assertEquals(4 * 4 * 4, resultado.voxelsOcupados)
        assertTrue(resultado.malha.validar())
    }

    @Test(expected = IllegalArgumentException::class)
    fun silhuetasSemIntersecaoFalhamComMensagemClara() {
        val n = 8
        val vazia = SilhuetaBinaria(n, n, BooleanArray(n * n))
        ReconstrutorCascaVisual.reconstruir(vazia, vazia, vazia, n)
    }
}
