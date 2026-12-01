package com.rplfeliciano.impressiona3d.editor

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Matrix as GraphicsMatrix
import android.media.ExifInterface
import android.net.Uri

fun decodificarFotoParaRelevo(contexto: Context, uri: Uri): android.graphics.Bitmap {
    val opcoesLimites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val fluxoLimites = contexto.contentResolver.openInputStream(uri)
        ?: error("Não foi possível ler a foto selecionada.")
    fluxoLimites.use { BitmapFactory.decodeStream(it, null, opcoesLimites) }
    if (opcoesLimites.outWidth <= 0 || opcoesLimites.outHeight <= 0) {
        error("O arquivo selecionado não contém uma imagem válida.")
    }

    var amostra = 1
    while (opcoesLimites.outWidth / amostra > 1200 || opcoesLimites.outHeight / amostra > 1200) {
        amostra *= 2
    }
    val orientacao = runCatching {
        contexto.contentResolver.openInputStream(uri)?.use { fluxo ->
            ExifInterface(fluxo).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    val opcoes = BitmapFactory.Options().apply {
        inSampleSize = amostra
        inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
    }
    val bitmap = contexto.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opcoes)
    } ?: error("O formato da imagem não pôde ser decodificado.")

    val graus = when (orientacao) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (graus == 0f) return bitmap

    val matriz = GraphicsMatrix().apply { postRotate(graus) }
    return android.graphics.Bitmap.createBitmap(
        bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true
    ).also { orientada ->
        if (orientada !== bitmap) bitmap.recycle()
    }
}

