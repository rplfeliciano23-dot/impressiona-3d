package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.editor.InterpretadorDescricao3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D

private val FundoChat = Color(0xFF101722)
private val CartaoChat = Color(0xFF1C2938)
private val CianoChat = Color(0xFF36D6E8)
private val TextoChat = Color(0xFFF5F5FA)
private val ApoioChat = Color(0xFFA7ADBD)
private data class MensagemModelagem(val texto: String, val usuario: Boolean)

@Composable
fun TelaModelagemConversacional(
    onVoltar: () -> Unit,
    onAbrirEditor: (Projeto3D) -> Unit,
    unidadePadrao: String = "mm"
) {
    var nomeProjeto by remember { mutableStateOf("Projeto criado por descrição") }
    var pecas by remember { mutableStateOf(emptyList<Peca3D>()) }
    var selecionadaId by remember { mutableStateOf<String?>(null) }
    var entrada by remember { mutableStateOf("") }
    var largura by remember { mutableStateOf("30") }
    var profundidade by remember { mutableStateOf("20") }
    var altura by remember { mutableStateOf("30") }
    var aviso by remember { mutableStateOf("Descreva uma peça para começar. Ex.: “Crie um suporte retangular de 80 × 30 × 5 mm”.") }
    val mensagens = remember { mutableStateListOf(MensagemModelagem("Sou o assistente de modelagem local. Posso criar cubos e cilindros paramétricos e alterar suas dimensões por texto.", false)) }
    val selecionada = pecas.firstOrNull { it.id == selecionadaId }

    fun sincronizarCampos(peca: Peca3D) {
        val fator = if (unidadePadrao == "cm") 10f else 1f
        largura = (peca.largura / fator).toString()
        profundidade = (peca.profundidade / fator).toString()
        altura = (peca.altura / fator).toString()
    }
    fun enviar() {
        val texto = entrada.trim()
        if (texto.isBlank()) return
        mensagens.add(MensagemModelagem(texto, true))
        val resultado = InterpretadorDescricao3D.processar(texto, pecas, selecionadaId)
        pecas = resultado.pecas
        selecionadaId = resultado.pecaSelecionadaId
        resultado.pecas.firstOrNull { it.id == resultado.pecaSelecionadaId }?.let(::sincronizarCampos)
        aviso = resultado.resposta
        mensagens.add(MensagemModelagem(resultado.resposta, false))
        entrada = ""
    }

    Column(Modifier.fillMaxSize().background(FundoChat).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row {
            TextButton(onClick = onVoltar) { Text("← Voltar", color = CianoChat) }
            Spacer(Modifier.width(8.dp))
            Column {
                Text("MODELAGEM POR CONVERSA", color = CianoChat, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Descreva. Ajuste. Crie.", color = TextoChat, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        OutlinedTextField(value = nomeProjeto, onValueChange = { nomeProjeto = it }, label = { Text("Nome do projeto") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Card(colors = CardDefaults.cardColors(containerColor = CartaoChat), shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mensagens) { mensagem ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mensagem.usuario) Arrangement.End else Arrangement.Start) {
                        Surface(color = if (mensagem.usuario) Color(0xFF174657) else Color(0xFF263548), shape = RoundedCornerShape(14.dp), modifier = Modifier.widthIn(max = 310.dp)) {
                            Text(mensagem.texto, color = TextoChat, modifier = Modifier.padding(11.dp), fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
        Row {
            OutlinedTextField(value = entrada, onValueChange = { entrada = it }, modifier = Modifier.weight(1f), placeholder = { Text("Ex.: aumente a altura para 45 mm") }, maxLines = 3)
            Spacer(Modifier.width(8.dp))
            Button(onClick = ::enviar, enabled = entrada.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = CianoChat)) { Text("Enviar", color = FundoChat) }
        }
        if (selecionada != null) {
            Card(colors = CardDefaults.cardColors(containerColor = CartaoChat), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("EDIÇÃO MANUAL • ${selecionada.nome}", color = CianoChat, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CampoMedida("Largura ($unidadePadrao)", largura, Modifier.weight(1f)) { largura = it }
                        CampoMedida("Prof. ($unidadePadrao)", profundidade, Modifier.weight(1f)) { profundidade = it }
                        CampoMedida("Altura ($unidadePadrao)", altura, Modifier.weight(1f)) { altura = it }
                    }
                    Button(onClick = {
                        val w = largura.replace(',', '.').toFloatOrNull()
                        val d = profundidade.replace(',', '.').toFloatOrNull()
                        val h = altura.replace(',', '.').toFloatOrNull()
                        if (w != null && d != null && h != null && w > 0 && d > 0 && h > 0) {
                            val fator = if (unidadePadrao == "cm") 10f else 1f
                            pecas = pecas.map {
                                if (it.id == selecionada.id) it.copy(
                                    largura = w * fator,
                                    profundidade = d * fator,
                                    altura = h * fator
                                ) else it
                            }
                            aviso = "Medidas atualizadas manualmente."
                            mensagens.add(MensagemModelagem(aviso, false))
                        } else aviso = "Informe medidas positivas em $unidadePadrao."
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A5361))) {
                        Text("Aplicar medidas manuais")
                    }
                }
            }
        }
        Text(aviso, color = ApoioChat, fontSize = 11.sp, lineHeight = 15.sp)
        Button(onClick = { onAbrirEditor(Projeto3D(nome = nomeProjeto.ifBlank { "Projeto por descrição" }, pecas = pecas)) }, enabled = pecas.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = CianoChat)) {
            Text("Abrir modelo no editor 3D", color = FundoChat, fontWeight = FontWeight.Bold)
        }
        Text("Unidade manual: $unidadePadrao. O modelo interno continua armazenado em milímetros para manter precisão.", color = ApoioChat, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun CampoMedida(rotulo: String, valor: String, modifier: Modifier, alterar: (String) -> Unit) {
    OutlinedTextField(value = valor, onValueChange = alterar, modifier = modifier, label = { Text(rotulo, fontSize = 10.sp) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
}
