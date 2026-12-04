package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.rplfeliciano.impressiona3d.editor.ControladorEscultura
import com.rplfeliciano.impressiona3d.editor.ConversorMalhaEscultura
import com.rplfeliciano.impressiona3d.editor.MalhaPecaEditor
import com.rplfeliciano.impressiona3d.editor.ModoEdicaoMalha
import com.rplfeliciano.impressiona3d.editor.TipoPincelEscultura
import com.rplfeliciano.impressiona3d.models.CamadaEsculturaDados
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.rendering.VisualizadorEscultura3D
import java.util.concurrent.atomic.AtomicBoolean

private val EsculturaFundo = Color(0xFF151F2D)
private val EsculturaDestaque = Color(0xFF43D8F2)
private val EsculturaTexto = Color(0xFFF2F6FC)
private val EsculturaSecundario = Color(0xFFA8B6C8)

private fun criarPecaComMalhaEsculpida(
    peca: Peca3D,
    controlador: ControladorEscultura
): Peca3D? {
    controlador.finalizarOperacao()
    val malha = controlador.obterCopiaMalha()
    val dados = DadosMalha3D(
        vertices = malha.vertices.toList(),
        indices = malha.indices.toList(),
        mascara = malha.masks?.toList().orEmpty()
    )
    if (!dados.validar()) return null

    val camadas = peca.camadasEscultura.toMutableList()
    val indice = camadas.indexOfFirst { it.visivel && !it.bloqueada }
    val camada = CamadaEsculturaDados(
        id = if (indice >= 0) camadas[indice].id else java.util.UUID.randomUUID().toString(),
        nome = if (indice >= 0) camadas[indice].nome else "Escultura direta",
        malha = dados
    )
    if (indice >= 0) camadas[indice] = camada else camadas.add(camada)
    return peca.copy(malhaPersonalizada = dados, camadasEscultura = camadas)
}

@Composable
fun PainelEsculturaDireta(
    peca: Peca3D,
    onSalvar: (Peca3D) -> Unit
) {
    val controlador = remember(peca.id) {
        var malhaBase = MalhaPecaEditor.obterMalha(peca)
        if (peca.malhaPersonalizada == null) {
            repeat(3) { malhaBase = MalhaPecaEditor.subdividirTodas(malhaBase) }
        }
        ControladorEscultura(
            ConversorMalhaEscultura.paraEscultura(
                malhaBase,
                mascara = peca.malhaPersonalizada?.mascara?.takeIf { it.isNotEmpty() }
            )
        )
    }
    var visualizador by remember(peca.id) { mutableStateOf<VisualizadorEscultura3D?>(null) }
    var pincel by remember(peca.id) { mutableStateOf(TipoPincelEscultura.INFLAR) }
    var raio by remember(peca.id) { mutableFloatStateOf(0.28f) }
    var intensidade by remember(peca.id) { mutableFloatStateOf(0.35f) }
    var suavidade by remember(peca.id) { mutableFloatStateOf(0.5f) }
    var simetria by remember(peca.id) { mutableStateOf(false) }
    var revisao by remember(peca.id) { mutableIntStateOf(0) }
    val podeDesfazer = remember(revisao) { controlador.podeDesfazer }
    val podeRefazer = remember(revisao) { controlador.podeRefazer }
    val houveAlteracao = remember(peca.id) { AtomicBoolean(false) }
    val pecaAtual by rememberUpdatedState(peca)
    val salvarAtual by rememberUpdatedState(onSalvar)
    var abaFerramentas by remember(peca.id) { mutableStateOf("Pincéis") }

    DisposableEffect(peca.id) {
        onDispose {
            val visualizadorAtual = visualizador
            val concluirESalvar = {
                if (houveAlteracao.get()) {
                    criarPecaComMalhaEsculpida(pecaAtual, controlador)?.let(salvarAtual)
                }
                visualizador = null
            }
            if (visualizadorAtual != null) {
                visualizadorAtual.finalizarEscultura(concluirESalvar)
            } else {
                concluirESalvar()
            }
        }
    }

    fun selecionarPincel(tipo: TipoPincelEscultura) {
        pincel = tipo
        controlador.selecionarPincel(tipo)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = EsculturaFundo),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("ESCULTURA DIRETA NA PEÇA", color = EsculturaDestaque, fontSize = 11.sp)
            Text(
                "Modele a superfície no próprio editor. Arraste um dedo para esculpir e use dois dedos para aproximar ou afastar.",
                color = EsculturaSecundario,
                fontSize = 11.sp
            )
            AndroidView(
                factory = { contexto ->
                    VisualizadorEscultura3D(contexto, controlador) {
                        houveAlteracao.set(true)
                        revisao++
                    }.also { visualizador = it }
                },
                modifier = Modifier.fillMaxWidth().height(300.dp)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { if (controlador.podeDesfazer) visualizador?.desfazer() },
                    enabled = podeDesfazer,
                    modifier = Modifier.weight(1f)
                ) { Text("↶ Desfazer") }
                OutlinedButton(
                    onClick = { if (controlador.podeRefazer) visualizador?.refazer() },
                    enabled = podeRefazer,
                    modifier = Modifier.weight(1f)
                ) { Text("↷ Refazer") }
            }
            Text("$revisao operação(ões) registrada(s) no histórico", color = EsculturaSecundario, fontSize = 10.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Pincéis", "Seleção", "Máscara").forEach { secao ->
                    FilterChip(
                        selected = abaFerramentas == secao,
                        onClick = { abaFerramentas = secao },
                        label = { Text(secao, fontSize = 10.sp) }
                    )
                }
            }
            if (abaFerramentas == "Pincéis") {
            Text("PINCÉIS", color = EsculturaDestaque, fontSize = 10.sp)
            val pinceis = listOf(
                TipoPincelEscultura.INFLAR to "Inflar",
                TipoPincelEscultura.EMPURRAR to "Empurrar",
                TipoPincelEscultura.SUAVIZAR to "Suavizar",
                TipoPincelEscultura.PUXAR to "Puxar",
                TipoPincelEscultura.ARGILA to "Argila",
                TipoPincelEscultura.ACHATAR to "Achatar",
                TipoPincelEscultura.PINCAR to "Pinçar",
                TipoPincelEscultura.SULCO to "Sulco",
                TipoPincelEscultura.MASCARAR to "Máscara",
                TipoPincelEscultura.REVELAR to "Revelar"
            )
            pinceis.chunked(2).forEach { linha ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    linha.forEach { (tipo, nome) ->
                        val selecionado = pincel == tipo
                        OutlinedButton(onClick = { selecionarPincel(tipo) }, modifier = Modifier.weight(1f)) {
                            Text(
                                if (selecionado) "✓ $nome" else nome,
                                color = if (selecionado) EsculturaDestaque else EsculturaTexto,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Simetria no eixo X", color = EsculturaTexto, fontSize = 12.sp)
                Switch(checked = simetria, onCheckedChange = {
                    simetria = it
                    controlador.definirSimetriaX(it)
                })
            }
            Text("Raio do pincel: ${String.format(java.util.Locale.getDefault(), "%.2f", raio)}", color = EsculturaTexto, fontSize = 11.sp)
            Slider(value = raio, onValueChange = {
                raio = it
                controlador.definirRaio(it)
            }, valueRange = 0.05f..0.8f)
            Text("Intensidade: ${(intensidade * 100).toInt()}%", color = EsculturaTexto, fontSize = 11.sp)
            Slider(value = intensidade, onValueChange = {
                intensidade = it
                controlador.definirIntensidade(it)
            }, valueRange = 0.05f..1f)
            Text("Suavidade: ${(suavidade * 100).toInt()}%", color = EsculturaTexto, fontSize = 11.sp)
            Slider(value = suavidade, onValueChange = {
                suavidade = it
                controlador.definirSuavidade(it)
            }, valueRange = 0f..1f)
            }
            if (abaFerramentas == "Seleção") {
            Text("MODO DE INTERAÇÃO", color = EsculturaDestaque, fontSize = 10.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(
                    ModoEdicaoMalha.ESCULPIR to "Esculpir",
                    ModoEdicaoMalha.VERTICES to "Vértices",
                    ModoEdicaoMalha.FACES to "Faces"
                ).forEach { (modo, rotulo) ->
                    OutlinedButton(
                        onClick = {
                            controlador.finalizarOperacao()
                            controlador.definirModoEdicao(modo)
                            visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(rotulo, color = EsculturaTexto, fontSize = 10.sp) }
                }
            }
            Text("Toque na malha no modo Vértices ou Faces para selecionar. Depois use Proteger seleção.", color = EsculturaSecundario, fontSize = 10.sp)
            val mascaraAtual = controlador.malha.masks ?: FloatArray(controlador.malha.vertexCount)
            val verticesProtegidos = mascaraAtual.count { it >= 0.5f }
            Text("Proteção ativa: ${verticesProtegidos}/${controlador.malha.vertexCount} vértices", color = EsculturaDestaque, fontSize = 11.sp)
            Text(
                "Seleção atual: ${controlador.verticesSelecionados.size} vértices · ${controlador.facesSelecionadas.size} faces",
                color = EsculturaSecundario,
                fontSize = 10.sp
            )
            OutlinedButton(
                onClick = {
                    controlador.limparSelecao()
                    visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                    revisao++
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Limpar seleção", color = EsculturaTexto, fontSize = 10.sp) }
            Text("OPERAÇÕES DE SELEÇÃO", color = EsculturaDestaque, fontSize = 10.sp)
            Text(
                "Crescer e reduzir seguem a conectividade real da malha. Inverter seleciona todos os elementos que não estão selecionados.",
                color = EsculturaSecundario,
                fontSize = 10.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        if (controlador.crescerSelecao()) {
                            visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                            houveAlteracao.set(true)
                            revisao++
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = controlador.modoEdicao != ModoEdicaoMalha.ESCULPIR
                ) { Text("Crescer", color = EsculturaTexto, fontSize = 10.sp) }
                OutlinedButton(
                    onClick = {
                        if (controlador.reduzirSelecao()) {
                            visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                            revisao++
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = controlador.modoEdicao != ModoEdicaoMalha.ESCULPIR
                ) { Text("Reduzir", color = EsculturaTexto, fontSize = 10.sp) }
                OutlinedButton(
                    onClick = {
                        if (controlador.inverterSelecao()) {
                            visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                            revisao++
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = controlador.modoEdicao != ModoEdicaoMalha.ESCULPIR
                ) { Text("Inverter", color = EsculturaTexto, fontSize = 10.sp) }
            }
            }
            if (abaFerramentas == "Máscara") {
            Text("FERRAMENTAS DE MÁSCARA", color = EsculturaDestaque, fontSize = 10.sp)
            Text(
                "Selecione vértices ou faces no modo de seleção do editor e aplique proteção. As operações abaixo também funcionam na máscara pintada.",
                color = EsculturaSecundario,
                fontSize = 10.sp
            )
            val operacoesMascara = listOf(
                "Proteger seleção" to { controlador.protegerSelecao() },
                "Expandir" to { controlador.expandirMascara() },
                "Contrair" to { controlador.contrairMascara() },
                "Suavizar" to { controlador.suavizarMascara() },
                "Inverter" to { controlador.inverterMascara() },
                "Limpar" to { controlador.limparMascara() }
            )
            operacoesMascara.chunked(2).forEach { linha ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    linha.forEach { (rotulo, operacao) ->
                        OutlinedButton(
                            onClick = {
                                controlador.finalizarOperacao()
                                if (operacao()) {
                                    visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                                    houveAlteracao.set(true)
                                    revisao++
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(rotulo, color = EsculturaTexto, fontSize = 10.sp) }
                    }
                }
            }
            Text(
                "Máscara protege a região pintada; Revelar remove a proteção. As áreas mascaradas resistem aos outros pincéis.",
                color = EsculturaSecundario,
                fontSize = 10.sp
            )
            }
            Button(
                onClick = {
                    criarPecaComMalhaEsculpida(peca, controlador)?.let(onSalvar)
                    houveAlteracao.set(false)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Salvar escultura na peça") }
            Text(
                "Geometria e máscaras de proteção são gravadas no projeto ao salvar. Projetos antigos sem máscara continuam compatíveis.",
                color = EsculturaSecundario,
                fontSize = 10.sp
            )
        }
    }
}
