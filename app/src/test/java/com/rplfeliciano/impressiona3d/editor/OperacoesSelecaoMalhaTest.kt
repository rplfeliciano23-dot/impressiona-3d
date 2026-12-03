package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.SculptMesh
import org.junit.Assert.assertEquals
import org.junit.Test

class OperacoesSelecaoMalhaTest {
    private fun malhaDoisTriangulos() = SculptMesh(
        vertices = floatArrayOf(
            0f, 0f, 0f,
            1f, 0f, 0f,
            0f, 1f, 0f,
            1f, 1f, 0f
        ),
        indices = intArrayOf(0, 1, 2, 1, 3, 2)
    )

    @Test fun crescerVerticesIncluiVizinhosConectados() {
        val resultado = OperacoesSelecaoMalha.crescerVertices(malhaDoisTriangulos(), setOf(0))
        assertEquals(setOf(0, 1, 2), resultado)
    }

    @Test fun reduzirVerticesRemoveBordaDaSelecao() {
        val malha = malhaDoisTriangulos()
        val resultado = OperacoesSelecaoMalha.reduzirVertices(malha, setOf(0, 1, 2))
        assertEquals(setOf(0), resultado)
    }

    @Test fun inverterVerticesSelecionaComplemento() {
        val resultado = OperacoesSelecaoMalha.inverterVertices(malhaDoisTriangulos(), setOf(0, 2))
        assertEquals(setOf(1, 3), resultado)
    }

    @Test fun crescerFacesSegueArestasCompartilhadas() {
        val resultado = OperacoesSelecaoMalha.crescerFaces(malhaDoisTriangulos(), setOf(0))
        assertEquals(setOf(0, 1), resultado)
    }

    @Test fun reduzirFacesRemoveFaceQueTemVizinhoNaoSelecionado() {
        val resultado = OperacoesSelecaoMalha.reduzirFaces(malhaDoisTriangulos(), setOf(0))
        assertEquals(emptySet<Int>(), resultado)
    }

    @Test fun reduzirFacesPreservaSelecaoQueCobreTodaMalha() {
        val resultado = OperacoesSelecaoMalha.reduzirFaces(malhaDoisTriangulos(), setOf(0, 1))
        assertEquals(setOf(0, 1), resultado)
    }

    @Test fun inverterFacesSelecionaComplemento() {
        val resultado = OperacoesSelecaoMalha.inverterFaces(malhaDoisTriangulos(), setOf(1))
        assertEquals(setOf(0), resultado)
    }
}
