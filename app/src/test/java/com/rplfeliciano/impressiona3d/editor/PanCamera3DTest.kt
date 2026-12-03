package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class PanCamera3DTest {
    @Test
    fun arrastarParaDireitaMoveCenaParaDireita() {
        val resultado = PanCamera3D.calcular(0f, 0f, 100f, 0f, 1000, 3f)
        assertEquals(true, resultado.first > 0f)
        assertEquals(0f, resultado.second, 0.0001f)
    }

    @Test
    fun arrastarParaBaixoMoveCenaParaBaixo() {
        val resultado = PanCamera3D.calcular(0f, 0f, 0f, 100f, 1000, 3f)
        assertEquals(true, resultado.second < 0f)
        assertEquals(0f, resultado.first, 0.0001f)
    }

    @Test
    fun panAcompanhaZoomEAlturaDoViewport() {
        val perto = PanCamera3D.calcular(0f, 0f, 50f, 0f, 1000, 6f).first
        val longe = PanCamera3D.calcular(0f, 0f, 50f, 0f, 1000, 3f).first
        val telaMenor = PanCamera3D.calcular(0f, 0f, 50f, 0f, 500, 3f).first
        assertEquals(perto, longe * 2f, 0.0001f)
        assertEquals(telaMenor, longe * 2f, 0.0001f)
    }

    @Test
    fun panFicaDentroDosLimites() {
        val resultado = PanCamera3D.calcular(7.9f, -7.9f, 100000f, 100000f, 100, 12f)
        assertEquals(8f, resultado.first, 0.0001f)
        assertEquals(-8f, resultado.second, 0.0001f)
    }

    @Test
    fun dadosInvalidosNaoAlteramCamera() {
        val resultado = PanCamera3D.calcular(1.5f, -2f, Float.NaN, 10f, 1000, 3f)
        assertEquals(1.5f, resultado.first, 0.0001f)
        assertEquals(-2f, resultado.second, 0.0001f)
    }
}
