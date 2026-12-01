package com.rplfeliciano.impressiona3d.reconstrucao

/** Manifesto versionado do pacote enviado ao serviço opcional de reconstrução. */
data class ManifestoPacoteCaptura(
    val schemaVersion: Int = 1,
    val projectId: String,
    val createdAtEpochMs: Long,
    val imagens: List<ImagemCapturaManifesto>
)
