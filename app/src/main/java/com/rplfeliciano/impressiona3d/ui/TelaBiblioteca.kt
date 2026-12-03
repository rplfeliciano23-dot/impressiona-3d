package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.data.ModeloBiblioteca
import com.rplfeliciano.impressiona3d.data.modelosProntosBiblioteca
import com.rplfeliciano.impressiona3d.models.Projeto3D

private val FundoBiblioteca = Color(0xFF08131F)
private val CartaoBiblioteca = Color(0xFF172638)
private val DestaqueBiblioteca = Color(0xFF39E6B0)
private val TextoBiblioteca = Color(0xFFF4F8FC)
private val SecundarioBiblioteca = Color(0xFFAAB8C8)
private val BordaBiblioteca = Color(0xFF2B4054)

@Composable
fun TelaBiblioteca(
    projetos: List<Projeto3D>,
    adicionarAutomaticamente: Boolean,
    onAlterarAdicaoAutomatica: (Boolean) -> Unit,
    onVoltar: () -> Unit,
    importandoArquivo: Boolean,
    mensagemImportacao: String?,
    onImportarArquivo: () -> Unit,
    onVisualizarModelo: (Projeto3D) -> Unit,
    onUsarModelo: (Projeto3D) -> Unit,
    onAbrirCriacao: (Projeto3D) -> Unit
) {
    var aba by remember { mutableStateOf("prontos") }
    var busca by remember { mutableStateOf("") }
    var categoriaSelecionada by remember { mutableStateOf("Todas") }
    var somenteFavoritos by remember { mutableStateOf(false) }
    val favoritos = remember { mutableStateListOf<String>() }
    val modelos = remember { modelosProntosBiblioteca() }
    val minhasModelagens = projetos.filter { it.naBiblioteca }
    val categorias = listOf("Todas") + modelos.map { it.categoria }.distinct().sorted()
    val modelosFiltrados = modelos.filter {
        (categoriaSelecionada == "Todas" || it.categoria == categoriaSelecionada) &&
            (!somenteFavoritos || it.id in favoritos) &&
            (busca.isBlank() || it.nome.contains(busca, true) ||
                it.categoria.contains(busca, true) || it.descricao.contains(busca, true))
    }
    val criacoesFiltradas = minhasModelagens.filter { busca.isBlank() || it.nome.contains(busca, true) }

    Column(
        Modifier.fillMaxSize().background(FundoBiblioteca)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onVoltar) { Text("‹  Voltar", color = DestaqueBiblioteca) }
            Spacer(Modifier.weight(1f))
            Text("IMPRESSIONA 3D", color = SecundarioBiblioteca, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("CENTRAL DE CRIAÇÃO", color = DestaqueBiblioteca, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Text("Biblioteca 3D", color = TextoBiblioteca, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("Comece com uma base pronta, personalize cada peça e transforme a ideia em um modelo imprimível.", color = SecundarioBiblioteca, fontSize = 12.sp, lineHeight = 18.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AbaBiblioteca("Modelos prontos", aba == "prontos", Modifier.weight(1f)) { aba = "prontos" }
            AbaBiblioteca("Minhas criações", aba == "minhas", Modifier.weight(1f)) { aba = "minhas" }
        }

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            label = { Text("Pesquisar modelos") },
            placeholder = { Text("Ex.: suporte, engrenagem, miniatura") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DestaqueBiblioteca,
                unfocusedBorderColor = BordaBiblioteca,
                focusedLabelColor = DestaqueBiblioteca,
                cursorColor = DestaqueBiblioteca
            )
        )

        if (aba == "prontos") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("EXPLORAR CATEGORIAS", color = SecundarioBiblioteca, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Spacer(Modifier.weight(1f))
                Text("${modelos.size} modelos", color = DestaqueBiblioteca, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                categorias.forEach { categoria ->
                    FilterChip(
                        selected = categoriaSelecionada == categoria,
                        onClick = { categoriaSelecionada = categoria },
                        label = { Text(categoria, fontSize = 10.sp) }
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${modelosFiltrados.size} resultados", color = SecundarioBiblioteca, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                FilterChip(
                    selected = somenteFavoritos,
                    onClick = { somenteFavoritos = !somenteFavoritos },
                    label = { Text(if (somenteFavoritos) "★ Favoritos" else "☆ Favoritos", fontSize = 10.sp) }
                )
            }
            if (modelosFiltrados.isEmpty()) {
                EstadoVazioBiblioteca(
                    titulo = if (somenteFavoritos) "Nenhum favorito ainda" else "Nenhum modelo encontrado",
                    descricao = if (somenteFavoritos) "Toque na estrela de um modelo para guardá-lo aqui." else "Tente outro termo ou selecione uma categoria diferente."
                )
            } else {
                modelosFiltrados.chunked(2).forEach { dupla ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        dupla.forEach { modelo ->
                            CartaoModeloPronto(
                                modelo = modelo,
                                favorito = modelo.id in favoritos,
                                onAlternarFavorito = {
                                    if (modelo.id in favoritos) favoritos.remove(modelo.id) else favoritos.add(modelo.id)
                                },
                                onVisualizar = onVisualizarModelo,
                                onUsar = onUsarModelo,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (dupla.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF122D31)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("＋", color = DestaqueBiblioteca, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Sua próxima criação começa aqui", color = TextoBiblioteca, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Importe STL, OBJ ou 3MF para continuar editando no Impressiona 3D.", color = SecundarioBiblioteca, fontSize = 10.sp, lineHeight = 14.sp)
                    }
                }
                Button(
                    onClick = onImportarArquivo,
                    enabled = !importandoArquivo,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DestaqueBiblioteca, contentColor = FundoBiblioteca)
                ) { Text(if (importandoArquivo) "Importando arquivo..." else "Importar modelo 3D", fontWeight = FontWeight.Bold) }
                mensagemImportacao?.let {
                    Text(it, modifier = Modifier.padding(horizontal = 13.dp).padding(bottom = 10.dp), color = if (it.startsWith("Falha")) Color(0xFFFFA58C) else DestaqueBiblioteca, fontSize = 10.sp)
                }
            }
            Text(
                "Os modelos são bases editáveis do próprio aplicativo. Antes de imprimir, confira encaixes, folgas, resistência e dimensões no perfil da sua impressora.",
                color = SecundarioBiblioteca, fontSize = 10.sp, lineHeight = 15.sp
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
                shape = RoundedCornerShape(17.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Guardar novas criações automaticamente", color = TextoBiblioteca, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Projetos e esculturas salvos também aparecem nesta coleção.", color = SecundarioBiblioteca, fontSize = 10.sp, lineHeight = 14.sp)
                    }
                    Switch(checked = adicionarAutomaticamente, onCheckedChange = onAlterarAdicaoAutomatica)
                }
            }
            Text("${criacoesFiltradas.size} projeto(s) na sua coleção", color = SecundarioBiblioteca, fontSize = 11.sp)
            if (criacoesFiltradas.isEmpty()) {
                EstadoVazioBiblioteca("Sua coleção está começando", "Salve um projeto ou uma escultura para encontrá-los rapidamente aqui.")
            } else {
                criacoesFiltradas.forEach { projeto ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            Box(Modifier.size(58.dp).background(Color(0xFF203B4B), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                                Text("◇", color = DestaqueBiblioteca, fontSize = 30.sp)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(projeto.nome, color = TextoBiblioteca, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${projeto.pecas.size} peça(s) • projeto salvo", color = SecundarioBiblioteca, fontSize = 10.sp)
                                OutlinedButton(onClick = { onAbrirCriacao(projeto) }) { Text("Abrir e editar", fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AbaBiblioteca(titulo: String, selecionada: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selecionada) DestaqueBiblioteca else CartaoBiblioteca,
            contentColor = if (selecionada) FundoBiblioteca else TextoBiblioteca
        ),
        shape = RoundedCornerShape(12.dp)
    ) { Text(titulo, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun CartaoModeloPronto(
    modelo: ModeloBiblioteca,
    favorito: Boolean,
    onAlternarFavorito: () -> Unit,
    onVisualizar: (Projeto3D) -> Unit,
    onUsar: (Projeto3D) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
        shape = RoundedCornerShape(17.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BordaBiblioteca.copy(alpha = 0.65f))
    ) {
        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.fillMaxWidth()) {
                MiniaturaModelo(modelo, Modifier.fillMaxWidth().height(112.dp))
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(29.dp).clickable(onClick = onAlternarFavorito),
                    color = Color(0xCC08131F),
                    shape = RoundedCornerShape(50)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (favorito) "★" else "☆", color = if (favorito) Color(0xFFFFD166) else TextoBiblioteca, fontSize = 17.sp)
                    }
                }
            }
            Text(modelo.categoria.uppercase(), color = DestaqueBiblioteca, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(modelo.nome, color = TextoBiblioteca, fontSize = 12.sp, fontWeight = FontWeight.Bold, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 15.sp)
            Text("${modelo.projeto.pecas.size} peça(s) • editável", color = SecundarioBiblioteca, fontSize = 9.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                OutlinedButton(
                    onClick = { onVisualizar(modelo.projeto.copy(id = java.util.UUID.randomUUID().toString())) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)
                ) { Text("Ver", fontSize = 9.sp) }
                Button(
                    onClick = { onUsar(modelo.projeto.copy(id = java.util.UUID.randomUUID().toString())) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DestaqueBiblioteca, contentColor = FundoBiblioteca),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)
                ) { Text("Usar", fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun MiniaturaModelo(modelo: ModeloBiblioteca, modifier: Modifier = Modifier) {
    Canvas(modifier.background(Color(0xFF203747), RoundedCornerShape(13.dp))) {
        val w = size.width
        val h = size.height
        val cx = w * .5f
        val stroke = Color(0xFFD7F8ED).copy(alpha = .85f)
        val base = Color(0xFF39B995)
        drawOval(Color.Black.copy(alpha = .22f), Offset(w*.25f,h*.79f), Size(w*.5f,h*.09f))
        val tipo = modelo.projeto.pecas.firstOrNull()?.tipo.orEmpty()
        if (tipo.contains("Cilindro", true)) {
            val x=w*.29f; val ww=w*.42f; val top=h*.20f; val bottom=h*.76f
            drawRect(Color(0xFF287E79), Offset(x,top+h*.07f), Size(ww,bottom-top-h*.07f))
            drawOval(Color(0xFF1C5C61), Offset(x,bottom-h*.08f), Size(ww,h*.16f))
            drawOval(base, Offset(x,top), Size(ww,h*.16f))
            drawOval(stroke, Offset(x,top), Size(ww,h*.16f), style=Stroke(1.2.dp.toPx()))
            drawLine(stroke.copy(alpha=.55f),Offset(x,top+h*.08f),Offset(x,bottom),1.dp.toPx())
            drawLine(stroke.copy(alpha=.55f),Offset(x+ww,top+h*.08f),Offset(x+ww,bottom),1.dp.toPx())
        } else {
            val top=Path().apply { moveTo(cx,h*.14f); lineTo(w*.79f,h*.32f); lineTo(cx,h*.50f); lineTo(w*.21f,h*.32f); close() }
            val left=Path().apply { moveTo(cx,h*.50f); lineTo(w*.21f,h*.32f); lineTo(w*.21f,h*.69f); lineTo(cx,h*.87f); close() }
            val right=Path().apply { moveTo(cx,h*.50f); lineTo(w*.79f,h*.32f); lineTo(w*.79f,h*.69f); lineTo(cx,h*.87f); close() }
            drawPath(left, base.copy(alpha=.78f))
            drawPath(right, Color(0xFF176F69))
            drawPath(top, Color(0xFF73D9B6))
            drawPath(top, stroke, style=Stroke(1.2.dp.toPx()))
            drawLine(stroke,Offset(cx,h*.50f),Offset(cx,h*.87f),1.2.dp.toPx(),cap=StrokeCap.Round)
            drawLine(stroke.copy(alpha=.55f),Offset(w*.21f,h*.32f),Offset(w*.21f,h*.69f),1.dp.toPx())
            drawLine(stroke.copy(alpha=.55f),Offset(w*.79f,h*.32f),Offset(w*.79f,h*.69f),1.dp.toPx())
        }
        if (modelo.projeto.pecas.size > 1) {
            drawCircle(Color(0xFFFFD166), radius=w*.035f, center=Offset(w*.82f,h*.18f))
        }
        drawCircle(Color.White.copy(alpha=.12f), radius=w*.11f, center=Offset(w*.18f,h*.18f))
    }
}

@Composable
private fun EstadoVazioBiblioteca(titulo: String, descricao: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
        shape = RoundedCornerShape(17.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("◇", color = DestaqueBiblioteca, fontSize = 34.sp)
            Text(titulo, color = TextoBiblioteca, fontWeight = FontWeight.Bold)
            Text(descricao, color = SecundarioBiblioteca, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
