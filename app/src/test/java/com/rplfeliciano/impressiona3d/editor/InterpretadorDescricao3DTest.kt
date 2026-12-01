package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InterpretadorDescricao3DTest {
    @Test fun criaCilindroComDimensoesEmMilimetros() {
        val resultado = InterpretadorDescricao3D.processar("Crie um cilindro com 20 mm de diâmetro e 40 mm de altura", emptyList(), null)
        val peca = resultado.pecas.single()
        assertEquals("Cilindro", peca.tipo)
        assertEquals(20f, peca.largura)
        assertEquals(20f, peca.profundidade)
        assertEquals(40f, peca.altura)
    }

    @Test fun converteDimensoesCentimetricasEEdicaoPorTexto() {
        val criado = InterpretadorDescricao3D.processar("Crie uma caixa 8 x 3 x 0,5 cm", emptyList(), null)
        val peca = criado.pecas.single()
        assertEquals(80f, peca.largura)
        assertEquals(30f, peca.profundidade)
        assertEquals(5f, peca.altura)
        val editado = InterpretadorDescricao3D.processar("aumente a altura para 12 mm", criado.pecas, peca.id)
        assertEquals(12f, editado.pecas.single().altura)
        assertTrue(editado.alterouModelo)
        val incremento = InterpretadorDescricao3D.processar("aumente a largura em 5 mm", editado.pecas, peca.id)
        assertEquals(85f, incremento.pecas.single().largura)
    }
}
