package com.rplfeliciano.impressiona3d.editor

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Isola pessoas, animais e objetos proeminentes do fundo usando o ML Kit no aparelho.
 *
 * A API é suspensa e não bloqueia a thread chamadora. Se a coroutine for cancelada,
 * o resultado que chegar depois é descartado e seu Bitmap é liberado. O segmentador
 * permanece vivo até a conclusão da tarefa do ML Kit, evitando fechar um recurso
 * nativo enquanto ele ainda está processando.
 *
 * O Bitmap de entrada continua pertencendo ao chamador.
 */
suspend fun removerFundoDaFoto(imagem: Bitmap): Bitmap {
    require(!imagem.isRecycled) { "A imagem de origem já foi liberada." }
    require(imagem.width >= 128 && imagem.height >= 128) {
        "A foto é pequena demais para identificar o objeto com qualidade."
    }

    val opcoes = SubjectSegmenterOptions.Builder()
        .enableForegroundBitmap()
        .build()
    val segmentador = SubjectSegmentation.getClient(opcoes)

    return suspendCancellableCoroutine { continuacao ->
        val tarefa = try {
            segmentador.process(InputImage.fromBitmap(imagem, 0))
        } catch (falha: Throwable) {
            segmentador.close()
            continuacao.resumeWithException(falha)
            return@suspendCancellableCoroutine
        }

        tarefa.addOnCompleteListener { concluida ->
            try {
                if (concluida.isSuccessful) {
                    val resultado = concluida.result.foregroundBitmap
                    if (resultado == null) {
                        continuacao.resumeWithException(
                            IllegalStateException("O serviço não retornou uma imagem recortada.")
                        )
                    } else {
                        continuacao.resume(resultado) { _, bitmapNaoEntregue, _ ->
                            if (!bitmapNaoEntregue.isRecycled) bitmapNaoEntregue.recycle()
                        }
                    }
                } else {
                    continuacao.resumeWithException(
                        concluida.exception
                            ?: IllegalStateException("Não foi possível remover o fundo da foto.")
                    )
                }
            } finally {
                segmentador.close()
            }
        }
    }
}
