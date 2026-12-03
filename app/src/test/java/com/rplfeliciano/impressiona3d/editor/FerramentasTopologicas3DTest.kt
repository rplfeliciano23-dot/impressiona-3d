package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FerramentasTopologicas3DTest {
    @Test fun shellSelecionaTodasAsFacesConectadasDoCubo() {
        val cubo = FabricaMalhas3D.criarCubo()
        val selecao = FerramentasTopologicas3D.selecionarShell(cubo, 0)
        assertEquals(cubo.faces.indices.toSet(), selecao.faces)
        assertEquals(cubo.vertices.indices.toSet(), selecao.vertices)
    }

    @Test fun clonarFacePreservaOriginalEAcrescentaTrianguloIndependente() {
        val cubo = FabricaMalhas3D.criarCubo()
        val clone = FerramentasTopologicas3D.clonarFace(cubo, 0)
        assertEquals(cubo.vertices.size + 3, clone.vertices.size)
        assertEquals(cubo.faces.size + 1, clone.faces.size)
        assertEquals(cubo.faces[0], clone.faces[0])
    }

    @Test fun destacarFaceDuplicaVerticesDaFace() {
        val cubo = FabricaMalhas3D.criarCubo()
        val destacada = FerramentasTopologicas3D.destacarFace(cubo, 0)
        assertEquals(cubo.vertices.size + 3, destacada.vertices.size)
        assertEquals(cubo.faces.size, destacada.faces.size)
        assertTrue(listOf(
            destacada.faces[0].a, destacada.faces[0].b, destacada.faces[0].c
        ).all { it >= cubo.vertices.size })
    }

    @Test fun inverterFaceTrocaOrientacao() {
        val cubo = FabricaMalhas3D.criarCubo()
        val invertida = FerramentasTopologicas3D.inverterFace(cubo, 0)
        assertEquals(Face3D(cubo.faces[0].a, cubo.faces[0].c, cubo.faces[0].b), invertida.faces[0])
    }

    @Test fun subdividirFaceMantemConectividadeComAsFacesVizinhas() {
        val cubo = FabricaMalhas3D.criarCubo()
        val face = cubo.faces[0]
        val subdividida = FerramentasTopologicas3D.subdividirFace(cubo, 0)
        assertEquals(cubo.vertices.size + 3, subdividida.vertices.size)
        assertEquals(cubo.faces.size + 6, subdividida.faces.size)
        val arestasOriginais = listOf(face.a to face.b, face.b to face.c, face.c to face.a)
        arestasOriginais.forEach { (a, b) ->
            assertFalse(subdividida.faces.any { f ->
                listOf(f.a to f.b, f.b to f.c, f.c to f.a).any { (u, v) ->
                    (u == a && v == b) || (u == b && v == a)
                }
            })
        }
    }

    @Test fun pincelMoverAlteraSomenteVerticesDentroDoRaio() {
        val malha = Malha3D(
            nome = "Pontos",
            vertices = listOf(Vertice3D(0f,0f,0f), Vertice3D(2f,0f,0f), Vertice3D(5f,0f,0f)),
            faces = emptyList()
        )
        val movida = FerramentasTopologicas3D.aplicarPincel(
            malha, Vertice3D(0f,0f,0f), 3f, 1f,
            FerramentasTopologicas3D.Pincel.MOVER, Vertice3D(1f,0f,0f)
        )
        assertTrue(movida.vertices[0].x > 0f)
        assertTrue(movida.vertices[1].x > malha.vertices[1].x)
        assertEquals(malha.vertices[2], movida.vertices[2])
    }

    @Test fun suavizacaoPreservaQuantidadeDeVerticesEFaces() {
        val cubo = FabricaMalhas3D.criarCubo()
        val suavizada = FerramentasTopologicas3D.suavizar(cubo, 1, 0.25f)
        assertEquals(cubo.vertices.size, suavizada.vertices.size)
        assertEquals(cubo.faces.size, suavizada.faces.size)
    }

    @Test fun diagnosticoInformaContagemDeElementosDaMalha() {
        val cubo = FabricaMalhas3D.criarCubo()
        val resultado = MalhaPecaEditor.diagnosticar(cubo)
        assertTrue(resultado.any { it.contains("8 vértice(s)") })
        assertTrue(resultado.any { it.contains("18 aresta(s)") })
        assertTrue(resultado.any { it.contains("12 face(s)") })
    }

    @Test fun diagnosticoIdentificaVerticesIsolados() {
        val cubo = FabricaMalhas3D.criarCubo()
        val comVerticeSolto = cubo.copy(
            vertices = cubo.vertices + Vertice3D(99f, 99f, 99f)
        )
        val resultado = MalhaPecaEditor.diagnosticar(comVerticeSolto)
        assertTrue(resultado.any { it.contains("1 vértice não está conectado") })
    }

    @Test fun diagnosticoIdentificaFacesDuplicadas() {
        val cubo = FabricaMalhas3D.criarCubo()
        val duplicada = cubo.copy(faces = cubo.faces + cubo.faces.first())
        val resultado = MalhaPecaEditor.diagnosticar(duplicada)
        assertTrue(resultado.any { it.contains("1 face duplicada") })
    }


    @Test
    fun pincelEmpurrarEPuxarSeguemNormalDaSuperficie() {
        val triangulo = Malha3D(
            nome = "Superfície",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )
        val empurrada = FerramentasTopologicas3D.aplicarPincel(
            triangulo, Vertice3D(0f, 0f, 0f), 2f, 1f,
            FerramentasTopologicas3D.Pincel.EMPURRAR
        )
        val puxada = FerramentasTopologicas3D.aplicarPincel(
            triangulo, Vertice3D(0f, 0f, 0f), 2f, 1f,
            FerramentasTopologicas3D.Pincel.PUXAR
        )
        assertTrue(empurrada.vertices[0].z > triangulo.vertices[0].z)
        assertTrue(puxada.vertices[0].z < triangulo.vertices[0].z)
    }



    @Test
    fun pincelInflarDeslocaVerticesNaDirecaoDasNormais() {
        val triangulo = Malha3D(
            nome = "Superfície",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )
        val inflada = FerramentasTopologicas3D.aplicarPincel(
            triangulo, Vertice3D(0f, 0f, 0f), 2f, 1f,
            FerramentasTopologicas3D.Pincel.INFLAR
        )
        assertTrue(inflada.vertices[0].z > triangulo.vertices[0].z)
        assertEquals(0f, triangulo.vertices[0].z)
    }



    @Test
    fun separarComponentesDesconectadosGeraDuasMalhasCompactas() {
        val cubo = FabricaMalhas3D.criarCubo()
        val combinado = OperacoesMalha3D.combinarMalhas(cubo, cubo)
        val partes = FerramentasTopologicas3D.separarComponentesConectados(combinado)
        assertEquals(2, partes.size)
        partes.forEach { parte ->
            assertEquals(8, parte.vertices.size)
            assertEquals(12, parte.faces.size)
            assertTrue(parte.faces.all { f ->
                listOf(f.a, f.b, f.c).all { it in parte.vertices.indices }
            })
        }
        assertEquals(16, combinado.vertices.size)
    }



    @Test
    fun selecionarLoopIncluiArestaInicialEIndicesValidos() {
        val cubo = FabricaMalhas3D.criarCubo()
        val inicial = FerramentasTopologicas3D.arestasDaMalha(cubo).first().chave()
        val selecao = FerramentasTopologicas3D.selecionarLoopAresta(cubo, inicial)
        assertTrue(inicial in selecao.arestas)
        assertTrue(selecao.arestas.all { it in FerramentasTopologicas3D.arestasDaMalha(cubo).map { a -> a.chave() } })
        assertEquals(selecao.arestas.flatMap { listOf(it.first,it.second) }.toSet(), selecao.vertices)
    }

    @Test
    fun selecionarAnelIncluiArestaInicialEFacesValidas() {
        val cubo = FabricaMalhas3D.criarCubo()
        val inicial = FerramentasTopologicas3D.arestasDaMalha(cubo).first().chave()
        val selecao = FerramentasTopologicas3D.selecionarAnelAresta(cubo, inicial)
        assertTrue(inicial in selecao.arestas)
        assertTrue(selecao.arestas.all { it in FerramentasTopologicas3D.arestasDaMalha(cubo).map { a -> a.chave() } })
        assertTrue(selecao.faces.all { it in cubo.faces.indices })
    }


}
