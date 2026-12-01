package com.rplfeliciano.impressiona3d.editor

import android.graphics.Bitmap
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Remove o fundo de uma imagem usando a segmentação local do ML Kit.
 *
 * A função é suspensa: não bloqueia a thread chamadora enquanto o modelo processa
 * a imagem. Deve ser chamada dentro de uma coroutine, preferencialmente em IO.
 */
suspend fun removerFundoDaFoto(imagem: Bitmap): Bitmap {
    require(imagem.width >= 128 && imagem.height >= 128) {
        "A foto é pequena demais para identificar o objeto com qualidade."
    }
    require(!imagem.isRecycled) { "A imagem já foi liberada da memória." }

    val opcoes = SubjectSegmenterOptions.Builder()
        .enableForegroundBitmap()
        .build()
    val segmentador = SubjectSegmentation.getClient(opcoes)
    val fechado = AtomicBoolean(false)

    fun fecharSegmentador() {
        if (fechado.compareAndSet(false, true)) {
            runCatching { segmentador.close() }
        }
    }

    return try {
        suspendCancellableCoroutine { continuacao ->
            continuacao.invokeOnCancellation { fecharSegmentador() }

            val tarefa: Task<com.google.mlkit.vision.segmentation.subject.SubjectSegmentationResult> =
                try {
                    segmentador.process(InputImage.fromBitmap(imagem, 0))
                } catch (falha: Throwable) {
                    fecharSegmentador()
                    if (continuacao.isActive) continuacao.resumeWithException(falha)
                    return@suspendCancellableCoroutine
                }

            tarefa.addOnSuccessListener { resultado ->
                fecharSegmentador()
                val bitmap = resultado.foregroundBitmap
                if (continuacao.isActive) {
                    if (bitmap != null) continuacao.resume(bitmap)
                    else continuacao.resumeWithException(
                        IllegalStateException("O serviço não retornou uma imagem recortada.")
                    )
                } else {
                    bitmap?.takeIf { !it.isRecycled }?.recycle()
                }
            }.addOnFailureListener { falha ->
                fecharSegmentador()
                if (continuacao.isActive) continuacao.resumeWithException(falha)
            }
        }
    } catch (falha: Throwable) {
        fecharSegmentador()
        throw falha
    }
}
