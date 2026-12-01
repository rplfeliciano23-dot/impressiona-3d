package com.rplfeliciano.impressiona3d.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DadosMalha3DTest {

    @Test
    fun trianguloValidoDevePassar() {
        val malha = DadosMalha3D(
            vertices = listOf(
                0f, 0f, 0f,
                1f, 0f, 0f,
                0f, 1f, 0f
            ),
            indices = listOf(0, 1, 2)
        )
        assertTrue(malha.validar())
        assertTrue(malha.diagnosticar().isEmpty())
    }

    @Test
    fun indiceForaDaFaixaDeveFalhar() {
        val malha = DadosMalha3D(
            vertices = listOf(0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f),
            indices = listOf(0, 1, 9)
        )
        assertFalse(malha.validar())
    }

    @Test
    fun trianguloComVerticesRepetidosDeveFalhar() {
        val malha = DadosMalha3D(
            vertices = listOf(0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f),
            indices = listOf(0, 1, 1)
        )
        assertFalse(malha.validar())
    }

    @Test
    fun trianguloColinearDeveFalhar() {
        val malha = DadosMalha3D(
            vertices = listOf(
                0f, 0f, 0f,
                1f, 0f, 0f,
                2f, 0f, 0f
            ),
            indices = listOf(0, 1, 2)
        )
        assertFalse(malha.validar())
    }

    @Test
    fun coordenadaNaoFinitaDeveFalhar() {
        val malha = DadosMalha3D(
            vertices = listOf(
                0f, 0f, 0f,
                Float.NaN, 0f, 0f,
                0f, 1f, 0f
            ),
            indices = listOf(0, 1, 2)
        )
        assertFalse(malha.validar())
    }
}
