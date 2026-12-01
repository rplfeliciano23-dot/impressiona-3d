package com.rplfeliciano.impressiona3d.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FabricaMalhasOrganicasTest {

    @Test
    fun vasoOnduladoGeraMalhaTrianguladaValida() {
        val malha = FabricaMalhasOrganicas.criarVasoOndulado()

        assertTrue(malha.vertices.isNotEmpty())
        assertEquals(0, malha.vertices.size % 3)
        assertTrue(malha.indices.isNotEmpty())
        assertEquals(0, malha.indices.size % 3)
        assertTrue(malha.validar())
        assertTrue(malha.indices.all { it in 0 until malha.vertices.size / 3 })
    }

    @Test
    fun vasoOnduladoFormaSuperficieFechadaEOrientada() {
        val diagnostico = FabricaMalhasOrganicas
            .criarVasoOndulado()
            .diagnosticarTopologia()

        assertEquals(1, diagnostico.size)
        assertTrue(diagnostico.single().startsWith("A incidência das arestas é compatível"))
    }

    @Test
    fun bibliotecaDisponibilizaModeloOrganicoComMalhaPersonalizada() {
        val modelo = modelosProntosBiblioteca()
            .first { it.id == "escultura-organica-ondulada" }

        assertFalse(modelo.projeto.pecas.isEmpty())
        assertTrue(modelo.projeto.pecas.any { it.malhaPersonalizada != null })
    }

    @Test
    fun vasoOcoGeraMalhaValidaComTopologiaFechada() {
        val malha = FabricaMalhasOrganicas.criarVasoOco()

        assertTrue(malha.validar())
        assertTrue(malha.vertices.isNotEmpty())
        assertTrue(malha.indices.isNotEmpty())
        assertTrue(malha.indices.all { it in 0 until malha.vertices.size / 3 })

        val diagnostico = malha.diagnosticarTopologia()
        assertEquals(1, diagnostico.size)
        assertTrue(diagnostico.single().startsWith("A incidência das arestas é compatível"))
    }

    @Test
    fun bibliotecaDisponibilizaVasoOcoSeparadoDaEsculturaSolida() {
        val modelos = modelosProntosBiblioteca()
        val vaso = modelos.first { it.id == "vaso-organico-oco" }
        val escultura = modelos.first { it.id == "escultura-organica-ondulada" }

        assertTrue(vaso.projeto.pecas.any { it.malhaPersonalizada != null })
        assertTrue(escultura.projeto.pecas.any { it.malhaPersonalizada != null })
    }

}
