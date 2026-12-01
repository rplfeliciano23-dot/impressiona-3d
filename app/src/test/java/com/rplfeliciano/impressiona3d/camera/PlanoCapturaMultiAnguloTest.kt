package com.rplfeliciano.impressiona3d.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanoCapturaMultiAnguloTest {
    @Test
    fun roteiroTemDoisAneisComDezoitoPosicoesMaisTopoEBase() {
        val roteiro = AnguloReferencia.roteiroCompleto()
        assertEquals(38, roteiro.size)
        assertEquals(36, roteiro.count { it.azimuteGraus != null })
        assertEquals(1, roteiro.count { it.id == "superior" })
        assertEquals(1, roteiro.count { it.id == "base" })
    }

    @Test
    fun cadaPosicaoPossuiIdentificadorUnicoEEstavel() {
        val primeiro = AnguloReferencia.roteiroCompleto()
        val segundo = AnguloReferencia.roteiroCompleto()
        assertEquals(primeiro.map { it.id }, segundo.map { it.id })
        assertEquals(primeiro.size, primeiro.map { it.id }.toSet().size)
    }

    @Test
    fun aneisCobremUmaVoltaCompletaComDuasElevacoes() {
        val anelInferior = AnguloReferencia.roteiroCompleto().filter { it.id.startsWith("anel_inferior") }
        val anelSuperior = AnguloReferencia.roteiroCompleto().filter { it.id.startsWith("anel_superior") }
        assertEquals(18, anelInferior.size)
        assertEquals(18, anelSuperior.size)
        assertEquals(0, anelInferior.first().azimuteGraus)
        assertEquals(340, anelInferior.last().azimuteGraus)
        assertTrue(anelInferior.all { it.elevacaoGraus == -20 })
        assertTrue(anelSuperior.all { it.elevacaoGraus == 25 })
    }

    @Test
    fun posicoesDoTopoEBaseNaoCompartilhamIdentificadores() {
        assertNotEquals(AnguloReferencia.SUPERIOR.id, "base")
        assertEquals(75, AnguloReferencia.SUPERIOR.elevacaoGraus)
        assertEquals(-65, AnguloReferencia.roteiroCompleto().last().elevacaoGraus)
    }
}
