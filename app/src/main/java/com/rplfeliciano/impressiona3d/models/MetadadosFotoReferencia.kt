package com.rplfeliciano.impressiona3d.models

/**
 * Metadados opcionais associados a uma foto de referência.
 *
 * Fotos importadas e projetos antigos podem não possuir posição de captura.
 * Os ângulos representam a posição guiada aproximada, não extrínsecos medidos.
 */
data class MetadadosFotoReferencia(
    val uri: String,
    val posicaoCapturaId: String? = null,
    val azimuteGraus: Int? = null,
    val elevacaoGraus: Int? = null,
    val capturadaEmEpochMs: Long? = null
)
