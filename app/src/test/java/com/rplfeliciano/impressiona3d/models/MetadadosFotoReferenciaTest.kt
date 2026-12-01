package com.rplfeliciano.impressiona3d.models

import org.junit.Assert.assertEquals
import org.junit.Test

class MetadadosFotoReferenciaTest {
    @Test
    fun guardaAnguloOpcionalEIdentidadeDaFoto() {
        val metadados = MetadadosFotoReferencia(
            uri = "content://captura/123",
            posicaoCapturaId = "anel_superior_03",
            azimuteGraus = 40,
            elevacaoGraus = 25,
            capturadaEmEpochMs = 1_798_000_000_000L
        )

        assertEquals("content://captura/123", metadados.uri)
        assertEquals("anel_superior_03", metadados.posicaoCapturaId)
        assertEquals(40, metadados.azimuteGraus)
        assertEquals(25, metadados.elevacaoGraus)
    }

    @Test
    fun permiteFotoImportadaSemAnguloGuiado() {
        val metadados = MetadadosFotoReferencia(uri = "file:///foto.jpg")

        assertEquals(null, metadados.posicaoCapturaId)
        assertEquals(null, metadados.azimuteGraus)
        assertEquals(null, metadados.elevacaoGraus)
        assertEquals(null, metadados.capturadaEmEpochMs)
    }
}
