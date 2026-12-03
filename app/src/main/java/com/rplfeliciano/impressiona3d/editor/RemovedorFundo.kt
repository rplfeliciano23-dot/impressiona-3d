package com.rplfeliciano.impressiona3d.editor

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import com.google.android.gms.tasks.Tasks

/**
 * Isola pessoas, animais e objetos proeminentes do fundo.
 * A segmentação é executada no próprio aparelho pelo ML Kit.
 */
fun removerFundoDaFoto(imagem: Bitmap): Bitmap {
    require(imagem.width >= 128 && imagem.height >= 128) {
        "A foto é pequena demais para identificar o objeto com qualidade."
    }

    val opcoes = SubjectSegmenterOptions.Builder()
        .enableForegroundBitmap()
        .build()
    val segmentador = SubjectSegmentation.getClient(opcoes)

    return try {
        val entrada = InputImage.fromBitmap(imagem, 0)
        val resultado = Tasks.await(segmentador.process(entrada))
        resultado.foregroundBitmap
            ?: error("O serviço não retornou uma imagem recortada.")
    } finally {
        segmentador.close()
    }
}
