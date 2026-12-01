package com.rplfeliciano.impressiona3d

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Exportador3DTest {

    @Test
    fun objDeveExportarTodasAsPecasDaMontagem() {
        val projeto = Projeto3D(
            nome = "Montagem",
            pecas = listOf(
                Peca3D(nome = "Base", tipo = "Cubo", largura = 2f, profundidade = 2f, altura = 2f),
                Peca3D(nome = "Suporte", tipo = "Cubo", largura = 1f, profundidade = 1f, altura = 1f, x = 5f)
            )
        )

        val obj = exportarObj(projeto)

        assertTrue(obj.startsWith("# Impressiona 3D"))
        assertTrue(obj.contains("o Base"))
        assertTrue(obj.contains("o Suporte"))
        assertEquals(72, obj.lineSequence().count { it.startsWith("v ") })
        assertEquals(24, obj.lineSequence().count { it.startsWith("f ") })
    }

    @Test
    fun stlDeveConterCabecalhoFacetasEVetorNormal() {
        val projeto = Projeto3D(
            nome = "Peça teste",
            pecas = listOf(Peca3D(nome = "Cubo", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f))
        )

        val stl = exportarStlAscii(projeto)

        assertTrue(stl.startsWith("solid Pe_a_teste"))
        assertTrue(stl.contains("facet normal"))
        assertTrue(stl.contains("vertex"))
        assertTrue(stl.trimEnd().endsWith("endsolid Pe_a_teste"))
        assertEquals(12, stl.lineSequence().count { it.trimStart().startsWith("facet normal") })
    }

    @Test
    fun objDeveAplicarPosicaoDaPecaUmaUnicaVez() {
        val projeto = Projeto3D(
            nome = "Posicionamento",
            pecas = listOf(Peca3D(nome = "Cubo", tipo = "Cubo", largura = 2f, profundidade = 2f, altura = 2f, x = 10f))
        )

        val obj = exportarObj(projeto)

        assertTrue(obj.contains("v 9.000000 -1.000000 1.000000"))
    }
}
