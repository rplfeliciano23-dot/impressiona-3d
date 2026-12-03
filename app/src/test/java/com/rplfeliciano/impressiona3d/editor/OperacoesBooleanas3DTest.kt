package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OperacoesBooleanas3DTest {
    @Test
    fun decodificaMalhaRetornadaPeloMotorNativo() {
        val dados = floatArrayOf(
            4f, 4f,
            0f, 0f, 0f,
            1f, 0f, 0f,
            0f, 1f, 0f,
            0f, 0f, 1f,
            0f, 1f, 2f,
            0f, 1f, 3f,
            0f, 2f, 3f,
            1f, 2f, 3f
        )
        val malha = OperacoesBooleanas3D.decodificarResultado(dados, "União")
        assertEquals(4, malha.vertices.size)
        assertEquals(4, malha.faces.size)
        assertEquals("União", malha.nome)
    }

    @Test
    fun decodificaResultadoVazioSemTratarComoFalhaDoMotor() {
        val malha = OperacoesBooleanas3D.decodificarResultado(
            floatArrayOf(0f, 0f),
            "Interseção vazia"
        )
        assertEquals(0, malha.vertices.size)
        assertEquals(0, malha.faces.size)
        assertEquals("Interseção vazia", malha.nome)
    }

    @Test
    fun rejeitaContagensNegativasNoResultadoNativo() {
        assertThrows(IllegalArgumentException::class.java) {
            OperacoesBooleanas3D.decodificarResultado(floatArrayOf(-1f, 0f), "Inválido")
        }
    }

    @Test
    fun rejeitaContagensFracionariasNoResultadoNativo() {
        assertThrows(IllegalArgumentException::class.java) {
            OperacoesBooleanas3D.decodificarResultado(floatArrayOf(0.5f, 0f), "Inválido")
        }
    }

    @Test
    fun rejeitaResultadoNativoTruncado() {
        assertThrows(IllegalArgumentException::class.java) {
            OperacoesBooleanas3D.decodificarResultado(floatArrayOf(4f, 4f, 0f), "Inválido")
        }
    }
}
