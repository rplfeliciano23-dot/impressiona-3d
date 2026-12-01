package com.rplfeliciano.impressiona3d.editor

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Matrix as GraphicsMatrix
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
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
    return try {
        android.graphics.Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true
        ).also { orientada ->
            if (orientada !== bitmap) bitmap.recycle()
        }
    } catch (falha: Throwable) {
        if (!bitmap.isRecycled) bitmap.recycle()
        throw falha
    }
}



/** Importa uma foto para o armazenamento privado, já reduzida e orientada. Executar em Dispatchers.IO. */
fun importarFotoReferencia(contexto: Context, uri: Uri): String {
    val bitmap = decodificarFotoParaRelevo(contexto, uri)
    try {
        val pasta = File(contexto.filesDir, "referencias").apply {
            if (!exists() && !mkdirs()) error("Não foi possível preparar a pasta de fotos.")
        }
        val arquivo = File.createTempFile("referencia_importada_", ".jpg", pasta)
        try {
            FileOutputStream(arquivo).use { saida ->
                if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, saida)) {
                    error("Não foi possível salvar a foto otimizada.")
                }
                saida.flush()
            }
            return FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", arquivo).toString()
        } catch (falha: Throwable) {
            arquivo.delete()
            throw falha
        }
    } finally {
        if (!bitmap.isRecycled) bitmap.recycle()
    }
}
