package com.rplfeliciano.impressiona3d.data

import android.content.Context
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val PREFS = "impressiona3d_projetos"
private const val CHAVE = "lista_projetos"

fun carregarProjetos(contexto: Context): List<Projeto3D> {
    val texto = contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(CHAVE, null) ?: return emptyList()

    return runCatching {
        val array = JSONArray(texto)

        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val pecasJson = item.optJSONArray("pecas")
                val pecas = mutableListOf<Peca3D>()

                if (pecasJson != null) {
                    for (j in 0 until pecasJson.length()) {
                        val p = pecasJson.optJSONObject(j) ?: continue

                        pecas.add(
                            Peca3D(
                                id = p.optString("id").ifBlank {
                                    UUID.randomUUID().toString()
                                },
                                nome = p.optString("nome", "Peça"),
                                tipo = p.optString("tipo", "Cubo"),
                                largura = p.optDouble("largura", 20.0).toFloat(),
                                profundidade = p.optDouble("profundidade", 20.0).toFloat(),
                                altura = p.optDouble("altura", 20.0).toFloat(),
                                x = p.optDouble("x", 0.0).toFloat(),
                                y = p.optDouble("y", 0.0).toFloat(),
                                z = p.optDouble("z", 0.0).toFloat(),
                                rotacaoX = p.optDouble("rotacaoX", 0.0).toFloat(),
                                rotacaoY = p.optDouble("rotacaoY", 0.0).toFloat(),
                                rotacaoZ = p.optDouble("rotacaoZ", 0.0).toFloat(),
                                diametroFuroMm = p.optDouble("diametroFuroMm", 4.4).toFloat(),
                                malhaPersonalizada = p.optJSONObject("malhaPersonalizada")?.let { malhaJson ->
                                    val verticesJson = malhaJson.optJSONArray("vertices")
                                    val indicesJson = malhaJson.optJSONArray("indices")
                                    if (verticesJson == null || indicesJson == null) null else {
                                        val vertices = buildList {
                                            for (k in 0 until verticesJson.length()) add(verticesJson.optDouble(k).toFloat())
                                        }
                                        val indices = buildList {
                                            for (k in 0 until indicesJson.length()) add(indicesJson.optInt(k))
                                        }
                                        DadosMalha3D(vertices, indices).takeIf { it.validar() }
                                    }
                                }
                            )
                        )
                    }
                } else {
                    val largura = item.optDouble("largura", 20.0).toFloat()
                    val profundidade = item.optDouble("profundidade", 20.0).toFloat()
                    val altura = item.optDouble("altura", 20.0).toFloat()

                    pecas.add(
                        Peca3D(
                            nome = item.optString("tipo", "Cubo"),
                            tipo = item.optString("tipo", "Cubo"),
                            largura = largura,
                            profundidade = profundidade,
                            altura = altura
                        )
                    )
                }

                if (pecas.isNotEmpty()) {
                    add(
                        Projeto3D(
                            item.optString("id").ifBlank {
                                UUID.randomUUID().toString()
                            },
                            item.optString("nome", "Meu projeto"),
                            pecas,
                            item.optString("fotoReferenciaUri").takeIf {
                                it.isNotBlank() && it != "null"
                            },
                            item.optJSONArray("fotosReferenciaUris")?.let { fotos ->
                                buildList {
                                    for (indice in 0 until fotos.length()) {
                                        fotos.optString(indice).takeIf { it.isNotBlank() && it != "null" }?.let(::add)
                                    }
                                }
                            }.orEmpty(),
                            especificacao = item.optJSONObject("especificacao")?.let { spec ->
                                buildMap {
                                    val chaves = spec.keys()
                                    while (chaves.hasNext()) {
                                        val chave = chaves.next()
                                        put(chave, spec.optString(chave))
                                    }
                                }
                            }.orEmpty()
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}

fun salvarProjetos(
    contexto: Context,
    projetos: List<Projeto3D>
) {
    val array = JSONArray()

    projetos.forEach { projeto ->
        val pecasJson = JSONArray()

        projeto.pecas.forEach { p ->
            pecasJson.put(
                JSONObject()
                    .put("id", p.id)
                    .put("nome", p.nome)
                    .put("tipo", p.tipo)
                    .put("largura", p.largura)
                    .put("profundidade", p.profundidade)
                    .put("altura", p.altura)
                    .put("x", p.x)
                    .put("y", p.y)
                    .put("z", p.z)
                    .put("rotacaoX", p.rotacaoX)
                    .put("rotacaoY", p.rotacaoY)
                    .put("rotacaoZ", p.rotacaoZ)
                    .put("diametroFuroMm", p.diametroFuroMm)
                    .put("malhaPersonalizada", p.malhaPersonalizada?.let { malha ->
                        JSONObject()
                            .put("vertices", JSONArray(malha.vertices))
                            .put("indices", JSONArray(malha.indices))
                    })
            )
        }

        array.put(
            JSONObject()
                .put("id", projeto.id)
                .put("nome", projeto.nome)
                .put("fotoReferenciaUri", projeto.fotoReferenciaUri)
                .put("fotosReferenciaUris", JSONArray(projeto.fotosReferenciaUris))
                .put("especificacao", JSONObject(projeto.especificacao))
                .put("pecas", pecasJson)
        )
    }

    contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(CHAVE, array.toString())
        .apply()
}

