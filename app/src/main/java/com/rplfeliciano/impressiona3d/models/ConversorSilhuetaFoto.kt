package com.rplfeliciano.impressiona3d.models

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.min

/**
 * Converte o bitmap com fundo transparente produzido pela remoção de fundo
 * em uma silhueta binária quadrada, preservando a proporção do objeto.
 */
object ConversorSilhuetaFoto {

    fun criar(
        imagemComFundoRemovido: Bitmap,
        resolucao: Int = 48,
        limiarAlpha: Int = 16
    ): SilhuetaBinaria {
        require(!imagemComFundoRemovido.isRecycled) { "A imagem já foi liberada da memória." }
        require(imagemComFundoRemovido.width >= 2 && imagemComFundoRemovido.height >= 2) {
            "A imagem precisa ter pelo menos 2 x 2 pixels."
        }
        require(resolucao in 8..96) { "A resolução deve ficar entre 8 e 96." }
        require(limiarAlpha in 1..254) { "O limiar de transparência deve ficar entre 1 e 254." }

        val lado = resolucao
        val quadro = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(quadro)
            canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
            val escala = min(
                lado.toFloat() / imagemComFundoRemovido.width,
                lado.toFloat() / imagemComFundoRemovido.height
            )
            val largura = imagemComFundoRemovido.width * escala
            val altura = imagemComFundoRemovido.height * escala
            val destino = RectF(
                (lado - largura) / 2f,
                (lado - altura) / 2f,
                (lado + largura) / 2f,
                (lado + altura) / 2f
            )
            canvas.drawBitmap(
                imagemComFundoRemovido,
                null,
                destino,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )

            val pixels = BooleanArray(lado * lado)
            var transparentes = 0
            var ocupados = 0
            for (y in 0 until lado) {
                for (x in 0 until lado) {
                    val alpha = (quadro.getPixel(x, y) ushr 24) and 0xFF
                    val objeto = alpha >= limiarAlpha
                    pixels[y * lado + x] = objeto
                    if (objeto) ocupados++ else transparentes++
                }
            }
            require(ocupados > 0 && transparentes > 0) {
                "A imagem precisa ter o fundo realmente transparente. Remova o fundo antes de gerar a silhueta."
            }
            return SilhuetaBinaria(lado, lado, pixels)
        } finally {
            if (!quadro.isRecycled) quadro.recycle()
        }
    }
}
