package com.rplfeliciano.impressiona3d

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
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
        assertEquals(16, obj.lineSequence().count { it.startsWith("v ") })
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
    fun tresMfDeveGerarPacoteComModeloEmMilimetros() {
        val projeto = Projeto3D(
            nome = "Peça 3MF",
            pecas = listOf(Peca3D(nome = "Cubo", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f))
        )
        val pacote = exportar3mf(projeto)
        val entradas = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(pacote)).use { zip ->
            while (true) {
                val entrada = zip.nextEntry ?: break
                entradas[entrada.name] = zip.readBytes().toString(Charsets.UTF_8)
                zip.closeEntry()
            }
        }
        assertTrue(entradas.containsKey("[Content_Types].xml"))
        assertTrue(entradas.containsKey("_rels/.rels"))
        val modelo = entradas["3D/3dmodel.model"] ?: error("Modelo 3MF ausente.")
        assertTrue(modelo.contains("unit=\"millimeter\""))
        assertTrue(modelo.contains("<vertices>"))
        assertTrue(modelo.contains("<triangles>"))
        assertEquals(8, Regex("<vertex ").findAll(modelo).count())
        assertEquals(12, Regex("<triangle ").findAll(modelo).count())
        val indicesTriangulos = Regex("<triangle v1=")
            .findAll(modelo)
            .mapNotNull { match ->
                val linha = modelo.substring(match.range.first).substringBefore("/>")
                Regex("""v[123]="(\d+)" """.trim()).findAll(linha).map { it.groupValues[1].toInt() }.toList()
            }.flatten().toList()
        assertEquals(8, indicesTriangulos.distinct().size)
        assertTrue("As faces precisam compartilhar índices de vértices.", indicesTriangulos.size > indicesTriangulos.distinct().size)
    }

    @Test
    fun tresMfNaoSoldaPecasDiferentesQueCompartilhamCoordenadas() {
        val projeto = Projeto3D(
            nome = "Duas peças",
            pecas = listOf(
                Peca3D(nome = "A", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f),
                Peca3D(nome = "B", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f)
            )
        )
        val entradas = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(exportar3mf(projeto))).use { zip ->
            while (true) {
                val entrada = zip.nextEntry ?: break
                entradas[entrada.name] = zip.readBytes().toString(Charsets.UTF_8)
                zip.closeEntry()
            }
        }
        val modelo = entradas["3D/3dmodel.model"] ?: error("Modelo 3MF ausente.")
        assertEquals(16, Regex("<vertex ").findAll(modelo).count())
        assertEquals(24, Regex("<triangle ").findAll(modelo).count())
    }

    @Test
    fun exportadoresIgnoramPecasOcultas() {
        val projeto = Projeto3D(
            nome = "Visibilidade",
            pecas = listOf(
                Peca3D(nome = "Visível", tipo = "Cubo", largura = 2f, profundidade = 2f, altura = 2f),
                Peca3D(nome = "Oculta", tipo = "Cubo", largura = 3f, profundidade = 3f, altura = 3f, visivel = false)
            )
        )
        val obj = exportarObj(projeto)
        val stl = exportarStlAscii(projeto)
        val tresMf = exportar3mf(projeto)
        assertTrue(obj.contains("o Vis_vel"))
        assertTrue(!obj.contains("o Oculta"))
        assertEquals(12, stl.lineSequence().count { it.trimStart().startsWith("facet normal") })
        assertTrue(tresMf.isNotEmpty())
    }

    @Test
    fun naoSubstituiMalhaPersonalizadaInvalidaPorCuboAoExportar() {
        val projeto = Projeto3D(
            nome = "Malha inválida",
            pecas = listOf(
                Peca3D(
                    nome = "Peça quebrada",
                    tipo = "Cubo",
                    largura = 10f,
                    profundidade = 10f,
                    altura = 10f,
                    malhaPersonalizada = DadosMalha3D(vertices = emptyList(), indices = emptyList())
                )
            )
        )
        val erro = runCatching { exportarStlAscii(projeto) }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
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
