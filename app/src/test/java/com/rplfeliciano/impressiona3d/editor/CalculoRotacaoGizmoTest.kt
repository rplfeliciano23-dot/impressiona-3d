package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculoRotacaoGizmoTest {
    @Test
    fun atravessarZeroNoSentidoPositivoNaoGeraSalto() {
        assertEquals(2f, CalculoRotacaoGizmo.diferencaAngular(359f, 1f), 0.001f)
    }

    @Test
    fun atravessarZeroNoSentidoNegativoNaoGeraSalto() {
        assertEquals(-2f, CalculoRotacaoGizmo.diferencaAngular(1f, 359f), 0.001f)
    }

    @Test
    fun movimentoNormalPreservaDiferenca() {
        assertEquals(42f, CalculoRotacaoGizmo.diferencaAngular(18f, 60f), 0.001f)
    }

    @Test
    fun movimentoMaiorQueUmaVoltaEhNormalizado() {
        assertEquals(20f, CalculoRotacaoGizmo.diferencaAngular(10f, 750f), 0.001f)
    }

    @Test
    fun giroHorarioMaiorQueMeiaVoltaUsaMenorPercurso() {
        assertEquals(-160f, CalculoRotacaoGizmo.diferencaAngular(350f, 190f), 0.001f)
    }
}
