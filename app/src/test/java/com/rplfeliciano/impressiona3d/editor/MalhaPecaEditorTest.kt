package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import org.junit.Assert.assertTrue
import org.junit.Test

class MalhaPecaEditorTest {
    @Test
    fun naoSubstituiMalhaPersonalizadaVaziaPorCuboPrimitivo() {
        val peca = Peca3D(
            nome = "Malha corrompida",
            tipo = "Cubo",
            largura = 1f,
            profundidade = 1f,
            altura = 1f,
            malhaPersonalizada = DadosMalha3D(emptyList(), emptyList())
        )
        val erro = runCatching { MalhaPecaEditor.obterMalha(peca) }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
        assertTrue(erro?.message?.contains("malha personalizada") == true)
    }

    @Test
    fun preservaVerticesDeMalhaSemFacesParaContinuarEdicao() {
        val peca = Peca3D(
            nome = "Pontos",
            tipo = "Malha",
            largura = 1f,
            profundidade = 1f,
            altura = 1f,
            malhaPersonalizada = DadosMalha3D(
                vertices = listOf(0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f),
                indices = emptyList()
            )
        )
        val malha = MalhaPecaEditor.obterMalha(peca)
        assertTrue(malha.vertices.size == 3)
        assertTrue(malha.faces.isEmpty())
    }

    @Test
    fun cilindroPrimitivoPossuiOrientacaoExternaConsistente() {
        val malha = MalhaPecaEditor.obterMalha(
            Peca3D(nome = "Cilindro", tipo = "Cilindro", largura = 20f, profundidade = 20f, altura = 20f)
        )
        val volumeAssinado = malha.faces.sumOf { face ->
            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]
            (
                a.x * (b.y * c.z - b.z * c.y) +
                    a.y * (b.z * c.x - b.x * c.z) +
                    a.z * (b.x * c.y - b.y * c.x)
                ).toDouble() / 6.0
        }
        assertTrue("O volume assinado deve ser positivo para normais externas.", volumeAssinado > 0.0)
    }
}
