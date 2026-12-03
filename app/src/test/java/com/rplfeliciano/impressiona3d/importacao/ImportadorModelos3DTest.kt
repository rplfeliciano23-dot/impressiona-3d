package com.rplfeliciano.impressiona3d.importacao

import com.rplfeliciano.impressiona3d.exportar3mf
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportadorModelos3DTest {

    @Test
    fun importaStlAsciiComoMalhaPersonalizada() {
        val stl = """
            solid teste
              facet normal 0 0 1
                outer loop
                  vertex 0 0 0
                  vertex 20 0 0
                  vertex 0 10 0
                endloop
              endfacet
            endsolid teste
        """.trimIndent()
        val projeto = importarModelo3D(ByteArrayInputStream(stl.toByteArray()), "triangulo.stl")
        val peca = projeto.pecas.single()
        assertEquals("triangulo", projeto.nome)
        assertEquals(20f, peca.largura, 0.001f)
        assertTrue(peca.malhaPersonalizada?.validar() == true)
    }

    @Test
    fun importaStlBinario() {
        val bytes = java.nio.ByteBuffer.allocate(134)
            .order(java.nio.ByteOrder.LITTLE_ENDIAN)
            .put(ByteArray(80))
            .putInt(1)
            .putFloat(0f).putFloat(0f).putFloat(1f)
            .putFloat(0f).putFloat(0f).putFloat(0f)
            .putFloat(10f).putFloat(0f).putFloat(0f)
            .putFloat(0f).putFloat(10f).putFloat(0f)
            .putShort(0)
            .array()
        val projeto = importarModelo3D(ByteArrayInputStream(bytes), "binario.stl")
        assertEquals(1, projeto.pecas.single().malhaPersonalizada!!.indices.size / 3)
    }

    @Test
    fun importaObjComFaceTriangular() {
        val obj = """
            v 0 0 0
            v 10 0 0
            v 0 10 0
            f 1 2 3
        """.trimIndent()
        val projeto = importarModelo3D(ByteArrayInputStream(obj.toByteArray()), "peca.obj")
        assertEquals(1, projeto.pecas.single().malhaPersonalizada!!.indices.size / 3)
    }

    @Test
    fun aceitaIndicesNegativosNoObj() {
        val obj = """
            v 0 0 0
            v 10 0 0
            v 0 10 0
            f -3 -2 -1
        """.trimIndent()
        val projeto = importarModelo3D(ByteArrayInputStream(obj.toByteArray()), "negativo.obj")
        assertEquals(3, projeto.pecas.single().malhaPersonalizada!!.indices.size)
    }

    @Test
    fun triangulaFaceObjComQuatroVertices() {
        val obj = """
            v 0 0 0
            v 10 0 0
            v 10 10 0
            v 0 10 0
            f 1 2 3 4
        """.trimIndent()
        val projeto = importarModelo3D(ByteArrayInputStream(obj.toByteArray()), "placa.obj")
        assertEquals(2, projeto.pecas.single().malhaPersonalizada!!.indices.size / 3)
    }

    @Test
    fun importaPacote3mfBasicoEConverteUnidade() {
        val xml = """<?xml version="1.0" encoding="UTF-8"?>
            <model unit="centimeter" xmlns="http://schemas.microsoft.com/3dmanufacturing/core/2015/02">
              <resources>
                <object id="1" type="model">
                  <mesh>
                    <vertices>
                      <vertex x="0" y="0" z="0"/>
                      <vertex x="1" y="0" z="0"/>
                      <vertex x="0" y="1" z="0"/>
                    </vertices>
                    <triangles><triangle v1="0" v2="1" v3="2"/></triangles>
                  </mesh>
                </object>
              </resources>
              <build><item objectid="1"/></build>
            </model>
        """.trimIndent()
        val bytes = ByteArrayOutputStream().also { output ->
            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry("3D/3dmodel.model"))
                zip.write(xml.toByteArray())
                zip.closeEntry()
            }
        }.toByteArray()
        val projeto = importarModelo3D(ByteArrayInputStream(bytes), "modelo.3mf")
        assertEquals(10f, projeto.pecas.single().largura, 0.001f)
        assertTrue(projeto.pecas.single().malhaPersonalizada!!.validar())
    }

    @Test
    fun exportaEImporta3mfPreservandoDimensoesDaMontagem() {
        val original = Projeto3D(
            nome = "Cubo de teste",
            pecas = listOf(Peca3D(nome = "Cubo", tipo = "Cubo", largura = 12f, profundidade = 8f, altura = 6f))
        )
        val arquivo = exportar3mf(original)
        val reimportado = importarModelo3D(ByteArrayInputStream(arquivo), "roundtrip.3mf")
        val peca = reimportado.pecas.single()
        assertEquals(12f, peca.largura, 0.001f)
        assertEquals(8f, peca.profundidade, 0.001f)
        assertEquals(6f, peca.altura, 0.001f)
        assertTrue(peca.malhaPersonalizada?.validar() == true)
    }

    @Test
    fun recusaFormatoNaoSuportado() {
        val erro = runCatching {
            importarModelo3D(ByteArrayInputStream(byteArrayOf(1, 2, 3)), "modelo.gcode")
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test
    fun recusaObjSemFaces() {
        val obj = "v 0 0 0\nv 1 0 0\nv 0 1 0"
        val erro = runCatching {
            importarModelo3D(ByteArrayInputStream(obj.toByteArray()), "sem_faces.obj")
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }
}
