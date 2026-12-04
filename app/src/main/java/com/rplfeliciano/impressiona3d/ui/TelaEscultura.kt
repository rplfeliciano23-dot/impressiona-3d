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
import com.rplfeliciano.impressiona3d.editor.ModoEdicaoMalha
import com.rplfeliciano.impressiona3d.editor.TipoPincelEscultura
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhasEscultura
import com.rplfeliciano.impressiona3d.models.Projeto3D
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.rendering.VisualizadorEscultura3D
import java.util.Locale

private val FundoEscultura = Color(0xFF101722)
private val CartaoEscultura = Color(0xFF1C2938)
private val DestaqueEscultura = Color(0xFF36D6E8)
private val TextoEscultura = Color(0xFFF5F5FA)
private val SecundarioEscultura = Color(0xFFA7ADBD)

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
    onSalvar: (String, DadosMalha3D) -> Unit
) {
    val pecaInicial = projetoInicial?.pecas?.firstOrNull {
        it.id == pecaInicialId
    }

    val controlador = remember(projetoInicial?.id, pecaInicial?.id) {
        val malhaSalva = pecaInicial?.malhaPersonalizada
            ?.takeIf { it.validar() }

        val malhaInicial = when {
            malhaSalva != null -> SculptMesh(
                vertices = malhaSalva.vertices.toFloatArray(),
                indices = malhaSalva.indices.toIntArray()
            )

            // Ao iniciar a escultura de uma peça existente, preserve sua forma.
            pecaInicial != null && pecaInicial.tipo.equals("Cubo", ignoreCase = true) ->
                FabricaMalhasEscultura.criarCuboSubdividido(
                    tamanho = 2f,
                    subdivisoes = 12
                )

            // A esfera continua sendo a forma padrão para uma escultura nova.
            else -> FabricaMalhasEscultura.criarEsferaDetalhada(
                nivel = 2,
                radius = 1f
            )
        }

        ControladorEscultura(malhaInicial)
    }

    var visualizador by remember {
        mutableStateOf<VisualizadorEscultura3D?>(null)
    }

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

    fun selecionarPincel(tipo: TipoPincelEscultura) {
        pincelSelecionado = tipo
        modoEdicao = ModoEdicaoMalha.ESCULPIR
        controlador.definirModoEdicao(ModoEdicaoMalha.ESCULPIR)
        controlador.selecionarPincel(tipo)
        visualizador?.definirModoEscultura(true)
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
            Box(Modifier.fillMaxSize().background(Color(0xFF0C1724))) {
                AndroidView(
                    factory = { ctx ->
                        VisualizadorEscultura3D(ctx, controlador) { revisaoHistorico++ }.also {
                            visualizador = it
                            it.definirModoEscultura(!modoGirar)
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
                        }, enabled = controlador.facesSelecionadas.isNotEmpty()) { Text("Extrudar") }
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

        Box(Modifier.fillMaxWidth().height(340.dp).background(Color(0xFF0C1724), RoundedCornerShape(24.dp))) {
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
                    visualizador?.definirModoEscultura(true)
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
                        visualizador?.definirModoEscultura(true)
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
                val copia = controlador.obterCopiaMalha()
                val dados = DadosMalha3D(
                    vertices = copia.vertices.toList(),
                    indices = copia.indices.toList()
                )
                if (nomeObjeto.isNotBlank() && dados.validar()) {
                    onSalvar(nomeObjeto.trim(), dados)
                }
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

