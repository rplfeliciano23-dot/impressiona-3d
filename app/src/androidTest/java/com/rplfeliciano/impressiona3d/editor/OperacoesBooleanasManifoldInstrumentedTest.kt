package com.rplfeliciano.impressiona3d.editor

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/**
 * Estes testes carregam a biblioteca JNI real e devem ser executados em
 * dispositivo Android ou emulador, não apenas na JVM local.
 */
@RunWith(AndroidJUnit4::class)
class OperacoesBooleanasManifoldInstrumentedTest {

    @Test
    fun diferencaEIntersecaoDeCubosSobrepostosProduzemVolumesCorretos() {
        val a = FabricaMalhas3D.criarCubo("A", 10f, 10f, 10f)
        val b = deslocar(FabricaMalhas3D.criarCubo("B", 10f, 10f, 10f), 5f, 0f, 0f)

        val intersecao = OperacoesBooleanas3D.executar(a, b, OperacaoBooleana3D.INTERSECAO)
        val diferenca = OperacoesBooleanas3D.executar(a, b, OperacaoBooleana3D.DIFERENCA)
        val uniao = OperacoesBooleanas3D.executar(a, b, OperacaoBooleana3D.UNIAO)

        assertEquals(500.0, volume(intersecao), 0.05)
        assertEquals(500.0, volume(diferenca), 0.05)
        assertEquals(1500.0, volume(uniao), 0.05)
    }

    @Test
    fun intersecaoDeSolidosSeparadosRetornaMalhaVazia() {
        val a = FabricaMalhas3D.criarCubo("A", 10f, 10f, 10f)
        val b = deslocar(FabricaMalhas3D.criarCubo("B", 10f, 10f, 10f), 20f, 0f, 0f)

        val resultado = OperacoesBooleanas3D.executar(a, b, OperacaoBooleana3D.INTERSECAO)

        assertTrue(resultado.vertices.isEmpty())
        assertTrue(resultado.faces.isEmpty())
    }

    @Test
    fun diferencaDeUmSolidoPorEleMesmoRetornaMalhaVazia() {
        val cubo = FabricaMalhas3D.criarCubo("Cubo", 10f, 10f, 10f)

        val resultado = OperacoesBooleanas3D.executar(cubo, cubo, OperacaoBooleana3D.DIFERENCA)

        assertTrue(resultado.vertices.isEmpty())
        assertTrue(resultado.faces.isEmpty())
    }

    @Test
    fun rejeitaMalhaAbertaAntesDeAlterarQualquerProjeto() {
        val cubo = FabricaMalhas3D.criarCubo("Cubo", 10f, 10f, 10f)
        val malhaAberta = cubo.copy(faces = cubo.faces.dropLast(1))

        assertThrows(IllegalArgumentException::class.java) {
            OperacoesBooleanas3D.executar(cubo, malhaAberta, OperacaoBooleana3D.UNIAO)
        }
    }

    @Test
    fun intersecaoDeSolidoContidoProduzVolumeDoMenor() {
        val externo = FabricaMalhas3D.criarCubo("Externo", 10f, 10f, 10f)
        val interno = FabricaMalhas3D.criarCubo("Interno", 2f, 2f, 2f)

        val resultado = OperacoesBooleanas3D.executar(
            externo,
            interno,
            OperacaoBooleana3D.INTERSECAO
        )

        assertEquals(8.0, volume(resultado), 0.05)
    }

    private fun deslocar(
        malha: Malha3D,
        x: Float,
        y: Float,
        z: Float
    ): Malha3D = malha.copy(
        vertices = malha.vertices.map { Vertice3D(it.x + x, it.y + y, it.z + z) }
    )

    private fun volume(malha: Malha3D): Double {
        if (malha.faces.isEmpty()) return 0.0
        var volumeAssinado = 0.0
        malha.faces.forEach { face ->
            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]
            volumeAssinado += (
                a.x.toDouble() * (b.y * c.z - b.z * c.y) +
                a.y.toDouble() * (b.z * c.x - b.x * c.z) +
                a.z.toDouble() * (b.x * c.y - b.y * c.x)
            ) / 6.0
        }
        return abs(volumeAssinado)
    }
}
