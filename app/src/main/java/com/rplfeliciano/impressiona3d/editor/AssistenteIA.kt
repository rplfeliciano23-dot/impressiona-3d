package com.rplfeliciano.impressiona3d.editor

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ConfiguracaoIA(val enderecoBase:String="https://api.openai.com/v1",val modelo:String="",val chaveApi:String="") {
    val configurada:Boolean get() = enderecoBase.startsWith("https://") && modelo.isNotBlank() && chaveApi.isNotBlank()
}

object AssistenteIA {
    fun gerarPerguntas(descricao:String,respostas:Map<String,String>,perguntasBase:List<PerguntaEspecificacao>,configuracao:ConfiguracaoIA):List<PerguntaEspecificacao>{
        require(configuracao.configurada) { "Configure um provedor de IA nas Configurações." }
        val endpoint=configuracao.enderecoBase.trimEnd('/')+if(configuracao.enderecoBase.endsWith("/chat/completions")) "" else "/chat/completions"
        val respondidas=respostas.filterValues{it.isNotBlank()}.keys
        val idsConhecidos=(respondidas+perguntasBase.map{it.id}).toSet()
        val base=JSONArray().apply{perguntasBase.forEach{put(JSONObject().put("id",it.id).put("titulo",it.titulo).put("ajuda",it.ajuda))}}
        val prompt="""
Você é o engenheiro de requisitos do Impressiona 3D. Faça perguntas curtas e específicas para esclarecer o objeto antes de modelá-lo. Adapte-as ao objeto. Não repita informações respondidas. Considere dimensões, encaixes, folgas, carga, fixação, orientação de impressão, montagem, partes móveis e detalhes visuais somente quando relevantes. Não invente medidas nem trate estimativas como confirmadas. Preserve perguntas essenciais de quantidade e dimensões quando aplicáveis.
Retorne SOMENTE JSON válido: {"questions":[{"id":"snake_case","title":"Pergunta","help":"Por que importa","options":["A","B"],"required":false}]}
Gere 2 a 6 perguntas; cada uma tem 2 a 5 opções ou options vazio para resposta livre. IDs únicos. Não repita IDs já perguntados nem respondidos: ${idsConhecidos.joinToString(", ")}.
Descrição: $descricao
Respostas: ${JSONObject(respostas)}
Perguntas-base: $base
""".trimIndent()
        val corpo=JSONObject().put("model",configuracao.modelo).put("temperature",0.2).put("messages",JSONArray()
            .put(JSONObject().put("role","system").put("content","Responda apenas JSON válido, sem Markdown."))
            .put(JSONObject().put("role","user").put("content",prompt)))
        val conexao=URL(endpoint).openConnection() as HttpURLConnection
        try{
            conexao.requestMethod="POST";conexao.connectTimeout=15000;conexao.readTimeout=35000;conexao.doOutput=true
            conexao.setRequestProperty("Authorization","Bearer ${configuracao.chaveApi}")
            conexao.setRequestProperty("Content-Type","application/json; charset=utf-8")
            conexao.outputStream.use{it.write(corpo.toString().toByteArray(Charsets.UTF_8))}
            val codigo=conexao.responseCode
            val fluxo=if(codigo in 200..299) conexao.inputStream else conexao.errorStream
            val texto=fluxo.bufferedReader(Charsets.UTF_8).use{it.readText()}
            if(codigo !in 200..299) throw IllegalStateException("O provedor respondeu HTTP $codigo: "+texto.take(400))
            val conteudo=JSONObject(texto).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                .replace(Regex("""^\s*\x60\x60\x60(?:json)?\s*""",RegexOption.IGNORE_CASE),"")
                .replace(Regex("""\s*\x60\x60\x60\s*$"""),"").trim()
            val array=JSONObject(conteudo).optJSONArray("questions")?:JSONArray()
            val geradas=mutableListOf<PerguntaEspecificacao>()
            for(i in 0 until minOf(array.length(),8)){
                val item=array.optJSONObject(i)?:continue
                val id=item.optString("id").lowercase().replace(Regex("[^a-z0-9_]+"),"_").trim('_')
                val titulo=item.optString("title").trim()
                if(id.isBlank()||titulo.isBlank()||id in idsConhecidos)continue
                val opcoesJson=item.optJSONArray("options")?:JSONArray()
                val opcoes=(0 until minOf(opcoesJson.length(),5)).map{opcoesJson.optString(it).trim()}.filter{it.isNotBlank()}
                geradas+=PerguntaEspecificacao(id,titulo.take(150),item.optString("help").take(300),opcoes,item.optBoolean("required",false))
            }
            val essenciais=perguntasBase.filter{it.obrigatoria&&it.id !in respondidas}
            return (geradas+essenciais.filterNot{q->geradas.any{it.id==q.id}}).distinctBy{it.id}.take(8)
        }finally{conexao.disconnect()}
    }
}
