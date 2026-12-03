package com.rplfeliciano.impressiona3d.camera

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class EstadoQualidadeFoto { ANALISANDO, BOA, NITIDEZ_BAIXA, SUBEXPOSTA, SUPEREXPOSTA, MOVIMENTO }

data class ResultadoQualidadeFoto(
    val nitidez: Double,
    val percentualEscuro: Double,
    val percentualClaro: Double,
    val movimento: Double,
    val estado: EstadoQualidadeFoto,
    val orientacao: String
)

/**
 * Avaliação heurística da luminância da prévia. Trabalha com amostras pequenas
 * para manter o custo baixo e não guarda imagens completas.
 * Os limiares são iniciais e devem ser calibrados com aparelhos reais.
 */
class AvaliadorQualidadeFoto(
    private val larguraMaxima: Int = 160,
    private val alturaMaxima: Int = 120,
    private val limiteNitidez: Double = 38.0,
    private val limiteMovimento: Double = 18.0
) {
    private var quadroAnterior: ByteArray? = null

    @Synchronized
    fun avaliar(largura: Int, altura: Int, luminancia: ByteArray): ResultadoQualidadeFoto {
        require(largura > 2 && altura > 2)
        require(luminancia.size >= largura * altura)

        val escala = min(1.0, min(larguraMaxima.toDouble() / largura, alturaMaxima.toDouble() / altura))
        val w = max(3, (largura * escala).toInt())
        val h = max(3, (altura * escala).toInt())
        val atual = ByteArray(w * h)
        for (y in 0 until h) {
            val sy = min(altura - 1, (y / escala).toInt())
            for (x in 0 until w) {
                val sx = min(largura - 1, (x / escala).toInt())
                atual[y * w + x] = luminancia[sy * largura + sx]
            }
        }

        var escuros = 0
        var claros = 0
        for (valor in atual) {
            val l = valor.toInt() and 0xFF
            if (l <= 25) escuros++
            if (l >= 245) claros++
        }
        val percentualEscuro = escuros.toDouble() / atual.size
        val percentualClaro = claros.toDouble() / atual.size

        var soma = 0.0
        var somaQuadrados = 0.0
        var quantidade = 0
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val i = y * w + x
                val centro = atual[i].toInt() and 0xFF
                val laplaciano = (atual[i - w].toInt() and 0xFF) +
                    (atual[i - 1].toInt() and 0xFF) +
                    (atual[i + 1].toInt() and 0xFF) +
                    (atual[i + w].toInt() and 0xFF) - 4 * centro
                soma += laplaciano
                somaQuadrados += laplaciano.toDouble() * laplaciano
                quantidade++
            }
        }
        val media = soma / quantidade
        val nitidez = max(0.0, somaQuadrados / quantidade - media * media)

        val anterior = quadroAnterior
        val movimento = if (anterior == null || anterior.size != atual.size) 0.0 else {
            var diferenca = 0.0
            for (i in atual.indices) {
                diferenca += abs((atual[i].toInt() and 0xFF) - (anterior[i].toInt() and 0xFF))
            }
            diferenca / atual.size
        }
        quadroAnterior = atual

        val estado = when {
            percentualEscuro > 0.22 -> EstadoQualidadeFoto.SUBEXPOSTA
            percentualClaro > 0.22 -> EstadoQualidadeFoto.SUPEREXPOSTA
            movimento > limiteMovimento -> EstadoQualidadeFoto.MOVIMENTO
            nitidez < limiteNitidez -> EstadoQualidadeFoto.NITIDEZ_BAIXA
            else -> EstadoQualidadeFoto.BOA
        }
        val orientacao = when (estado) {
            EstadoQualidadeFoto.ANALISANDO -> "Aguardando análise da câmera…"
            EstadoQualidadeFoto.BOA -> "Boa imagem. Pode fotografar."
            EstadoQualidadeFoto.NITIDEZ_BAIXA -> "Imagem pouco nítida. Toque na tela para focar e mantenha o celular firme."
            EstadoQualidadeFoto.SUBEXPOSTA -> "Imagem escura. Aumente a iluminação do objeto."
            EstadoQualidadeFoto.SUPEREXPOSTA -> "Imagem clara demais. Evite luz direta e reduza o brilho da cena."
            EstadoQualidadeFoto.MOVIMENTO -> "Movimento detectado. Pare por um instante antes de fotografar."
        }
        return ResultadoQualidadeFoto(nitidez, percentualEscuro, percentualClaro, movimento, estado, orientacao)
    }

    @Synchronized
    fun reiniciar() {
        quadroAnterior = null
    }
}
