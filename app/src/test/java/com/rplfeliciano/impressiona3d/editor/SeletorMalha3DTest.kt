package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SeletorMalha3DTest {
    private fun raio(x: Float = 0f, y: Float = 0f) =
        RaioSelecao3D(x, y, 5f, 0f, 0f, -1f)

    @Test fun selecionaFaceMaisProximaAFrenteDoRaio() {
        val cubo = FabricaMalhas3D.criarCubo()
        val resultado = SeletorMalha3D.selecionar(
            cubo, raio(), ModoSelecaoMalha.FACE, distanciaMaxima = 100f
        )
        assertNotNull(resultado)
        assertEquals(ModoSelecaoMalha.FACE, resultado!!.modo)
        assertNotNull(resultado.indiceFace)
    }

    @Test fun selecionaVerticeDentroDaTolerancia() {
        val malha = Malha3D(
            nome = "Ponto",
            vertices = listOf(Vertice3D(0.02f, 0.01f, 0f), Vertice3D(2f, 2f, 0f)),
            faces = emptyList()
        )
        val resultado = SeletorMalha3D.selecionar(
            malha, raio(), ModoSelecaoMalha.VERTICE, tolerancia = 0.1f
        )
        assertEquals(0, resultado?.indiceVertice)
    }

    @Test fun priorizaVerticeMaisProximoQuandoDoisEstaoNaMesmaLinhaDeVisao() {
        val malha = Malha3D(
            nome = "Profundidade",
            vertices = listOf(
                Vertice3D(0.02f, 0f, 0f),
                Vertice3D(0.02f, 0f, 1f)
            ),
            faces = emptyList()
        )
        val resultado = SeletorMalha3D.selecionar(
            malha, raio(), ModoSelecaoMalha.VERTICE, tolerancia = 0.1f
        )
        assertEquals(1, resultado?.indiceVertice)
    }

    @Test fun escolheVerticeDaFrenteMesmoQuandoODeTrasEstaMaisCentralizado() {
        val malha = Malha3D(
            nome = "Sobreposição",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(0.08f, 0f, 1f)
            ),
            faces = emptyList()
        )
        val resultado = SeletorMalha3D.selecionar(
            malha, raio(), ModoSelecaoMalha.VERTICE, tolerancia = 0.1f
        )
        assertEquals(1, resultado?.indiceVertice)
    }

    @Test fun selecionaArestaProximaAoRaio() {
        val malha = Malha3D(
            nome = "Aresta",
            vertices = listOf(
                Vertice3D(-1f, 0.02f, 0f),
                Vertice3D(1f, 0.02f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(com.rplfeliciano.impressiona3d.models.Face3D(0, 1, 2))
        )
        val resultado = SeletorMalha3D.selecionar(
            malha, raio(), ModoSelecaoMalha.ARESTA, tolerancia = 0.05f
        )
        assertNotNull(resultado)
        assertEquals(0 to 1, resultado?.aresta)
    }

    @Test fun naoSelecionaFaceAtrasDoRaio() {
        val malha = Malha3D(
            nome = "Atrás",
            vertices = listOf(
                Vertice3D(-1f, -1f, 8f),
                Vertice3D(1f, -1f, 8f),
                Vertice3D(0f, 1f, 8f)
            ),
            faces = listOf(com.rplfeliciano.impressiona3d.models.Face3D(0, 1, 2))
        )
        assertNull(SeletorMalha3D.selecionar(malha, raio(), ModoSelecaoMalha.FACE))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejeitaRaioInvalido() {
        SeletorMalha3D.selecionar(
            FabricaMalhas3D.criarCubo(),
            RaioSelecao3D(0f, 0f, 0f, 0f, 0f, 0f),
            ModoSelecaoMalha.FACE
        )
    }
}
