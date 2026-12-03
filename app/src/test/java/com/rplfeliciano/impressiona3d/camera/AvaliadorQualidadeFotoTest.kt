package com.rplfeliciano.impressiona3d.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvaliadorQualidadeFotoTest {
    @Test
    fun imagemUniformeEIdentificadaComoPoucoNitida() {
        val avaliador = AvaliadorQualidadeFoto()
        val resultado = avaliador.avaliar(32, 32, ByteArray(32 * 32) { 120.toByte() })
        assertEquals(EstadoQualidadeFoto.NITIDEZ_BAIXA, resultado.estado)
    }

    @Test
    fun imagemMuitoEscuraEIdentificada() {
        val avaliador = AvaliadorQualidadeFoto()
        val resultado = avaliador.avaliar(32, 32, ByteArray(32 * 32) { 5.toByte() })
        assertEquals(EstadoQualidadeFoto.SUBEXPOSTA, resultado.estado)
        assertTrue(resultado.percentualEscuro > 0.9)
    }

    @Test
    fun imagemMuitoClaraEIdentificada() {
        val avaliador = AvaliadorQualidadeFoto()
        val resultado = avaliador.avaliar(32, 32, ByteArray(32 * 32) { 250.toByte() })
        assertEquals(EstadoQualidadeFoto.SUPEREXPOSTA, resultado.estado)
    }

    @Test
    fun diferencaEntreQuadrosDetectaMovimento() {
        val avaliador = AvaliadorQualidadeFoto(limiteMovimento = 10.0)
        avaliador.avaliar(32, 32, ByteArray(32 * 32) { 30.toByte() })
        val resultado = avaliador.avaliar(32, 32, ByteArray(32 * 32) { 100.toByte() })
        assertEquals(EstadoQualidadeFoto.MOVIMENTO, resultado.estado)
        assertTrue(resultado.movimento > 10.0)
    }
}
