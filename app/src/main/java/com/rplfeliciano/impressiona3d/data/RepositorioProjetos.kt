package com.rplfeliciano.impressiona3d.data

import android.content.Context
import com.rplfeliciano.impressiona3d.models.CamadaEsculturaDados
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val PREFS = "impressiona3d_projetos"
private const val CHAVE = "lista_projetos"

private fun lerMalha(json: JSONObject?): DadosMalha3D? {
    if (json == null) return null
    val verticesJson = json.optJSONArray("vertices") ?: return null
    val indicesJson = json.optJSONArray("indices") ?: return null
    val vertices = buildList {
        for (i in 0 until verticesJson.length()) add(verticesJson.optDouble(i).toFloat())
    }
    val indices = buildList {
        for (i in 0 until indicesJson.length()) add(indicesJson.optInt(i))
    }
    val mascaraJson = json.optJSONArray("mascara")
    val mascara = mascaraJson?.let {
        buildList { for (i in 0 until it.length()) add(it.optDouble(i).toFloat()) }
    }.orEmpty()
    return DadosMalha3D(vertices, indices, mascara).takeIf { it.validar() }
}

private fun escreverMalha(malha: DadosMalha3D): JSONObject =
    JSONObject()
        .put("vertices", JSONArray(malha.vertices))
        .put("indices", JSONArray(malha.indices))
        .put("mascara", JSONArray(malha.mascara))

private fun lerEspecificacao(json: JSONObject?): Map<String, String> {
    if (json == null) return emptyMap()
    return buildMap {
        val chaves = json.keys()
        while (chaves.hasNext()) {
            val chave = chaves.next()
            put(chave, json.optString(chave, ""))
        }
    }
}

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
                        val camadas = buildList {
                            val camadasJson = p.optJSONArray("camadasEscultura")
                            if (camadasJson != null) {
                                for (k in 0 until camadasJson.length()) {
                                    val camadaJson = camadasJson.optJSONObject(k) ?: continue
                                    val malha = lerMalha(camadaJson.optJSONObject("malha")) ?: continue
                                    val camada = CamadaEsculturaDados(
                                        id = camadaJson.optString("id").ifBlank { UUID.randomUUID().toString() },
                                        nome = camadaJson.optString("nome", "Camada"),
                                        visivel = camadaJson.optBoolean("visivel", true),
                                        bloqueada = camadaJson.optBoolean("bloqueada", false),
                                        malha = malha
                                    )
                                    if (camada.validar()) add(camada)
                                }
                            }
                        }

                        pecas.add(
                            Peca3D(
                                id = p.optString("id").ifBlank { UUID.randomUUID().toString() },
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
                                malhaPersonalizada = lerMalha(p.optJSONObject("malhaPersonalizada")),
                                camadasEscultura = camadas,
                                visivel = p.optBoolean("visivel", true),
                                bloqueada = p.optBoolean("bloqueada", false)
                            )
                        )
                    }
                } else {
                    val largura = item.optDouble("largura", 20.0).toFloat()
                    val profundidade = item.optDouble("profundidade", 20.0).toFloat()
                    val altura = item.optDouble("altura", 20.0).toFloat()
                    pecas.add(Peca3D(
                        nome = item.optString("tipo", "Cubo"),
                        tipo = item.optString("tipo", "Cubo"),
                        largura = largura,
                        profundidade = profundidade,
                        altura = altura
                    ))
                }

                if (pecas.isNotEmpty()) {
                    add(Projeto3D(
                        id = item.optString("id").ifBlank { UUID.randomUUID().toString() },
                        nome = item.optString("nome", "Meu projeto"),
                        pecas = pecas,
                        fotoReferenciaUri = item.optString("fotoReferenciaUri").takeIf { it.isNotBlank() && it != "null" },
                        fotosReferenciaUris = item.optJSONArray("fotosReferenciaUris")?.let { fotos ->
                            buildList {
                                for (indice in 0 until fotos.length()) {
                                    fotos.optString(indice).takeIf { it.isNotBlank() && it != "null" }?.let(::add)
                                }
                            }
                        }.orEmpty(),
                        naBiblioteca = item.optBoolean("naBiblioteca", true),
                        especificacao = lerEspecificacao(item.optJSONObject("especificacao"))
                    ))
                }
            }
        }
    }.getOrDefault(emptyList())
}

fun salvarProjetos(contexto: Context, projetos: List<Projeto3D>) {
    val array = JSONArray()
    projetos.forEach { projeto ->
        val pecasJson = JSONArray()
        projeto.pecas.forEach { p ->
            val camadasJson = JSONArray()
            p.camadasEscultura.filter { it.validar() }.forEach { camada ->
                camadasJson.put(
                    JSONObject()
                        .put("id", camada.id)
                        .put("nome", camada.nome)
                        .put("visivel", camada.visivel)
                        .put("bloqueada", camada.bloqueada)
                        .put("malha", escreverMalha(camada.malha))
                )
            }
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
                    .put("malhaPersonalizada", p.malhaPersonalizada?.let(::escreverMalha))
                    .put("camadasEscultura", camadasJson)
                    .put("visivel", p.visivel)
                    .put("bloqueada", p.bloqueada)
            )
        }
        array.put(
            JSONObject()
                .put("id", projeto.id)
                .put("nome", projeto.nome)
                .put("fotoReferenciaUri", projeto.fotoReferenciaUri)
                .put("fotosReferenciaUris", JSONArray(projeto.fotosReferenciaUris))
                .put("naBiblioteca", projeto.naBiblioteca)
                .put("especificacao", JSONObject(projeto.especificacao))
                .put("pecas", pecasJson)
        )
    }
    contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(CHAVE, array.toString())
        .apply()
}
