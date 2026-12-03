package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FerramentasConstrucaoMalhaTest {
    private fun quadradoAberto() = Malha3D(
        nome = "Quadrado aberto",
        vertices = listOf(
            Vertice3D(0f, 0f, 0f), Vertice3D(10f, 0f, 0f),
            Vertice3D(10f, 10f, 0f), Vertice3D(0f, 10f, 0f)
        ),
        faces = emptyList()
    )

    @Test fun criaFaceTrianguladaParaContornoConvexo() {
        val resultado = FerramentasConstrucaoMalha.criarFacePorVertices(quadradoAberto(), listOf(0, 1, 2, 3))
        assertEquals(2, resultado.faces.size)
        assertEquals(4, resultado.vertices.size)
    }

    @Test fun triangulaPoligonoConcavoSemAdicionarVertices() {
        val malha = Malha3D(
            nome = "Polígono côncavo",
            vertices = listOf(
                Vertice3D(0f,0f,0f), Vertice3D(4f,0f,0f),
                Vertice3D(2f,1f,0f), Vertice3D(4f,4f,0f),
                Vertice3D(0f,4f,0f)
            ), faces = emptyList()
        )
        val resultado = FerramentasConstrucaoMalha.criarFacePorVertices(malha, listOf(0,1,2,3,4))
        assertEquals(3, resultado.faces.size)
        assertEquals(5, resultado.vertices.size)
    }

    @Test fun preencheCicloAbertoDeUmaMalha() {
        val cubo = FabricaMalhas3D.criarCubo()
        val malha = cubo.copy(faces = cubo.faces.filterIndexed { indice, _ -> indice !in setOf(2, 3) })
        val resultado = FerramentasConstrucaoMalha.preencherBuraco(malha)
        assertEquals(12, resultado.faces.size)
    }

    @Test fun recusaContornoComVerticeRepetido() {
        val erro = runCatching {
            FerramentasConstrucaoMalha.criarFacePorVertices(quadradoAberto(), listOf(0,1,2,1))
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test fun recusaContornoQueCruzaASiProprio() {
        val erro = runCatching {
            FerramentasConstrucaoMalha.criarFacePorVertices(quadradoAberto(), listOf(0,2,1,3))
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test fun reorientaFacesVizinhasComSentidosConsistentes() {
        val cubo = FabricaMalhas3D.criarCubo()
        val corrompida = cubo.copy(faces = cubo.faces.mapIndexed { i, f ->
            if (i == 0) Face3D(f.a, f.c, f.b) else f
        })
        val corrigida = FerramentasConstrucaoMalha.reorientarFaces(corrompida)
        val usos = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        corrigida.faces.forEach { f ->
            listOf(f.a to f.b, f.b to f.c, f.c to f.a).forEach { (a,b) ->
                val key = minOf(a,b) to maxOf(a,b)
                usos.getOrPut(key) { mutableListOf() }.add(if (a < b) 1 else -1)
            }
        }
        assertTrue(usos.values.all { it.size == 2 && it.sum() == 0 })
    }

    @Test fun recusaOrientacaoDeArestaNaoManifold() {
        val malha = Malha3D(
            nome = "Aresta não manifold",
            vertices = listOf(Vertice3D(0f,0f,0f), Vertice3D(1f,0f,0f), Vertice3D(0f,1f,0f), Vertice3D(0f,-1f,0f), Vertice3D(0f,0f,1f)),
            faces = listOf(Face3D(0,1,2), Face3D(1,0,3), Face3D(0,1,4))
        )
        val erro = runCatching { FerramentasConstrucaoMalha.reorientarFaces(malha) }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test fun naoAlteraMalhaOriginal() {
        val original = quadradoAberto()
        FerramentasConstrucaoMalha.criarFacePorVertices(original, listOf(0,1,2,3))
        assertEquals(0, original.faces.size)
        assertNotEquals(original, original.copy(faces = listOf(Face3D(0,1,2))))
    }
}
