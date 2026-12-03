package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistenteImpressaoTest {

    @Test
    fun projetoDentroDoVolumeDeveSerConsideradoCompativel() {
        val projeto = Projeto3D(
            nome = "Peça pequena",
            pecas = listOf(Peca3D(nome = "Cubo", tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 20f))
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertTrue(resultado.cabeNaMesa)
        assertEquals(20f, resultado.larguraMm, 0.001f)
        assertEquals(20f, resultado.profundidadeMm, 0.001f)
        assertEquals(20f, resultado.alturaMm, 0.001f)
    }

    @Test
    fun projetoMaiorQueVolumeDeveGerarAviso() {
        val projeto = Projeto3D(
            nome = "Peça grande",
            pecas = listOf(Peca3D(nome = "Bloco", tipo = "Cubo", largura = 250f, profundidade = 20f, altura = 20f))
        )
        val perfil = PerfilImpressao("Pequena", 100f, 100f, 100f)
        val resultado = analisarProjetoParaImpressao(
            projeto, perfil, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertFalse(resultado.cabeNaMesa)
        assertTrue(resultado.avisos.any { it.contains("excede") })
    }

    @Test
    fun rotacaoDeveSerConsideradaNoVolumeOcupado() {
        val projeto = Projeto3D(
            nome = "Peça girada",
            pecas = listOf(
                Peca3D(
                    nome = "Barra",
                    tipo = "Cubo",
                    largura = 40f,
                    profundidade = 10f,
                    altura = 10f,
                    rotacaoZ = 90f
                )
            )
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertEquals(10f, resultado.larguraMm, 0.01f)
        assertEquals(10f, resultado.profundidadeMm, 0.01f)
        assertEquals(40f, resultado.alturaMm, 0.01f)
    }

    @Test
    fun analiseIgnoraPecasOcultas() {
        val projeto = Projeto3D(
            nome = "Visibilidade",
            pecas = listOf(
                Peca3D(nome = "Visível", tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 20f),
                Peca3D(nome = "Oculta", tipo = "Cubo", largura = 500f, profundidade = 500f, altura = 500f, visivel = false)
            )
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertTrue(resultado.cabeNaMesa)
        assertEquals(20f, resultado.larguraMm, 0.001f)
        assertFalse(resultado.avisos.any { it.contains("montagem") })
    }

    @Test
    fun analiseRecusaProjetoSemPecasVisiveis() {
        val projeto = Projeto3D(
            nome = "Tudo oculto",
            pecas = listOf(Peca3D(nome = "Oculta", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f, visivel = false))
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertFalse(resultado.cabeNaMesa)
        assertTrue(resultado.avisos.any { it.contains("visíveis") })
    }

    @Test
    fun perfilComDimensoesInvalidasNaoDeveSerAprovado() {
        val perfil = PerfilImpressao("Inválido", Float.NaN, 220f, 250f)
        val projeto = Projeto3D(
            nome = "Teste",
            pecas = listOf(Peca3D(nome = "Cubo", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f))
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, perfil, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertFalse(resultado.cabeNaMesa)
        assertTrue(resultado.avisos.any { it.contains("perfil da impressora") })
    }

    @Test
    fun pecasSeparadasDevemAmpliarCaixaDelimitadora() {
        val projeto = Projeto3D(
            nome = "Montagem",
            pecas = listOf(
                Peca3D(nome = "A", tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 20f, x = 0f),
                Peca3D(nome = "B", tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 20f, x = 30f)
            )
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PETG", 0.4f, 0.2f, 30, "Funcional"
        )
        assertEquals(50f, resultado.larguraMm, 0.001f)
    }

    @Test
    @Test
    fun alertaQuandoCaixasDelimitadorasDePecasSeSobrepoem() {
        val projeto = Projeto3D(
            nome = "Peças sobrepostas",
            pecas = listOf(
                Peca3D(nome = "A", tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 20f, x = 0f),
                Peca3D(nome = "B", tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 20f, x = 10f)
            )
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertTrue(resultado.avisos.any { it.contains("SOBREPOSIÇÃO DE CAIXAS") })
        assertTrue(resultado.avisos.any { it.contains("não uma prova de colisão") })
    }

    @Test
    fun naoAlertaSobreposicaoQuandoPecasEstaoSeparadas() {
        val projeto = Projeto3D(
            nome = "Peças separadas",
            pecas = listOf(
                Peca3D(nome = "A", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f, x = 0f),
                Peca3D(nome = "B", tipo = "Cubo", largura = 10f, profundidade = 10f, altura = 10f, x = 20f)
            )
        )
        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )
        assertFalse(resultado.avisos.any { it.contains("SOBREPOSIÇÃO DE CAIXAS") })
    }

    fun dimensoesDaMalhaPersonalizadaConsideramVerticesReaisENormalizacao() {
        val malha = DadosMalha3D(
            vertices = listOf(
                -1f, -1f, -1f,
                3f, -1f, -1f,
                -1f, 1f, 1f
            ),
            indices = listOf(0, 1, 2)
        )
        val projeto = Projeto3D(
            nome = "Malha fora da caixa padrão",
            pecas = listOf(
                Peca3D(
                    nome = "Triângulo estendido",
                    tipo = "Personalizada",
                    largura = 20f,
                    profundidade = 10f,
                    altura = 30f,
                    x = 12f,
                    malhaPersonalizada = malha
                )
            )
        )

        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )

        assertEquals(40f, resultado.larguraMm, 0.001f)
        assertEquals(10f, resultado.profundidadeMm, 0.001f)
        assertEquals(30f, resultado.alturaMm, 0.001f)
    }

    @Test
    fun rotacaoDaMalhaPersonalizadaUsaLimitesGeometricosEixosReais() {
        val malha = DadosMalha3D(
            vertices = listOf(
                -1f, -1f, -1f,
                3f, -1f, -1f,
                -1f, 1f, 1f
            ),
            indices = listOf(0, 1, 2)
        )
        val projeto = Projeto3D(
            nome = "Malha girada",
            pecas = listOf(
                Peca3D(
                    nome = "Triângulo estendido",
                    tipo = "Personalizada",
                    largura = 20f,
                    profundidade = 10f,
                    altura = 30f,
                    rotacaoZ = 90f,
                    malhaPersonalizada = malha
                )
            )
        )

        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )

        assertEquals(30f, resultado.larguraMm, 0.001f)
        assertEquals(40f, resultado.alturaMm, 0.001f)
        assertEquals(10f, resultado.profundidadeMm, 0.001f)
    }

    @Test
    fun malhaPersonalizadaSemTriangulosNaoPodeSerAprovadaParaImpressao() {
        val malha = DadosMalha3D(
            vertices = listOf(-1f, -1f, -1f, 1f, 1f, 1f),
            indices = emptyList()
        )
        val projeto = Projeto3D(
            nome = "Malha vazia",
            pecas = listOf(
                Peca3D(
                    nome = "Sem faces",
                    tipo = "Personalizada",
                    largura = 20f,
                    profundidade = 20f,
                    altura = 20f,
                    malhaPersonalizada = malha
                )
            )
        )

        val resultado = analisarProjetoParaImpressao(
            projeto, PerfilImpressao.padrao, "PLA", 0.4f, 0.2f, 20, "Geral"
        )

        assertFalse(resultado.cabeNaMesa)
        assertTrue(resultado.avisos.any { it.contains("triângulos") })
    }

}
