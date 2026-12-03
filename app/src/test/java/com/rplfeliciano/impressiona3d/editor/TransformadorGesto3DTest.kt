package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import org.junit.Assert.assertEquals
import org.junit.Test

class TransformadorGesto3DTest {
    private fun peca() = Peca3D(
        nome = "Peça", tipo = "Cubo",
        largura = 20f, profundidade = 30f, altura = 40f
    )

    @Test
    fun moverAlteraSomenteEixoSelecionado() {
        val original = peca()
        val resultado = TransformadorGesto3D.aplicar(original, "Mover", "X", 10f)
        assertEquals(1f, resultado.x, 0.001f)
        assertEquals(0f, resultado.y, 0.001f)
        assertEquals(0f, resultado.z, 0.001f)
    }

    @Test
    fun moverRespeitaLimitesDoEspaco() {
        val resultado = TransformadorGesto3D.aplicar(peca().copy(x = 249.9f), "Mover", "X", 100f)
        assertEquals(250f, resultado.x, 0.001f)
    }

    @Test
    fun escalarAlteraSomenteDimensaoDoEixo() {
        val original = peca()
        val resultado = TransformadorGesto3D.aplicar(original, "Escalar", "Y", 10f)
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
    fun girarAtualizaSomenteEixoSelecionado() {
        val resultado = TransformadorGesto3D.aplicar(peca(), "Girar", "Z", 45f)
        assertEquals(0f, resultado.rotacaoX, 0.001f)
        assertEquals(0f, resultado.rotacaoY, 0.001f)
        assertEquals(45f, resultado.rotacaoZ, 0.001f)
    }

    @Test
    fun girarEixoYCompensaOrientacaoDoAnel() {
        val resultado = TransformadorGesto3D.aplicar(peca(), "Girar", "Y", 15f)
        assertEquals(-15f, resultado.rotacaoY, 0.001f)
    }
}
