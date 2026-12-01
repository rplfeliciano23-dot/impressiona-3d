package com.rplfeliciano.impressiona3d.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FabricaEsculturasBibliotecaTest {

    @Test
    fun corujinhaGeraMalhaTrianguladaComIndicesValidos() {
        val malha = FabricaEsculturasBiblioteca.criarCorujinha()

        assertTrue(malha.vertices.isNotEmpty())
        assertTrue(malha.indices.isNotEmpty())
        assertEquals(0, malha.vertices.size % 3)
        assertEquals(0, malha.indices.size % 3)
        assertTrue(malha.validar())
        assertTrue(malha.indices.all { it in 0 until malha.vertices.size / 3 })
    }

    @Test
    fun componentesDaCorujinhaSaoSuperficiesFechadasEOrientadas() {
        val diagnostico = FabricaEsculturasBiblioteca
            .criarCorujinha()
            .diagnosticarTopologia()

        assertEquals(1, diagnostico.size)
        assertTrue(diagnostico.single().startsWith("A incidência das arestas é compatível"))
    }

    @Test
    fun bibliotecaIncluiEsculturaOrganicaPersonalizada() {
        val modelo = modelosProntosBiblioteca()
            .first { it.id == "corujinha-escultura" }

        assertTrue(modelo.projeto.pecas.any { it.malhaPersonalizada != null })
    }
}
