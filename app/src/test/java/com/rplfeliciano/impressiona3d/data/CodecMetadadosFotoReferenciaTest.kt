package com.rplfeliciano.impressiona3d.data

import com.rplfeliciano.impressiona3d.models.MetadadosFotoReferencia
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CodecMetadadosFotoReferenciaTest {
    @Test
    fun serializaEDesserializaTodosOsCampos() {
        val original = listOf(
            MetadadosFotoReferencia(
                uri = "content://foto/1",
                posicaoCapturaId = "anel_inferior_02",
                azimuteGraus = 20,
                elevacaoGraus = -20,
                capturadaEmEpochMs = 1_798_000_000_000L
            ),
            MetadadosFotoReferencia(uri = "content://foto/2")
        )

        val recuperado = CodecMetadadosFotoReferencia.desserializar(
            CodecMetadadosFotoReferencia.serializar(original)
        )

        assertEquals(original, recuperado)
    }

    @Test
    fun chaveAusenteEmProjetoLegadoRetornaListaVazia() {
        assertTrue(CodecMetadadosFotoReferencia.desserializar(null).isEmpty())
    }

    @Test
    fun ignoraEntradaSemUriEConservaEntradaValida() {
        val json = JSONArray()
            .put(JSONObject().put("azimuteGraus", 90))
            .put(JSONObject().put("uri", "content://foto/ok"))

        val recuperado = CodecMetadadosFotoReferencia.desserializar(json)

        assertEquals(1, recuperado.size)
        assertEquals("content://foto/ok", recuperado.single().uri)
    }
}
