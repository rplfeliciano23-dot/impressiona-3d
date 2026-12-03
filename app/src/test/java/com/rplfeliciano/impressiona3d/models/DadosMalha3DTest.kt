package com.rplfeliciano.impressiona3d.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DadosMalha3DTest {
    private val vertices = listOf(0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f)
    private val indices = listOf(0, 1, 2)

    @Test fun trianguloValidoDevePassar() {
        val malha = DadosMalha3D(vertices, indices)
        assertTrue(malha.validar())
        assertTrue(malha.diagnosticar().isEmpty())
    }

    @Test fun indiceForaDaFaixaDeveFalhar() {
        assertFalse(DadosMalha3D(vertices, listOf(0, 1, 9)).validar())
    }

    @Test fun trianguloComVerticesRepetidosDeveFalhar() {
        assertFalse(DadosMalha3D(vertices, listOf(0, 1, 1)).validar())
    }

    @Test fun trianguloColinearDeveFalhar() {
        val malha = DadosMalha3D(listOf(0f, 0f, 0f, 1f, 0f, 0f, 2f, 0f, 0f), indices)
        assertFalse(malha.validar())
    }

    @Test fun trianguloAbertoDeveSerIdentificadoNaTopologia() {
        val malha = DadosMalha3D(vertices, indices)
        assertTrue(malha.diagnosticarTopologia().any { it.contains("arestas abertas") })
    }

    @Test fun tetraedroFechadoEOrientadoDevePassarNaTopologia() {
        val malha = DadosMalha3D(
            listOf(0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f),
            listOf(0, 2, 1, 0, 1, 3, 0, 3, 2, 1, 2, 3)
        )
        assertTrue(malha.diagnosticarTopologia().single().contains("compatível com uma superfície fechada"))
    }

    @Test fun coordenadaNaoFinitaDeveFalhar() {
        val malha = DadosMalha3D(
            listOf(0f, 0f, 0f, Float.NaN, 0f, 0f, 0f, 1f, 0f),
            indices
        )
        assertFalse(malha.validar())
    }

    @Test fun mascaraValidaComUmValorPorVerticeDevePassar() {
        assertTrue(DadosMalha3D(vertices, indices, listOf(0f, 0.5f, 1f)).validar())
    }

    @Test fun mascaraComQuantidadeIncorretaDeveFalhar() {
        assertFalse(DadosMalha3D(vertices, indices, listOf(1f, 0f)).validar())
    }

    @Test fun mascaraForaDoIntervaloDeveFalhar() {
        assertFalse(DadosMalha3D(vertices, indices, listOf(0f, 1.2f, 1f)).validar())
    }
}
