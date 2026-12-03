package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D

/**
 * Concentra as regras de transformação do editor em um único ponto.
 * O deslocamento recebido é incremental, em pixels de arraste.
 */
object TransformadorGesto3D {
    fun aplicar(
        peca: Peca3D,
        modo: String,
        eixo: String,
        deslocamento: Float
    ): Peca3D {
        val fator = when (modo) {
            "Girar" -> 1f
            "Escalar" -> 0.12f
            else -> 0.10f
        }
        val deltaBase = deslocamento * fator
        // O anel Y usa o plano XZ, cuja parametrização tem orientação inversa.
        val delta = if (modo == "Girar" && eixo == "Y") -deltaBase else deltaBase

        return when (modo) {
            "Mover" -> when (eixo) {
                "X" -> peca.copy(x = (peca.x + delta).coerceIn(-250f, 250f))
                "Y" -> peca.copy(y = (peca.y - delta).coerceIn(-250f, 250f))
                else -> peca.copy(z = (peca.z + delta).coerceIn(-250f, 250f))
            }
            "Girar" -> when (eixo) {
                "X" -> peca.copy(rotacaoX = peca.rotacaoX + delta)
                "Y" -> peca.copy(rotacaoY = peca.rotacaoY + delta)
                else -> peca.copy(rotacaoZ = peca.rotacaoZ + delta)
            }
            "Escalar" -> when (eixo) {
                "X" -> peca.copy(largura = (peca.largura + delta).coerceIn(1f, 500f))
                "Y" -> peca.copy(altura = (peca.altura + delta).coerceIn(1f, 500f))
                else -> peca.copy(profundidade = (peca.profundidade + delta).coerceIn(1f, 500f))
            }
            else -> peca
        }
    }
}
