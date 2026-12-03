package com.rplfeliciano.impressiona3d.data

import com.rplfeliciano.impressiona3d.models.MetadadosFotoReferencia
import org.json.JSONArray
import org.json.JSONObject

/**
 * Codec isolado para persistir metadados opcionais sem alterar as URIs originais.
 * Entradas ausentes ou inválidas são ignoradas para manter a leitura de projetos antigos.
 */
object CodecMetadadosFotoReferencia {
    fun serializar(lista: List<MetadadosFotoReferencia>): JSONArray =
        JSONArray().apply {
            lista.forEach { metadados ->
                put(
                    JSONObject()
                        .put("uri", metadados.uri)
                        .put("posicaoCapturaId", metadados.posicaoCapturaId)
                        .put("azimuteGraus", metadados.azimuteGraus)
                        .put("elevacaoGraus", metadados.elevacaoGraus)
                        .put("capturadaEmEpochMs", metadados.capturadaEmEpochMs)
                )
            }
        }

    fun desserializar(array: JSONArray?): List<MetadadosFotoReferencia> {
        if (array == null) return emptyList()

        return buildList {
            for (indice in 0 until array.length()) {
                val item = array.optJSONObject(indice) ?: continue
                val uri = item.optString("uri")
                    .takeIf { it.isNotBlank() && it != "null" } ?: continue

                add(
                    MetadadosFotoReferencia(
                        uri = uri,
                        posicaoCapturaId = item.optNullableString("posicaoCapturaId"),
                        azimuteGraus = item.optNullableInt("azimuteGraus"),
                        elevacaoGraus = item.optNullableInt("elevacaoGraus"),
                        capturadaEmEpochMs = item.optNullableLong("capturadaEmEpochMs")
                    )
                )
            }
        }
    }

    private fun JSONObject.optNullableString(chave: String): String? {
        if (!has(chave) || isNull(chave)) return null
        return optString(chave).takeIf { it.isNotBlank() && it != "null" }
    }

    private fun JSONObject.optNullableInt(chave: String): Int? {
        if (!has(chave) || isNull(chave)) return null
        return when (val valor = opt(chave)) {
            is Number -> valor.toInt()
            is String -> valor.toIntOrNull()
            else -> null
        }
    }

    private fun JSONObject.optNullableLong(chave: String): Long? {
        if (!has(chave) || isNull(chave)) return null
        return when (val valor = opt(chave)) {
            is Number -> valor.toLong()
            is String -> valor.toLongOrNull()
            else -> null
        }
    }
}
