package com.rplfeliciano.impressiona3d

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.rplfeliciano.impressiona3d.data.modelosProntosBiblioteca
import com.rplfeliciano.impressiona3d.editor.TransformadorGesto3D
import com.rplfeliciano.impressiona3d.editor.MalhaPecaEditor
import com.rplfeliciano.impressiona3d.editor.ModoSelecaoMalha
import com.rplfeliciano.impressiona3d.editor.ResultadoSelecaoMalha
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import com.rplfeliciano.impressiona3d.ui.PainelEsculturaDireta
import com.rplfeliciano.impressiona3d.ui.DialogCorteCircular3D
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.rplfeliciano.impressiona3d.editor.OperacaoBooleana3D
import com.rplfeliciano.impressiona3d.editor.OperacoesBooleanasProjeto
import com.rplfeliciano.impressiona3d.editor.OperacoesMalha3D
import com.rplfeliciano.impressiona3d.editor.FerramentasTopologicas3D

private val EditorFundo = Color(0xFF0A1019)
private val EditorCartao = Color(0xFF151F2D)
private val EditorDestaque = Color(0xFF43D8F2)
private val EditorTexto = Color(0xFFF2F6FC)
private val EditorSecundario = Color(0xFFA8B6C8)

@Composable
fun EditorIntegrado(
    projetoInicial: Projeto3D?,
    tipoInicial: String?,
    onVoltar: () -> Unit,
    onSalvar: (Projeto3D) -> Unit,
    onEditarEscultura: (Projeto3D, String) -> Unit,
    onImportarModelo: (Projeto3D) -> Unit,
    onCriarPelaFoto: (Projeto3D) -> Unit,
    mensagemImportacao: String? = null
) {
    val idProjeto = remember(projetoInicial, tipoInicial) {
        projetoInicial?.id ?: UUID.randomUUID().toString()
    }
    var nomeProjeto by remember(projetoInicial, tipoInicial) {
        mutableStateOf(projetoInicial?.nome ?: "Meu projeto")
    }
    var pecas by remember(projetoInicial, tipoInicial) {
        mutableStateOf(
            projetoInicial?.pecas?.toList()
                ?: tipoInicial?.let {
                    listOf(Peca3D(nome = it, tipo = it, largura = 20f, profundidade = 20f, altura = 20f))
                }.orEmpty()
        )
    }
    var selecionadaId by remember(projetoInicial, tipoInicial) {
        mutableStateOf(pecas.lastOrNull()?.id)
    }
    val historico = remember(projetoInicial, tipoInicial) { mutableStateListOf<List<Peca3D>>().apply { add(pecas.toList()) } }
    var indiceHistorico by remember(projetoInicial, tipoInicial) { mutableIntStateOf(0) }
    var gestoManipulacaoAtivo by remember { mutableStateOf(false) }
    var modo by remember { mutableStateOf("Selecionar") }
    var eixoGizmo by remember { mutableStateOf("X") }
    var mostrarAdicionar by remember { mutableStateOf(false) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var faceSelecionadaViewport by remember(selecionadaId) { mutableIntStateOf(-1) }
    var modoSelecaoMalha by remember { mutableStateOf(ModoSelecaoMalha.FACE) }
    var elementoSelecionadoViewport by remember(selecionadaId) { mutableStateOf<ResultadoSelecaoMalha?>(null) }
    var selecaoMultiplaMalha by remember(selecionadaId) { mutableStateOf<FerramentasTopologicas3D.Selecao?>(null) }
    var buscaBiblioteca by remember { mutableStateOf("") }
    var mostrarMenuBooleana by remember { mutableStateOf(false) }
    var mostrarCorteCircular by remember { mutableStateOf(false) }
    var secaoFerramentas by remember { mutableStateOf("Objetos") }
    var idPecaBooleana by remember(pecas, selecionadaId) { mutableStateOf(pecas.firstOrNull { it.id != selecionadaId && it.visivel && !it.bloqueada }?.id) }
    var booleanaEmAndamento by remember { mutableStateOf(false) }
    var mostrarGradeViewport by remember { mutableStateOf(true) }
    var mostrarEixosViewport by remember { mutableStateOf(true) }
    var mostrarWireframeViewport by remember { mutableStateOf(false) }
    var usarOrtograficaViewport by remember { mutableStateOf(false) }
    val escopoEditor = rememberCoroutineScope()
    val modelosBiblioteca = remember { modelosProntosBiblioteca() }
    val visualizadorRef = remember { mutableStateOf<Visualizador3D?>(null) }
    val visibilidadeAntesIsolar = remember(projetoInicial, tipoInicial) {
        mutableStateOf<Map<String, Boolean>?>(null)
    }

    val projetoAtual = remember(idProjeto, nomeProjeto, pecas) {
        Projeto3D(
            id = idProjeto,
            nome = nomeProjeto,
            pecas = pecas,
            fotoReferenciaUri = projetoInicial?.fotoReferenciaUri,
            fotosReferenciaUris = projetoInicial?.fotosReferenciaUris.orEmpty(),
            naBiblioteca = projetoInicial?.naBiblioteca ?: true,
            especificacao = projetoInicial?.especificacao.orEmpty()
        )
    }
    fun registrarPecas(novas: List<Peca3D>) {
        if (novas == pecas) return
        // Durante um arrasto, atualiza o viewport sem criar uma entrada por movimento.
        if (gestoManipulacaoAtivo) {
            pecas = novas
            return
        }
        while (historico.lastIndex > indiceHistorico) historico.removeAt(historico.lastIndex)
        historico.add(novas.toList())
        if (historico.size > 100) historico.removeAt(0)
        indiceHistorico = historico.lastIndex
        pecas = novas
    }

    fun iniciarGestoManipulacao() {
        if (!gestoManipulacaoAtivo) gestoManipulacaoAtivo = true
    }

    fun finalizarGestoManipulacao() {
        if (!gestoManipulacaoAtivo) return
        gestoManipulacaoAtivo = false
        val resultado = pecas.toList()
        if (historico.getOrNull(indiceHistorico) == resultado) return
        while (historico.lastIndex > indiceHistorico) historico.removeAt(historico.lastIndex)
        historico.add(resultado)
        if (historico.size > 100) historico.removeAt(0)
        indiceHistorico = historico.lastIndex
    }

    fun desfazer() {
        if (indiceHistorico > 0) {
            indiceHistorico--
            pecas = historico[indiceHistorico]
        }
    }

    fun refazer() {
        if (indiceHistorico < historico.lastIndex) {
            indiceHistorico++
            pecas = historico[indiceHistorico]
        }
    }

    val selecionada = pecas.firstOrNull { it.id == selecionadaId }

    fun executarBooleana(operacao: OperacaoBooleana3D) {
        val primeira = selecionada
        val segundaId = idPecaBooleana
        if (primeira == null || segundaId == null || booleanaEmAndamento) {
            mensagem = "Escolha dois objetos visíveis e desbloqueados."
            return
        }
        val projetoNoInicio = projetoAtual
        val pecasNoInicio = pecas.toList()
        val idsAntes = pecasNoInicio.map { it.id }.toSet()
        booleanaEmAndamento = true
        mensagem = "Calculando geometria. Isso pode levar alguns instantes..."
        escopoEditor.launch {
            try {
                val resultado = withContext(Dispatchers.Default) {
                    OperacoesBooleanasProjeto.executar(projetoNoInicio, primeira.id, segundaId, operacao)
                }
                if (pecas != pecasNoInicio) {
                    mensagem = "O projeto mudou durante o cálculo. O resultado foi descartado para proteger suas alterações. Execute a operação novamente."
                    return@launch
                }
                val novaPeca = resultado.pecas.firstOrNull { it.id !in idsAntes }
                registrarPecas(resultado.pecas)
                selecionadaId = novaPeca?.id
                mensagem = "Operação ${operacao.name.lowercase()} concluída. As duas peças foram substituídas pelo sólido resultante."
            } catch (falha: LinkageError) {
                mensagem = "O motor geométrico nativo não está disponível nesta instalação. Reinstale uma versão compilada com a biblioteca nativa. Detalhe: ${falha.message ?: falha.javaClass.simpleName}"
            } catch (falha: Exception) {
                mensagem = falha.message ?: "Não foi possível concluir a operação booleana."
            } finally {
                booleanaEmAndamento = false
            }
        }
    }

    fun atualizarPeca(atualizada: Peca3D) {
        val indice = pecas.indexOfFirst { it.id == atualizada.id }
        if (indice < 0) return
        if (pecas[indice].bloqueada) {
            mensagem = "Esta peça está bloqueada. Desbloqueie-a para editar."
            return
        }
        registrarPecas(pecas.toMutableList().also { it[indice] = atualizada })
        mensagem = null
    }

    fun adicionarObjeto(tipo: String) {
        if (pecas.size >= 100) {
            mensagem = "O projeto atingiu o limite de 100 objetos."
            return
        }
        val nova = Peca3D(
            nome = tipo,
            tipo = tipo,
            largura = 20f,
            profundidade = 20f,
            altura = 20f,
            x = (pecas.size % 4) * 24f
        )
        registrarPecas(pecas + nova)
        selecionadaId = nova.id
        modo = "Mover"
        mensagem = "$tipo adicionado ao projeto."
        mostrarAdicionar = false
    }

    Column(
        Modifier.fillMaxSize().background(EditorFundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onVoltar) { Text("← Voltar", color = EditorDestaque) }
            Text("EDITOR 3D", color = EditorDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { desfazer() }, enabled = indiceHistorico > 0) {
                    Text("↶", color = if (indiceHistorico > 0) EditorDestaque else EditorSecundario)
                }
                TextButton(onClick = { refazer() }, enabled = indiceHistorico < historico.lastIndex) {
                    Text("↷", color = if (indiceHistorico < historico.lastIndex) EditorDestaque else EditorSecundario)
                }
            }
            TextButton(
                onClick = {
                    if (nomeProjeto.isBlank()) {
                        mensagem = "Informe o nome do projeto."
                    } else if (pecas.isEmpty()) {
                        mensagem = "Adicione pelo menos um objeto."
                    } else {
                        onSalvar(projetoAtual)
                    }
                }
            ) { Text("Salvar", color = EditorDestaque, fontWeight = FontWeight.Bold) }
        }

        Text(
            "Desfazer/refazer: ${indiceHistorico + 1}/${historico.size} etapas • histórico desta sessão",
            color = EditorSecundario,
            fontSize = 9.sp
        )

        OutlinedTextField(
            value = nomeProjeto,
            onValueChange = { nomeProjeto = it },
            label = { Text("Nome do projeto") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = EditorTexto,
                unfocusedTextColor = EditorTexto,
                focusedBorderColor = EditorDestaque,
                unfocusedBorderColor = EditorSecundario
            )
        )

        // O viewport permanece montado enquanto os painéis e ferramentas mudam.
        Box(
            Modifier.fillMaxWidth().height(300.dp)
                .background(Color(0xFF101B2A), RoundedCornerShape(20.dp))
        ) {
            AndroidView(
                factory = { contexto ->
                    Visualizador3D(contexto).also { visualizadorRef.value = it }.apply {
                        definirProjeto(projetoAtual)
                        configurarGizmo(selecionadaId, modo, eixoGizmo)
                        configurarSelecaoDeMalha(modoSelecaoMalha) { id, elemento ->
                            if (id == selecionadaId) {
                                elementoSelecionadoViewport = elemento
                                faceSelecionadaViewport = elemento.indiceFace ?: -1
                            }
                        }
                        configurarManipulacao(
                            modo, eixoGizmo, selecionada?.bloqueada != false,
                            aoManipular = { eixo, deslocamento ->
                                val peca = pecas.firstOrNull { it.id == selecionadaId }
                                if (peca != null && !peca.bloqueada) {
                                    val atualizada = TransformadorGesto3D.aplicar(peca, modo, eixo, deslocamento)
                                    if (atualizada != peca) atualizarPeca(atualizada)
                                }
                            },
                            aoIniciar = { iniciarGestoManipulacao() },
                            aoFinalizar = { finalizarGestoManipulacao() }
                        )
                    }
                },
                update = {
                    visualizadorRef.value = it
                    it.definirProjeto(projetoAtual)
                    it.configurarGizmo(selecionadaId, modo, eixoGizmo)
                    it.configurarSelecaoDeMalha(modoSelecaoMalha) { id, elemento ->
                        if (id == selecionadaId) {
                            elementoSelecionadoViewport = elemento
                            faceSelecionadaViewport = elemento.indiceFace ?: -1
                        }
                    }
                    it.configurarManipulacao(
                        modo, eixoGizmo, selecionada?.bloqueada != false,
                        aoManipular = { eixo, deslocamento ->
                            val peca = pecas.firstOrNull { item -> item.id == selecionadaId }
                            if (peca != null && !peca.bloqueada) {
                                val atualizada = TransformadorGesto3D.aplicar(peca, modo, eixo, deslocamento)
                                if (atualizada != peca) atualizarPeca(atualizada)
                            }
                        },
                        aoIniciar = { iniciarGestoManipulacao() },
                        aoFinalizar = { finalizarGestoManipulacao() }
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                Modifier.align(Alignment.TopStart).padding(9.dp),
                color = Color(0xCC172536),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    if (modo == "Selecionar") "1 dedo: girar • 2 dedos: mover visão e pinça: zoom" else "Arraste no gizmo: $modo • 2 dedos: mover visão/zoom",
                    Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    color = EditorSecundario,
                    fontSize = 10.sp
                )
            }
            Surface(
                Modifier.align(Alignment.BottomEnd).padding(9.dp),
                color = Color(0xCC172536),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    "${pecas.count { it.visivel }} visível(is) / ${pecas.size} objeto(s)",
                    Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    color = EditorDestaque,
                    fontSize = 10.sp
                )
            }
        }


        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("VISTA", color = EditorDestaque, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            listOf("Frente", "Trás", "Direita", "Esquerda", "Topo", "Base", "Isométrica").forEach { vista ->
                TextButton(
                    onClick = { visualizadorRef.value?.definirVisaoCamera(vista) },
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(vista, color = EditorTexto, fontSize = 10.sp)
                }
            }
            TextButton(
                onClick = { visualizadorRef.value?.ajustarZoomCamera(1.2f) },
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp)
            ) { Text("＋ Zoom", color = EditorTexto, fontSize = 10.sp) }
            TextButton(
                onClick = { visualizadorRef.value?.ajustarZoomCamera(1f / 1.2f) },
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp)
            ) { Text("− Zoom", color = EditorTexto, fontSize = 10.sp) }
            TextButton(
                onClick = { visualizadorRef.value?.definirVisaoCamera("Perspectiva") },
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp)
            ) { Text("↺ Reset", color = EditorDestaque, fontSize = 10.sp) }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("EXIBIÇÃO", color = EditorDestaque, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            FilterChip(
                selected = mostrarGradeViewport,
                onClick = {
                    mostrarGradeViewport = !mostrarGradeViewport
                    visualizadorRef.value?.configurarExibicao(mostrarGradeViewport, mostrarEixosViewport, mostrarWireframeViewport)
                },
                label = { Text("Grade") }
            )
            FilterChip(
                selected = mostrarEixosViewport,
                onClick = {
                    mostrarEixosViewport = !mostrarEixosViewport
                    visualizadorRef.value?.configurarExibicao(mostrarGradeViewport, mostrarEixosViewport, mostrarWireframeViewport)
                },
                label = { Text("Eixos") }
            )
            FilterChip(
                selected = mostrarWireframeViewport,
                onClick = {
                    mostrarWireframeViewport = !mostrarWireframeViewport
                    visualizadorRef.value?.configurarExibicao(mostrarGradeViewport, mostrarEixosViewport, mostrarWireframeViewport)
                },
                label = { Text("Wireframe") }
            )
            FilterChip(
                selected = usarOrtograficaViewport,
                onClick = {
                    usarOrtograficaViewport = !usarOrtograficaViewport
                    visualizadorRef.value?.definirProjecaoOrtografica(usarOrtograficaViewport)
                },
                label = { Text("Ortográfica") }
            )
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Objetos", "Transformar", "Malha", "Esculpir", "Cortes", "Importar").forEach { secao ->
                FilterChip(
                    selected = secaoFerramentas == secao,
                    onClick = { secaoFerramentas = secao },
                    label = { Text(secao) }
                )
            }
        }

        if (secaoFerramentas == "Transformar") {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Selecionar", "Mover", "Girar", "Escalar").forEach { ferramenta ->
                FilterChip(
                    selected = modo == ferramenta,
                    onClick = { modo = ferramenta },
                    label = { Text(ferramenta) }
                )
            }
            Button(onClick = { secaoFerramentas = "Esculpir" }, enabled = selecionada != null && !selecionada.bloqueada) {
                Text("Esculpir")
            }
            Button(onClick = { mostrarAdicionar = true }) { Text("＋ Adicionar") }
        }
        if (modo != "Selecionar") {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Eixo:", color = EditorSecundario, fontSize = 11.sp)
                listOf("X", "Y", "Z").forEach { eixo ->
                    FilterChip(
                        selected = eixoGizmo == eixo,
                        onClick = { eixoGizmo = eixo },
                        enabled = selecionada != null && !selecionada.bloqueada,
                        label = { Text(eixo) }
                    )
                }
                Text(
                    when (modo) {
                        "Mover" -> "Arraste para mover"
                        "Girar" -> "Arraste para girar"
                        else -> "Arraste para escalar"
                    },
                    color = EditorSecundario,
                    fontSize = 10.sp
                )
            }
        }
        }
        }

        if (secaoFerramentas == "Objetos") {
        Card(
            colors = CardDefaults.cardColors(containerColor = EditorCartao),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("OBJETOS DO PROJETO", color = EditorDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("${pecas.size}/100", color = EditorSecundario, fontSize = 10.sp)
                }
                Button(
                    onClick = { mostrarAdicionar = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("＋ Adicionar objeto") }
                if (pecas.isEmpty()) {
                    Text("Adicione um objeto para começar a modelar.", color = EditorSecundario, fontSize = 12.sp)
                }
                pecas.forEach { peca ->
                    Row(
                        Modifier.fillMaxWidth()
                            .background(
                                if (peca.id == selecionadaId) Color(0xFF28465C) else Color(0xFF111D2B),
                                RoundedCornerShape(11.dp)
                            )
                            .clickable { selecionadaId = peca.id }
                            .padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(peca.nome, color = EditorTexto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("${peca.tipo} • ${peca.largura.toInt()} × ${peca.profundidade.toInt()} × ${peca.altura.toInt()} mm", color = EditorSecundario, fontSize = 9.sp)
                        }
                        TextButton(onClick = {
                            registrarPecas(pecas.map { atual ->
                                if (atual.id == peca.id) atual.copy(visivel = !atual.visivel) else atual
                            })
                        }) {
                            Text(if (peca.visivel) "Ocultar" else "Exibir", fontSize = 10.sp, color = EditorDestaque)
                        }
                        TextButton(onClick = {
                            registrarPecas(pecas.map { atual ->
                                if (atual.id == peca.id) atual.copy(bloqueada = !atual.bloqueada) else atual
                            })
                        }) {
                            Text(if (peca.bloqueada) "🔒" else "🔓", fontSize = 12.sp)
                        }
                    }
                }
            }
        }


        if (selecionada != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (visibilidadeAntesIsolar.value == null) {
                            visibilidadeAntesIsolar.value = pecas.associate { it.id to it.visivel }
                        }
                        registrarPecas(pecas.map { peca ->
                            peca.copy(visivel = peca.id == selecionada.id)
                        })
                        mensagem = "Objeto isolado. A visibilidade anterior foi guardada."
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Isolar selecionado") }
                OutlinedButton(
                    onClick = {
                        val anterior = visibilidadeAntesIsolar.value
                        registrarPecas(pecas.map { peca ->
                            peca.copy(visivel = anterior?.get(peca.id) ?: peca.visivel)
                        })
                        visibilidadeAntesIsolar.value = null
                        mensagem = "Visibilidade anterior restaurada."
                    },
                    enabled = visibilidadeAntesIsolar.value != null,
                    modifier = Modifier.weight(1f)
                ) { Text("Restaurar visibilidade") }
            }
        }

        }

        if (secaoFerramentas == "Transformar" && selecionada != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = EditorCartao),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("PROPRIEDADES • ${selecionada.nome}", color = EditorDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    if (selecionada.bloqueada) {
                        Text("Peça bloqueada. Desbloqueie-a na lista para alterar suas propriedades.", color = EditorSecundario, fontSize = 11.sp)
                    } else {
                        when (modo) {
                            "Mover" -> {
                                Text("Posição (mm)", color = EditorTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                LinhaCampos(
                                    listOf("X" to selecionada.x, "Y" to selecionada.y, "Z" to selecionada.z)
                                ) { eixo, valor ->
                                    atualizarPeca(when (eixo) {
                                        "X" -> selecionada.copy(x = valor)
                                        "Y" -> selecionada.copy(y = valor)
                                        else -> selecionada.copy(z = valor)
                                    })
                                }
                            }
                            "Girar" -> {
                                Text("Rotação (graus)", color = EditorTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                LinhaCampos(
                                    listOf("X" to selecionada.rotacaoX, "Y" to selecionada.rotacaoY, "Z" to selecionada.rotacaoZ)
                                ) { eixo, valor ->
                                    atualizarPeca(when (eixo) {
                                        "X" -> selecionada.copy(rotacaoX = valor)
                                        "Y" -> selecionada.copy(rotacaoY = valor)
                                        else -> selecionada.copy(rotacaoZ = valor)
                                    })
                                }
                            }
                            "Escalar" -> {
                                Text("Dimensões (mm)", color = EditorTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                LinhaCampos(
                                    listOf("Largura" to selecionada.largura, "Profundidade" to selecionada.profundidade, "Altura" to selecionada.altura)
                                ) { eixo, valor ->
                                    if (valor > 0f && valor <= 500f) {
                                        atualizarPeca(when (eixo) {
                                            "Largura" -> selecionada.copy(largura = valor)
                                            "Profundidade" -> selecionada.copy(profundidade = valor)
                                            else -> selecionada.copy(altura = valor)
                                        })
                                    } else mensagem = "As dimensões devem ficar entre 0 e 500 mm."
                                }
                            }
                            else -> Text("Selecione uma ferramenta para editar posição, rotação ou dimensões.", color = EditorSecundario, fontSize = 11.sp)
                        }
                        OutlinedTextField(
                            value = selecionada.nome,
                            onValueChange = { novoNome -> atualizarPeca(selecionada.copy(nome = novoNome)) },
                            label = { Text("Nome da peça") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (pecas.size < 100) {
                                        val copia = selecionada.copy(id = UUID.randomUUID().toString(), nome = "${selecionada.nome} (cópia)", x = selecionada.x + 10f)
                                        registrarPecas(pecas + copia)
                                        selecionadaId = copia.id
                                    } else mensagem = "O projeto atingiu o limite de 100 objetos."
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Duplicar") }
                            OutlinedButton(
                                onClick = {
                                    registrarPecas(pecas.filterNot { it.id == selecionada.id })
                                    selecionadaId = pecas.firstOrNull()?.id
                                },
                                enabled = !selecionada.bloqueada,
                                modifier = Modifier.weight(1f)
                            ) { Text("Excluir") }
                        }
                    }
                }
            }
        }

        if (secaoFerramentas == "Malha" && selecionada != null && !selecionada.bloqueada) {
            var diagnosticoMalha by remember(selecionada.id) { mutableStateOf<List<String>>(emptyList()) }
            Card(
                colors = CardDefaults.cardColors(containerColor = EditorCartao),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("EDIÇÃO DE MALHA", color = EditorDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            if (selecionada.malhaPersonalizada == null) "Forma paramétrica" else "Malha personalizada",
                            color = EditorSecundario,
                            fontSize = 9.sp
                        )
                    }
                    Text(
                        "Converta a forma em geometria editável e refine a superfície. Cada operação entra no histórico de desfazer/refazer.",
                        color = EditorSecundario,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        OutlinedButton(
                            onClick = {
                                val malha = MalhaPecaEditor.obterMalha(selecionada)
                                atualizarPeca(MalhaPecaEditor.salvarNaPeca(selecionada, malha))
                                diagnosticoMalha = emptyList()
                                mensagem = "Forma convertida em malha editável."
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (selecionada.malhaPersonalizada == null) "Converter em malha" else "Recriar malha", fontSize = 10.sp) }
                        OutlinedButton(
                            onClick = {
                                val malha = MalhaPecaEditor.subdividirTodas(MalhaPecaEditor.obterMalha(selecionada))
                                atualizarPeca(MalhaPecaEditor.salvarNaPeca(selecionada, malha))
                                diagnosticoMalha = emptyList()
                                mensagem = "Superfície subdividida. Os pontos médios das arestas foram compartilhados."
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Subdividir", fontSize = 10.sp) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        OutlinedButton(
                            onClick = {
                                val malha = MalhaPecaEditor.suavizar(MalhaPecaEditor.obterMalha(selecionada))
                                atualizarPeca(MalhaPecaEditor.salvarNaPeca(selecionada, malha))
                                diagnosticoMalha = emptyList()
                                mensagem = "Suavização aplicada à malha."
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Suavizar", fontSize = 10.sp) }
                        OutlinedButton(
                            onClick = {
                                val malha = MalhaPecaEditor.inverterNormais(MalhaPecaEditor.obterMalha(selecionada))
                                atualizarPeca(MalhaPecaEditor.salvarNaPeca(selecionada, malha))
                                diagnosticoMalha = emptyList()
                                mensagem = "Orientação das faces invertida."
                            },
                            modifier = Modifier.weight(1f)

                        ) { Text("Inverter faces", fontSize = 10.sp) }
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val original = MalhaPecaEditor.obterMalha(selecionada)
                                val corrigida = MalhaPecaEditor.corrigirOrientacaoGlobal(original)
                                when {
                                    corrigida == null -> {
                                        mensagem = "Correção automática indisponível: a malha precisa ser fechada, manifold e ter orientação consistente."
                                    }
                                    corrigida == original -> {
                                        mensagem = "A orientação global já está positiva. Nenhuma alteração foi necessária."
                                    }
                                    else -> {
                                        atualizarPeca(MalhaPecaEditor.salvarNaPeca(selecionada, corrigida))
                                        diagnosticoMalha = emptyList()
                                        mensagem = "Orientação global corrigida: normais externas restauradas."
                                    }
                                }
                            }.onFailure {
                                mensagem = it.message ?: "Não foi possível corrigir a orientação."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Corrigir orientação externa automaticamente") }
                    Text("ESPELHAR GEOMETRIA", color = EditorDestaque, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Reflete a malha pelo plano central do objeto e corrige a orientação das faces.",
                        color = EditorSecundario,
                        fontSize = 9.sp
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "X" to OperacoesMalha3D.Eixo.X,
                            "Y" to OperacoesMalha3D.Eixo.Y,
                            "Z" to OperacoesMalha3D.Eixo.Z
                        ).forEach { (rotulo, eixo) ->
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val malha = OperacoesMalha3D.espelharMalha(
                                            MalhaPecaEditor.obterMalha(selecionada), eixo
                                        )
                                        atualizarPeca(MalhaPecaEditor.salvarNaPeca(selecionada, malha))
                                        diagnosticoMalha = emptyList()
                                        mensagem = "Geometria espelhada no eixo $rotulo."
                                    }.onFailure {
                                        mensagem = it.message ?: "Não foi possível espelhar a geometria."
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Espelhar $rotulo", fontSize = 10.sp) }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val malhaAtual = MalhaPecaEditor.obterMalha(selecionada)
                                val componentes = FerramentasTopologicas3D.separarComponentesConectados(malhaAtual)
                                if (componentes.size <= 1) {
                                    mensagem = "A malha possui apenas um componente conectado."
                                } else if (pecas.size + componentes.size - 1 > 100) {
                                    mensagem = "A separação ultrapassaria o limite de 100 objetos."
                                } else {
                                    val principal = MalhaPecaEditor.salvarNaPeca(selecionada, componentes.first())
                                    val novas = componentes.drop(1).mapIndexed { indice, componente ->
                                        val dados = MalhaPecaEditor.salvarNaPeca(selecionada, componente)
                                        selecionada.copy(
                                            id = UUID.randomUUID().toString(),
                                            nome = "${selecionada.nome} - Parte ${indice + 2}",
                                            malhaPersonalizada = dados.malhaPersonalizada
                                        )
                                    }
                                    registrarPecas(pecas.map { if (it.id == selecionada.id) principal else it } + novas)
                                    mensagem = "${componentes.size} componentes separados em objetos independentes."
                                }
                            }.onFailure { mensagem = it.message ?: "Não foi possível separar os componentes." }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Separar componentes desconectados") }

                    OutlinedButton(
                        onClick = {
                            diagnosticoMalha = MalhaPecaEditor.diagnosticar(MalhaPecaEditor.obterMalha(selecionada))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Analisar integridade da malha") }
                    if (diagnosticoMalha.isNotEmpty()) {
                        Column(
                            Modifier.fillMaxWidth().background(Color(0xFF111D2B), RoundedCornerShape(10.dp)).padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("RESULTADO DA ANÁLISE", color = EditorDestaque, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            diagnosticoMalha.forEach { item ->
                                Text("• $item", color = EditorTexto, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        if (secaoFerramentas == "Esculpir" && selecionada != null && !selecionada.bloqueada) {
            PainelEsculturaDireta(
                peca = selecionada,
                onSalvar = { atualizada ->
                    atualizarPeca(atualizada)
                    mensagem = "Escultura aplicada e salva na peça selecionada."
                }
            )
        }

        if (secaoFerramentas == "Malha" && selecionada != null && !selecionada.bloqueada) {
            PainelEdicaoTopologica(
                peca = selecionada,
                faceSelecionadaViewport = faceSelecionadaViewport,
                modoSelecao = modoSelecaoMalha,
                elementoSelecionado = elementoSelecionadoViewport,
                selecaoMultipla = selecaoMultiplaMalha,
                aoAlterarSelecaoMultipla = { selecaoMultiplaMalha = it; mensagem = "Conjunto selecionado: ${it.arestas.size} aresta(s), ${it.vertices.size} vértice(s)." },
                aoAlterarModoSelecao = { modoSelecaoMalha = it; elementoSelecionadoViewport = null; selecaoMultiplaMalha = null; faceSelecionadaViewport = -1 },
                aoAplicar = { atualizada, texto ->
                    atualizarPeca(atualizada)
                    // Operações topológicas podem mudar os índices. Limpa a seleção antiga.
                    elementoSelecionadoViewport = null
                    selecaoMultiplaMalha = null
                    faceSelecionadaViewport = -1
                    mensagem = texto
                }
            )
        }

        if (secaoFerramentas == "Cortes" && selecionada != null && !selecionada.bloqueada) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EditorCartao),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CORTE CIRCULAR", color = EditorDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Crie um furo cego com fundo fechado ou um furo passante usando um cilindro de corte real.", color = EditorSecundario, fontSize = 10.sp)
                    Button(
                        onClick = { mostrarCorteCircular = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EditorDestaque)
                    ) { Text("＋ Configurar corte circular", color = EditorFundo, fontWeight = FontWeight.Bold) }
                }
            }
        }

        if (secaoFerramentas == "Cortes" && selecionada != null && pecas.count { it.id != selecionada.id && it.visivel && !it.bloqueada } > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EditorCartao),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("OPERAÇÕES BOOLEANAS", color = EditorDestaque, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Combine sólidos fechados para criar uma nova geometria.", color = EditorSecundario, fontSize = 10.sp)
                    Box {
                        OutlinedButton(
                            onClick = { mostrarMenuBooleana = true },
                            enabled = !booleanaEmAndamento,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(pecas.firstOrNull { it.id == idPecaBooleana }?.nome ?: "Escolher segundo objeto")
                        }
                        DropdownMenu(expanded = mostrarMenuBooleana, onDismissRequest = { mostrarMenuBooleana = false }) {
                            pecas.filter { it.id != selecionada.id && it.visivel && !it.bloqueada }.forEach { peca ->
                                DropdownMenuItem(
                                    text = { Text(peca.nome) },
                                    onClick = { idPecaBooleana = peca.id; mostrarMenuBooleana = false }
                                )
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { executarBooleana(OperacaoBooleana3D.UNIAO) }, enabled = !booleanaEmAndamento && idPecaBooleana != null, modifier = Modifier.weight(1f)) { Text("União") }
                        OutlinedButton(onClick = { executarBooleana(OperacaoBooleana3D.DIFERENCA) }, enabled = !booleanaEmAndamento && idPecaBooleana != null, modifier = Modifier.weight(1f)) { Text("Diferença") }
                        OutlinedButton(onClick = { executarBooleana(OperacaoBooleana3D.INTERSECAO) }, enabled = !booleanaEmAndamento && idPecaBooleana != null, modifier = Modifier.weight(1f)) { Text("Interseção") }
                    }
                    if (booleanaEmAndamento) {
                        LinearProgressIndicator(Modifier.fillMaxWidth(), color = EditorDestaque)
                    }
                }
            }
        }

        if (secaoFerramentas == "Importar") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onImportarModelo(projetoAtual) }, modifier = Modifier.weight(1f)) { Text("Importar modelo") }
                OutlinedButton(onClick = { onCriarPelaFoto(projetoAtual) }, modifier = Modifier.weight(1f)) { Text("Criar pela foto") }
            }
        }

        mensagemImportacao?.let { Text(it, color = EditorDestaque, fontSize = 11.sp) }
        mensagem?.let { Text(it, color = EditorDestaque, fontSize = 11.sp) }
        Text(
            "O editor integrado reúne modelagem por objetos, seleção topológica, operações booleanas, escultura, importação e preparação para impressão. Recursos que dependem de validação externa, como fatiamento real, são identificados como recomendações.",
            color = EditorSecundario,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    }

    if (mostrarAdicionar) {
        AlertDialog(
            onDismissRequest = { mostrarAdicionar = false },
            title = { Text("Adicionar objeto ao projeto") },
            text = {
                Column(
                    Modifier.heightIn(max = 470.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Formas básicas", color = EditorDestaque, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Escolha uma forma ou um modelo pronto para inserir no projeto atual.", fontSize = 12.sp)
                    listOf("Cubo", "Cilindro").forEach { tipo ->
                        OutlinedButton(onClick = { adicionarObjeto(tipo) }, modifier = Modifier.fillMaxWidth()) {
                            Text("＋ $tipo")
                        }
                    }
                    Divider(color = EditorSecundario.copy(alpha = 0.25f))
                    Text("Biblioteca de modelos", color = EditorDestaque, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = buscaBiblioteca,
                        onValueChange = { buscaBiblioteca = it },
                        label = { Text("Buscar modelo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    modelosBiblioteca.filter {
                        it.nome.contains(buscaBiblioteca, ignoreCase = true) ||
                            it.categoria.contains(buscaBiblioteca, ignoreCase = true)
                    }.forEach { modelo ->
                        OutlinedButton(
                            onClick = {
                                val vagas = (100 - pecas.size).coerceAtLeast(0)
                                val novas = modelo.projeto.pecas.take(vagas).map { peca ->
                                    peca.copy(id = UUID.randomUUID().toString())
                                }
                                if (novas.isNotEmpty()) {
                                    registrarPecas(pecas + novas)
                                    selecionadaId = novas.last().id
                                    mensagem = "${modelo.nome} adicionado ao projeto."
                                } else {
                                    mensagem = "Não há espaço para adicionar esse modelo. O limite é 100 objetos."
                                }
                                mostrarAdicionar = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                                Text("${modelo.simbolo}  ${modelo.nome}", fontWeight = FontWeight.SemiBold)
                                Text("${modelo.categoria} • ${modelo.projeto.pecas.size} peça(s)", fontSize = 10.sp, color = EditorSecundario)
                            }
                        }
                    }
                    Divider(color = EditorSecundario.copy(alpha = 0.25f))
                    OutlinedButton(
                        onClick = {
                            mostrarAdicionar = false
                            onImportarModelo(projetoAtual)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Importar STL, OBJ ou 3MF") }
                    OutlinedButton(
                        onClick = {
                            mostrarAdicionar = false
                            onCriarPelaFoto(projetoAtual)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Criar objeto por fotografia") }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarAdicionar = false }) { Text("Fechar") }
            }
        )
    }

    if (mostrarCorteCircular && selecionada != null) {
        DialogCorteCircular3D(
            peca = selecionada,
            onFechar = { mostrarCorteCircular = false },
            onAplicar = { atualizada ->
                atualizarPeca(atualizada)
                mensagem = "Corte circular aplicado. A malha da peça foi atualizada."
            }
        )
    }
}

@Composable
private fun LinhaCampos(
    campos: List<Pair<String, Float>>,
    onAlterar: (String, Float) -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        campos.forEach { (rotulo, valor) ->
            OutlinedTextField(
                value = valor.toString(),
                onValueChange = { texto -> texto.replace(',', '.').toFloatOrNull()?.let { onAlterar(rotulo, it) } },
                label = { Text(rotulo, fontSize = 10.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
    }
}
