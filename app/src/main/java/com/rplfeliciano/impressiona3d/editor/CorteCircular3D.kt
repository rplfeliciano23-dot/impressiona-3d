package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.CamadaEsculturaDados
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class EixoCorteCircular3D { X, Y, Z }
enum class LadoCorteCircular3D { POSITIVO, NEGATIVO }

data class ConfiguracaoCorteCircular3D(
    val eixo: EixoCorteCircular3D = EixoCorteCircular3D.Y,
    val lado: LadoCorteCircular3D = LadoCorteCircular3D.POSITIVO,
    val diametroMm: Float = 6f,
    val profundidadeMm: Float = 5f,
    val passante: Boolean = false,
    /** Deslocamentos no plano da face. Zero posiciona o furo no centro. */
    val deslocamentoUMm: Float = 0f,
    val deslocamentoVMm: Float = 0f
)

/**
 * Cria furos circulares verdadeiros por diferença booleana.
 *
 * O objeto de origem é convertido para milímetros no seu próprio referencial.
 * O cilindro de corte atravessa ligeiramente a face de entrada para evitar
 * tampas coplanares. Em furos cegos, o fundo permanece fechado; em furos
 * passantes, o cilindro atravessa toda a dimensão escolhida.
 *
 * A peça original só é substituída depois que o motor nativo retorna uma
 * malha válida. Em caso de falha, o projeto permanece intacto.
 */
object CorteCircular3D {
    fun aplicar(
        peca: Peca3D,
        configuracao: ConfiguracaoCorteCircular3D
    ): Peca3D {
        require(!peca.bloqueada) { "Desbloqueie a peça antes de cortar." }
        require(peca.largura.isFinite() && peca.altura.isFinite() && peca.profundidade.isFinite()) {
            "As dimensões da peça são inválidas."
        }
        require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
            "A peça precisa ter dimensões positivas."
        }
        require(configuracao.diametroMm.isFinite() && configuracao.diametroMm > 0f) {
            "Informe um diâmetro positivo."
        }
        require(configuracao.deslocamentoUMm.isFinite() && configuracao.deslocamentoVMm.isFinite()) {
            "A posição do círculo contém valores inválidos."
        }

        val (dimensaoEixo, dimensaoU, dimensaoV) = when (configuracao.eixo) {
            EixoCorteCircular3D.X -> Triple(peca.largura, peca.altura, peca.profundidade)
            EixoCorteCircular3D.Y -> Triple(peca.altura, peca.largura, peca.profundidade)
            EixoCorteCircular3D.Z -> Triple(peca.profundidade, peca.largura, peca.altura)
        }
        val raio = configuracao.diametroMm * 0.5f
        require(configuracao.diametroMm < min(dimensaoU, dimensaoV)) {
            "O diâmetro precisa ser menor que as duas dimensões da face."
        }
        require(abs(configuracao.deslocamentoUMm) + raio <= dimensaoU * 0.5f - 0.05f) {
            "O círculo ultrapassa a borda da face no primeiro deslocamento."
        }
        require(abs(configuracao.deslocamentoVMm) + raio <= dimensaoV * 0.5f - 0.05f) {
            "O círculo ultrapassa a borda da face no segundo deslocamento."
        }

        val margem = max(0.2f, min(peca.largura, min(peca.altura, peca.profundidade)) * 0.005f)
        val comprimentoCortador: Float
        val centroEixo: Float
        if (configuracao.passante) {
            comprimentoCortador = dimensaoEixo + margem * 2f
            centroEixo = 0f
        } else {
            require(configuracao.profundidadeMm.isFinite() &&
                configuracao.profundidadeMm > 0f &&
                configuracao.profundidadeMm <= dimensaoEixo - margem
            ) {
                "A profundidade do furo cego deve ser positiva e menor que a espessura da peça. Ative Furo passante para atravessar."
            }
            comprimentoCortador = configuracao.profundidadeMm + margem
            val sinal = if (configuracao.lado == LadoCorteCircular3D.POSITIVO) 1f else -1f
            centroEixo = sinal * (dimensaoEixo * 0.5f - configuracao.profundidadeMm * 0.5f + margem * 0.5f)
        }

        val malhaOriginal = MalhaPecaEditor.obterMalha(peca)
        val originalEmMm = escalarMalha(
            malhaOriginal,
            peca.largura * 0.5f,
            peca.altura * 0.5f,
            peca.profundidade * 0.5f
        )

        val cortador = Peca3D(
            nome = "Cortador circular",
            tipo = "Cilindro",
            largura = configuracao.diametroMm,
            profundidade = configuracao.diametroMm,
            altura = comprimentoCortador,
            x = when (configuracao.eixo) {
                EixoCorteCircular3D.X -> centroEixo
                EixoCorteCircular3D.Y -> configuracao.deslocamentoUMm
                EixoCorteCircular3D.Z -> configuracao.deslocamentoUMm
            },
            y = when (configuracao.eixo) {
                EixoCorteCircular3D.X -> configuracao.deslocamentoUMm
                EixoCorteCircular3D.Y -> centroEixo
                EixoCorteCircular3D.Z -> configuracao.deslocamentoVMm
            },
            z = when (configuracao.eixo) {
                EixoCorteCircular3D.X -> configuracao.deslocamentoVMm
                EixoCorteCircular3D.Y -> configuracao.deslocamentoVMm
                EixoCorteCircular3D.Z -> centroEixo
            },
            rotacaoX = if (configuracao.eixo == EixoCorteCircular3D.Z) 90f else 0f,
            rotacaoZ = if (configuracao.eixo == EixoCorteCircular3D.X) 90f else 0f
        )
        val malhaCortador = transformarCortador(
            MalhaPecaEditor.obterMalha(cortador),
            cortador
        )

        val resultado = OperacoesBooleanas3D.executar(
            originalEmMm,
            malhaCortador,
            OperacaoBooleana3D.DIFERENCA
        )
        require(resultado.vertices.isNotEmpty() && resultado.faces.isNotEmpty()) {
            "O corte removeria toda a peça. Reduza o diâmetro ou reposicione o círculo."
        }

        // Retorna para coordenadas normalizadas sem alterar as dimensões,
        // posição ou rotação da peça original.
        val dados = DadosMalha3D(
            vertices = resultado.vertices.flatMap { v ->
                listOf(
                    v.x * 2f / peca.largura,
                    v.y * 2f / peca.altura,
                    v.z * 2f / peca.profundidade
                )
            },
            indices = resultado.faces.flatMap { listOf(it.a, it.b, it.c) },
            mascara = emptyList()
        )
        require(dados.validar()) {
            "O corte gerou uma malha inválida: ${dados.diagnosticar().joinToString(" ")}"
        }

        val camadasAtualizadas = peca.camadasEscultura.toMutableList()
        val camadaAtiva = camadasAtualizadas.indexOfFirst { it.visivel && !it.bloqueada }
        if (camadaAtiva >= 0) {
            camadasAtualizadas[camadaAtiva] = camadasAtualizadas[camadaAtiva].copy(malha = dados)
        } else if (camadasAtualizadas.isNotEmpty()) {
            camadasAtualizadas.add(
                CamadaEsculturaDados(
                    nome = "Geometria após corte",
                    malha = dados
                )
            )
        }

        return peca.copy(
            malhaPersonalizada = dados,
            camadasEscultura = camadasAtualizadas
        )
    }

    private fun escalarMalha(
        malha: Malha3D,
        meioX: Float,
        meioY: Float,
        meioZ: Float
    ): Malha3D = malha.copy(
        vertices = malha.vertices.map { v ->
            Vertice3D(v.x * meioX, v.y * meioY, v.z * meioZ)
        }
    )

    private fun transformarCortador(malha: Malha3D, peca: Peca3D): Malha3D {
        val rx = Math.toRadians(peca.rotacaoX.toDouble())
        val ry = Math.toRadians(peca.rotacaoY.toDouble())
        val rz = Math.toRadians(peca.rotacaoZ.toDouble())
        val sx = sin(rx).toFloat()
        val cx = cos(rx).toFloat()
        val sy = sin(ry).toFloat()
        val cy = cos(ry).toFloat()
        val sz = sin(rz).toFloat()
        val cz = cos(rz).toFloat()

        return malha.copy(vertices = malha.vertices.map { v ->
            val x = v.x * peca.largura * 0.5f
            val y = v.y * peca.altura * 0.5f
            val z = v.z * peca.profundidade * 0.5f
            val y1 = y * cx - z * sx
            val z1 = y * sx + z * cx
            val x2 = x * cy + z1 * sy
            val z2 = -x * sy + z1 * cy
            val x3 = x2 * cz - y1 * sz
            val y3 = x2 * sz + y1 * cz
            Vertice3D(x3 + peca.x, y3 + peca.y, z2 + peca.z)
        })
    }
}
