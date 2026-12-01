package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import java.util.Locale

data class ResultadoDescricao3D(
    val pecas: List<Peca3D>,
    val pecaSelecionadaId: String?,
    val resposta: String,
    val alterouModelo: Boolean
)

/** Interpretador local isolado para permitir futura troca por um provedor de IA. */
object InterpretadorDescricao3D {
    private val numero = """(\d+(?:[.,]\d+)?)""".toRegex()
    private val unidade = """(mm|milímetros?|cm|centímetros?|m|metros?)?""".toRegex(RegexOption.IGNORE_CASE)

    fun processar(mensagem: String, pecasAtuais: List<Peca3D>, selecionadaId: String?): ResultadoDescricao3D {
        val texto = mensagem.trim()
        if (texto.isBlank()) return ResultadoDescricao3D(pecasAtuais, selecionadaId, "Escreva o que deseja criar ou alterar.", false)
        val selecionada = pecasAtuais.firstOrNull { it.id == selecionadaId } ?: pecasAtuais.lastOrNull()
        val normalizado = texto.lowercase(Locale("pt", "BR"))
        val criando = selecionada == null || listOf("crie", "criar", "gere", "gerar", "novo", "nova", "adicione", "adicionar", "faça", "faca").any { normalizado.contains(it) }

        if (!criando && selecionada != null) {
            val atualizada = aplicarEdicao(normalizado, selecionada)
            if (atualizada != selecionada) {
                return ResultadoDescricao3D(pecasAtuais.map { if (it.id == selecionada.id) atualizada else it }, atualizada.id,
                    "Atualizei ${atualizada.nome}. As outras características e peças foram preservadas.", true)
            }
        }

        if (criando) {
            if (pecasAtuais.size >= 100) return ResultadoDescricao3D(pecasAtuais, selecionadaId, "O projeto atingiu o limite de 100 peças.", false)
            val cilindro = listOf("cilindro", "eixo", "pino", "coluna", "rolo").any { normalizado.contains(it) }
            val tipo = if (cilindro) "Cilindro" else "Cubo"
            val medidas = extrairMedidas(normalizado)
            val largura = medidas["largura"] ?: medidas["diametro"] ?: 30f
            val profundidade = medidas["profundidade"] ?: if (cilindro) largura else 20f
            val altura = medidas["altura"] ?: 30f
            val nova = Peca3D(
                nome = if (cilindro) "Cilindro ${pecasAtuais.size + 1}" else "Peça ${pecasAtuais.size + 1}",
                tipo = tipo,
                largura = largura.coerceIn(0.5f, 1000f),
                profundidade = profundidade.coerceIn(0.5f, 1000f),
                altura = altura.coerceIn(0.5f, 1000f),
                x = pecasAtuais.size * 5f
            )
            return ResultadoDescricao3D(pecasAtuais + nova, nova.id,
                "Criei uma base paramétrica: $tipo, ${formatar(nova.largura)} × ${formatar(nova.profundidade)} × ${formatar(nova.altura)} mm. Você pode ajustar as medidas abaixo ou pedir outra alteração.", true)
        }
        return ResultadoDescricao3D(pecasAtuais, selecionada?.id,
            "Ainda não consegui interpretar esse pedido no modo local. Experimente: “crie um cilindro com 20 mm de diâmetro e 40 mm de altura” ou “aumente a largura para 50 mm”.", false)
    }

    private fun aplicarEdicao(texto: String, peca: Peca3D): Peca3D {
        var largura = peca.largura
        var profundidade = peca.profundidade
        var altura = peca.altura
        val eixos = listOf(
            "largura|comprimento|diâmetro|diametro" to 0,
            "profundidade" to 1,
            "altura" to 2
        )
        for ((nomes, indice) in eixos) {
            val regex = """(?:$nomes)\s*(?:para|de|=)?\s*$numero\s*$unidade""".toRegex(RegexOption.IGNORE_CASE)
            val encontrado = regex.find(texto)
            if (encontrado != null) {
                val valor = converterMm(encontrado.groupValues[1], encontrado.groupValues.getOrNull(2).orEmpty())
                when (indice) { 0 -> largura = valor; 1 -> profundidade = valor; else -> altura = valor }
            } else {
                val incremento = """(aumente|aumentar|diminua|diminuir)\s+(?:a\s+)?(?:$nomes)\s+em\s*$numero\s*$unidade""".toRegex(RegexOption.IGNORE_CASE).find(texto)
                if (incremento != null) {
                    val delta = converterMm(incremento.groupValues[2], incremento.groupValues.getOrNull(3).orEmpty())
                    val novo = if (incremento.groupValues[1].startsWith("dim")) -delta else delta
                    when (indice) { 0 -> largura += novo; 1 -> profundidade += novo; else -> altura += novo }
                }
            }
        }
        return peca.copy(largura = largura.coerceIn(0.5f, 1000f), profundidade = profundidade.coerceIn(0.5f, 1000f), altura = altura.coerceIn(0.5f, 1000f))
    }

    private fun extrairMedidas(texto: String): Map<String, Float> {
        val resultado = mutableMapOf<String, Float>()
        val dimensao = """(largura|comprimento|diâmetro|diametro|profundidade|altura)\s*(?:de|para|=)?\s*$numero\s*$unidade""".toRegex(RegexOption.IGNORE_CASE)
        dimensao.findAll(texto).forEach { m ->
            val eixo = if (m.groupValues[1] in listOf("diâmetro", "diametro")) "diametro" else m.groupValues[1]
            resultado[eixo] = converterMm(m.groupValues[2], m.groupValues.getOrNull(3).orEmpty())
        }
        val dimensaoInvertida = """$numero\s*$unidade\s*(?:de\s*)?(largura|comprimento|profundidade|altura|diâmetro|diametro)""".toRegex(RegexOption.IGNORE_CASE)
        dimensaoInvertida.findAll(texto).forEach { m ->
            val eixo = when (m.groupValues[3]) {
                "diâmetro", "diametro" -> "diametro"
                else -> m.groupValues[3]
            }
            resultado[eixo] = converterMm(m.groupValues[1], m.groupValues.getOrNull(2).orEmpty())
        }
        val tripla = """$numero\s*[x×]\s*$numero\s*[x×]\s*$numero\s*(mm|cm|m)?""".toRegex(RegexOption.IGNORE_CASE).find(texto)
        if (tripla != null) {
            val fator = fatorMm(tripla.groupValues[4])
            resultado.putIfAbsent("largura", tripla.groupValues[1].replace(',', '.').toFloat() * fator)
            resultado.putIfAbsent("profundidade", tripla.groupValues[2].replace(',', '.').toFloat() * fator)
            resultado.putIfAbsent("altura", tripla.groupValues[3].replace(',', '.').toFloat() * fator)
        }
        return resultado
    }

    private fun converterMm(valor: String, unidade: String): Float = valor.replace(',', '.').toFloatOrNull()?.times(fatorMm(unidade)) ?: 30f
    private fun fatorMm(unidade: String): Float = when (unidade.lowercase(Locale.ROOT)) {
        "cm", "centímetro", "centímetros" -> 10f
        "m", "metro", "metros" -> 1000f
        else -> 1f
    }
    private fun formatar(valor: Float): String = String.format(Locale("pt", "BR"), "%.1f", valor)
}
