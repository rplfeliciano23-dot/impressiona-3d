package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OperacoesMalha3DTest {
    @Test fun espelhamentoInverteCoordenadaEOrdemDasFaces() {
        val original = FabricaMalhas3D.criarCubo()
        val espelhada = OperacoesMalha3D.espelharMalha(original, OperacoesMalha3D.Eixo.X)
        assertEquals(-original.vertices[0].x, espelhada.vertices[0].x)
        assertEquals(original.faces[0].a, espelhada.faces[0].a)
        assertEquals(original.faces[0].c, espelhada.faces[0].b)
        assertEquals(original.faces[0].b, espelhada.faces[0].c)
    }

    @Test fun combinarMalhasDeslocaIndicesDaSegundaMalha() {
        val cubo = FabricaMalhas3D.criarCubo()
        val combinado = OperacoesMalha3D.combinarMalhas(cubo, cubo)
        assertEquals(cubo.vertices.size * 2, combinado.vertices.size)
        assertEquals(cubo.faces.size * 2, combinado.faces.size)
        assertEquals(cubo.faces.last().c + cubo.vertices.size, combinado.faces.last().c)
    }

    @Test fun limpezaRemoveFacesDegeneradasSemApagarFacesValidas() {
        val malha = Malha3D(
            nome = "Teste",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f),
                Vertice3D(2f, 0f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2), Face3D(0, 1, 3), Face3D(0, 0, 2))
        )
        val limpa = OperacoesMalha3D.removerFacesDegeneradas(malha)
        assertEquals(1, limpa.faces.size)
        assertEquals(Face3D(0, 1, 2), limpa.faces.single())
    }

    @Test fun limpezaRemoveTriangulosDuplicadosMesmoComOrdemInvertida() {
        val malha = Malha3D(
            nome = "Duplicadas",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2), Face3D(2, 1, 0), Face3D(1, 2, 0))
        )
        val limpa = OperacoesMalha3D.removerFacesDegeneradas(malha)
        assertEquals(1, limpa.faces.size)
        assertEquals(Face3D(0, 1, 2), limpa.faces.single())
    }

    @Test fun deslocarArestaMoveOsDoisExtremosSemAlterarOsDemaisVertices() {
        val malha = Malha3D(
            nome = "Aresta",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )
        val resultado = OperacoesMalha3D.deslocarAresta(malha, 0 to 1, 0f, 2f, 0f)
        assertEquals(Vertice3D(0f, 2f, 0f), resultado.vertices[0])
        assertEquals(Vertice3D(1f, 2f, 0f), resultado.vertices[1])
        assertEquals(Vertice3D(0f, 1f, 0f), resultado.vertices[2])
    }

    @Test fun dividirArestaAdicionaPontoMedioESubdivideFaceIncidente() {
        val malha = Malha3D(
            nome = "Triângulo",
            vertices = listOf(Vertice3D(0f, 0f, 0f), Vertice3D(2f, 0f, 0f), Vertice3D(0f, 2f, 0f)),
            faces = listOf(Face3D(0, 1, 2))
        )
        val resultado = OperacoesMalha3D.dividirAresta(malha, 0 to 1)
        assertEquals(4, resultado.vertices.size)
        assertEquals(2, resultado.faces.size)
        assertEquals(Vertice3D(1f, 0f, 0f), resultado.vertices.last())
        assertTrue(resultado.faces.all { listOf(it.a, it.b, it.c).all { id -> id in resultado.vertices.indices } })
    }

    @Test fun insetFaceCriaFaixaInternaSemAlterarContorno() {
        val malha = FabricaMalhas3D.criarCubo()
        val original = malha.faces[0]
        val resultado = OperacoesMalha3D.insetFace(malha, 0, 0.25f)
        assertEquals(malha.vertices.size + 3, resultado.vertices.size)
        assertEquals(malha.faces.size + 6, resultado.faces.size)
        assertEquals(original, malha.faces[0])
        val erro = runCatching { OperacoesMalha3D.insetFace(malha, 0, 1f) }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test fun criarFacePorVerticesRejeitaVerticesColineares() {
        val malha = Malha3D(
            nome = "Linha",
            vertices = listOf(Vertice3D(0f, 0f, 0f), Vertice3D(1f, 0f, 0f), Vertice3D(2f, 0f, 0f)),
            faces = emptyList()
        )
        try {
            OperacoesMalha3D.criarFacePorVertices(malha, 0, 1, 2)
            throw AssertionError("Era esperado rejeitar vértices colineares.")
        } catch (_: IllegalArgumentException) {
            assertTrue(true)
        }
    }

    @Test fun criarFacePorVerticesAdicionaTriangulo() {
        val malha = Malha3D(
            nome = "Triângulo",
            vertices = listOf(Vertice3D(0f, 0f, 0f), Vertice3D(1f, 0f, 0f), Vertice3D(0f, 1f, 0f)),
            faces = emptyList()
        )
        val resultado = OperacoesMalha3D.criarFacePorVertices(malha, 0, 1, 2)
        assertEquals(listOf(Face3D(0, 1, 2)), resultado.faces)
    }

    @Test fun extrudarFacePelaNormalDeslocaNoEixoGeometricoCorreto() {
        val malha = Malha3D(
            nome = "Triângulo vertical",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(0f, 1f, 0f),
                Vertice3D(0f, 0f, 1f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )
        val resultado = OperacoesMalha3D.extrudarFacePelaNormal(malha, 0, 2f)
        assertEquals(6, resultado.vertices.size)
        assertTrue(resultado.vertices.takeLast(3).all { kotlin.math.abs(it.x - 2f) < 0.001f })
    }

    @Test fun soldagemEncontraVerticesEmCelulasEspaciaisVizinhas() {
        val malha = Malha3D(
            nome = "Células vizinhas",
            vertices = listOf(
                Vertice3D(0.049f, 0f, 0f),
                Vertice3D(0.051f, 0f, 0f)
            ),
            faces = emptyList()
        )
        val resultado = OperacoesMalha3D.fundirVerticesProximos(malha, 0.05f)
        assertEquals(1, resultado.vertices.size)
        assertEquals(Vertice3D(0.049f, 0f, 0f), resultado.vertices.single())
    }

    @Test fun malhaGeradaContinuaValidaDepoisDeDeslocar() {
        val cubo = FabricaMalhas3D.criarCubo()
        val movido = OperacoesMalha3D.deslocarMalha(cubo, 4f, -2f, 8f)
        assertTrue(OperacoesMalha3D.validarMalha(movido).isEmpty())
    }

    @Test fun extrusaoDeFaceCriaTampaESparedesLaterais() {
        val triangulo = Malha3D(
            nome = "Face",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2))
        )
        val extrudida = OperacoesMalha3D.extrudarFace(triangulo, 0, 0f, 0f, 2f)
        assertEquals(6, extrudida.vertices.size)
        assertEquals(8, extrudida.faces.size)
        assertTrue(OperacoesMalha3D.validarMalha(extrudida).isEmpty())
    }

    @Test fun extrusaoEmSolidoFechadoRemoveFaceInternaOriginal() {
        val cubo = FabricaMalhas3D.criarCubo()
        val resultado = OperacoesMalha3D.extrudarFacePelaNormal(cubo, 0, 0.5f)
        assertEquals(cubo.faces.size + 6, resultado.faces.size)
        assertTrue(OperacoesMalha3D.validarMalha(resultado).isEmpty())
        val incidencias = resultado.faces.flatMap { face ->
            listOf(
                minOf(face.a, face.b) to maxOf(face.a, face.b),
                minOf(face.b, face.c) to maxOf(face.b, face.c),
                minOf(face.c, face.a) to maxOf(face.c, face.a)
            )
        }.groupingBy { it }.eachCount()
        assertTrue("A extrusão de um sólido fechado não pode deixar arestas abertas.", incidencias.values.all { it == 2 })
    }

    @Test fun extrusaoEmSuperficieCompartilhadaNaoCriaArestaComTresFaces() {
        val malha = Malha3D(
            nome = "Superfície aberta",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f),
                Vertice3D(1f, 1f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2), Face3D(1, 3, 2))
        )
        val resultado = OperacoesMalha3D.extrudarFace(malha, 0, 0f, 0f, 1f)
        val incidencias = resultado.faces.flatMap { face ->
            listOf(
                minOf(face.a, face.b) to maxOf(face.a, face.b),
                minOf(face.b, face.c) to maxOf(face.b, face.c),
                minOf(face.c, face.a) to maxOf(face.c, face.a)
            )
        }.groupingBy { it }.eachCount()
        assertTrue(incidencias.values.all { it <= 2 })
    }

    @Test fun removerFaceDeixaAberturaSemAlterarVertices() {
        val cubo = FabricaMalhas3D.criarCubo()
        val resultado = OperacoesMalha3D.removerFace(cubo, 0)
        assertEquals(cubo.vertices.size, resultado.vertices.size)
        assertEquals(cubo.faces.size - 1, resultado.faces.size)
    }

    @Test fun soldagemUneVerticesProximosEEliminaFaceDuplicada() {
        val malha = Malha3D(
            nome = "Soldagem",
            vertices = listOf(
                Vertice3D(0f, 0f, 0f),
                Vertice3D(1f, 0f, 0f),
                Vertice3D(0f, 1f, 0f),
                Vertice3D(0f, 1.0001f, 0f)
            ),
            faces = listOf(Face3D(0, 1, 2), Face3D(0, 1, 3))
        )
        val soldada = OperacoesMalha3D.fundirVerticesProximos(malha, 0.001f)
        assertEquals(3, soldada.vertices.size)
        assertEquals(1, soldada.faces.size)
    }


    @Test
    fun colapsarArestaUneExtremosNoPontoMedioECompactaIndices() {
        val cubo = FabricaMalhas3D.criarCubo()
        val aresta = FerramentasTopologicas3D.arestasDaMalha(cubo).first()
        val a = cubo.vertices[aresta.inicio]
        val b = cubo.vertices[aresta.fim]
        val resultado = OperacoesMalha3D.colapsarAresta(cubo, aresta.inicio to aresta.fim)
        assertEquals(cubo.vertices.size - 1, resultado.vertices.size)
        assertTrue(resultado.vertices.any {
            kotlin.math.abs(it.x - (a.x + b.x) / 2f) < 0.0001f &&
                kotlin.math.abs(it.y - (a.y + b.y) / 2f) < 0.0001f &&
                kotlin.math.abs(it.z - (a.z + b.z) / 2f) < 0.0001f
        })
        assertTrue(resultado.faces.all { f ->
            listOf(f.a, f.b, f.c).all { it in resultado.vertices.indices } &&
                setOf(f.a, f.b, f.c).size == 3
        })
        assertTrue(OperacoesMalha3D.validarMalha(resultado).isEmpty())
        assertEquals(8, cubo.vertices.size)
    }



    @Test
    fun espelhamentoNosTresEixosPreservaIndicesEInverteOrientacao() {
        val original = FabricaMalhas3D.criarCubo()
        listOf(OperacoesMalha3D.Eixo.X, OperacoesMalha3D.Eixo.Y, OperacoesMalha3D.Eixo.Z).forEach { eixo ->
            val resultado = OperacoesMalha3D.espelharMalha(original, eixo)
            assertEquals(original.vertices.size, resultado.vertices.size)
            assertEquals(original.faces.size, resultado.faces.size)
            resultado.faces.forEachIndexed { i, face ->
                assertEquals(original.faces[i].a, face.a)
                assertEquals(original.faces[i].b, face.c)
                assertEquals(original.faces[i].c, face.b)
            }
        }
    }



    @Test
    fun colapsarFaceUneTresVerticesNoCentroideERemoveFacesDegeneradas() {
        val original = FabricaMalhas3D.criarCubo()
        val resultado = OperacoesMalha3D.colapsarFace(original, 0)
        assertEquals(original.vertices.size - 2, resultado.vertices.size)
        assertTrue(resultado.faces.all { f ->
            listOf(f.a, f.b, f.c).all { it in resultado.vertices.indices } &&
                setOf(f.a, f.b, f.c).size == 3
        })
        assertTrue(OperacoesMalha3D.validarMalha(resultado).isEmpty())
        assertEquals(8, original.vertices.size)
    }



    @Test
    fun fundirVerticeNoDestinoPreservaPosicaoDoAlvoECompactaIndices() {
        val original = FabricaMalhas3D.criarCubo()
        val destino = original.vertices[0]
        val resultado = OperacoesMalha3D.fundirVerticeNoDestino(original, 1, 0)
        assertEquals(original.vertices.size - 1, resultado.vertices.size)
        assertEquals(destino, resultado.vertices[0])
        assertTrue(resultado.faces.all { f ->
            listOf(f.a, f.b, f.c).all { it in resultado.vertices.indices } &&
                setOf(f.a, f.b, f.c).size == 3
        })
        assertEquals(8, original.vertices.size)
    }



    @Test
    fun dividirArestasSelecionadasSubdivideFacesSemIndicesInvalidos() {
        val cubo = FabricaMalhas3D.criarCubo()
        val arestas = FerramentasTopologicas3D.arestasDaMalha(cubo).take(3).map { it.chave() }.toSet()
        val resultado = OperacoesMalha3D.dividirArestas(cubo, arestas)
        assertEquals(cubo.vertices.size + arestas.size, resultado.vertices.size)
        assertTrue(resultado.faces.all { f ->
            listOf(f.a,f.b,f.c).all { it in resultado.vertices.indices } && setOf(f.a,f.b,f.c).size==3
        })
        assertEquals(cubo.vertices.size, cubo.vertices.distinct().size)
    }


}
