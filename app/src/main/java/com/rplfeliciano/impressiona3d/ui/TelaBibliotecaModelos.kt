package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BibliotecaFundo = Color(0xFF0A1019)
private val BibliotecaCartao = Color(0xFF151F2D)
private val BibliotecaDestaque = Color(0xFF43D8F2)
private val BibliotecaTexto = Color(0xFFF2F6FC)
private val BibliotecaSecundario = Color(0xFFA8B6C8)

private data class ModeloBiblioteca(
    val nome: String,
    val descricao: String,
    val categoria: String,
    val detalhe: String,
    val cor: Color,
    val selo: String
)

@Composable
fun TelaBibliotecaModelos(
    onVoltar: () -> Unit,
    onEscolher: (String) -> Unit
) {
    val modelos = remember {
        listOf(
            ModeloBiblioteca("Cubo", "Bloco técnico para bases, caixas, carcaças e estruturas.", "Formas básicas", "Geometria sólida • dimensões ajustáveis", Color(0xFF397B68), "BASE"),
            ModeloBiblioteca("Cilindro", "Corpo circular para buchas, espaçadores, roletes e colunas.", "Formas básicas", "Perfil circular • altura configurável", Color(0xFFB77A42), "CIRCULAR"),
            ModeloBiblioteca("Tubo com furo", "Tubo vazado para eixos, passagens, mangas e conexões.", "Peças funcionais", "Furo central passante • malha personalizada", Color(0xFF4F91B7), "VAZADO")
        )
    }
    var busca by remember { mutableStateOf("") }
    var categoriaSelecionada by remember { mutableStateOf("Todos") }

    val filtrados = modelos.filter { modelo ->
        val correspondeBusca = busca.isBlank() ||
            modelo.nome.contains(busca, ignoreCase = true) ||
            modelo.descricao.contains(busca, ignoreCase = true) ||
            modelo.detalhe.contains(busca, ignoreCase = true)
        val correspondeCategoria = categoriaSelecionada == "Todos" || modelo.categoria == categoriaSelecionada
        correspondeBusca && correspondeCategoria
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BibliotecaFundo)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text("← Voltar", color = BibliotecaDestaque, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onVoltar).padding(vertical = 7.dp))

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("BIBLIOTECA DE MODELOS", color = BibliotecaDestaque, fontSize = 10.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Peças com personalidade", color = BibliotecaTexto, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text("Modelos organizados por finalidade, com prévias tridimensionais e informações claras sobre cada geometria.",
                color = BibliotecaSecundario, fontSize = 13.sp, lineHeight = 19.sp)
        }

        OutlinedTextField(
            value = busca, onValueChange = { busca = it }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, shape = RoundedCornerShape(14.dp),
            placeholder = { Text("Buscar peça ou aplicação...", color = BibliotecaSecundario) },
            label = { Text("Pesquisar na biblioteca") }
        )

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Formas básicas", "Peças funcionais").forEach { categoria ->
                FilterChip(selected = categoriaSelecionada == categoria,
                    onClick = { categoriaSelecionada = categoria }, label = { Text(categoria) })
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("MODELOS DISPONÍVEIS", color = BibliotecaDestaque, fontSize = 10.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.weight(1f))
            Text("${filtrados.size} modelos", color = BibliotecaSecundario, fontSize = 12.sp)
        }

        if (filtrados.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BibliotecaCartao)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nenhum modelo encontrado", color = BibliotecaTexto, fontWeight = FontWeight.Bold)
                    Text("Tente outro termo de busca. Novos modelos serão adicionados quando estiverem ligados a geometrias reais do editor.",
                        color = BibliotecaSecundario, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        } else {
            filtrados.forEach { modelo ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onEscolher(modelo.nome) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = BibliotecaCartao),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF111D2B)).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            PreviewGeometria(modelo.nome, modelo.cor, Modifier.size(width = 122.dp, height = 116.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(modelo.categoria.uppercase(), color = BibliotecaDestaque, fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(modelo.nome, color = BibliotecaTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(modelo.descricao, color = BibliotecaSecundario, fontSize = 11.sp, lineHeight = 16.sp)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(start = 15.dp, end = 15.dp, top = 11.dp, bottom = 13.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(modelo.selo, color = modelo.cor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                                Text(modelo.detalhe, color = BibliotecaSecundario, fontSize = 10.sp)
                            }
                            Text("EDITAR  ↗", color = BibliotecaDestaque, fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF172535))) {
            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Modelos em expansão", color = BibliotecaTexto, fontWeight = FontWeight.Bold)
                Text("A biblioteca vai ganhar suportes, engrenagens, conectores, organizadores e peças decorativas. Cada modelo novo deverá ter uma geometria própria e editável, não apenas uma ilustração.",
                    color = BibliotecaSecundario, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PreviewGeometria(nome: String, cor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(Color(0xFF172D25), RoundedCornerShape(17.dp))) {
        val w = size.width
        val h = size.height
        val linha = Color(0xFFDAF7E8).copy(alpha = 0.82f)
        val sombra = Color.Black.copy(alpha = 0.22f)
        drawOval(sombra, Offset(w * 0.17f, h * 0.77f), Size(w * 0.68f, h * 0.11f))

        when (nome) {
            "Cubo" -> {
                val topo = Path().apply {
                    moveTo(w * .50f, h * .15f); lineTo(w * .82f, h * .31f)
                    lineTo(w * .50f, h * .48f); lineTo(w * .18f, h * .31f); close()
                }
                val lado = Path().apply {
                    moveTo(w * .50f, h * .48f); lineTo(w * .82f, h * .31f)
                    lineTo(w * .82f, h * .68f); lineTo(w * .50f, h * .86f); close()
                }
                val frente = Path().apply {
                    moveTo(w * .50f, h * .48f); lineTo(w * .18f, h * .31f)
                    lineTo(w * .18f, h * .68f); lineTo(w * .50f, h * .86f); close()
                }
                drawPath(frente, cor.copy(alpha = .82f))
                drawPath(lado, Color(0xFF245344))
                drawPath(topo, Color(0xFF69B69A))
                drawPath(topo, linha.copy(alpha = .75f), style = Stroke(1.5.dp.toPx()))
                drawLine(linha, Offset(w * .50f, h * .48f), Offset(w * .50f, h * .86f), 1.3.dp.toPx())
                drawLine(linha.copy(alpha = .6f), Offset(w * .18f, h * .31f), Offset(w * .18f, h * .68f), 1.dp.toPx())
                drawLine(linha.copy(alpha = .6f), Offset(w * .82f, h * .31f), Offset(w * .82f, h * .68f), 1.dp.toPx())
                drawLine(Color.White.copy(alpha = .4f), Offset(w * .31f, h * .30f), Offset(w * .50f, h * .20f), 2.dp.toPx(), cap = StrokeCap.Round)
            }
            "Cilindro" -> {
                val x = w * .23f; val largura = w * .54f; val topoY = h * .19f; val baseY = h * .70f
                drawRect(cor.copy(alpha = .78f), Offset(x, topoY + h * .08f), Size(largura, baseY - topoY - h * .08f))
                drawOval(Color(0xFF80502E), Offset(x, baseY - h * .08f), Size(largura, h * .17f))
                drawOval(Color(0xFFD59A5D), Offset(x, topoY), Size(largura, h * .18f))
                drawOval(linha, Offset(x, topoY), Size(largura, h * .18f), style = Stroke(1.5.dp.toPx()))
                drawLine(linha.copy(alpha = .6f), Offset(x, topoY + h * .1f), Offset(x, baseY), 1.dp.toPx())
                drawLine(linha.copy(alpha = .5f), Offset(x + largura, topoY + h * .1f), Offset(x + largura, baseY), 1.dp.toPx())
                drawArc(linha.copy(alpha = .8f), 180f, 180f, false, Offset(x, baseY - h * .08f), Size(largura, h * .17f), style = Stroke(1.3.dp.toPx()))
                drawArc(Color.White.copy(alpha = .32f), 195f, 125f, false, Offset(x + w * .04f, topoY + h * .015f), Size(largura * .8f, h * .14f), style = Stroke(2.dp.toPx()))
            }
            else -> {
                val cx = w * .5f; val top = h * .18f; val bottom = h * .75f
                val rx = w * .31f; val ry = h * .13f
                val corpo = Path().apply {
                    moveTo(cx - rx, top); lineTo(cx - rx, bottom)
                    cubicTo(cx - rx, bottom + ry, cx + rx, bottom + ry, cx + rx, bottom)
                    lineTo(cx + rx, top)
                    cubicTo(cx + rx, top - ry, cx - rx, top - ry, cx - rx, top); close()
                }
                drawPath(corpo, Color(0xFF397493))
                drawOval(Color(0xFF69B4D7), Offset(cx - rx, top - ry), Size(rx * 2f, ry * 2f))
                drawOval(Color(0xFF0A1712), Offset(cx - rx * .43f, top - ry * .48f), Size(rx * .86f, ry * .96f))
                drawOval(linha, Offset(cx - rx, top - ry), Size(rx * 2f, ry * 2f), style = Stroke(1.5.dp.toPx()))
                drawOval(Color(0xFF8CC9B0), Offset(cx - rx * .43f, top - ry * .48f), Size(rx * .86f, ry * .96f), style = Stroke(1.dp.toPx()))
                drawLine(linha.copy(alpha = .55f), Offset(cx - rx, top + h * .06f), Offset(cx - rx, bottom), 1.dp.toPx())
                drawLine(linha.copy(alpha = .55f), Offset(cx + rx, top + h * .06f), Offset(cx + rx, bottom), 1.dp.toPx())
                drawArc(linha.copy(alpha = .8f), 0f, 180f, false, Offset(cx - rx, bottom - ry), Size(rx * 2f, ry * 2f), style = Stroke(1.2.dp.toPx()))
            }
        }
    }
}
