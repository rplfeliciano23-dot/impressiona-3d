package com.rplfeliciano.impressiona3d.ui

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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.editor.ConfiguracaoCorteCircular3D
import com.rplfeliciano.impressiona3d.editor.CorteCircular3D
import com.rplfeliciano.impressiona3d.editor.EixoCorteCircular3D
import com.rplfeliciano.impressiona3d.editor.LadoCorteCircular3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val CorteFundo = Color(0xFF101722)
private val CorteDestaque = Color(0xFF43D8F2)
private val CorteTexto = Color(0xFFF2F6FC)
private val CorteSecundario = Color(0xFFA8B6C8)
private val CorteAlerta = Color(0xFFFFB36B)

@Composable
fun DialogCorteCircular3D(
    peca: Peca3D,
    onFechar: () -> Unit,
    onAplicar: (Peca3D) -> Unit
) {
    var eixo by remember(peca.id) { mutableStateOf(EixoCorteCircular3D.Y) }
    var lado by remember(peca.id) { mutableStateOf(LadoCorteCircular3D.POSITIVO) }
    var diametro by remember(peca.id) { mutableStateOf("6") }
    var profundidade by remember(peca.id) { mutableStateOf("5") }
    var deslocamentoU by remember(peca.id) { mutableStateOf("0") }
    var deslocamentoV by remember(peca.id) { mutableStateOf("0") }
    var passante by remember(peca.id) { mutableStateOf(false) }
    var processando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()

    val descricaoEixo = when (eixo) {
        EixoCorteCircular3D.X -> "O cilindro entra pela face esquerda/direita. A posição horizontal e vertical localiza o centro do furo na face."
        EixoCorteCircular3D.Y -> "O cilindro entra pela face superior/inferior. A posição horizontal e vertical localiza o centro do furo na face."
        EixoCorteCircular3D.Z -> "O cilindro entra pela frente/trás. A posição horizontal e vertical localiza o centro do furo na face."
    }
    val dimensaoEixo = when (eixo) {
        EixoCorteCircular3D.X -> peca.largura
        EixoCorteCircular3D.Y -> peca.altura
        EixoCorteCircular3D.Z -> peca.profundidade
    }
    val margemMinima = maxOf(0.2f, minOf(peca.largura, peca.altura, peca.profundidade) * 0.005f)
    val profundidadeMaxima = (dimensaoEixo - margemMinima).coerceAtLeast(0f)

    fun aplicar() {
        val d = diametro.replace(',', '.').toFloatOrNull()
        // A profundidade não é usada no modo passante, portanto não deve bloquear o corte.
        val h = if (passante) 5f else profundidade.replace(',', '.').toFloatOrNull()
        val u = deslocamentoU.replace(',', '.').toFloatOrNull()
        val v = deslocamentoV.replace(',', '.').toFloatOrNull()
        if (d == null || h == null || u == null || v == null ||
            !d.isFinite() || !h.isFinite() || !u.isFinite() || !v.isFinite()
        ) {
            erro = "Preencha diâmetro, profundidade e posição com números válidos."
            return
        }
        processando = true
        erro = null
        escopo.launch {
            val resultado = runCatching {
                withContext(Dispatchers.Default) {
                    CorteCircular3D.aplicar(
                        peca,
                        ConfiguracaoCorteCircular3D(
                            eixo = eixo,
                            lado = lado,
                            diametroMm = d,
                            profundidadeMm = h,
                            passante = passante,
                            deslocamentoUMm = u,
                            deslocamentoVMm = v
                        )
                    )
                }
            }
            processando = false
            resultado.onSuccess { novaPeca ->
                onAplicar(novaPeca)
                onFechar()
            }.onFailure {
                erro = it.message ?: "Não foi possível executar o corte circular."
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!processando) onFechar() },
        containerColor = CorteFundo,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("FERRAMENTA DE CORTE", color = CorteDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Círculo / furo", color = CorteTexto, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Peça selecionada: ${peca.nome}", color = CorteSecundario, fontSize = 11.sp)
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text("1. ESCOLHA A FACE", color = CorteDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EixoCorteCircular3D.values().forEach { item ->
                        FilterChip(
                            selected = eixo == item,
                            onClick = { eixo = item },
                            label = { Text("Eixo ${item.name}") }
                        )
                    }
                }
                Text(descricaoEixo, color = CorteSecundario, fontSize = 11.sp, lineHeight = 16.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = lado == LadoCorteCircular3D.POSITIVO,
                        onClick = { lado = LadoCorteCircular3D.POSITIVO },
                        label = { Text("Face +") }
                    )
                    FilterChip(
                        selected = lado == LadoCorteCircular3D.NEGATIVO,
                        onClick = { lado = LadoCorteCircular3D.NEGATIVO },
                        label = { Text("Face −") }
                    )
                }

                Text("2. TAMANHO E PROFUNDIDADE", color = CorteDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = diametro,
                        onValueChange = { diametro = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        label = { Text("Diâmetro (mm)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = profundidade,
                        onValueChange = { profundidade = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        label = { Text("Profundidade (mm)") },
                        modifier = Modifier.weight(1f),
                        enabled = !passante,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Furo passante", color = CorteTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Atravessa toda a peça e abre do outro lado.", color = CorteSecundario, fontSize = 10.sp)
                    }
                    Switch(checked = passante, onCheckedChange = { passante = it })
                }
                if (!passante) {
                    Text(
                        "Furo cego: o fundo permanece fechado. Profundidade máxima nesta orientação: ${String.format(java.util.Locale("pt", "BR"), "%.1f mm", profundidadeMaxima)}.",
                        color = CorteSecundario,
                        fontSize = 10.sp
                    )
                } else {
                    Text("Furo passante: a profundidade é calculada automaticamente para atravessar a espessura inteira.", color = CorteDestaque, fontSize = 10.sp)
                }

                Text("3. POSIÇÃO DO CÍRCULO", color = CorteDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = deslocamentoU,
                        onValueChange = { deslocamentoU = it.filter { ch -> ch.isDigit() || ch == '-' || ch == ',' || ch == '.' } },
                        label = { Text("Deslocamento horizontal (mm)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = deslocamentoV,
                        onValueChange = { deslocamentoV = it.filter { ch -> ch.isDigit() || ch == '-' || ch == ',' || ch == '.' } },
                        label = { Text("Deslocamento vertical (mm)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Text("Use 0 e 0 para cortar exatamente no centro da face. Valores positivos e negativos deslocam o círculo para os lados.", color = CorteSecundario, fontSize = 10.sp, lineHeight = 14.sp)
                Text(
                    "O corte é calculado na geometria real. A peça só é atualizada depois que o motor confirma o resultado; a posição, a rotação e as dimensões externas da peça são preservadas.",
                    color = CorteSecundario,
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
                erro?.let { Text(it, color = CorteAlerta, fontSize = 11.sp) }
                if (processando) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = CorteDestaque)
                    Text("Calculando a nova malha…", color = CorteDestaque, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = ::aplicar,
                enabled = !processando,
                colors = ButtonDefaults.buttonColors(containerColor = CorteDestaque)
            ) { Text(if (processando) "Calculando…" else "Aplicar corte", color = CorteFundo) }
        },
        dismissButton = {
            TextButton(onClick = onFechar, enabled = !processando) { Text("Cancelar", color = CorteSecundario) }
        }
    )
}
