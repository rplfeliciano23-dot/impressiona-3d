package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.data.ModeloBiblioteca
import com.rplfeliciano.impressiona3d.data.modelosProntosBiblioteca
import com.rplfeliciano.impressiona3d.models.Projeto3D

private val FundoBiblioteca = Color(0xFF101722)
private val CartaoBiblioteca = Color(0xFF1C2938)
private val DestaqueBiblioteca = Color(0xFF36D6E8)
private val TextoBiblioteca = Color(0xFFF5F5FA)
private val SecundarioBiblioteca = Color(0xFFA7ADBD)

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
    val modelos = remember { modelosProntosBiblioteca() }
    val minhasModelagens = projetos.filter { it.naBiblioteca }
    val categorias = listOf("Todas") + modelos.map { it.categoria }.distinct().sorted()
    val modelosFiltrados = modelos.filter {
        (categoriaSelecionada == "Todas" || it.categoria == categoriaSelecionada) &&
            (busca.isBlank() || it.nome.contains(busca, true) ||
                it.categoria.contains(busca, true) || it.descricao.contains(busca, true))
    }
    val criacoesFiltradas = minhasModelagens.filter {
        busca.isBlank() || it.nome.contains(busca, true)
    }

    Column(
        Modifier.fillMaxSize().background(FundoBiblioteca)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onVoltar) { Text("← Voltar", color = DestaqueBiblioteca) }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("CENTRAL DE MODELOS", color = DestaqueBiblioteca, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Biblioteca 3D", color = TextoBiblioteca, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            Text("Explore modelos prontos para personalizar ou encontre tudo o que você mesmo criou.", color = SecundarioBiblioteca, fontSize = 13.sp, lineHeight = 19.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AbaBiblioteca("Modelos prontos", aba == "prontos", Modifier.weight(1f)) { aba = "prontos" }
            AbaBiblioteca("Minhas modelagens", aba == "minhas", Modifier.weight(1f)) { aba = "minhas" }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17364A)),
            shape = RoundedCornerShape(17.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("IMPORTAR UM MODELO", color = DestaqueBiblioteca, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Traga uma peça de outro programa para sua biblioteca e continue trabalhando nela.", color = TextoBiblioteca, fontSize = 12.sp, lineHeight = 17.sp)
                Text("STL e OBJ serão interpretados em milímetros. No 3MF, o aplicativo usa a unidade declarada no arquivo.", color = SecundarioBiblioteca, fontSize = 10.sp, lineHeight = 14.sp)
                Button(
                    onClick = onImportarArquivo,
                    enabled = !importandoArquivo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (importandoArquivo) "Importando arquivo..." else "＋  Importar STL, OBJ ou 3MF")
                }
                mensagemImportacao?.let {
                    Text(it, color = if (it.startsWith("Falha")) Color(0xFFFFB38A) else DestaqueBiblioteca, fontSize = 11.sp)
                }
            }
        }

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Buscar na biblioteca") },
            placeholder = { Text("Ex.: suporte, caixa, decoração") }
        )

        if (aba == "prontos") {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                categorias.forEach { categoria ->
                    FilterChip(selected = categoriaSelecionada == categoria, onClick = { categoriaSelecionada = categoria }, label = { Text(categoria, fontSize = 10.sp) })
                }
            }
            Text("${modelosFiltrados.size} modelos disponíveis neste catálogo offline", color = SecundarioBiblioteca, fontSize = 11.sp)
            modelosFiltrados.forEach { modelo -> CartaoModeloPronto(modelo, onVisualizarModelo, onUsarModelo) }
            Text(
                "Os modelos deste catálogo são bases paramétricas editáveis, montadas com sólidos do próprio aplicativo. Ajuste medidas, encaixes e resistência antes de imprimir.",
                color = SecundarioBiblioteca, fontSize = 11.sp, lineHeight = 16.sp
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF17364A)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Adicionar novas criações automaticamente", color = TextoBiblioteca, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Quando ativado, projetos e esculturas salvos também aparecem nesta biblioteca.", color = SecundarioBiblioteca, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                    Switch(checked = adicionarAutomaticamente, onCheckedChange = onAlterarAdicaoAutomatica)
                }
            }
            Text("${criacoesFiltradas.size} modelagem(ns) na sua biblioteca pessoal", color = SecundarioBiblioteca, fontSize = 11.sp)
            if (criacoesFiltradas.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("◇", color = DestaqueBiblioteca, fontSize = 34.sp)
                        Text("Sua coleção está começando", color = TextoBiblioteca, fontWeight = FontWeight.Bold)
                        Text("Salve um projeto ou uma escultura. Com a inclusão automática ativada, ela aparecerá aqui.", color = SecundarioBiblioteca, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            } else {
                criacoesFiltradas.forEach { projeto ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(projeto.nome, color = TextoBiblioteca, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("${projeto.pecas.size} peça(s)", color = SecundarioBiblioteca, fontSize = 11.sp)
                            OutlinedButton(onClick = { onAbrirCriacao(projeto) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Abrir e editar")
                            }
                        }
                    }
                }
            }
        }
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
private fun CartaoModeloPronto(modelo: ModeloBiblioteca, onVisualizar: (Projeto3D) -> Unit, onUsar: (Projeto3D) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CartaoBiblioteca),
        shape = RoundedCornerShape(17.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(54.dp).background(Color(0xFF234052), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) { Text(modelo.simbolo, color = DestaqueBiblioteca, fontSize = 27.sp, fontWeight = FontWeight.Bold) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(modelo.nome, color = TextoBiblioteca, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(modelo.categoria.uppercase(), color = DestaqueBiblioteca, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                Text(modelo.descricao, color = SecundarioBiblioteca, fontSize = 11.sp, lineHeight = 15.sp)
                Text("${modelo.projeto.pecas.size} peça(s) • editável", color = SecundarioBiblioteca, fontSize = 10.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedButton(onClick = { onVisualizar(modelo.projeto.copy(id = java.util.UUID.randomUUID().toString())) }, modifier = Modifier.weight(1f)) { Text("Visualizar", fontSize = 11.sp) }
                    Button(onClick = { onUsar(modelo.projeto.copy(id = java.util.UUID.randomUUID().toString())) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = DestaqueBiblioteca, contentColor = FundoBiblioteca)) { Text("Usar modelo", fontSize = 11.sp) }
                }
            }
        }
    }
}
