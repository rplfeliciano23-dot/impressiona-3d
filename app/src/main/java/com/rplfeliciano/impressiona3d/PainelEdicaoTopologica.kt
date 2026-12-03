package com.rplfeliciano.impressiona3d

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.editor.MalhaPecaEditor
import com.rplfeliciano.impressiona3d.editor.OperacoesMalha3D
import com.rplfeliciano.impressiona3d.editor.FerramentasConstrucaoMalha
import com.rplfeliciano.impressiona3d.editor.FerramentasTopologicas3D
import com.rplfeliciano.impressiona3d.editor.ModoSelecaoMalha
import com.rplfeliciano.impressiona3d.editor.ResultadoSelecaoMalha
import com.rplfeliciano.impressiona3d.models.Peca3D

private val TopologiaDestaque = Color(0xFF43D8F2)
private val TopologiaTexto = Color(0xFFF2F6FC)
private val TopologiaSecundario = Color(0xFFA8B6C8)
private val TopologiaCartao = Color(0xFF151F2D)

/**
 * Painel de seleção de elementos e operações topológicas por face.
 */
@Composable
fun PainelEdicaoTopologica(
    peca: Peca3D,
    faceSelecionadaViewport: Int = -1,
    modoSelecao: ModoSelecaoMalha = ModoSelecaoMalha.FACE,
    elementoSelecionado: ResultadoSelecaoMalha? = null,
    aoAlterarModoSelecao: (ModoSelecaoMalha) -> Unit = {},
    selecaoMultipla: FerramentasTopologicas3D.Selecao? = null,
    aoAlterarSelecaoMultipla: (FerramentasTopologicas3D.Selecao) -> Unit = {},
    aoAplicar: (Peca3D, String) -> Unit
) {
    val malha = remember(peca.malhaPersonalizada, peca.nome) {
        MalhaPecaEditor.obterMalha(peca)
    }
    var indiceFace by remember(peca.id, malha.faces.size) { mutableStateOf(0) }
    var menuFaces by remember { mutableStateOf(false) }
    var deslocamentoZ by remember(peca.id) { mutableStateOf("0.25") }
    var deslocamentoVerticeX by remember(peca.id) { mutableStateOf("0") }
    var deslocamentoVerticeY by remember(peca.id) { mutableStateOf("0") }
    var deslocamentoVerticeZ by remember(peca.id) { mutableStateOf("0") }
    var indiceFaceA by remember(peca.id) { mutableStateOf("1") }
    var indiceFaceB by remember(peca.id) { mutableStateOf("2") }
    var indiceFaceC by remember(peca.id) { mutableStateOf("3") }
    var contornoVertices by remember(peca.id) { mutableStateOf("1, 2, 3, 4") }
    var toleranciaSolda by remember(peca.id) { mutableStateOf("0.01") }
    var fatorInset by remember(peca.id) { mutableStateOf("0.2") }
    var raioPincel by remember(peca.id) { mutableStateOf("5") }
    var intensidadePincel by remember(peca.id) { mutableStateOf("0.5") }
    var indiceDestinoVertice by remember(peca.id) { mutableStateOf("2") }
    var erro by remember(peca.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(faceSelecionadaViewport, malha.faces.size) {
        if (faceSelecionadaViewport in malha.faces.indices) indiceFace = faceSelecionadaViewport
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TopologiaCartao)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("SELEÇÃO E EDIÇÃO DE MALHA", color = TopologiaDestaque, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (modoSelecao == ModoSelecaoMalha.VERTICE) Button(onClick = { aoAlterarModoSelecao(ModoSelecaoMalha.VERTICE) }, modifier = Modifier.weight(1f)) { Text("Vértices") }
                else OutlinedButton(onClick = { aoAlterarModoSelecao(ModoSelecaoMalha.VERTICE) }, modifier = Modifier.weight(1f)) { Text("Vértices") }
                if (modoSelecao == ModoSelecaoMalha.ARESTA) Button(onClick = { aoAlterarModoSelecao(ModoSelecaoMalha.ARESTA) }, modifier = Modifier.weight(1f)) { Text("Arestas") }
                else OutlinedButton(onClick = { aoAlterarModoSelecao(ModoSelecaoMalha.ARESTA) }, modifier = Modifier.weight(1f)) { Text("Arestas") }
                if (modoSelecao == ModoSelecaoMalha.FACE) Button(onClick = { aoAlterarModoSelecao(ModoSelecaoMalha.FACE) }, modifier = Modifier.weight(1f)) { Text("Faces") }
                else OutlinedButton(onClick = { aoAlterarModoSelecao(ModoSelecaoMalha.FACE) }, modifier = Modifier.weight(1f)) { Text("Faces") }
            }
            elementoSelecionado?.let { selecionado ->
                val descricao = when (selecionado.modo) {
                    ModoSelecaoMalha.VERTICE -> "Vértice " + ((selecionado.indiceVertice ?: -1) + 1) + " selecionado"
                    ModoSelecaoMalha.ARESTA -> "Aresta " + ((selecionado.aresta?.first ?: -1) + 1) + "–" + ((selecionado.aresta?.second ?: -1) + 1) + " selecionada"
                    ModoSelecaoMalha.FACE -> "Face " + ((selecionado.indiceFace ?: -1) + 1) + " selecionada"
                }
                Text(descricao, color = TopologiaDestaque, fontSize = 11.sp)
            }
            Text(
                if (modoSelecao == ModoSelecaoMalha.FACE) "Toque em uma face do modelo ou escolha pelo índice. As alterações entram no histórico."
                else "Toque em um " + (if (modoSelecao == ModoSelecaoMalha.VERTICE) "vértice" else "trecho de aresta") + " do modelo para identificá-lo.",
                color = TopologiaSecundario,
                fontSize = 10.sp
            )
            if (modoSelecao == ModoSelecaoMalha.FACE) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { menuFaces = true }, modifier = Modifier.weight(1f)) {
                    Text("Face ${if (malha.faces.isEmpty()) "0/0" else "${indiceFace + 1}/${malha.faces.size}"}")
                }
                DropdownMenu(expanded = menuFaces, onDismissRequest = { menuFaces = false }) {
                    malha.faces.indices.forEach { indice ->
                        DropdownMenuItem(
                            text = { Text("Face ${indice + 1}") },
                            onClick = { indiceFace = indice; menuFaces = false }
                        )
                    }
                }
                OutlinedTextField(
                    value = deslocamentoZ,
                    onValueChange = { deslocamentoZ = it.replace(',', '.') },
                    label = { Text("Altura") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val altura = deslocamentoZ.toFloatOrNull()
                        if (altura == null || !altura.isFinite() || altura == 0f) {
                            erro = "Informe uma altura válida diferente de zero."
                        } else {
                            runCatching {
                                val atualizada = OperacoesMalha3D.extrudarFace(malha, indiceFace, 0f, 0f, altura)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face extrudada em Z.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível extrudar a face." }
                        }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Extrudar") }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val atualizada = OperacoesMalha3D.removerFace(malha, indiceFace)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face removida. A abertura foi mantida.")
                            indiceFace = (indiceFace - 1).coerceAtLeast(0)
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível remover a face." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Remover face") }
            }
            OutlinedButton(
                onClick = {
                    val distancia = deslocamentoZ.toFloatOrNull()
                    if (distancia == null || !distancia.isFinite() || distancia == 0f) {
                        erro = "Informe uma distância válida para a extrusão pela normal."
                    } else {
                        runCatching {
                            val atualizada = OperacoesMalha3D.extrudarFacePelaNormal(malha, indiceFace, distancia)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face extrudada pela normal.")
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível extrudar pela normal." }
                    }
                },
                enabled = malha.faces.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Extrudar pela normal da face") }
            OutlinedButton(
                onClick = {
                    runCatching {
                        val atualizada = OperacoesMalha3D.removerFacesDegeneradas(malha)
                        aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Limpeza de faces inválidas concluída.")
                        erro = null
                    }.onFailure { erro = it.message ?: "Falha ao limpar a malha." }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Limpar faces inválidas e duplicadas") }
            OutlinedButton(
                onClick = {
                    runCatching {
                        val atualizada = FerramentasConstrucaoMalha.preencherBuraco(malha)
                        aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "A borda aberta foi preenchida.")
                        erro = null
                    }.onFailure { erro = it.message ?: "Não foi possível preencher a abertura." }
                },
                enabled = malha.faces.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Preencher borda aberta") }
            OutlinedButton(
                onClick = {
                    runCatching {
                        val atualizada = FerramentasConstrucaoMalha.reorientarFaces(malha)
                        aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Orientação local das faces corrigida.")
                        erro = null
                    }.onFailure { erro = it.message ?: "Não foi possível reorientar as faces." }
                },
                enabled = malha.faces.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Corrigir orientação das faces") }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = fatorInset,
                    onValueChange = { fatorInset = it.replace(',', '.') },
                    label = { Text("Inset (0 a 0,95)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedButton(
                    onClick = {
                        val fator = fatorInset.toFloatOrNull()
                        if (fator == null || !fator.isFinite()) {
                            erro = "Informe um fator de inset válido."
                        } else {
                            runCatching {
                                val indice = elementoSelecionado?.indiceFace ?: indiceFace
                                val atualizada = OperacoesMalha3D.insetFace(malha, indice, fator)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Inset aplicado à face.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível aplicar o inset." }
                        }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Inset da face") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val indice = elementoSelecionado?.indiceFace ?: indiceFace
                            val atualizada = FerramentasTopologicas3D.destacarFace(malha, indice)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face destacada, com vértices independentes.")
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível destacar a face." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Separar face") }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val indice = elementoSelecionado?.indiceFace ?: indiceFace
                            val atualizada = FerramentasTopologicas3D.inverterFace(malha, indice)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Sentido da face invertido.")
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível inverter a face." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Inverter face") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val indice = elementoSelecionado?.indiceFace ?: indiceFace
                            val atualizada = FerramentasTopologicas3D.subdividirFace(malha, indice)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face subdividida em quatro triângulos.")
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível subdividir a face." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Subdividir face") }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            val indice = elementoSelecionado?.indiceFace ?: indiceFace
                            val atualizada = OperacoesMalha3D.colapsarFace(malha, indice)
                            aoAplicar(
                                MalhaPecaEditor.salvarNaPeca(peca, atualizada),
                                "Face colapsada no centroide; faces degeneradas removidas."
                            )
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível colapsar a face." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Colapsar face no centroide") }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val atualizada = FerramentasTopologicas3D.suavizar(malha, iteracoes = 1, intensidade = 0.2f)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Suavização leve aplicada à malha.")
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível suavizar a malha." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Suavizar malha") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = toleranciaSolda,
                    onValueChange = { toleranciaSolda = it.replace(',', '.') },
                    label = { Text("Tolerância mm") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        val tolerancia = toleranciaSolda.toFloatOrNull()
                        if (tolerancia == null || !tolerancia.isFinite() || tolerancia <= 0f) {
                            erro = "Informe uma tolerância positiva em milímetros."
                        } else {
                            runCatching {
                                require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
                                    "As dimensões da peça precisam ser positivas."
                                }
                                val fisica = malha.copy(vertices = malha.vertices.map { v ->
                                    com.rplfeliciano.impressiona3d.models.Vertice3D(
                                        v.x * peca.largura / 2f,
                                        v.y * peca.altura / 2f,
                                        v.z * peca.profundidade / 2f
                                    )
                                })
                                val soldada = OperacoesMalha3D.fundirVerticesProximos(fisica, tolerancia)
                                val local = soldada.copy(vertices = soldada.vertices.map { v ->
                                    com.rplfeliciano.impressiona3d.models.Vertice3D(
                                        v.x * 2f / peca.largura,
                                        v.y * 2f / peca.altura,
                                        v.z * 2f / peca.profundidade
                                    )
                                })
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, local), "Vértices próximos soldados.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível soldar os vértices." }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Soldar vértices") }
            }
            erro?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 10.sp) }
            Text(
                "A face selecionada pelo toque é sincronizada com este painel. A extrusão cria paredes laterais e uma nova face superior.",
                color = TopologiaSecundario,
                fontSize = 9.sp
            )
            } else if (modoSelecao == ModoSelecaoMalha.VERTICE) {
                Text(
                    "Desloque o vértice selecionado em milímetros nos eixos locais da peça.",
                    color = TopologiaSecundario,
                    fontSize = 10.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = deslocamentoVerticeX,
                        onValueChange = { deslocamentoVerticeX = it.replace(',', '.') },
                        label = { Text("ΔX mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = deslocamentoVerticeY,
                        onValueChange = { deslocamentoVerticeY = it.replace(',', '.') },
                        label = { Text("ΔY mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = deslocamentoVerticeZ,
                        onValueChange = { deslocamentoVerticeZ = it.replace(',', '.') },
                        label = { Text("ΔZ mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Button(
                    onClick = {
                        val indice = elementoSelecionado?.indiceVertice
                        val dx = deslocamentoVerticeX.toFloatOrNull()
                        val dy = deslocamentoVerticeY.toFloatOrNull()
                        val dz = deslocamentoVerticeZ.toFloatOrNull()
                        if (indice == null || dx == null || dy == null || dz == null ||
                            !dx.isFinite() || !dy.isFinite() || !dz.isFinite()
                        ) {
                            erro = "Selecione um vértice e informe deslocamentos válidos."
                        } else {
                            runCatching {
                                require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
                                    "As dimensões da peça precisam ser positivas."
                                }
                                val atualizada = OperacoesMalha3D.deslocarVertice(
                                    malha, indice,
                                    dx * 2f / peca.largura,
                                    dy * 2f / peca.altura,
                                    dz * 2f / peca.profundidade
                                )
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Vértice deslocado.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível mover o vértice." }
                        }
                    },
                    enabled = elementoSelecionado?.indiceVertice?.let { it in malha.vertices.indices } == true,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Mover vértice selecionado") }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = indiceDestinoVertice,
                        onValueChange = { indiceDestinoVertice = it.filter(Char::isDigit) },
                        label = { Text("Destino (índice)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedButton(
                        onClick = {
                            val origem = elementoSelecionado?.indiceVertice
                            val destino = indiceDestinoVertice.toIntOrNull()?.minus(1)
                            if (origem == null || destino == null) {
                                erro = "Selecione a origem e informe o índice do vértice de destino."
                            } else {
                                runCatching {
                                    val atualizada = OperacoesMalha3D.fundirVerticeNoDestino(malha, origem, destino)
                                    aoAplicar(
                                        MalhaPecaEditor.salvarNaPeca(peca, atualizada),
                                        "Vértice fundido no destino selecionado."
                                    )
                                    erro = null
                                }.onFailure { erro = it.message ?: "Não foi possível fundir os vértices." }
                            }
                        },
                        enabled = elementoSelecionado?.indiceVertice?.let { it in malha.vertices.indices } == true,
                        modifier = Modifier.weight(1f)
                    ) { Text("Fundir no destino") }
                }

                Text("ESCULTURA LOCAL", color = TopologiaDestaque, fontSize = 10.sp)
                Text(
                    "O pincel usa o vértice selecionado como centro e mede o raio em milímetros. Mover utiliza os valores ΔX, ΔY e ΔZ acima.",
                    color = TopologiaSecundario,
                    fontSize = 9.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = raioPincel,
                        onValueChange = { raioPincel = it.replace(',', '.') },
                        label = { Text("Raio mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = intensidadePincel,
                        onValueChange = { intensidadePincel = it.replace(',', '.') },
                        label = { Text("Força 0-1") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Mover" to FerramentasTopologicas3D.Pincel.MOVER,
                        "Empurrar" to FerramentasTopologicas3D.Pincel.EMPURRAR
                    ).forEach { (rotulo, pincel) ->
                        OutlinedButton(
                            onClick = {
                                val indice = elementoSelecionado?.indiceVertice
                                val raio = raioPincel.toFloatOrNull()
                                val intensidade = intensidadePincel.toFloatOrNull()
                                val dx = deslocamentoVerticeX.toFloatOrNull()
                                val dy = deslocamentoVerticeY.toFloatOrNull()
                                val dz = deslocamentoVerticeZ.toFloatOrNull()
                                if (indice == null || indice !in malha.vertices.indices ||
                                    raio == null || intensidade == null ||
                                    !raio.isFinite() || raio <= 0f ||
                                    !intensidade.isFinite() || intensidade !in 0f..1f ||
                                    dx == null || dy == null || dz == null ||
                                    !dx.isFinite() || !dy.isFinite() || !dz.isFinite()
                                ) {
                                    erro = "Selecione um vértice e informe raio, força e deslocamento válidos."
                                } else {
                                    runCatching {
                                        require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
                                            "As dimensões da peça precisam ser positivas."
                                        }
                                        val fisica = malha.copy(vertices = malha.vertices.map { v ->
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(
                                                v.x * peca.largura / 2f,
                                                v.y * peca.altura / 2f,
                                                v.z * peca.profundidade / 2f
                                            )
                                        })
                                        val resultado = FerramentasTopologicas3D.aplicarPincel(
                                            fisica,
                                            fisica.vertices[indice],
                                            raio,
                                            intensidade,
                                            pincel,
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(dx, dy, dz)
                                        )
                                        val local = resultado.copy(vertices = resultado.vertices.map { v ->
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(
                                                v.x * 2f / peca.largura,
                                                v.y * 2f / peca.altura,
                                                v.z * 2f / peca.profundidade
                                            )
                                        })
                                        aoAplicar(
                                            MalhaPecaEditor.salvarNaPeca(peca, local),
                                            "Pincel $rotulo aplicado à região selecionada."
                                        )
                                        erro = null
                                    }.onFailure { erro = it.message ?: "Não foi possível aplicar o pincel." }
                                }
                            },
                            enabled = elementoSelecionado?.indiceVertice?.let { it in malha.vertices.indices } == true,
                            modifier = Modifier.weight(1f)
                        ) { Text(rotulo) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Puxar" to FerramentasTopologicas3D.Pincel.PUXAR,
                        "Suavizar" to FerramentasTopologicas3D.Pincel.SUAVIZAR
                    ).forEach { (rotulo, pincel) ->
                        OutlinedButton(
                            onClick = {
                                val indice = elementoSelecionado?.indiceVertice
                                val raio = raioPincel.toFloatOrNull()
                                val intensidade = intensidadePincel.toFloatOrNull()
                                if (indice == null || indice !in malha.vertices.indices ||
                                    raio == null || intensidade == null ||
                                    !raio.isFinite() || raio <= 0f ||
                                    !intensidade.isFinite() || intensidade !in 0f..1f
                                ) {
                                    erro = "Selecione um vértice e informe raio e força válidos."
                                } else {
                                    runCatching {
                                        require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
                                            "As dimensões da peça precisam ser positivas."
                                        }
                                        val fisica = malha.copy(vertices = malha.vertices.map { v ->
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(
                                                v.x * peca.largura / 2f,
                                                v.y * peca.altura / 2f,
                                                v.z * peca.profundidade / 2f
                                            )
                                        })
                                        val resultado = FerramentasTopologicas3D.aplicarPincel(
                                            fisica, fisica.vertices[indice], raio, intensidade, pincel
                                        )
                                        val local = resultado.copy(vertices = resultado.vertices.map { v ->
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(
                                                v.x * 2f / peca.largura,
                                                v.y * 2f / peca.altura,
                                                v.z * 2f / peca.profundidade
                                            )
                                        })
                                        aoAplicar(
                                            MalhaPecaEditor.salvarNaPeca(peca, local),
                                            "Pincel $rotulo aplicado à região selecionada."
                                        )
                                        erro = null
                                    }.onFailure { erro = it.message ?: "Não foi possível aplicar o pincel." }
                                }
                            },
                            enabled = elementoSelecionado?.indiceVertice?.let { it in malha.vertices.indices } == true,
                            modifier = Modifier.weight(1f)
                        ) { Text(rotulo) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Inflar" to FerramentasTopologicas3D.Pincel.INFLAR,
                        "Achatar" to FerramentasTopologicas3D.Pincel.ACHATAR
                    ).forEach { (rotulo, pincel) ->
                        OutlinedButton(
                            onClick = {
                                val indice = elementoSelecionado?.indiceVertice
                                val raio = raioPincel.toFloatOrNull()
                                val intensidade = intensidadePincel.toFloatOrNull()
                                if (indice == null || indice !in malha.vertices.indices ||
                                    raio == null || intensidade == null ||
                                    !raio.isFinite() || raio <= 0f ||
                                    !intensidade.isFinite() || intensidade !in 0f..1f
                                ) {
                                    erro = "Selecione um vértice e informe raio e força válidos."
                                } else {
                                    runCatching {
                                        require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
                                            "As dimensões da peça precisam ser positivas."
                                        }
                                        val fisica = malha.copy(vertices = malha.vertices.map { v ->
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(
                                                v.x * peca.largura / 2f,
                                                v.y * peca.altura / 2f,
                                                v.z * peca.profundidade / 2f
                                            )
                                        })
                                        val resultado = FerramentasTopologicas3D.aplicarPincel(
                                            fisica, fisica.vertices[indice], raio, intensidade, pincel
                                        )
                                        val local = resultado.copy(vertices = resultado.vertices.map { v ->
                                            com.rplfeliciano.impressiona3d.models.Vertice3D(
                                                v.x * 2f / peca.largura,
                                                v.y * 2f / peca.altura,
                                                v.z * 2f / peca.profundidade
                                            )
                                        })
                                        aoAplicar(
                                            MalhaPecaEditor.salvarNaPeca(peca, local),
                                            "Pincel $rotulo aplicado à região selecionada."
                                        )
                                        erro = null
                                    }.onFailure { erro = it.message ?: "Não foi possível aplicar o pincel." }
                                }
                            },
                            enabled = elementoSelecionado?.indiceVertice?.let { it in malha.vertices.indices } == true,
                            modifier = Modifier.weight(1f)
                        ) { Text(rotulo) }
                    }
                }


                Text("Criar face usando três índices de vértice (começando em 1).", color = TopologiaSecundario, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = indiceFaceA, onValueChange = { indiceFaceA = it.filter(Char::isDigit) }, label = { Text("V1") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = indiceFaceB, onValueChange = { indiceFaceB = it.filter(Char::isDigit) }, label = { Text("V2") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = indiceFaceC, onValueChange = { indiceFaceC = it.filter(Char::isDigit) }, label = { Text("V3") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(
                    value = contornoVertices,
                    onValueChange = { contornoVertices = it.filter { ch -> ch.isDigit() || ch == ',' || ch == ' ' } },
                    label = { Text("Contorno ordenado: 1, 2, 3, 4...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedButton(
                    onClick = {
                        val tokens = contornoVertices.split(',')
                        val indices = tokens.mapNotNull { it.trim().toIntOrNull()?.minus(1) }
                        if (tokens.size < 3 || indices.size != tokens.size) {
                            erro = "Informe ao menos três índices válidos, separados por vírgulas."
                        } else {
                            runCatching {
                                val atualizada = FerramentasConstrucaoMalha.criarFacePorVertices(malha, indices)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Superfície criada a partir do contorno.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível criar a superfície." }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Criar superfície por contorno") }
                Button(
                    onClick = {
                        val a = indiceFaceA.toIntOrNull()?.minus(1)
                        val b = indiceFaceB.toIntOrNull()?.minus(1)
                        val c = indiceFaceC.toIntOrNull()?.minus(1)
                        if (a == null || b == null || c == null) {
                            erro = "Informe três índices de vértices válidos."
                        } else {
                            runCatching {
                                val atualizada = OperacoesMalha3D.criarFacePorVertices(malha, a, b, c)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face criada.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível criar a face." }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Criar face por vértices") }
            } else {
                Text(
                    "Desloque os dois extremos da aresta selecionada em milímetros, preservando sua conectividade.",
                    color = TopologiaSecundario,
                    fontSize = 10.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            val aresta = elementoSelecionado?.aresta
                            if (aresta == null) erro = "Selecione uma aresta para iniciar o loop."
                            else runCatching {
                                aoAlterarSelecaoMultipla(FerramentasTopologicas3D.selecionarLoopAresta(malha, aresta))
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível selecionar o loop." }
                        },
                        enabled = elementoSelecionado?.aresta != null,
                        modifier = Modifier.weight(1f)
                    ) { Text("Selecionar loop") }
                    OutlinedButton(
                        onClick = {
                            val aresta = elementoSelecionado?.aresta
                            if (aresta == null) erro = "Selecione uma aresta para iniciar o anel."
                            else runCatching {
                                aoAlterarSelecaoMultipla(FerramentasTopologicas3D.selecionarAnelAresta(malha, aresta))
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível selecionar o anel." }
                        },
                        enabled = elementoSelecionado?.aresta != null,
                        modifier = Modifier.weight(1f)
                    ) { Text("Selecionar anel") }
                }
                selecaoMultipla?.takeIf { it.arestas.isNotEmpty() }?.let { conjunto ->
                    Text("${conjunto.arestas.size} aresta(s) e ${conjunto.vertices.size} vértice(s) selecionados", color = TopologiaDestaque, fontSize = 10.sp)
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val atualizada = OperacoesMalha3D.dividirArestas(malha, conjunto.arestas)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Corte aplicado em ${conjunto.arestas.size} aresta(s).")
                                aoAlterarSelecaoMultipla(FerramentasTopologicas3D.Selecao())
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível dividir o conjunto de arestas." }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Dividir loop/anel selecionado") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = deslocamentoVerticeX,
                        onValueChange = { deslocamentoVerticeX = it.replace(',', '.') },
                        label = { Text("ΔX mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = deslocamentoVerticeY,
                        onValueChange = { deslocamentoVerticeY = it.replace(',', '.') },
                        label = { Text("ΔY mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = deslocamentoVerticeZ,
                        onValueChange = { deslocamentoVerticeZ = it.replace(',', '.') },
                        label = { Text("ΔZ mm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Button(
                    onClick = {
                        val aresta = elementoSelecionado?.aresta
                        val dx = deslocamentoVerticeX.toFloatOrNull()
                        val dy = deslocamentoVerticeY.toFloatOrNull()
                        val dz = deslocamentoVerticeZ.toFloatOrNull()
                        if (aresta == null || dx == null || dy == null || dz == null ||
                            !dx.isFinite() || !dy.isFinite() || !dz.isFinite()
                        ) {
                            erro = "Selecione uma aresta e informe deslocamentos válidos."
                        } else {
                            runCatching {
                                require(peca.largura > 0f && peca.altura > 0f && peca.profundidade > 0f) {
                                    "As dimensões da peça precisam ser positivas."
                                }
                                val atualizada = OperacoesMalha3D.deslocarAresta(
                                    malha, aresta,
                                    dx * 2f / peca.largura,
                                    dy * 2f / peca.altura,
                                    dz * 2f / peca.profundidade
                                )
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Aresta deslocada.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível mover a aresta." }
                        }
                    },
                    enabled = elementoSelecionado?.aresta?.let {
                        it.first in malha.vertices.indices && it.second in malha.vertices.indices
                    } == true,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Mover aresta selecionada") }
                Button(
                    onClick = {
                        val aresta = elementoSelecionado?.aresta
                        if (aresta == null) {
                            erro = "Selecione uma aresta no modelo."
                        } else {
                            runCatching {
                                val atualizada = OperacoesMalha3D.dividirAresta(malha, aresta)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Aresta dividida.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível dividir a aresta." }
                        }
                    },
                    enabled = elementoSelecionado?.aresta?.let {
                        it.first in malha.vertices.indices && it.second in malha.vertices.indices
                    } == true,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Dividir aresta") }

                OutlinedButton(
                    onClick = {
                        val aresta = elementoSelecionado?.aresta
                        if (aresta == null) {
                            erro = "Selecione uma aresta no modelo."
                        } else {
                            runCatching {
                                val atualizada = OperacoesMalha3D.colapsarAresta(malha, aresta)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Aresta colapsada no ponto médio.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível colapsar a aresta." }
                        }
                    },
                    enabled = elementoSelecionado?.aresta?.let {
                        it.first in malha.vertices.indices && it.second in malha.vertices.indices
                    } == true,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Colapsar aresta") }
            }
        }
    }
}
