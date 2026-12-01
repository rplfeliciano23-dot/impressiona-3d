package com.rplfeliciano.impressiona3d.reconstrucao

/**
 * Descrição verificável de uma imagem dentro do pacote de captura.
 * fileName é sempre um caminho relativo do ZIP, nunca uma URI do Android.
 */
data class ImagemCapturaManifesto(
    val fileName: String,
    val sha256: String,
    val width: Int,
    val height: Int,
    val byteCount: Long,
    val capturedAtEpochMs: Long? = null,
    val posicaoCapturaId: String? = null,
    val azimuteGraus: Int? = null,
    val elevacaoGraus: Int? = null
)
