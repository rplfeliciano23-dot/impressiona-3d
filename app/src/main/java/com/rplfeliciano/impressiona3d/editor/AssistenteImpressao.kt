package com.rplfeliciano.impressiona3d.editor

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val FundoAssistente = Color(0xFF101722)
private val CartaoAssistente = Color(0xFF1C2938)
private val CianoAssistente = Color(0xFF36D6E8)
private val TextoAssistente = Color(0xFFF5F5FA)
private val SecundarioAssistente = Color(0xFFA7ADBD)
private val AlertaAssistente = Color(0xFFFFB36B)

data class PerfilImpressao(
    val nome: String,
    val larguraMesaMm: Float,
    val profundidadeMesaMm: Float,
    val alturaMaximaMm: Float
) {
    companion object {
        val padrao = PerfilImpressao("Padrão 220 × 220 × 250", 220f, 220f, 250f)
        val grande = PerfilImpressao("Grande 300 × 300 × 400", 300f, 300f, 400f)
    }
}

data class ResultadoAnaliseImpressao(
    val larguraMm: Float,
    val profundidadeMm: Float,
    val alturaMm: Float,
    val avisos: List<String>,
    val recomendacoes: List<String>,
    val cabeNaMesa: Boolean
)

private data class LimitesPecaMundo(
    val minimoX: Float,
    val maximoX: Float,
    val minimoY: Float,
    val maximoY: Float,
    val minimoZ: Float,
    val maximoZ: Float
)

/**
 * Calcula os limites físicos reais da geometria. Malhas personalizadas usam
 * coordenadas normalizadas: cada unidade local corresponde à metade da
 * dimensão física da peça. Todos os vértices são transformados com a mesma
 * ordem de rotação usada pelo editor (X, Y, Z).
 */
private fun calcularLimitesPecaMundo(peca: Peca3D): LimitesPecaMundo {
    val verticesLocais: List<Triple<Float, Float, Float>> =
        peca.malhaPersonalizada?.let { malha ->
            require(malha.vertices.isNotEmpty() && malha.vertices.size % 3 == 0) {
                "A malha personalizada de ${peca.nome} não possui coordenadas XYZ válidas."
            }
            require(malha.indices.isNotEmpty() && malha.indices.size % 3 == 0 &&
                malha.indices.all { it in 0 until malha.vertices.size / 3 }
            ) {
                "A malha personalizada de ${peca.nome} não possui triângulos válidos."
            }
            require(malha.vertices.all { it.isFinite() }) {
                "A malha personalizada de ${peca.nome} contém coordenadas não finitas."
            }
            malha.vertices.chunked(3).map { v ->
                Triple(
                    v[0] * 0.5f * peca.largura,
                    v[1] * 0.5f * peca.altura,
                    v[2] * 0.5f * peca.profundidade
                )
            }
        } ?: run {
            val x = peca.largura / 2f
            val y = peca.altura / 2f
            val z = peca.profundidade / 2f
            listOf(
                Triple(-x, -y, -z), Triple(x, -y, -z),
                Triple(-x, y, -z), Triple(x, y, -z),
                Triple(-x, -y, z), Triple(x, -y, z),
                Triple(-x, y, z), Triple(x, y, z)
            )
        }

    val rx = Math.toRadians(peca.rotacaoX.toDouble())
    val ry = Math.toRadians(peca.rotacaoY.toDouble())
    val rz = Math.toRadians(peca.rotacaoZ.toDouble())
    val sx = sin(rx).toFloat()
    val cx = cos(rx).toFloat()
    val sy = sin(ry).toFloat()
    val cy = cos(ry).toFloat()
    val sz = sin(rz).toFloat()
    val cz = cos(rz).toFloat()

    val m00 = cz * cy
    val m01 = cz * sy * sx - sz * cx
    val m02 = cz * sy * cx + sz * sx
    val m10 = sz * cy
    val m11 = sz * sy * sx + cz * cx
    val m12 = sz * sy * cx - cz * sx
    val m20 = -sy
    val m21 = cy * sx
    val m22 = cy * cx

    var minX = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY
    var minY = Float.POSITIVE_INFINITY
    var maxY = Float.NEGATIVE_INFINITY
    var minZ = Float.POSITIVE_INFINITY
    var maxZ = Float.NEGATIVE_INFINITY

    verticesLocais.forEach { (x, y, z) ->
        val mundoX = peca.x + m00 * x + m01 * y + m02 * z
        val mundoY = peca.y + m10 * x + m11 * y + m12 * z
        val mundoZ = peca.z + m20 * x + m21 * y + m22 * z
        require(mundoX.isFinite() && mundoY.isFinite() && mundoZ.isFinite()) {
            "A geometria transformada de ${peca.nome} excede a faixa numérica suportada."
        }
        minX = minOf(minX, mundoX); maxX = maxOf(maxX, mundoX)
        minY = minOf(minY, mundoY); maxY = maxOf(maxY, mundoY)
        minZ = minOf(minZ, mundoZ); maxZ = maxOf(maxZ, mundoZ)
    }

    return LimitesPecaMundo(minX, maxX, minY, maxY, minZ, maxZ)
}

fun analisarProjetoParaImpressao(
    projeto: Projeto3D,
    perfil: PerfilImpressao,
    material: String,
    bicoMm: Float,
    camadaMm: Float,
    preenchimento: Int,
    uso: String
): ResultadoAnaliseImpressao {
    val pecasVisiveis = projeto.pecas.filter { it.visivel }
    if (pecasVisiveis.isEmpty()) {
        return ResultadoAnaliseImpressao(
            0f, 0f, 0f,
            listOf(if (projeto.pecas.isEmpty()) "O projeto não possui peças." else "Não há peças visíveis para analisar."),
            emptyList(),
            false
        )
    }
    val dimensoesPerfil = listOf(perfil.larguraMesaMm, perfil.profundidadeMesaMm, perfil.alturaMaximaMm)
    if (dimensoesPerfil.any { !it.isFinite() || it <= 0f }) {
        return ResultadoAnaliseImpressao(0f, 0f, 0f, listOf("As dimensões do perfil da impressora precisam ser positivas e válidas."), emptyList(), false)
    }
    val pecasInvalidas = pecasVisiveis.filter { peca ->
        listOf(peca.largura, peca.altura, peca.profundidade).any { !it.isFinite() || it <= 0f } ||
            listOf(peca.x, peca.y, peca.z, peca.rotacaoX, peca.rotacaoY, peca.rotacaoZ).any { !it.isFinite() } ||
            peca.malhaPersonalizada?.diagnosticar()?.isNotEmpty() == true
    }
    if (pecasInvalidas.isNotEmpty()) {
        val detalhes = pecasInvalidas.flatMap { peca ->
            val problemasMalha = peca.malhaPersonalizada?.diagnosticar().orEmpty()
            if (problemasMalha.isNotEmpty()) {
                problemasMalha.map { "${peca.nome}: $it" }
            } else {
                listOf("${peca.nome}: dimensões, posição ou rotação inválidas.")
            }
        }
        return ResultadoAnaliseImpressao(
            0f, 0f, 0f,
            listOf("Há dados que impedem a análise de impressão.") + detalhes,
            emptyList(),
            false
        )
    }
    val caixas = try {
        pecasVisiveis.map(::calcularLimitesPecaMundo)
    } catch (falha: IllegalArgumentException) {
        return ResultadoAnaliseImpressao(
            0f, 0f, 0f,
            listOf(falha.message ?: "Não foi possível calcular as dimensões reais da geometria."),
            emptyList(),
            false
        )
    }
    val largura = (caixas.maxOf { it.maximoX } - caixas.minOf { it.minimoX }).coerceAtLeast(0f)
    val altura = (caixas.maxOf { it.maximoY } - caixas.minOf { it.minimoY }).coerceAtLeast(0f)
    val profundidade = (caixas.maxOf { it.maximoZ } - caixas.minOf { it.minimoZ }).coerceAtLeast(0f)

    val avisos = mutableListOf<String>()
    val cabe = largura <= perfil.larguraMesaMm && profundidade <= perfil.profundidadeMesaMm && altura <= perfil.alturaMaximaMm
    if (!cabe) {
        avisos.add("O volume delimitador excede a área útil informada da impressora. Reposicione, reoriente ou divida o projeto.")
    } else {
        avisos.add("O volume delimitador nominal cabe nas dimensões informadas. Isso não garante que a malha esteja pronta para fatiar.")
    }
    val pecasComMalha = pecasVisiveis.filter { it.malhaPersonalizada != null }
    if (pecasComMalha.isNotEmpty()) {
        avisos.add("DIAGNÓSTICO DE MALHA:")
        pecasComMalha.forEach { peca ->
            peca.malhaPersonalizada?.diagnosticarTopologia()?.forEach { diagnostico ->
                avisos.add("${peca.nome}: $diagnostico")
            }
        }
        avisos.add("Mesmo uma malha aprovada nesta verificação básica deve ser conferida no fatiador antes da impressão.")
    }
    if (pecasVisiveis.size > 1) {
        avisos.add("A análise considera a caixa delimitadora da montagem. Verifique folgas, contato entre peças e se deseja imprimir separado ou montado.")
    }
    if (pecasVisiveis.size > 1) {
        val sobreposicoes = mutableListOf<Pair<Int, Int>>()
        for (i in caixas.indices) {
            for (j in i + 1 until caixas.size) {
                val a = caixas[i]
                val b = caixas[j]
                val sobrepoeX = minOf(a.maximoX, b.maximoX) - maxOf(a.minimoX, b.minimoX)
                val sobrepoeY = minOf(a.maximoY, b.maximoY) - maxOf(a.minimoY, b.minimoY)
                val sobrepoeZ = minOf(a.maximoZ, b.maximoZ) - maxOf(a.minimoZ, b.minimoZ)
                if (sobrepoeX > 0.01f && sobrepoeY > 0.01f && sobrepoeZ > 0.01f) {
                    sobreposicoes += (i + 1) to (j + 1)
                }
            }
        }
        if (sobreposicoes.isNotEmpty()) {
            avisos.add("SOBREPOSIÇÃO DE CAIXAS: " + sobreposicoes.joinToString { "peças ${it.first} e ${it.second}" } +
                ". Isso é uma triagem por caixas delimitadoras, não uma prova de colisão entre as superfícies.")
        }
    }
    if (!bicoMm.isFinite() || bicoMm <= 0f) {
        avisos.add("O diâmetro do bico precisa ser positivo e válido.")
    }
    if (!camadaMm.isFinite() || camadaMm <= 0f ||
        (bicoMm.isFinite() && bicoMm > 0f && (camadaMm < bicoMm * 0.25f || camadaMm > bicoMm * 0.8f))
    ) {
        avisos.add("A altura de camada precisa ser positiva e, como referência inicial, ficar entre 25% e 80% do diâmetro do bico.")
    }
    if (preenchimento !in 0..100) {
        avisos.add("O preenchimento precisa estar entre 0% e 100%.")
    }

    val paredes = if (uso == "Funcional") 4 else 3
    val recomendacoes = mutableListOf(
        "Bico ${bicoMm.formatarMm()} mm: use cerca de $paredes paredes como ponto de partida. Ajuste a largura de linha no fatiador.",
        "Camada ${camadaMm.formatarMm()} mm: camadas menores favorecem detalhes; camadas maiores reduzem o tempo, com perda de acabamento.",
        "Preenchimento de $preenchimento%: é um ponto de partida, não uma medida direta de resistência. Geometria e paredes também contam."
    )
    when (material) {
        "PLA" -> {
            recomendacoes.add("PLA: normalmente é a opção mais simples para começar. Use ventilação conforme o filamento e a impressora.")
            recomendacoes.add("Comece pela faixa de temperatura indicada pelo fabricante do filamento; não use um valor universal.")
        }
        "PETG" -> {
            recomendacoes.add("PETG: ajuste ventilação e retração conforme o fabricante e o perfil validado para sua impressora.")
            recomendacoes.add("Use brim se houver pouca área de contato ou tendência de levantar cantos.")
        }
        "ABS/ASA" -> {
            recomendacoes.add("ABS/ASA: prefira impressora fechada e ventilação/exaustão apropriadas. Evite imprimir em ambiente sem ventilação.")
            recomendacoes.add("Controle correntes de ar e aderência da primeira camada para reduzir empenamento.")
        }
    }
    when (uso) {
        "Detalhado" -> recomendacoes.add("Para miniaturas e detalhes, teste camada de 0,12 a 0,16 mm e reduza a velocidade externa.")
        "Funcional" -> recomendacoes.add("Para peças funcionais, priorize a orientação das camadas em relação aos esforços, paredes extras e folgas dimensionais.")
        else -> recomendacoes.add("Para uso geral, 15% a 20% de preenchimento costuma ser um ponto inicial para peças não estruturais.")
    }
    return ResultadoAnaliseImpressao(largura, profundidade, altura, avisos, recomendacoes, cabe)
}

private fun Float.formatarMm(): String =
    String.format(java.util.Locale("pt", "BR"), "%.2f", this).replace(",00", "")

@Composable
fun AssistenteImpressaoDialog(projeto: Projeto3D, onFechar: () -> Unit) {
    val contexto = LocalContext.current
    val preferencias = remember(contexto) {
        contexto.getSharedPreferences("impressiona3d_perfil_impressao", Context.MODE_PRIVATE)
    }
    var perfilNome by remember(contexto) { mutableStateOf(preferencias.getString("perfil", "Padrão") ?: "Padrão") }
    var mesaX by remember(contexto) { mutableStateOf(preferencias.getString("mesa_x", "220") ?: "220") }
    var mesaY by remember(contexto) { mutableStateOf(preferencias.getString("mesa_y", "220") ?: "220") }
    var mesaZ by remember(contexto) { mutableStateOf(preferencias.getString("mesa_z", "250") ?: "250") }
    var material by remember(contexto) { mutableStateOf(preferencias.getString("material", "PLA") ?: "PLA") }
    var bico by remember(contexto) { mutableFloatStateOf(preferencias.getFloat("bico", 0.4f).takeIf { it.isFinite() }?.coerceIn(0.2f, 0.8f) ?: 0.4f) }
    var camada by remember(contexto) {
        val salva = preferencias.getFloat("camada", 0.2f)
        mutableFloatStateOf(
            salva.takeIf { it.isFinite() }?.coerceIn(bico * 0.25f, bico * 0.8f) ?: bico * 0.5f
        )
    }
    var preenchimento by remember(contexto) { mutableFloatStateOf(preferencias.getFloat("preenchimento", 20f).takeIf { it.isFinite() }?.coerceIn(0f, 100f) ?: 20f) }
    var uso by remember(contexto) { mutableStateOf(preferencias.getString("uso", "Geral") ?: "Geral") }

    SideEffect {
        preferencias.edit()
            .putString("perfil", perfilNome)
            .putString("mesa_x", mesaX)
            .putString("mesa_y", mesaY)
            .putString("mesa_z", mesaZ)
            .putString("material", material)
            .putFloat("bico", bico)
            .putFloat("camada", camada)
            .putFloat("preenchimento", preenchimento)
            .putString("uso", uso)
            .apply()
    }
    val perfilBase = when (perfilNome) {
        "Grande" -> PerfilImpressao.grande
        "Personalizado" -> PerfilImpressao(
            "Personalizado",
            mesaX.replace(',', '.').toFloatOrNull()?.takeIf { it > 0f } ?: 220f,
            mesaY.replace(',', '.').toFloatOrNull()?.takeIf { it > 0f } ?: 220f,
            mesaZ.replace(',', '.').toFloatOrNull()?.takeIf { it > 0f } ?: 250f
        )
        else -> PerfilImpressao.padrao
    }
    val perfil = perfilBase
    val resultado = analisarProjetoParaImpressao(projeto, perfil, material, bico, camada, preenchimento.toInt(), uso)

    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = FundoAssistente,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ASSISTENTE DE IMPRESSÃO", color = CianoAssistente, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Preparar ${projeto.nome}", color = TextoAssistente, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("PERFIL DE VOLUME", color = CianoAssistente, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = perfilNome == "Padrão", onClick = { perfilNome = "Padrão" }, label = { Text("220 × 220 × 250") })
                    FilterChip(selected = perfilNome == "Grande", onClick = { perfilNome = "Grande" }, label = { Text("300 × 300 × 400") })
                    FilterChip(selected = perfilNome == "Personalizado", onClick = { perfilNome = "Personalizado" }, label = { Text("Personalizado") })
                }
                if (perfilNome == "Personalizado") {
                    Text("Área útil da sua impressora (mm)", color = SecundarioAssistente, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = mesaX, onValueChange = { mesaX = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            label = { Text("X") }, modifier = Modifier.weight(1f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            value = mesaY, onValueChange = { mesaY = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            label = { Text("Y") }, modifier = Modifier.weight(1f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            value = mesaZ, onValueChange = { mesaZ = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            label = { Text("Z") }, modifier = Modifier.weight(1f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                    Text("Valores inválidos usam temporariamente 220 × 220 × 250 mm.", color = AlertaAssistente, fontSize = 10.sp)
                }
                Text("Material", color = TextoAssistente, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("PLA", "PETG", "ABS/ASA").forEach { item ->
                        FilterChip(selected = material == item, onClick = { material = item }, label = { Text(item) })
                    }
                }
                Text("Diâmetro do bico: ${bico.formatarMm()} mm", color = TextoAssistente, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(0.2f, 0.4f, 0.6f, 0.8f).forEach { item ->
                        FilterChip(selected = bico == item, onClick = { bico = item; camada = (item * 0.5f).coerceIn(0.05f, 0.4f) }, label = { Text(item.formatarMm()) })
                    }
                }
                Text("Altura de camada: ${camada.formatarMm()} mm", color = TextoAssistente, fontSize = 13.sp)
                Slider(value = camada, onValueChange = { camada = it }, valueRange = (bico * 0.25f)..(bico * 0.8f))
                Text("Objetivo da peça", color = TextoAssistente, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Geral", "Detalhado", "Funcional").forEach { item ->
                        FilterChip(selected = uso == item, onClick = { uso = item }, label = { Text(item) })
                    }
                }
                Text("Preenchimento: ${preenchimento.toInt()}%", color = TextoAssistente, fontSize = 13.sp)
                Slider(value = preenchimento, onValueChange = { preenchimento = it }, valueRange = 0f..100f)
                Column(
                    Modifier.fillMaxWidth().background(CartaoAssistente, RoundedCornerShape(14.dp)).padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("DIMENSÕES ESTIMADAS DA MONTAGEM", color = CianoAssistente, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${resultado.larguraMm.formatarMm()} × ${resultado.profundidadeMm.formatarMm()} × ${resultado.alturaMm.formatarMm()} mm", color = TextoAssistente, fontWeight = FontWeight.Bold)
                    Text("Volume útil informado: ${perfil.larguraMesaMm.toInt()} × ${perfil.profundidadeMesaMm.toInt()} × ${perfil.alturaMaximaMm.toInt()} mm", color = SecundarioAssistente, fontSize = 11.sp)
                }
                Text("ANÁLISE", color = CianoAssistente, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                resultado.avisos.forEach { aviso ->
                    Text("• $aviso", color = if (aviso.startsWith("O volume delimitador excede")) AlertaAssistente else SecundarioAssistente, fontSize = 12.sp, lineHeight = 17.sp)
                }
                CalculadoraCustosSection()
                Text("RECOMENDAÇÕES INICIAIS", color = CianoAssistente, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                resultado.recomendacoes.forEach { recomendacao ->
                    Text("• $recomendacao", color = TextoAssistente, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Text(
                    "Estas recomendações são orientações preliminares, não substituem o fatiador nem o perfil oficial da sua impressora/filamento. Não há cálculo de tempo ou consumo nesta análise.",
                    color = AlertaAssistente,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onFechar, colors = ButtonDefaults.buttonColors(containerColor = CianoAssistente)) {
                Text("Concluir", color = FundoAssistente)
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) { Text("Fechar", color = SecundarioAssistente) }
        }
    )
}
