package com.rplfeliciano.impressiona3d.editor

/**
 * Operações angulares independentes do Android para o gizmo de rotação.
 */
object CalculoRotacaoGizmo {
    /**
     * Calcula a menor diferença assinada entre dois ângulos em graus.
     * O resultado fica no intervalo [-180, 180], evitando saltos na passagem
     * pelo limite 0/360 graus.
     */
    fun diferencaAngular(anterior: Float, atual: Float): Float {
        var diferenca = (atual - anterior) % 360f
        if (diferenca > 180f) diferenca -= 360f
        if (diferenca < -180f) diferenca += 360f
        return diferenca
    }
}
