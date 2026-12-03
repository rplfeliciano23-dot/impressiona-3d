package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D

/**
 * Concentra as regras de transformação do editor em um único ponto.
 *
 * Para Mover e Escalar, deslocamento é expresso em milímetros físicos.
 * Para Girar, deslocamento é expresso em graus.
 */
object TransformadorGesto3D {
    fun aplicar(
        peca: Peca3D,
        modo: String,
        eixo: String,
        deslocamento: Float
    ): Peca3D {
        if (!deslocamento.isFinite()) return peca

        // O anel Y usa o plano XZ, cuja parametrização tem orientação inversa.
        val delta = if (modo == "Girar" && eixo == "Y") -deslocamento else deslocamento

        return when (modo) {
            "Mover" -> when (eixo) {
                "X" -> peca.copy(x = (peca.x + delta).coerceIn(-250f, 250f))
                "Y" -> peca.copy(y = (peca.y - delta).coerceIn(-250f, 250f))
                "Z" -> peca.copy(z = (peca.z + delta).coerceIn(-250f, 250f))
                else -> peca
            }
            "Girar" -> when (eixo) {
                "X" -> peca.copy(rotacaoX = normalizarAngulo(peca.rotacaoX + delta))
                "Y" -> peca.copy(rotacaoY = normalizarAngulo(peca.rotacaoY + delta))
                "Z" -> peca.copy(rotacaoZ = normalizarAngulo(peca.rotacaoZ + delta))
                else -> peca
            }
            "Escalar" -> when (eixo) {
                "X" -> peca.copy(largura = (peca.largura + delta).coerceIn(1f, 500f))
                "Y" -> peca.copy(altura = (peca.altura + delta).coerceIn(1f, 500f))
                "Z" -> peca.copy(profundidade = (peca.profundidade + delta).coerceIn(1f, 500f))
                else -> peca
            }
            else -> peca
        }
    }

    private fun normalizarAngulo(valor: Float): Float {
        val normalizado = valor % 360f
        return if (normalizado < 0f) normalizado + 360f else normalizado
    }
}
