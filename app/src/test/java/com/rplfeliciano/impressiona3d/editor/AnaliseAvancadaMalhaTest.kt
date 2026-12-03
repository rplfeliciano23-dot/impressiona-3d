package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AnaliseAvancadaMalhaTest {

    @Test
    fun calculaAreaEVolumeDeUmCuboFechado() {
        val cubo = FabricaMalhas3D.criarCubo(largura = 2f, altura = 2f, profundidade = 2f)
        val area = AnaliseAvancadaMalha.calcularAreaSuperficial(cubo)
        val volume = abs(AnaliseAvancadaMalha.calcularVolumeAssinado(cubo))

        assertTrue("A área do cubo 2x2x2 deve ser 24.", abs(area - 24.0) < 0.0001)
        assertTrue("O volume do cubo 2x2x2 deve ser 8.", abs(volume - 8.0) < 0.0001)
    }

    @Test
    fun diagnosticoAvancadoMostraMetricasEComponentes() {
        val resultado = AnaliseAvancadaMalha.analisar(FabricaMalhas3D.criarCubo())

        assertTrue(resultado.any { it.startsWith("Área superficial:") })
        assertTrue(resultado.any { it.startsWith("Volume geométrico:") })
        assertTrue(resultado.any { it.contains("Componentes conectados: 1") })
        assertTrue(resultado.any { it.contains("não substitui a validação no fatiador") })
    }

    @Test
    fun naoApresentaVolumeComoConfiavelParaSuperficieAberta() {
        val triangulo = Malha3D(
            nome = "Superfície aberta",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )

        val resultado = AnaliseAvancadaMalha.analisar(triangulo)

        assertTrue(resultado.any { it.startsWith("Volume não calculado:") })
        assertTrue(resultado.any { it.contains("arestas abertas") || it.contains("aresta aberta") })
    }

    @Test
    fun corrigeNormaisInvertidasSomenteEmMalhaFechada() {
        val original = FabricaMalhas3D.criarCubo()
        val invertida = MalhaPecaEditor.inverterNormais(original)

        val corrigida = MalhaPecaEditor.corrigirOrientacaoGlobal(invertida)

        assertEquals(original.faces, corrigida?.faces)
    }

    @Test
    fun recusaCorrigirAutomaticamenteSuperficieAberta() {
        val triangulo = Malha3D(
            nome = "Superfície aberta",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )

        assertNull(MalhaPecaEditor.corrigirOrientacaoGlobal(triangulo))
    }

}
