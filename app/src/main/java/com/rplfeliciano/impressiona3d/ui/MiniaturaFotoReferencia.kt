package com.rplfeliciano.impressiona3d.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/**
 * Carrega somente uma miniatura reduzida, fora da thread principal.
 * Evita decodificar a fotografia original inteira em cada ImageView da lista.
 */
@Composable
fun MiniaturaFotoReferencia(
    uri: String,
    descricao: String,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    val estado = produceState<Bitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val endereco = Uri.parse(uri)
                val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contexto.contentResolver.openInputStream(endereco)?.use {
                    BitmapFactory.decodeStream(it, null, limites)
                } ?: error("Não foi possível abrir a imagem.")

                if (limites.outWidth <= 0 || limites.outHeight <= 0) {
                    error("Imagem inválida.")
                }

                var amostra = 1
                while (limites.outWidth / amostra > 192 ||
                    limites.outHeight / amostra > 192
                ) {
                    amostra *= 2
                }

                val opcoes = BitmapFactory.Options().apply {
                    inSampleSize = max(1, amostra)
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                contexto.contentResolver.openInputStream(endereco)?.use {
                    BitmapFactory.decodeStream(it, null, opcoes)
                } ?: error("Não foi possível gerar a miniatura.")
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF263748)),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = estado.value
        if (bitmap != null && !bitmap.isRecycled) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = descricao,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            androidx.compose.material3.Text(
                text = "FOTO",
                color = Color(0xFF91A4B8),
                fontSize = 9.sp
            )
        }
    }
}
