package com.rplfeliciano.impressiona3d.editor

import kotlin.math.tan

/**
 * Converte o arrasto de dois dedos em deslocamento no plano da câmera.
 * A escala acompanha zoom e altura do viewport, mantendo a mesma sensação
 * de movimento em telas e níveis de aproximação diferentes.
 */
object PanCamera3D {
    private const val CAMPO_VISAO_GRAUS = 42.0
    private const val LIMITE_PAN = 8f

    fun calcular(
        panXAtual: Float,
        panYAtual: Float,
        deltaTelaX: Float,
        deltaTelaY: Float,
        alturaViewport: Int,
        zoom: Float
    ): Pair<Float, Float> {
        if (alturaViewport <= 0 ||
            !panXAtual.isFinite() || !panYAtual.isFinite() ||
            !deltaTelaX.isFinite() || !deltaTelaY.isFinite() ||
            !zoom.isFinite() || zoom <= 0f
        ) return panXAtual to panYAtual

        val escalaPorPixel =
            (2.0 * zoom.toDouble() * tan(Math.toRadians(CAMPO_VISAO_GRAUS / 2.0)) /
                alturaViewport.toDouble()).toFloat()

        val novoX = (panXAtual + deltaTelaX * escalaPorPixel)
            .coerceIn(-LIMITE_PAN, LIMITE_PAN)
        val novoY = (panYAtual - deltaTelaY * escalaPorPixel)
            .coerceIn(-LIMITE_PAN, LIMITE_PAN)
        return novoX to novoY
    }
}
