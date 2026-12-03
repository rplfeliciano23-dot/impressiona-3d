package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.SculptMesh
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class OperacoesMascaraEsculturaTest {

    private fun malhaTriangular() = SculptMesh(
        vertices = floatArrayOf(
            0f, 0f, 0f,
            1f, 0f, 0f,
            0f, 1f, 0f,
            1f, 1f, 0f
        ),
        indices = intArrayOf(0, 1, 2, 1, 3, 2)
    )

    @Test fun inverterEClampearValores() {
        assertArrayEquals(floatArrayOf(1f, 0.5f, 0f), OperacoesMascaraEscultura.inverter(floatArrayOf(0f, 0.5f, 1f)), 0.0001f)
    }

    @Test fun expandirPropagaProtecaoAosVizinhos() {
        val malha = malhaTriangular()
        val resultado = OperacoesMascaraEscultura.expandir(malha, floatArrayOf(1f, 0f, 0f, 0f))
        assertEquals(1f, resultado[1], 0.0001f)
        assertEquals(1f, resultado[2], 0.0001f)
    }

    @Test fun limparCriaMascaraLivre() {
        assertArrayEquals(floatArrayOf(0f, 0f, 0f), OperacoesMascaraEscultura.limpar(3), 0f)
    }

    @Test fun selecaoDeFacesGeraMascaraPorVertice() {
        val resultado = OperacoesMascaraEscultura.aPartirDeFaces(malhaTriangular(), setOf(1))
        assertArrayEquals(floatArrayOf(0f, 1f, 1f, 1f), resultado, 0f)
    }

    @Test fun suavizarMantemValoresNoIntervalo() {
        val malha = malhaTriangular()
        val resultado = OperacoesMascaraEscultura.suavizar(malha, floatArrayOf(1f, 0f, 0f, 0f), 1f)
        assertEquals(true, resultado.all { it in 0f..1f })
    }
}
