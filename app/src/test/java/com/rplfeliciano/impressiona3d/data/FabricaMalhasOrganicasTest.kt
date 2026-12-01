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
        assertTrue(malha.indices.all { it in malha.vertices.indices.step(3).map { indice -> indice / 3 } })
    }

    @Test
    fun vasoOnduladoFormaSuperficieFechadaEOrientada() {
        val diagnostico = FabricaMalhasOrganicas
            .criarVasoOndulado()
            .diagnosticarTopologia()

        assertTrue(diagnostico.toString(), diagnostico.isEmpty())
    }

    @Test
    fun bibliotecaDisponibilizaModeloOrganicoComMalhaPersonalizada() {
        val modelo = modelosProntosBiblioteca()
            .first { it.id == "vaso-organico-ondulado" }

        assertFalse(modelo.projeto.pecas.isEmpty())
        assertTrue(modelo.projeto.pecas.any { it.malhaPersonalizada != null })
    }
}
