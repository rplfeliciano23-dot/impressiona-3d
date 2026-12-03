package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class TransformadorGesto3DTest {
    private fun peca() = Peca3D(
        nome = "Peça", tipo = "Cubo",
        largura = 20f, profundidade = 30f, altura = 40f
    )

    @Test
    fun moverUsaDeslocamentoFisicoEmMilimetros() {
        val resultado = TransformadorGesto3D.aplicar(peca(), "Mover", "X", 1.25f)
        assertEquals(1.25f, resultado.x, 0.001f)
        assertEquals(0f, resultado.y, 0.001f)
        assertEquals(0f, resultado.z, 0.001f)
    }

    @Test
    fun moverRespeitaLimitesDoEspaco() {
        val resultado = TransformadorGesto3D.aplicar(peca().copy(x = 249.9f), "Mover", "X", 100f)
        assertEquals(250f, resultado.x, 0.001f)
    }

    @Test
    fun escalarAlteraSomenteDimensaoDoEixoEmMilimetros() {
        val original = peca()
        val resultado = TransformadorGesto3D.aplicar(original, "Escalar", "Y", 1.2f)
        assertEquals(original.largura, resultado.largura, 0.001f)
        assertEquals(41.2f, resultado.altura, 0.001f)
        assertEquals(original.profundidade, resultado.profundidade, 0.001f)
    }

    @Test
    fun escalarNaoPermiteDimensaoZero() {
        val resultado = TransformadorGesto3D.aplicar(peca(), "Escalar", "X", -1000f)
        assertEquals(1f, resultado.largura, 0.001f)
    }

    @Test
    fun girarAtualizaSomenteEixoSelecionadoENormalizaAngulo() {
        val resultado = TransformadorGesto3D.aplicar(peca(), "Girar", "Z", 405f)
        assertEquals(0f, resultado.rotacaoX, 0.001f)
        assertEquals(0f, resultado.rotacaoY, 0.001f)
        assertEquals(45f, resultado.rotacaoZ, 0.001f)
    }

    @Test
    fun girarEixoYCompensaOrientacaoDoAnel() {
        val resultado = TransformadorGesto3D.aplicar(peca(), "Girar", "Y", 15f)
        assertEquals(345f, resultado.rotacaoY, 0.001f)
    }

    @Test
    fun deslocamentoNaoFinitoNaoAlteraPeca() {
        val original = peca()
        val resultado = TransformadorGesto3D.aplicar(original, "Mover", "X", Float.NaN)
        assertSame(original, resultado)
    }

    @Test
    fun eixoDesconhecidoNaoAlteraPeca() {
        val original = peca()
        val resultado = TransformadorGesto3D.aplicar(original, "Mover", "Q", 5f)
        assertSame(original, resultado)
    }
}
