package com.rplfeliciano.impressiona3d.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import com.rplfeliciano.impressiona3d.models.FabricaMalhasEscultura
import com.rplfeliciano.impressiona3d.models.Projeto3D
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.rendering.VisualizadorEscultura3D
import java.util.Locale
import java.util.UUID

private val FundoEscultura = Color(0xFF0A1019)
private val CartaoEscultura = Color(0xFF151F2D)
private val DestaqueEscultura = Color(0xFF43D8F2)
private val TextoEscultura = Color(0xFFF2F6FC)
private val SecundarioEscultura = Color(0xFFA8B6C8)

private fun encontrarActivity(contexto: Context): Activity? {
    var atual: Context? = contexto
    while (atual is ContextWrapper) {
        if (atual is Activity) return atual
        atual = atual.baseContext
    }
    return atual as? Activity
}

@Composable
private fun BotaoVoltarEscultura(acao: () -> Unit) {
    TextButton(onClick = acao) {
        Text("← Voltar", color = DestaqueEscultura)
    }
}

@Composable
fun TelaEscultura(
    projetoInicial: Projeto3D? = null,
    pecaInicialId: String? = null,
    onVoltar: () -> Unit,
    onSalvar: (String, DadosMalha3D, List<CamadaEsculturaDados>) -> Unit
) {
    val pecaInicial = projetoInicial?.pecas?.firstOrNull {
        it.id == pecaInicialId
    }

    val controlador = remember(
        projetoInicial?.id,
        pecaInicial?.id,
        pecaInicial?.malhaPersonalizada,
        pecaInicial?.camadasEscultura,
        pecaInicial?.largura,
        pecaInicial?.altura,
        pecaInicial?.profundidade
    ) {
        val camadaSalva = pecaInicial?.camadasEscultura
            ?.firstOrNull { it.visivel && !it.bloqueada && it.validar() }
        val malhaSalva = camadaSalva?.malha
            ?: pecaInicial?.malhaPersonalizada?.takeIf { it.validar() }

        val malhaInicial = if (pecaInicial != null) {
            // Quando a escultura é aberta a partir de uma peça, a geometria
            // selecionada é a base. Uma peça nova sem malha personalizada
            // nunca deve ser substituída pela esfera de escultura livre.
            val origem = if (malhaSalva != null) {
                pecaInicial.copy(malhaPersonalizada = malhaSalva)
            } else {
                pecaInicial
            }
            var malhaBase = MalhaPecaEditor.obterMalha(origem)
            if (malhaSalva == null) {
                // Acrescenta resolução para que os pincéis consigam deformar
                // as faces do cubo/cilindro sem mudar sua forma inicial.
                repeat(3) { malhaBase = MalhaPecaEditor.subdividirTodas(malhaBase) }
            }
            ConversorMalhaEscultura.paraEscultura(
                malhaBase,
                mascara = malhaSalva?.mascara?.takeIf { it.isNotEmpty() }
            )
        } else {
            // A esfera fica reservada para a escultura livre iniciada na tela inicial.
            FabricaMalhasEscultura.criarEsferaDetalhada(nivel = 2, radius = 1f)
        }

        ControladorEscultura(malhaInicial)
    }

    var visualizador by remember {
        mutableStateOf<VisualizadorEscultura3D?>(null)
    }
    val camadasEscultura = remember(pecaInicial?.id) {
        mutableStateListOf<CamadaEsculturaDados>().apply { addAll(pecaInicial?.camadasEscultura.orEmpty()) }
    }
    var camadaSelecionadaId by remember(pecaInicial?.id) {
        mutableStateOf(camadasEscultura.firstOrNull { it.visivel }?.id)
    }
    val camadaAtivaBloqueada = camadasEscultura.firstOrNull { it.id == camadaSelecionadaId }?.bloqueada == true

    var revisaoHistorico by remember { mutableIntStateOf(0) }
    val quantidadeOperacoes = remember(revisaoHistorico) {
        controlador.quantidadeOperacoes
    }
    val podeDesfazer = remember(revisaoHistorico) {
        controlador.podeDesfazer
    }
    val podeRefazer = remember(revisaoHistorico) {
        controlador.podeRefazer
    }

    var pincelSelecionado by remember {
        mutableStateOf(TipoPincelEscultura.INFLAR)
    }

    var raio by remember { mutableFloatStateOf(0.25f) }
    var intensidade by remember { mutableFloatStateOf(0.35f) }
    var suavidade by remember { mutableFloatStateOf(0.5f) }
    var modoGirar by remember { mutableStateOf(false) }
    var modoEdicao by remember { mutableStateOf(ModoEdicaoMalha.ESCULPIR) }
    var simetriaX by remember { mutableStateOf(false) }
    var distanciaOperacao by remember { mutableFloatStateOf(0.25f) }
    var nomeObjeto by remember(pecaInicial?.id) {
        mutableStateOf(pecaInicial?.nome ?: "Minha escultura")
    }

    var telaCheia by remember { mutableStateOf(false) }
    val contexto = LocalContext.current
    val viewAtual = LocalView.current
    val janela = encontrarActivity(contexto)?.window

    BackHandler(enabled = telaCheia) { telaCheia = false }

    DisposableEffect(telaCheia, janela, viewAtual) {
        val barras = janela?.let { WindowCompat.getInsetsController(it, viewAtual) }
        barras?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (telaCheia) barras?.hide(WindowInsetsCompat.Type.systemBars())
        else barras?.show(WindowInsetsCompat.Type.systemBars())
        onDispose { barras?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    fun dadosMalhaAtual(): DadosMalha3D {
        controlador.finalizarOperacao()
        val copia = controlador.obterCopiaMalha()
        return DadosMalha3D(copia.vertices.toList(), copia.indices.toList())
    }

    fun salvarSnapshotCamada() {
        val id = camadaSelecionadaId ?: return
        val indice = camadasEscultura.indexOfFirst { it.id == id }
        if (indice >= 0) camadasEscultura[indice] = camadasEscultura[indice].copy(malha = dadosMalhaAtual())
    }

    fun selecionarCamada(id: String) {
        salvarSnapshotCamada()
        val indiceCamada = camadasEscultura.indexOfFirst { it.id == id }
        if (indiceCamada < 0) return
        if (!camadasEscultura[indiceCamada].visivel) camadasEscultura[indiceCamada] = camadasEscultura[indiceCamada].copy(visivel = true)
        val camada = camadasEscultura[indiceCamada]
        camadaSelecionadaId = id
        controlador.substituirMalha(SculptMesh(camada.malha.vertices.toFloatArray(), camada.malha.indices.toIntArray()))
        visualizador?.atualizarMalha(controlador.obterCopiaMalha())
        visualizador?.definirModoEscultura(!modoGirar && !camada.bloqueada)
        revisaoHistorico++
    }

    fun criarCamada() {
        if (camadasEscultura.size >= 30) return
        salvarSnapshotCamada()
        val malha = dadosMalhaAtual()
        val camada = CamadaEsculturaDados(nome = "Camada ${camadasEscultura.size + 1}", malha = malha)
        camadasEscultura.add(camada)
        camadaSelecionadaId = camada.id
        controlador.substituirMalha(SculptMesh(malha.vertices.toFloatArray(), malha.indices.toIntArray()))
        visualizador?.atualizarMalha(controlador.obterCopiaMalha())
        visualizador?.definirModoEscultura(!modoGirar)
        revisaoHistorico++
    }

    fun duplicarCamada(id: String) {
        if (camadasEscultura.size >= 30) return
        salvarSnapshotCamada()
        val origem = camadasEscultura.firstOrNull { it.id == id } ?: return
        val copia = origem.copy(id = UUID.randomUUID().toString(), nome = "${origem.nome} (cópia)", visivel = true, bloqueada = false)
        camadasEscultura.add(copia)
        camadaSelecionadaId = copia.id
        controlador.substituirMalha(SculptMesh(copia.malha.vertices.toFloatArray(), copia.malha.indices.toIntArray()))
        visualizador?.atualizarMalha(controlador.obterCopiaMalha())
        revisaoHistorico++
    }

    fun alterarVisibilidadeCamada(id: String, visivel: Boolean) {
        val indice = camadasEscultura.indexOfFirst { it.id == id }
        if (indice < 0) return
        camadasEscultura[indice] = camadasEscultura[indice].copy(visivel = visivel)
        if (!visivel && camadaSelecionadaId == id) {
            val proxima = camadasEscultura.firstOrNull { it.visivel }
            if (proxima != null) selecionarCamada(proxima.id)
            else {
                camadaSelecionadaId = null
                visualizador?.definirModoEscultura(false)
            }
        }
    }

    fun alterarBloqueioCamada(id: String, bloqueada: Boolean) {
        val indice = camadasEscultura.indexOfFirst { it.id == id }
        if (indice < 0) return
        camadasEscultura[indice] = camadasEscultura[indice].copy(bloqueada = bloqueada)
        if (id == camadaSelecionadaId) visualizador?.definirModoEscultura(!modoGirar && !bloqueada)
    }

    fun excluirCamada(id: String) {
        camadasEscultura.removeAll { it.id == id }
        if (camadaSelecionadaId == id) {
            val proxima = camadasEscultura.firstOrNull { it.visivel }
            camadaSelecionadaId = proxima?.id
            if (proxima != null) {
                controlador.substituirMalha(SculptMesh(proxima.malha.vertices.toFloatArray(), proxima.malha.indices.toIntArray()))
                visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                visualizador?.definirModoEscultura(!modoGirar && !proxima.bloqueada)
            } else visualizador?.definirModoEscultura(false)
            revisaoHistorico++
        }
    }

    fun selecionarPincel(tipo: TipoPincelEscultura) {
        if (camadaAtivaBloqueada) return
        pincelSelecionado = tipo
        modoEdicao = ModoEdicaoMalha.ESCULPIR
        controlador.definirModoEdicao(ModoEdicaoMalha.ESCULPIR)
        controlador.selecionarPincel(tipo)
        visualizador?.definirModoEscultura(!camadaAtivaBloqueada)
        modoGirar = false
    }

    Column(
        Modifier.fillMaxSize().background(FundoEscultura).then(
            if (telaCheia) Modifier
            else Modifier.verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (telaCheia) {
            Box(Modifier.fillMaxSize().background(Color(0xFF101B2A))) {
                AndroidView(
                    factory = { ctx ->
                        VisualizadorEscultura3D(ctx, controlador) { revisaoHistorico++ }.also {
                            visualizador = it
                            it.definirModoEscultura(!modoGirar && !camadaAtivaBloqueada)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = { telaCheia = false }) { Text("⛶ Sair da tela cheia") }
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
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
                        ).forEach { (tipo, rotulo) ->
                            Button(onClick = { selecionarPincel(tipo) }) { Text(rotulo) }
                        }
                        OutlinedButton(enabled = podeDesfazer, onClick = { visualizador?.desfazer() }) { Text("↶") }
                        OutlinedButton(enabled = podeRefazer, onClick = { visualizador?.refazer() }) { Text("↷") }
                        OutlinedButton(onClick = {
                            modoEdicao = ModoEdicaoMalha.VERTICES
                            controlador.definirModoEdicao(modoEdicao)
                            modoGirar = false
                            visualizador?.definirModoEscultura(true)
                        }) { Text("Vértices") }
                        OutlinedButton(onClick = {
                            modoEdicao = ModoEdicaoMalha.FACES
                            controlador.definirModoEdicao(modoEdicao)
                            modoGirar = false
                            visualizador?.definirModoEscultura(true)
                        }) { Text("Faces") }
                        OutlinedButton(onClick = {
                            modoEdicao = ModoEdicaoMalha.ESCULPIR
                            controlador.definirModoEdicao(modoEdicao)
                            visualizador?.definirModoEscultura(true)
                        }) { Text("Esculpir") }
                        OutlinedButton(onClick = {
                            if (controlador.extrudarFacesSelecionadas(distanciaOperacao)) {
                                visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                                revisaoHistorico++
                            }
                        }, enabled = !camadaAtivaBloqueada && controlador.facesSelecionadas.isNotEmpty()) { Text("Extrudar") }
                        OutlinedButton(onClick = {
                            if (controlador.chanfrarFacesSelecionadas(distanciaOperacao)) {
                                visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                                revisaoHistorico++
                            }
                        }, enabled = controlador.facesSelecionadas.isNotEmpty()) { Text("Chanfro") }
                        OutlinedButton(onClick = {
                            controlador.limparSelecao()
                            visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                            revisaoHistorico++
                        }) { Text("Limpar") }
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Simetria", color = TextoEscultura, fontSize = 11.sp)
                            Switch(checked = simetriaX, onCheckedChange = {
                                simetriaX = it
                                controlador.definirSimetriaX(it)
                            })
                        }
                    }
                }
            }
        } else {
        BotaoVoltarEscultura(onVoltar)

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "OFICINA DE MODELAGEM ORGÂNICA",
                color = DestaqueEscultura,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                "Escultura 3D",
                color = TextoEscultura,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Dê forma ao seu modelo com pincéis digitais. Você pode desfazer etapas e continuar de qualquer ponto do histórico.",
                color = SecundarioEscultura,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        PainelCamadasEscultura(
            camadas = camadasEscultura,
            selecionadaId = camadaSelecionadaId,
            onSelecionar = ::selecionarCamada,
            onCriar = ::criarCamada,
            onDuplicar = ::duplicarCamada,
            onRenomear = { id, nome ->
                val indice = camadasEscultura.indexOfFirst { it.id == id }
                if (indice >= 0 && nome.isNotBlank()) camadasEscultura[indice] = camadasEscultura[indice].copy(nome = nome.trim())
            },
            onVisibilidade = ::alterarVisibilidadeCamada,
            onBloqueio = ::alterarBloqueioCamada,
            onExcluir = ::excluirCamada
        )

        Box(Modifier.fillMaxWidth().height(340.dp).background(Color(0xFF101B2A), RoundedCornerShape(24.dp))) {
            AndroidView(
                factory = { ctx ->
                    VisualizadorEscultura3D(ctx, controlador) { revisaoHistorico++ }.also {
                        visualizador = it
                        it.definirModoEscultura(!modoGirar)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            Button(
                onClick = { telaCheia = true },
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(8.dp)
            ) { Text("⛶ Tela cheia") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    modoGirar = false
                    visualizador?.definirModoEscultura(!camadaAtivaBloqueada)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (!modoGirar) {
                        Color(0xFF20445A)
                    } else {
                        Color.Transparent
                    }
                )
            ) {
                Text("✦ Esculpir")
            }

            OutlinedButton(
                onClick = {
                    modoGirar = true
                    visualizador?.definirModoEscultura(false)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (modoGirar) {
                        Color(0xFF20445A)
                    } else {
                        Color.Transparent
                    }
                )
            ) {
                Text("↻ Girar objeto")
            }
        }

        Text(
            "FERRAMENTAS DE ESCULTURA",
            color = DestaqueEscultura,
            fontSize = 10.sp,
            letterSpacing = 1.3.sp,
            fontWeight = FontWeight.Bold
        )

        val pinceladas = listOf(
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

        pinceladas.chunked(3).forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                linha.forEach { (tipo, nome) ->
                    val selecionado = pincelSelecionado == tipo

                    Button(
                        onClick = { selecionarPincel(tipo) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 5.dp,
                            vertical = 9.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selecionado) {
                                DestaqueEscultura
                            } else {
                                CartaoEscultura
                            },
                            contentColor = if (selecionado) {
                                FundoEscultura
                            } else {
                                TextoEscultura
                            }
                        )
                    ) {
                        Text(
                            nome,
                            fontSize = 12.sp,
                            fontWeight = if (selecionado) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    }
                }

                if (linha.size < 3) {
                    Spacer(Modifier.weight((3 - linha.size).toFloat()))
                }
            }
        }

        Divider(color = SecundarioEscultura.copy(alpha = 0.2f))

        Text("FERRAMENTAS DE MALHA", color = DestaqueEscultura, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                ModoEdicaoMalha.ESCULPIR to "Esculpir",
                ModoEdicaoMalha.VERTICES to "Vértices",
                ModoEdicaoMalha.FACES to "Faces"
            ).forEach { (modo, rotulo) ->
                OutlinedButton(
                    onClick = {
                        modoEdicao = modo
                        controlador.definirModoEdicao(modo)
                        if (modo != ModoEdicaoMalha.ESCULPIR) modoGirar = false
                        visualizador?.definirModoEscultura(!camadaAtivaBloqueada)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (modoEdicao == modo) Color(0xFF20445A) else Color.Transparent
                    )
                ) { Text(rotulo, fontSize = 11.sp) }
            }
        }
        Text(
            "Selecionados: ${controlador.verticesSelecionados.size} vértices · ${controlador.facesSelecionadas.size} faces",
            color = SecundarioEscultura,
            fontSize = 12.sp
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { controlador.limparSelecao(); visualizador?.atualizarMalha(controlador.obterCopiaMalha()); revisaoHistorico++ },
                modifier = Modifier.weight(1f)
            ) { Text("Limpar seleção") }
            OutlinedButton(
                onClick = {
                    if (controlador.extrudarFacesSelecionadas(distanciaOperacao)) {
                        visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                        revisaoHistorico++
                    }
                },
                enabled = controlador.facesSelecionadas.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) { Text("Extrudar") }
            OutlinedButton(
                onClick = {
                    if (controlador.chanfrarFacesSelecionadas(distanciaOperacao)) {
                        visualizador?.atualizarMalha(controlador.obterCopiaMalha())
                        revisaoHistorico++
                    }
                },
                enabled = controlador.facesSelecionadas.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) { Text("Chanfro") }
        }
        Text("Profundidade / largura: ${String.format(Locale.getDefault(), "%.2f", distanciaOperacao)}", color = SecundarioEscultura, fontSize = 12.sp)
        Slider(value = distanciaOperacao, onValueChange = { distanciaOperacao = it }, valueRange = 0.02f..0.8f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Simetria automática no eixo X", color = TextoEscultura, fontSize = 13.sp)
            Switch(
                checked = simetriaX,
                onCheckedChange = {
                    simetriaX = it
                    controlador.definirSimetriaX(it)
                }
            )
        }
        Text(
            "Máscara: selecione o pincel Máscara para proteger a região tocada. Revelar remove a proteção. A simetria também espelha esses pincéis.",
            color = SecundarioEscultura,
            fontSize = 12.sp
        )

        Text(
            "TAMANHO DO PINCEL",
            color = TextoEscultura,
            fontWeight = FontWeight.Medium
        )

        Text(
            String.format(Locale.getDefault(), "%.2f", raio),
            color = DestaqueEscultura
        )

        Slider(
            value = raio,
            onValueChange = {
                raio = it
                controlador.definirRaio(it)
            },
            valueRange = 0.05f..0.8f
        )

        Text(
            "INTENSIDADE",
            color = TextoEscultura,
            fontWeight = FontWeight.Medium
        )

        Text(
            "${(intensidade * 100).toInt()}%",
            color = DestaqueEscultura
        )

        Slider(
            value = intensidade,
            onValueChange = {
                intensidade = it
                controlador.definirIntensidade(it)
            },
            valueRange = 0.05f..1f
        )

        Text(
            "SUAVIDADE DO PINCEL",
            color = TextoEscultura,
            fontWeight = FontWeight.Medium
        )

        Text(
            "${(suavidade * 100).toInt()}%",
            color = DestaqueEscultura
        )

        Slider(
            value = suavidade,
            onValueChange = {
                suavidade = it
                controlador.definirSuavidade(it)
            },
            valueRange = 0f..1f
        )

        Text(
            if (quantidadeOperacoes == 0) {
                "Nenhuma etapa de escultura registrada ainda."
            } else {
                "$quantidadeOperacoes etapas de escultura no histórico."
            },
            color = SecundarioEscultura,
            fontSize = 12.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    visualizador?.desfazer()
                },
                enabled = podeDesfazer,
                modifier = Modifier.weight(1f)
            ) {
                Text("↶ Desfazer")
            }

            OutlinedButton(
                onClick = {
                    visualizador?.refazer()
                },
                enabled = podeRefazer,
                modifier = Modifier.weight(1f)
            ) {
                Text("↷ Refazer")
            }
        }

        OutlinedTextField(
            value = nomeObjeto,
            onValueChange = { nomeObjeto = it },
            label = { Text("Nome da escultura") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                controlador.finalizarOperacao()
                val dados = dadosMalhaAtual()
                val camadasSalvas = camadasEscultura.toMutableList()
                val indiceAtivo = camadasSalvas.indexOfFirst { it.id == camadaSelecionadaId }
                if (indiceAtivo >= 0) camadasSalvas[indiceAtivo] = camadasSalvas[indiceAtivo].copy(malha = dados)
                else camadasSalvas.add(CamadaEsculturaDados(nome = "Camada 1", malha = dados))
                if (nomeObjeto.isNotBlank() && dados.validar()) onSalvar(nomeObjeto.trim(), dados, camadasSalvas)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = DestaqueEscultura)
        ) {
            Text("Salvar escultura no projeto", color = FundoEscultura)
        }

        Text(
            "A escultura será salva como uma peça editável do projeto e poderá ser visualizada e exportada em STL.",
            color = SecundarioEscultura,
            fontSize = 12.sp
        )

        Text(
            "Dica: use um dedo para esculpir e dois dedos para controlar o zoom. Para girar o objeto com um dedo, selecione Girar objeto. Na tela cheia, os controles principais continuam acessíveis.",
            color = SecundarioEscultura,
            fontSize = 12.sp
        )
        }
    }
}

