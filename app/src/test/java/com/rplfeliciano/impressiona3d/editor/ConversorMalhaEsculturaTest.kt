package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversorMalhaEsculturaTest {

    @Test
    fun conversaoDeIdaEVoltaPreservaVerticesEFaces() {
        val original = FabricaMalhas3D.criarCubo(
            nome = "Cubo de teste",
            largura = 2f,
            altura = 3f,
            profundidade = 4f
        )
        val escultura = ConversorMalhaEscultura.paraEscultura(original)
        val convertido = ConversorMalhaEscultura.paraMalha3D(escultura, nome = original.nome)
        assertEquals(original.vertices, convertido.vertices)
        assertEquals(original.faces, convertido.faces)
    }

    @Test
    fun malhaConvertidaPossuiDadosDeMascaraECorPorVertice() {
        val original = FabricaMalhas3D.criarCubo(largura = 2f, altura = 2f, profundidade = 2f)
        val escultura = ConversorMalhaEscultura.paraEscultura(original)
        assertEquals(original.vertices.size, escultura.vertexCount)
        assertEquals(original.faces.size, escultura.triangleCount)
        assertEquals(0f, escultura.masks?.sum() ?: -1f, 0.0001f)
        assertTrue((escultura.colors?.size ?: 0) == original.vertices.size * 3)
    }

    @Test
    fun mascaraPersistidaEhRestauradaNaConversao() {
        val original = FabricaMalhas3D.criarCubo(largura = 2f, altura = 2f, profundidade = 2f)
        val mascara = List(original.vertices.size) { indice -> if (indice % 2 == 0) 1f else 0.25f }
        val escultura = ConversorMalhaEscultura.paraEscultura(original, mascara)
        assertEquals(mascara, escultura.masks?.toList())
    }

    @Test
    fun mascaraComTamanhoInvalidoNaoDeveSerAplicada() {
        val original = FabricaMalhas3D.criarCubo()
        val escultura = ConversorMalhaEscultura.paraEscultura(original, listOf(1f))
        assertEquals(0f, escultura.masks?.sum() ?: -1f, 0.0001f)
    }

    @Test
    fun copiaDeEsculturaNaoCompartilhaArraysDeVertices() {
        val original = FabricaMalhas3D.criarCubo()
        val escultura = ConversorMalhaEscultura.paraEscultura(original)
        val copia = escultura.copy()
        assertNotSame(escultura.vertices, copia.vertices)
    }
}
