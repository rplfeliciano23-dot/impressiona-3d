package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraCustosTest {

    @Test
    fun calculaMaterialEnergiaEDesperdicio() {
        val resultado = calcularCustoImpressao(
            EntradasCustoImpressao(
                filamentoGramas = 100.0,
                precoRoloPorKg = 80.0,
                desperdicioPercentual = 10.0,
                duracaoHoras = 5.0,
                potenciaMediaWatts = 120.0,
                tarifaEnergiaPorKwh = 0.90
            )
        ).getOrThrow()

        assertEquals(110.0, resultado.filamentoComDesperdicioGramas, 0.0001)
        assertEquals(8.80, resultado.custoFilamento, 0.0001)
        assertEquals(0.60, resultado.energiaKwh, 0.0001)
        assertEquals(0.54, resultado.custoEnergia, 0.0001)
        assertEquals(9.34, resultado.custoTotal, 0.0001)
    }

    @Test
    fun rejeitaValoresDeFilamentoNegativos() {
        val resultado = calcularCustoImpressao(
            EntradasCustoImpressao(-1.0, 80.0, 0.0, 1.0, 100.0, 1.0)
        )
        assertTrue(resultado.isFailure)
    }

    @Test
    fun rejeitaDesperdicioForaDaFaixa() {
        val resultado = calcularCustoImpressao(
            EntradasCustoImpressao(100.0, 80.0, 150.0, 1.0, 100.0, 1.0)
        )
        assertTrue(resultado.isFailure)
    }

    @Test
    fun aceitaImpressaoSemConsumoEletricoInformadoComoZero() {
        val resultado = calcularCustoImpressao(
            EntradasCustoImpressao(50.0, 100.0, 0.0, 0.0, 0.0, 0.0)
        ).getOrThrow()

        assertEquals(5.0, resultado.custoFilamento, 0.0001)
        assertEquals(0.0, resultado.custoEnergia, 0.0001)
        assertEquals(5.0, resultado.custoTotal, 0.0001)
    }
}
