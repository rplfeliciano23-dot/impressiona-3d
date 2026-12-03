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

private data class DimensoesPeca(val largura: Float, val profundidade: Float, val altura: Float)

private fun dimensoesRotacionadas(peca: Peca3D): DimensoesPeca {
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
    val w = peca.largura
    val h = peca.altura
    val d = peca.profundidade
    return DimensoesPeca(
        largura = abs(m00) * w + abs(m01) * h + abs(m02) * d,
        profundidade = abs(m20) * w + abs(m21) * h + abs(m22) * d,
        altura = abs(m10) * w + abs(m11) * h + abs(m12) * d
    )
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
            listOf(peca.x, peca.y, peca.z, peca.rotacaoX, peca.rotacaoY, peca.rotacaoZ).any { !it.isFinite() }
    }
    if (pecasInvalidas.isNotEmpty()) {
        return ResultadoAnaliseImpressao(
            0f, 0f, 0f,
            listOf("Há peças com dimensões, posição ou rotação inválidas: ${pecasInvalidas.joinToString { it.nome }}."),
            emptyList(),
            false
        )
    }
    val caixas = pecasVisiveis.map { peca ->
        val d = dimensoesRotacionadas(peca)
        listOf(
            floatArrayOf(peca.x - d.largura / 2f, peca.x + d.largura / 2f),
            floatArrayOf(peca.y - d.altura / 2f, peca.y + d.altura / 2f),
            floatArrayOf(peca.z - d.profundidade / 2f, peca.z + d.profundidade / 2f)
        )
    }
    val largura = (caixas.maxOf { it[0][1] } - caixas.minOf { it[0][0] }).coerceAtLeast(0f)
    val altura = (caixas.maxOf { it[1][1] } - caixas.minOf { it[1][0] }).coerceAtLeast(0f)
    val profundidade = (caixas.maxOf { it[2][1] } - caixas.minOf { it[2][0] }).coerceAtLeast(0f)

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
