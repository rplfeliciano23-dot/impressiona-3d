
package com.rplfeliciano.impressiona3d

import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rplfeliciano.impressiona3d.camera.AnguloReferencia
import com.rplfeliciano.impressiona3d.camera.CameraXCapturaGuiada
import com.rplfeliciano.impressiona3d.camera.LIMITE_FOTOS_DIGITALIZACAO
import com.rplfeliciano.impressiona3d.models.ConversorSilhuetaFoto
import com.rplfeliciano.impressiona3d.models.ReconstrutorCascaVisual
import com.rplfeliciano.impressiona3d.data.CofreConfiguracaoIA
import com.rplfeliciano.impressiona3d.editor.ConfiguracaoIA
import com.rplfeliciano.impressiona3d.ui.TelaAssistenteEspecificacao
import com.rplfeliciano.impressiona3d.ui.TelaConfiguracoes
import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.rplfeliciano.impressiona3d.importacao.importarModelo3D
import com.rplfeliciano.impressiona3d.editor.AssistenteImpressaoDialog
import com.rplfeliciano.impressiona3d.editor.CalculoRotacaoGizmo
import com.rplfeliciano.impressiona3d.editor.PanCamera3D
import com.rplfeliciano.impressiona3d.editor.MalhaPecaEditor
import com.rplfeliciano.impressiona3d.editor.SeletorMalha3D
import com.rplfeliciano.impressiona3d.editor.ModoSelecaoMalha
import com.rplfeliciano.impressiona3d.editor.RaioSelecao3D
import com.rplfeliciano.impressiona3d.editor.ResultadoSelecaoMalha
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import com.rplfeliciano.impressiona3d.editor.decodificarFotoParaRelevo
import com.rplfeliciano.impressiona3d.editor.importarFotoReferencia
import com.rplfeliciano.impressiona3d.editor.removerFundoDaFoto
import com.rplfeliciano.impressiona3d.editor.ControladorEscultura
import com.rplfeliciano.impressiona3d.editor.TipoPincelEscultura
import com.rplfeliciano.impressiona3d.models.FabricaMalhasEscultura
import com.rplfeliciano.impressiona3d.models.GeradorRelevoFoto
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import com.rplfeliciano.impressiona3d.data.carregarProjetos
import com.rplfeliciano.impressiona3d.data.salvarProjetos
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.rendering.VisualizadorEscultura3D
import com.rplfeliciano.impressiona3d.ui.AberturaImpressiona3D
import com.rplfeliciano.impressiona3d.ui.TelaInicial
import com.rplfeliciano.impressiona3d.ui.TelaBiblioteca
import com.rplfeliciano.impressiona3d.ui.TelaEscultura
import com.rplfeliciano.impressiona3d.ui.MiniaturaFotoReferencia
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val Fundo = Color(0xFF0A1019)
private val Cartao = Color(0xFF151F2D)
private val Destaque = Color(0xFF43D8F2)
private val Laranja = Color(0xFFFFA34D)
private val Texto = Color(0xFFF2F6FC)
private val Secundario = Color(0xFFA8B6C8)

@Composable
private fun Campo(
    titulo: String,
    valor: String,
    teclado: KeyboardType = KeyboardType.Decimal,
    alterar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alterar,
        label = { Text(titulo) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado)
    )
}

@Composable
private fun Voltar(acao: () -> Unit) {
    TextButton(onClick = acao) {
        Text("← Voltar", color = Destaque)
    }
}

/* ÁREA DE ESCULTURA DIGITAL */

@Composable
private fun ControleRotacao(
    eixo: String,
    valor: Float,
    onAlterar: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(eixo, color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(
                "${"%.0f".format(valor)}°",
                color = Destaque,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        listOf(-15f, -5f, 5f, 15f).forEach { passo ->
            OutlinedButton(
                onClick = { onAlterar(valor + passo) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(if (passo > 0) "+${passo.toInt()}" else passo.toInt().toString())
            }
        }
    }
}

@Composable
private fun ControleEixo(
    eixo: String,
    valor: Float,
    onAlterar: (Float) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            "$eixo: ${"%.2f".format(valor)} mm",
            color = Texto,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        listOf(
            listOf(-10f, -1f, -0.1f),
            listOf(0.1f, 1f, 10f)
        ).forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                linha.forEach { passo ->
                    OutlinedButton(
                        onClick = { onAlterar(valor + passo) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 5.dp)
                    ) {
                        val rotulo = when (passo) {
                            -0.1f -> "−0,1"
                            0.1f -> "+0,1"
                            else -> if (passo > 0f) "+${passo.toInt()}" else passo.toInt().toString()
                        }
                        Text(rotulo, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun criarMalhaTubo(
    largura: Float = 20f,
    profundidade: Float = 20f,
    diametroFuroMm: Float = 4.4f
): DadosMalha3D {
    val vertices = mutableListOf<Float>()
    val indices = mutableListOf<Int>()

    fun ponto(x: Float, y: Float, z: Float): Int {
        val indice = vertices.size / 3
        vertices.add(x)
        vertices.add(y)
        vertices.add(z)
        return indice
    }

    fun face(a: Int, b: Int, c: Int, d: Int) {
        indices.addAll(listOf(a, b, c, a, c, d))
    }

    val segmentos = 64
    val raioExterno = 1f
    val raioInternoX = (diametroFuroMm / largura).coerceIn(0.01f, 0.98f)
    val raioInternoZ = (diametroFuroMm / profundidade).coerceIn(0.01f, 0.98f)

    for (i in 0 until segmentos) {
        val a1 = (2.0 * Math.PI * i / segmentos).toFloat()
        val a2 = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()
        val c1 = kotlin.math.cos(a1)
        val s1 = kotlin.math.sin(a1)
        val c2 = kotlin.math.cos(a2)
        val s2 = kotlin.math.sin(a2)

        val externoBase1 = ponto(raioExterno * c1, -0.5f, raioExterno * s1)
        val externoTopo1 = ponto(raioExterno * c1, 0.5f, raioExterno * s1)
        val externoTopo2 = ponto(raioExterno * c2, 0.5f, raioExterno * s2)
        val externoBase2 = ponto(raioExterno * c2, -0.5f, raioExterno * s2)
        face(externoBase1, externoTopo1, externoTopo2, externoBase2)

        val internoBase1 = ponto(raioInternoX * c1, -0.5f, raioInternoZ * s1)
        val internoBase2 = ponto(raioInternoX * c2, -0.5f, raioInternoZ * s2)
        val internoTopo2 = ponto(raioInternoX * c2, 0.5f, raioInternoZ * s2)
        val internoTopo1 = ponto(raioInternoX * c1, 0.5f, raioInternoZ * s1)
        face(internoBase1, internoBase2, internoTopo2, internoTopo1)

        val anelTopoExterno1 = ponto(raioExterno * c1, 0.5f, raioExterno * s1)
        val anelTopoInterno1 = ponto(raioInternoX * c1, 0.5f, raioInternoZ * s1)
        val anelTopoInterno2 = ponto(raioInternoX * c2, 0.5f, raioInternoZ * s2)
        val anelTopoExterno2 = ponto(raioExterno * c2, 0.5f, raioExterno * s2)
        face(anelTopoExterno1, anelTopoInterno1, anelTopoInterno2, anelTopoExterno2)

        val anelBaseExterno1 = ponto(raioExterno * c1, -0.5f, raioExterno * s1)
        val anelBaseExterno2 = ponto(raioExterno * c2, -0.5f, raioExterno * s2)
        val anelBaseInterno2 = ponto(raioInternoX * c2, -0.5f, raioInternoZ * s2)
        val anelBaseInterno1 = ponto(raioInternoX * c1, -0.5f, raioInternoZ * s1)
        face(anelBaseExterno1, anelBaseExterno2, anelBaseInterno2, anelBaseInterno1)
    }

    return DadosMalha3D(vertices, indices)
}

@Composable
fun TelaCriacao(
    projetoInicial: Projeto3D?,
    tipoInicial: String?,
    onVoltar: () -> Unit,
    onSalvar: (Projeto3D) -> Unit
) {
    val contexto = LocalContext.current
    var nome by remember(projetoInicial?.id) {
        mutableStateOf(projetoInicial?.nome ?: "Meu projeto")
    }
    var fotoReferenciaUri by remember(projetoInicial?.id) {
        mutableStateOf(projetoInicial?.fotoReferenciaUri)
    }
    val fotosReferencia = remember(projetoInicial?.id) {
        mutableStateListOf<String>().apply {
            val salvas = projetoInicial?.fotosReferenciaUris.orEmpty()
            if (salvas.isNotEmpty()) addAll(salvas)
            else projetoInicial?.fotoReferenciaUri?.let { add(it) }
        }
    }
    val fotosSegmentadas = remember(projetoInicial?.id) {
        mutableStateListOf<String>().apply {
            addAll(projetoInicial?.fotosReferenciaUris.orEmpty().filter { it.contains("objeto_sem_fundo_") })
        }
    }
    var erro by remember { mutableStateOf<String?>(null) }
    var importandoFotos by remember { mutableStateOf(false) }
    var cameraIntegradaAberta by remember { mutableStateOf(false) }
    val chaveSessaoCaptura = remember(projetoInicial?.id) { projetoInicial?.id ?: UUID.randomUUID().toString() }
    val escopo = rememberCoroutineScope()
    var uriFotoCapturada by remember { mutableStateOf<Uri?>(null) }
    val tirarFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { sucesso ->
        val uri = uriFotoCapturada
        if (sucesso && uri != null) {
            if (fotosReferencia.size < LIMITE_FOTOS_DIGITALIZACAO) {
                if (uri.toString() !in fotosReferencia) {
                    fotosReferencia.add(uri.toString())
                }
                fotoReferenciaUri = fotosReferencia.firstOrNull()
                erro = null
            } else {
                contexto.contentResolver.delete(uri, null, null)
                erro = "Limite de $LIMITE_FOTOS_DIGITALIZACAO fotos por projeto atingido."
            }
        } else if (uri != null) {
            contexto.contentResolver.delete(uri, null, null)
        }
        uriFotoCapturada = null
    }

    fun abrirCamera() {
        if (fotosReferencia.size >= LIMITE_FOTOS_DIGITALIZACAO) {
            erro = "Limite de $LIMITE_FOTOS_DIGITALIZACAO fotos por projeto atingido."
            return
        }
        runCatching {
            val pasta = File(contexto.filesDir, "referencias").apply { mkdirs() }
            val arquivo = File.createTempFile("foto_referencia_", ".jpg", pasta)
            FileProvider.getUriForFile(
                contexto,
                "${contexto.packageName}.fileprovider",
                arquivo
            )
        }.onSuccess { uri ->
            uriFotoCapturada = uri
            tirarFoto.launch(uri)
        }.onFailure { falha ->
            erro = "Não foi possível abrir a câmera: ${falha.message ?: "verifique o aplicativo de câmera do aparelho"}"
        }
    }

    val seletorFotos = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty() && !importandoFotos) {
            val vagas = (LIMITE_FOTOS_DIGITALIZACAO - fotosReferencia.size).coerceAtLeast(0)
            if (vagas == 0) {
                erro = "Limite de $LIMITE_FOTOS_DIGITALIZACAO fotos por projeto atingido."
            } else {
                importandoFotos = true
                erro = "Preparando e otimizando as fotos..."
                escopo.launch {
                    val resultados = withContext(Dispatchers.IO) {
                        uris.take(vagas).mapNotNull { origem ->
                            runCatching { importarFotoReferencia(contexto, origem) }.getOrNull()
                        }
                    }
                    resultados.forEach { uriLocal ->
                        if (uriLocal !in fotosReferencia) fotosReferencia.add(uriLocal)
                    }
                    fotoReferenciaUri = fotosReferencia.firstOrNull()
                    importandoFotos = false
                    erro = if (resultados.isNotEmpty()) {
                        "${resultados.size} foto(s) importada(s) e otimizadas."
                    } else {
                        "Não foi possível importar a foto. Tente uma imagem JPG ou PNG."
                    }
                }
            }
        }
    }

    val pecas = remember(projetoInicial?.id) {
        mutableStateListOf<Peca3D>().apply {
            addAll(projetoInicial?.pecas ?: emptyList())

            if (isEmpty() && tipoInicial != null) {
                add(
                    Peca3D(
                        nome = tipoInicial,
                        tipo = tipoInicial,
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f
                    )
                )
            }
        }
    }

    var selecionadaId by remember(projetoInicial?.id) {
        mutableStateOf(pecas.firstOrNull()?.id)
    }

    var gerandoRelevo by remember { mutableStateOf(false) }
    var uriVistaFrontal by remember { mutableStateOf<String?>(null) }
    var uriVistaLateral by remember { mutableStateOf<String?>(null) }
    var uriVistaSuperior by remember { mutableStateOf<String?>(null) }
    var menuFrente by remember { mutableStateOf(false) }
    var menuLateral by remember { mutableStateOf(false) }
    var menuSuperior by remember { mutableStateOf(false) }
    var reconstruindoFotos by remember { mutableStateOf(false) }
    var larguraReconstrucao by remember { mutableStateOf("80") }
    var profundidadeReconstrucao by remember { mutableStateOf("80") }
    var alturaReconstrucao by remember { mutableStateOf("80") }
    var processandoFundoUri by remember { mutableStateOf<String?>(null) }
    var filtroPecas by remember { mutableStateOf("") }
    var alinhamentoAlvoId by remember(projetoInicial?.id) {
        mutableStateOf(pecas.firstOrNull { it.id != selecionadaId }?.id)
    }

    val selecionada = pecas.firstOrNull { it.id == selecionadaId }
    val alvoAlinhamento = pecas.firstOrNull { it.id == alinhamentoAlvoId && it.id != selecionadaId }

    fun atualizarPeca(nova: Peca3D) {
        val indice = pecas.indexOfFirst { it.id == nova.id }
        if (indice >= 0 && !pecas[indice].bloqueada) pecas[indice] = nova
        else if (indice >= 0) erro = "A peça está bloqueada. Desbloqueie-a para editar."
    }


    if (cameraIntegradaAberta) {
        Dialog(
            onDismissRequest = { cameraIntegradaAberta = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            CameraXCapturaGuiada(
                onFechar = { cameraIntegradaAberta = false },
                sessionKey = chaveSessaoCaptura,
                onFotoCapturada = { uri, angulo ->
                    if (fotosReferencia.size >= LIMITE_FOTOS_DIGITALIZACAO) {
                        erro = "Limite de $LIMITE_FOTOS_DIGITALIZACAO fotos por projeto atingido."
                    } else {
                        importandoFotos = true
                        erro = "Importando foto do ângulo ${angulo.titulo.lowercase()}..."
                        escopo.launch {
                            val resultado = runCatching {
                                withContext(Dispatchers.IO) { importarFotoReferencia(contexto, uri) }
                            }
                            resultado.onSuccess { uriLocal ->
                                if (uriLocal !in fotosReferencia) fotosReferencia.add(uriLocal)
                                fotoReferenciaUri = fotosReferencia.firstOrNull()
                                erro = "Foto do ângulo ${angulo.titulo.lowercase()} adicionada ao projeto."
                            }.onFailure { falha ->
                                erro = "Não foi possível importar a captura: ${falha.message ?: "tente novamente"}"
                            }
                            importandoFotos = false
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }


    Column(
        Modifier.fillMaxSize()
            .background(Fundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Voltar(onVoltar)

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                if (projetoInicial == null) "COMECE A CONSTRUIR" else "EDIÇÃO DE PROJETO",
                color = Destaque,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                if (projetoInicial == null) "Novo projeto" else "Editar projeto",
                color = Texto,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Adicione peças, ajuste medidas e organize sua montagem em milímetros.",
                color = Secundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        Campo("Nome do projeto", nome, KeyboardType.Text) {
            nome = it
            erro = null
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    "FOTO DE REFERÊNCIA",
                    color = Destaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    "Adicione fotos de vários ângulos para documentar o objeto que deseja modelar. As imagens ficam vinculadas ao projeto.",
                    color = Secundario,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Button(
                    onClick = { cameraIntegradaAberta = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Destaque)
                ) {
                    Text("📷  Tirar foto agora", color = Fundo, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { abrirCamera() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Usar câmera do aparelho")
                }
                OutlinedButton(
                    onClick = { seletorFotos.launch(arrayOf("image/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("▣  Escolher fotos da galeria")
                }
                if (importandoFotos) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Destaque
                        )
                        Text("Otimizando foto com segurança...", color = Destaque, fontSize = 12.sp)
                    }
                }
                if (fotosReferencia.isNotEmpty()) {
                    Text(
                        "${fotosReferencia.size} foto(s) vinculada(s)",
                        color = Texto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    fotosReferencia.toList().forEachIndexed { indice, uri ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniaturaFotoReferencia(
                                uri = uri,
                                descricao = "Foto de referência ${indice + 1}",
                                modifier = Modifier.size(58.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    "Imagem ${indice + 1}",
                                    color = Secundario,
                                    fontSize = 12.sp
                                )
                                TextButton(
                                    enabled = processandoFundoUri == null,
                                    onClick = {
                                        processandoFundoUri = uri
                                        erro = null
                                        escopo.launch {
                                            val resultado = runCatching {
                                                withContext(Dispatchers.IO) {
                                                    val bitmapOriginal = decodificarFotoParaRelevo(
                                                        contexto,
                                                        Uri.parse(uri)
                                                    )
                                                    try {
                                                        val bitmapSemFundo = removerFundoDaFoto(bitmapOriginal)
                                                        try {
                                                            val pasta = File(contexto.filesDir, "referencias").apply { mkdirs() }
                                                            val arquivo = File.createTempFile("objeto_sem_fundo_", ".png", pasta)
                                                            java.io.FileOutputStream(arquivo).use { saida ->
                                                                if (!bitmapSemFundo.compress(
                                                                        android.graphics.Bitmap.CompressFormat.PNG,
                                                                        100,
                                                                        saida
                                                                    )
                                                                ) {
                                                                    error("Não foi possível salvar a imagem sem fundo.")
                                                                }
                                                            }
                                                            FileProvider.getUriForFile(
                                                                contexto,
                                                                "${contexto.packageName}.fileprovider",
                                                                arquivo
                                                            ).toString()
                                                        } finally {
                                                            if (!bitmapSemFundo.isRecycled) bitmapSemFundo.recycle()
                                                        }
                                                    } finally {
                                                        if (!bitmapOriginal.isRecycled) bitmapOriginal.recycle()
                                                    }
                                                }
                                            }
                                            resultado.onSuccess { uriProcessada ->
                                                val indiceOriginal = fotosReferencia.indexOf(uri)
                                                if (indiceOriginal >= 0) {
                                                    fotosReferencia.add(indiceOriginal, uriProcessada)
                                                } else {
                                                    fotosReferencia.add(uriProcessada)
                                                }
                                                if (uriProcessada !in fotosSegmentadas) fotosSegmentadas.add(uriProcessada)
                                                fotoReferenciaUri = uriProcessada
                                                erro = "Fundo removido! A versão transparente foi adicionada às referências. A original foi preservada."
                                            }.onFailure { falha ->
                                                erro = "Não foi possível remover o fundo: ${falha.message ?: "tente novamente com uma foto mais nítida"}"
                                            }
                                            processandoFundoUri = null
                                        }
                                    }
                                ) {
                                    Text(
                                        if (processandoFundoUri == uri) "Processando..." else "Remover fundo",
                                        color = Destaque,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            TextButton(onClick = {
                                fotosReferencia.remove(uri)
                                fotosSegmentadas.remove(uri)
                                fotoReferenciaUri = fotosReferencia.firstOrNull()
                            }) {
                                Text("Remover", color = Laranja)
                            }
                        }
                    }
                }
                if (fotosReferencia.isNotEmpty()) {
                    Button(
                        onClick = {
                            if (pecas.size >= 100) {
                                erro = "O projeto atingiu o limite de 100 peças."
                            } else if (!gerandoRelevo) {
                                gerandoRelevo = true
                                erro = null
                                val uriFoto = fotosReferencia.first()
                                escopo.launch {
                                    val resultado = runCatching {
                                        withContext(Dispatchers.IO) {
                                            val bitmap = decodificarFotoParaRelevo(contexto, Uri.parse(uriFoto))
                                            try {
                                                GeradorRelevoFoto.gerar(bitmap)
                                            } finally {
                                                bitmap.recycle()
                                            }
                                        }
                                    }
                                    resultado.onSuccess { malha ->
                                        val peca = Peca3D(
                                            nome = "Relevo de foto ${pecas.size + 1}",
                                            tipo = "Relevo de foto",
                                            largura = 80f,
                                            profundidade = 5f,
                                            altura = 80f,
                                            malhaPersonalizada = malha
                                        )
                                        pecas.add(peca)
                                        selecionadaId = peca.id
                                        erro = "Relevo 3D criado a partir da primeira foto. Ajuste as dimensões e confira a malha."
                                    }.onFailure { falha ->
                                        erro = "Não foi possível gerar o relevo: ${falha.message ?: "erro desconhecido"}"
                                    }
                                    gerandoRelevo = false
                                }
                            }
                        },
                        enabled = !gerandoRelevo && pecas.size < 100,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Destaque)
                    ) {
                        if (gerandoRelevo) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Fundo
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Gerando relevo...")
                        } else {
                            Text("Criar relevo 3D da primeira foto", color = Fundo, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    "O relevo local cria uma placa 2.5D em tons de altura. Não reconstrói o objeto fotografado por todos os lados nem substitui a futura geração 3D por IA.",
                    color = Secundario,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Cartao)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Text(
                            "RECONSTRUÇÃO 3D POR TRÊS VISTAS",
                            color = Destaque,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            "Escolha três fotos do mesmo objeto. Antes, use Remover fundo em cada uma. Alinhe o objeto no centro e fotografe frente, lateral e parte superior.",
                            color = Secundario,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        Text("Somente fotos com fundo removido aparecem nesta lista.", color = Secundario, fontSize = 11.sp)
                        if (fotosSegmentadas.isEmpty()) {
                            Text("Ainda não há fotos prontas. Use Remover fundo nas imagens acima.", color = Laranja, fontSize = 12.sp)
                        }
                        Box {
                            OutlinedButton(onClick = { menuFrente = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Frente: ${uriVistaFrontal?.let { "Imagem ${fotosSegmentadas.indexOf(it) + 1}" } ?: "Selecionar foto"}")
                            }
                            DropdownMenu(expanded = menuFrente, onDismissRequest = { menuFrente = false }) {
                                fotosSegmentadas.forEachIndexed { indice, uri ->
                                    DropdownMenuItem(
                                        text = { Text("Imagem ${indice + 1}") },
                                        onClick = { uriVistaFrontal = uri; menuFrente = false }
                                    )
                                }
                            }
                        }
                        Box {
                            OutlinedButton(onClick = { menuLateral = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Lateral: ${uriVistaLateral?.let { "Imagem ${fotosSegmentadas.indexOf(it) + 1}" } ?: "Selecionar foto"}")
                            }
                            DropdownMenu(expanded = menuLateral, onDismissRequest = { menuLateral = false }) {
                                fotosSegmentadas.forEachIndexed { indice, uri ->
                                    DropdownMenuItem(
                                        text = { Text("Imagem ${indice + 1}") },
                                        onClick = { uriVistaLateral = uri; menuLateral = false }
                                    )
                                }
                            }
                        }
                        Box {
                            OutlinedButton(onClick = { menuSuperior = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Superior: ${uriVistaSuperior?.let { "Imagem ${fotosSegmentadas.indexOf(it) + 1}" } ?: "Selecionar foto"}")
                            }
                            DropdownMenu(expanded = menuSuperior, onDismissRequest = { menuSuperior = false }) {
                                fotosSegmentadas.forEachIndexed { indice, uri ->
                                    DropdownMenuItem(
                                        text = { Text("Imagem ${indice + 1}") },
                                        onClick = { uriVistaSuperior = uri; menuSuperior = false }
                                    )
                                }
                            }
                        }
                        Text("Dimensões finais (mm)", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Campo("Largura X", larguraReconstrucao) { larguraReconstrucao = it }
                        Campo("Profundidade Y", profundidadeReconstrucao) { profundidadeReconstrucao = it }
                        Campo("Altura Z", alturaReconstrucao) { alturaReconstrucao = it }
                        Button(
                            onClick = {
                                val frente = uriVistaFrontal
                                val lateral = uriVistaLateral
                                val superior = uriVistaSuperior
                                if (frente == null || lateral == null || superior == null) {
                                    erro = "Selecione uma imagem para cada uma das três vistas."
                                } else if (setOf(frente, lateral, superior).size != 3) {
                                    erro = "Escolha três fotografias diferentes do mesmo objeto."
                                } else if (pecas.size >= 100) {
                                    erro = "O projeto atingiu o limite de 100 peças."
                                } else if (!reconstruindoFotos) {
                                    val larguraMm = larguraReconstrucao.replace(",", ".").toFloatOrNull()
                                    val profundidadeMm = profundidadeReconstrucao.replace(",", ".").toFloatOrNull()
                                    val alturaMm = alturaReconstrucao.replace(",", ".").toFloatOrNull()
                                    if (larguraMm == null || profundidadeMm == null || alturaMm == null ||
                                        larguraMm <= 0f || profundidadeMm <= 0f || alturaMm <= 0f) {
                                        erro = "Informe largura, profundidade e altura válidas, maiores que zero."
                                        return@Button
                                    }
                                    val nomeModelo = "Modelo reconstruído ${pecas.size + 1}"
                                    reconstruindoFotos = true
                                    erro = "Reconstruindo o volume a partir das três silhuetas..."
                                    escopo.launch {
                                        val resultado = runCatching {
                                            withContext(Dispatchers.IO) {
                                                fun carregarSilhueta(uri: String): com.rplfeliciano.impressiona3d.models.SilhuetaBinaria {
                                                    val bitmap = decodificarFotoParaRelevo(contexto, Uri.parse(uri))
                                                    return try {
                                                        ConversorSilhuetaFoto.criar(bitmap, resolucao = 48)
                                                    } finally {
                                                        if (!bitmap.isRecycled) bitmap.recycle()
                                                    }
                                                }
                                                val silhuetaFrente = carregarSilhueta(frente)
                                                val silhuetaLateral = carregarSilhueta(lateral)
                                                val silhuetaSuperior = carregarSilhueta(superior)
                                                ReconstrutorCascaVisual.reconstruir(
                                                    frente = silhuetaFrente,
                                                    lateral = silhuetaLateral,
                                                    superior = silhuetaSuperior,
                                                    resolucao = 48
                                                ).paraPeca3D(
                                                    nome = nomeModelo,
                                                    larguraMm = larguraMm,
                                                    profundidadeMm = profundidadeMm,
                                                    alturaMm = alturaMm
                                                )
                                            }
                                        }
                                        resultado.onSuccess { peca ->
                                            pecas.add(peca)
                                            selecionadaId = peca.id
                                            erro = "Modelo volumétrico criado. Confira proporções e malha antes de imprimir."
                                        }.onFailure { falha ->
                                            erro = "Não foi possível reconstruir: ${falha.message ?: "verifique as fotos e o fundo transparente"}"
                                        }
                                        reconstruindoFotos = false
                                    }
                                }
                            },
                            enabled = !reconstruindoFotos && fotosReferencia.size >= 3 && pecas.size < 100,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Destaque)
                        ) {
                            if (reconstruindoFotos) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = Fundo, strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Reconstruindo...", color = Fundo)
                            } else {
                                Text("Gerar modelo 3D pelas três vistas", color = Fundo, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "Protótipo: gera um volume aproximado por silhuetas. Não é fotogrametria completa e exige fotos alinhadas com fundo removido.",
                            color = Secundario,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }

                if (fotosReferencia.isNotEmpty()) {
                    Button(
                        onClick = {
                            if (pecas.size >= 100) {
                                erro = "O projeto atingiu o limite de 100 peças."
                            } else if (!gerandoRelevo) {
                                gerandoRelevo = true
                                erro = null
                                val uriFoto = fotosReferencia.first()
                                escopo.launch {
                                    val resultado = runCatching {
                                        withContext(Dispatchers.IO) {
                                            val bitmap = decodificarFotoParaRelevo(contexto, Uri.parse(uriFoto))
                                            try {
                                                GeradorRelevoFoto.gerar(bitmap)
                                            } finally {
                                                bitmap.recycle()
                                            }
                                        }
                                    }
                                    resultado.onSuccess { malha ->
                                        val peca = Peca3D(
                                            nome = "Relevo de foto ${pecas.size + 1}",
                                            tipo = "Relevo de foto",
                                            largura = 80f,
                                            profundidade = 5f,
                                            altura = 80f,
                                            malhaPersonalizada = malha
                                        )
                                        pecas.add(peca)
                                        selecionadaId = peca.id
                                        erro = "Relevo 3D criado a partir da primeira foto. Ajuste as dimensões e confira a malha."
                                    }.onFailure { falha ->
                                        erro = "Não foi possível gerar o relevo: ${falha.message ?: "erro desconhecido"}"
                                    }
                                    gerandoRelevo = false
                                }
                            }
                        },
                        enabled = !gerandoRelevo && pecas.size < 100,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Destaque)
                    ) {
                        if (gerandoRelevo) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Fundo
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Gerando relevo...")
                        } else {
                            Text("Criar relevo 3D da primeira foto", color = Fundo, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    "O relevo local cria uma placa 2.5D em tons de altura. Não reconstrói o objeto fotografado por todos os lados nem substitui a futura geração 3D por IA.",
                    color = Secundario,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )

        Text(
            "PEÇAS DO PROJETO  •  ${pecas.size}",
            color = Destaque,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val p = Peca3D(
                        nome = "Cubo ${pecas.size + 1}",
                        tipo = "Cubo",
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f,
                        x = pecas.size * 5f
                    )
                    pecas.add(p)
                    selecionadaId = p.id
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Destaque)
            ) {
                Text("+ Cubo", color = Fundo)
            }

            OutlinedButton(
                onClick = {
                    val p = Peca3D(
                        nome = "Cilindro ${pecas.size + 1}",
                        tipo = "Cilindro",
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f,
                        x = pecas.size * 5f
                    )
                    pecas.add(p)
                    selecionadaId = p.id
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("+ Cilindro")
            }
        }

        OutlinedButton(
            onClick = {
                if (pecas.size >= 100) {
                    erro = "O projeto atingiu o limite de 100 peças."
                } else {
                    val tubo = Peca3D(
                        nome = "Tubo com furo ${pecas.size + 1}",
                        tipo = "Tubo com furo",
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f,
                        x = pecas.size * 5f,
                        malhaPersonalizada = criarMalhaTubo(),
                        diametroFuroMm = 4.4f
                    )
                    pecas.add(tubo)
                    selecionadaId = tubo.id
                    erro = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Tubo com furo central")
        }

        Campo("Buscar peça por nome ou tipo", filtroPecas, KeyboardType.Text) {
            filtroPecas = it
        }

        if (pecas.isEmpty()) {
            Text("Adicione um cubo ou cilindro para começar.", color = Secundario)
        } else if (pecas.none {
                it.nome.contains(filtroPecas.trim(), ignoreCase = true) ||
                    it.tipo.contains(filtroPecas.trim(), ignoreCase = true)
            }) {
            Text("Nenhuma peça encontrada para essa busca.", color = Secundario)
        } else if (filtroPecas.isNotBlank()) {
            Text(
                "${pecas.count {
                    it.nome.contains(filtroPecas.trim(), ignoreCase = true) ||
                        it.tipo.contains(filtroPecas.trim(), ignoreCase = true)
                }} resultado(s) de ${pecas.size} peças",
                color = Secundario,
                fontSize = 11.sp
            )
        }

        pecas.mapIndexed { indice, peca -> indice to peca }
            .filter { (_, peca) ->
                filtroPecas.isBlank() ||
                    peca.nome.contains(filtroPecas.trim(), ignoreCase = true) ||
                    peca.tipo.contains(filtroPecas.trim(), ignoreCase = true)
            }
            .forEach { (indice, peca) ->
            val estaSelecionada = peca.id == selecionadaId
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    selecionadaId = peca.id
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (estaSelecionada) {
                        Color(0xFF20445A)
                    } else {
                        Cartao
                    }
                ),
                border = if (estaSelecionada) {
                    androidx.compose.foundation.BorderStroke(1.dp, Destaque.copy(alpha = 0.75f))
                } else null,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                "${indice + 1}.",
                                color = Destaque,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                peca.nome,
                                color = Texto,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (estaSelecionada) {
                                Text(
                                    "EM EDIÇÃO",
                                    color = Destaque,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Text(
                            "${peca.tipo}  •  ${peca.largura} × ${peca.profundidade} × ${peca.altura} mm",
                            color = Secundario,
                            fontSize = 11.sp
                        )
                        Text(
                            "Posição: X ${peca.x}  Y ${peca.y}  Z ${peca.z} mm",
                            color = Secundario.copy(alpha = 0.82f),
                            fontSize = 10.sp
                        )
                        Text(
                            if (peca.bloqueada) "🔒 Bloqueada" else if (peca.visivel) "Visível" else "Oculta",
                            color = if (peca.bloqueada) Laranja else Secundario,
                            fontSize = 9.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        TextButton(
                            onClick = {
                                if (indice > 0) {
                                    val item = pecas.removeAt(indice)
                                    pecas.add(indice - 1, item)
                                }
                            },
                            enabled = indice > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("↑", color = if (indice > 0) Destaque else Secundario)
                        }
                        TextButton(
                            onClick = {
                                if (indice < pecas.lastIndex) {
                                    val item = pecas.removeAt(indice)
                                    pecas.add(indice + 1, item)
                                }
                            },
                            enabled = indice < pecas.lastIndex,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("↓", color = if (indice < pecas.lastIndex) Destaque else Secundario)
                        }
                        TextButton(onClick = { pecas[indice] = peca.copy(visivel = !peca.visivel) }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                            Text(if (peca.visivel) "Ocultar" else "Mostrar", color = Destaque, fontSize = 10.sp)
                        }
                        TextButton(onClick = { pecas[indice] = peca.copy(bloqueada = !peca.bloqueada) }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                            Text(if (peca.bloqueada) "Desbloquear" else "Bloquear", color = Laranja, fontSize = 10.sp)
                        }

                        TextButton(
                            onClick = {
                                if (pecas.size < 100) {
                                    val nomeBase = "${peca.nome} (cópia)"
                                    var nomeCopia = nomeBase
                                    var numeroCopia = 2
                                    while (pecas.any { it.nome.equals(nomeCopia, ignoreCase = true) }) {
                                        nomeCopia = "$nomeBase $numeroCopia"
                                        numeroCopia++
                                    }

                                    val copia = peca.copy(
                                        id = UUID.randomUUID().toString(),
                                        nome = nomeCopia,
                                        x = peca.x + maxOf(5f, peca.largura * 0.6f)
                                    )
                                    pecas.add(indice + 1, copia)
                                    selecionadaId = copia.id
                                }
                            },
                            enabled = pecas.size < 100,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("Duplicar", color = if (pecas.size < 100) Destaque else Secundario, fontSize = 10.sp)
                        }
                    }

                    TextButton(
                        enabled = !peca.bloqueada,
                        onClick = {
                            pecas.removeAll { it.id == peca.id }
                            if (selecionadaId == peca.id) {
                                selecionadaId = pecas.firstOrNull()?.id
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Text("Excluir", color = Laranja, fontSize = 11.sp)
                    }
                }
            }
        }

        if (selecionada != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cartao),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "PAINEL DE EDIÇÃO",
                                color = Destaque,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                selecionada.nome,
                                color = Texto,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            selecionada.tipo.uppercase(),
                            color = Laranja,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Divider(color = Secundario.copy(alpha = 0.3f))

            Text(
                "EDITAR PEÇA: ${selecionada.nome}",
                color = Destaque,
                fontWeight = FontWeight.Bold
            )

            Campo("Nome da peça", selecionada.nome, KeyboardType.Text) {
                atualizarPeca(selecionada.copy(nome = it))
            }

            Text("Dimensões (mm)", color = Texto, fontWeight = FontWeight.Medium)

            Campo("Largura", selecionada.largura.toString()) {
                it.numero()?.takeIf { v ->
                    v > 0f && (selecionada.tipo != "Tubo com furo" || v >= 0.5264f)
                }?.let { v ->
                    val novoDiametro = if (selecionada.tipo == "Tubo com furo") {
                        minOf(selecionada.diametroFuroMm, minOf(v, selecionada.profundidade) * 0.95f)
                    } else selecionada.diametroFuroMm
                    val malha = if (selecionada.tipo == "Tubo com furo") {
                        criarMalhaTubo(v, selecionada.profundidade, novoDiametro)
                    } else selecionada.malhaPersonalizada
                    atualizarPeca(
                        selecionada.copy(
                            largura = v,
                            diametroFuroMm = novoDiametro,
                            malhaPersonalizada = malha
                        )
                    )
                }
            }

            Campo("Profundidade", selecionada.profundidade.toString()) {
                it.numero()?.takeIf { v ->
                    v > 0f && (selecionada.tipo != "Tubo com furo" || v >= 0.5264f)
                }?.let { v ->
                    val novoDiametro = if (selecionada.tipo == "Tubo com furo") {
                        minOf(selecionada.diametroFuroMm, minOf(selecionada.largura, v) * 0.95f)
                    } else selecionada.diametroFuroMm
                    val malha = if (selecionada.tipo == "Tubo com furo") {
                        criarMalhaTubo(selecionada.largura, v, novoDiametro)
                    } else selecionada.malhaPersonalizada
                    atualizarPeca(
                        selecionada.copy(
                            profundidade = v,
                            diametroFuroMm = novoDiametro,
                            malhaPersonalizada = malha
                        )
                    )
                }
            }

            Campo("Altura", selecionada.altura.toString()) {
                it.numero()?.takeIf { v -> v > 0f }?.let { v ->
                    atualizarPeca(selecionada.copy(altura = v))
                }
            }

            if (selecionada.tipo == "Tubo com furo") {
                Campo("Diâmetro interno do furo (mm)", selecionada.diametroFuroMm.toString()) {
                    it.numero()?.let { v ->
                        val limite = minOf(selecionada.largura, selecionada.profundidade) * 0.95f
                        if (v >= 0.5f && v < limite) {
                            atualizarPeca(
                                selecionada.copy(
                                    diametroFuroMm = v,
                                    malhaPersonalizada = criarMalhaTubo(
                                        selecionada.largura,
                                        selecionada.profundidade,
                                        v
                                    )
                                )
                            )
                            erro = null
                        } else {
                            erro = "O furo deve ter pelo menos 0,5 mm e ser menor que ${"%.1f".format(limite)} mm."
                        }
                    }
                }
                Text("O diâmetro é mantido em milímetros mesmo quando você altera a largura ou a profundidade.", color = Secundario, fontSize = 12.sp)
            }

            Text("Posição no projeto (mm)", color = Texto, fontWeight = FontWeight.Medium)

            Campo("Posição X", selecionada.x.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(x = v))
                }
            }

            Campo("Posição Y", selecionada.y.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(y = v))
                }
            }

            Campo("Posição Z", selecionada.z.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(z = v))
                }
            }

            Text("Ajuste rápido de posição", color = Texto, fontWeight = FontWeight.Medium)
            Text(
                "Use os botões para mover a peça em milímetros.",
                color = Secundario,
                fontSize = 12.sp
            )
            ControleEixo("Eixo X", selecionada.x) { novoValor ->
                atualizarPeca(selecionada.copy(x = novoValor))
            }
            ControleEixo("Eixo Y", selecionada.y) { novoValor ->
                atualizarPeca(selecionada.copy(y = novoValor))
            }
            ControleEixo("Eixo Z", selecionada.z) { novoValor ->
                atualizarPeca(selecionada.copy(z = novoValor))
            }

            if (pecas.size > 1) {
                Spacer(Modifier.height(8.dp))
                Divider(color = Secundario.copy(alpha = 0.22f))
                Text("ALINHAMENTO ENTRE PEÇAS", color = Destaque, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                Text(
                    "Escolha uma peça de referência. O alinhamento ajusta a posição da peça selecionada sem alterar tamanho ou rotação.",
                    color = Secundario,
                    fontSize = 12.sp
                )
                pecas.filter { it.id != selecionada.id }.forEach { referencia ->
                    OutlinedButton(
                        onClick = { alinhamentoAlvoId = referencia.id },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (alinhamentoAlvoId == referencia.id) Destaque.copy(alpha = 0.16f) else Color.Transparent
                        )
                    ) {
                        Text(
                            if (alinhamentoAlvoId == referencia.id) "✓ ${referencia.nome} (referência)" else "Usar ${referencia.nome} como referência",
                            color = if (alinhamentoAlvoId == referencia.id) Destaque else Texto,
                            fontSize = 12.sp
                        )
                    }
                }

                if (alvoAlinhamento != null) {
                    Text("Alinhar eixo X (esquerda / centro / direita)", color = Texto, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Esquerda" to -1f, "Centro" to 0f, "Direita" to 1f).forEach { (rotulo, lado) ->
                            OutlinedButton(
                                onClick = {
                                    val novaPosicao = alvoAlinhamento.x + lado * (alvoAlinhamento.largura - selecionada.largura) / 2f
                                    atualizarPeca(selecionada.copy(x = novaPosicao))
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                            ) { Text(rotulo, fontSize = 10.sp, color = Texto) }
                        }
                    }

                    Text("Alinhar eixo Y (base / centro / topo)", color = Texto, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Base" to -1f, "Centro" to 0f, "Topo" to 1f).forEach { (rotulo, lado) ->
                            OutlinedButton(
                                onClick = {
                                    val novaPosicao = alvoAlinhamento.y + lado * (alvoAlinhamento.altura - selecionada.altura) / 2f
                                    atualizarPeca(selecionada.copy(y = novaPosicao))
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                            ) { Text(rotulo, fontSize = 10.sp, color = Texto) }
                        }
                    }

                    Text("Alinhar eixo Z (frente / centro / trás)", color = Texto, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Frente" to -1f, "Centro" to 0f, "Trás" to 1f).forEach { (rotulo, lado) ->
                            OutlinedButton(
                                onClick = {
                                    val novaPosicao = alvoAlinhamento.z + lado * (alvoAlinhamento.profundidade - selecionada.profundidade) / 2f
                                    atualizarPeca(selecionada.copy(z = novaPosicao))
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                            ) { Text(rotulo, fontSize = 10.sp, color = Texto) }
                        }
                    }
                    Text(
                        "Alinhamento calculado pelas dimensões nominais das peças. A rotação e a malha esculpida não são usadas para calcular as faces.",
                        color = Secundario,
                        fontSize = 10.sp
                    )
                }
            }

            Text("Rotação (graus)", color = Texto, fontWeight = FontWeight.Medium)

            Campo("Rotação X", selecionada.rotacaoX.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(rotacaoX = v))
                }
            }

            Campo("Rotação Y", selecionada.rotacaoY.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(rotacaoY = v))
                }
            }

            Campo("Rotação Z", selecionada.rotacaoZ.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(rotacaoZ = v))
                }
            }

            Text(
                "Ajuste rápido de rotação",
                color = Texto,
                fontWeight = FontWeight.Medium
            )
            Text(
                "Gire a peça em passos de 5 ou 15 graus.",
                color = Secundario,
                fontSize = 12.sp
            )
            ControleRotacao("Eixo X", selecionada.rotacaoX) { valor ->
                atualizarPeca(selecionada.copy(rotacaoX = valor))
            }
            ControleRotacao("Eixo Y", selecionada.rotacaoY) { valor ->
                atualizarPeca(selecionada.copy(rotacaoY = valor))
            }
            ControleRotacao("Eixo Z", selecionada.rotacaoZ) { valor ->
                atualizarPeca(selecionada.copy(rotacaoZ = valor))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (pecas.size >= 100) {
                            erro = "O projeto atingiu o limite de 100 peças."
                        } else {
                            val copia = selecionada.copy(
                                id = UUID.randomUUID().toString(),
                                nome = "${selecionada.nome} (cópia)",
                                x = selecionada.x + 10f
                            )
                            pecas.add(copia)
                            selecionadaId = copia.id
                            erro = null
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Duplicar peça")
                }

                OutlinedButton(
                    onClick = {
                        atualizarPeca(
                            selecionada.copy(x = 0f, y = 0f, z = 0f)
                        )
                        erro = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Centralizar")
                }
            }
                }
            }
        }

        erro?.let {
            Text(it, color = Color(0xFFFF7777))
        }

        Button(
            onClick = {
                erro = when {
                    nome.isBlank() -> "Informe o nome do projeto."
                    pecas.size > 100 -> "O projeto pode ter no máximo 100 peças."
                    pecas.isEmpty() -> "Adicione pelo menos uma peça."
                    pecas.any { it.nome.isBlank() } -> "Todas as peças precisam ter um nome."
                    pecas.any {
                        it.largura <= 0f || it.profundidade <= 0f || it.altura <= 0f
                    } -> "As dimensões devem ser maiores que zero."
                    pecas.any {
                        maxOf(it.largura, it.profundidade, it.altura) > 500f
                    } -> "Cada dimensão deve ter no máximo 500 mm."
                    else -> null
                }

                if (erro == null) {
                    onSalvar(
                        Projeto3D(
                            id = projetoInicial?.id ?: UUID.randomUUID().toString(),
                            nome = nome.trim(),
                            pecas = pecas.toList(),
                            fotoReferenciaUri = fotosReferencia.firstOrNull(),
                            fotosReferenciaUris = fotosReferencia.toList()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Destaque)
        ) {
            Text("Salvar projeto e visualizar", color = Fundo)
        }
    }
}


private fun String.numero(): Float? =
    replace(',', '.').toFloatOrNull()

@Composable
fun TelaVisualizacao(
    projeto: Projeto3D,
    onVoltar: () -> Unit,
    onEditar: () -> Unit,
    onEditarEscultura: (String) -> Unit
) {
    val contexto = LocalContext.current
    var mensagem by remember { mutableStateOf<String?>(null) }
    var mostrarAssistenteImpressao by remember(projeto.id) { mutableStateOf(false) }
    val pecaEsculpida = projeto.pecas.firstOrNull {
        it.malhaPersonalizada?.validar() == true
    }

    val exportadorObj = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("model/obj")
    ) { uri ->
        if (uri == null) {
            mensagem = "Exportação OBJ cancelada."
        } else {
            mensagem = runCatching {
                val stream = contexto.contentResolver.openOutputStream(uri)
                    ?: error("Não foi possível abrir o arquivo.")
                stream.bufferedWriter(Charsets.UTF_8).use { it.write(exportarObj(projeto)) }
                "Arquivo OBJ exportado com sucesso."
            }.getOrElse { "Falha ao exportar OBJ: ${it.message}" }
        }
    }

    val exportador3mf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("model/3mf")
    ) { uri ->
        if (uri == null) {
            mensagem = "Exportação 3MF cancelada."
        } else {
            mensagem = runCatching {
                val stream = contexto.contentResolver.openOutputStream(uri)
                    ?: error("Não foi possível abrir o arquivo.")
                stream.use { it.write(exportar3mf(projeto)) }
                "Arquivo 3MF exportado com sucesso."
            }.getOrElse { "Falha ao exportar 3MF: ${it.message}" }
        }
    }

    val exportador = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("model/stl")
    ) { uri ->
        if (uri == null) {
            mensagem = "Exportação cancelada."
        } else {
            mensagem = runCatching {
                val stream = contexto.contentResolver.openOutputStream(uri)
                    ?: error("Não foi possível abrir o arquivo.")
                stream.bufferedWriter(Charsets.UTF_8).use {
                    it.write(exportarStlAscii(projeto))
                }
                "Arquivo STL exportado com sucesso."
            }.getOrElse {
                "Falha ao exportar: ${it.message}"
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Fundo).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Voltar(onVoltar)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("VISUALIZAÇÃO DO PROJETO", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(projeto.nome, color = Texto, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Confira sua montagem antes de exportar.", color = Secundario, fontSize = 13.sp)
            if (!projeto.fotoReferenciaUri.isNullOrBlank() || projeto.fotosReferenciaUris.isNotEmpty()) {
                Text(
                    "✓ ${(projeto.fotosReferenciaUris.ifEmpty { listOfNotNull(projeto.fotoReferenciaUri) }).size} foto(s) de referência anexada(s)",
                    color = Destaque,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Box(
            Modifier.fillMaxWidth().weight(1f)
                .background(Color(0xFF101B2A), RoundedCornerShape(24.dp))
                .padding(1.dp)
        ) {
            AndroidView(
                factory = { Visualizador3D(it).apply { definirProjeto(projeto) } },
                update = { it.definirProjeto(projeto) },
                modifier = Modifier.fillMaxSize()
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("MONTAGEM", color = Secundario, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("${projeto.pecas.size} peça(s)", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Text("STL • 3D", color = Destaque, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text("Arraste para girar. Use dois dedos para aproximar ou afastar.", color = Secundario, fontSize = 11.sp)

        if (pecaEsculpida != null) {
            OutlinedButton(
                onClick = { onEditarEscultura(pecaEsculpida.id) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Continuar esculpindo")
            }
        }

        OutlinedButton(
            onClick = { mostrarAssistenteImpressao = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("✦  Preparar impressão")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedButton(
                onClick = onEditar,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("Editar")
            }
            OutlinedButton(
                onClick = {
                    val nome = projeto.nome.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "projeto_3d" }
                    exportadorObj.launch("$nome.obj")
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("Exportar OBJ")
            }
            Button(
                onClick = {
                    val nome = projeto.nome.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "projeto_3d" }
                    exportador.launch("$nome.stl")
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Destaque)
            ) {
                Text("Exportar STL", color = Fundo, fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(
            onClick = {
                val nome = projeto.nome.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "projeto_3d" }
                exportador3mf.launch("$nome.3mf")
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(13.dp)
        ) {
            Text("Exportar 3MF")
        }
        mensagem?.let { Text(it, color = Destaque, fontSize = 12.sp) }
    }

    if (mostrarAssistenteImpressao) {
        AssistenteImpressaoDialog(
            projeto = projeto,
            onFechar = { mostrarAssistenteImpressao = false }
        )
    }
}

@Composable
fun TelaModelos(
    onVoltar: () -> Unit,
    onEscolher: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Fundo).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Voltar(onVoltar)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("BIBLIOTECA DE FORMAS", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Modelos básicos", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("Escolha uma base para começar a construir sua peça.", color = Secundario, fontSize = 13.sp, lineHeight = 19.sp)
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { onEscolher("Cubo") },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(Modifier.size(62.dp).background(Color(0xFF234052), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Text("▧", color = Destaque, fontSize = 34.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cubo", color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Base para blocos, suportes e peças retas.", color = Secundario, fontSize = 12.sp, lineHeight = 17.sp)
                    Text("CRIAR MODELO  →", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { onEscolher("Cilindro") },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(Modifier.size(62.dp).background(Color(0xFF3A3028), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Text("◉", color = Laranja, fontSize = 34.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cilindro", color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Ideal para eixos, colunas e componentes circulares.", color = Secundario, fontSize = 12.sp, lineHeight = 17.sp)
                    Text("CRIAR MODELO  →", color = Laranja, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF172535))
        ) {
            Text(
                "Dica: depois de criar a forma, você poderá ajustar as dimensões em milímetros e adicionar outras peças ao projeto.",
                Modifier.padding(16.dp),
                color = Secundario,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun TelaCriacoes(
    projetos: List<Projeto3D>,
    onVoltar: () -> Unit,
    onAbrir: (Projeto3D) -> Unit,
    onEditar: (Projeto3D) -> Unit,
    onExcluir: (Projeto3D) -> Unit
) {
    var excluir by remember { mutableStateOf<Projeto3D?>(null) }

    Column(
        Modifier.fillMaxSize().background(Fundo).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Voltar(onVoltar)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("SUA BIBLIOTECA", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Minhas criações", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("${projetos.size} projeto(s) salvo(s) neste aparelho.", color = Secundario, fontSize = 13.sp)
        }

        if (projetos.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Cartao)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("◇", color = Destaque, fontSize = 38.sp)
                    Text("Sua bancada está vazia", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Quando você salvar um projeto, ele aparecerá aqui para abrir, editar ou excluir.", color = Secundario, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }

        projetos.forEachIndexed { indice, projeto ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Cartao)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.size(46.dp).background(Color(0xFF234052), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("3D", color = Destaque, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(projeto.nome, color = Texto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("PROJETO ${indice + 1}  •  ${projeto.pecas.size} peça(s)", color = Secundario, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                        }
                    }
                    Divider(color = Secundario.copy(alpha = 0.16f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { onAbrir(projeto) }) {
                            Text("Visualizar", color = Destaque, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = { onEditar(projeto) }) {
                            Text("Editar", color = Texto, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { excluir = projeto }) {
                            Text("Excluir", color = Laranja, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    excluir?.let { p ->
        AlertDialog(
            onDismissRequest = { excluir = null },
            title = { Text("Excluir projeto?") },
            text = { Text("O projeto \"${p.nome}\" será removido do aparelho.") },
            confirmButton = {
                TextButton(onClick = {
                    onExcluir(p)
                    excluir = null
                }) {
                    Text("Excluir", color = Laranja)
                }
            },
            dismissButton = {
                TextButton(onClick = { excluir = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TelaPrincipal() {
    val contexto = LocalContext.current
    val preferencias = remember(contexto) {
        contexto.getSharedPreferences("impressiona_preferencias", Context.MODE_PRIVATE)
    }
    var unidadeMedida by remember {
        mutableStateOf(preferencias.getString("unidade_medida", "mm") ?: "mm")
    }
    var configuracaoIA by remember(contexto) {
        mutableStateOf(CofreConfiguracaoIA.carregar(contexto))
    }


    var tela by remember { mutableStateOf("inicio") }
    var retornoCriacao by remember { mutableStateOf("inicio") }
    var retornoVisualizacao by remember { mutableStateOf("inicio") }
    var projetoAtual by remember { mutableStateOf<Projeto3D?>(null) }
    var projetoEdicao by remember { mutableStateOf<Projeto3D?>(null) }
    var projetoEscultura by remember { mutableStateOf<Projeto3D?>(null) }
    var pecaEsculturaId by remember { mutableStateOf<String?>(null) }
    var retornoEscultura by remember { mutableStateOf("inicio") }
    var tipoInicial by remember { mutableStateOf<String?>(null) }
    val preferenciasBiblioteca = remember(contexto) {
        contexto.getSharedPreferences("impressiona3d_biblioteca", Context.MODE_PRIVATE)
    }
    var adicionarAutomaticamenteBiblioteca by remember(contexto) {
        mutableStateOf(preferenciasBiblioteca.getBoolean("adicionar_automaticamente", true))
    }

    val projetos = remember(contexto) {
        mutableStateListOf<Projeto3D>().apply {
            addAll(carregarProjetos(contexto))
        }
    }

    fun salvar(p: Projeto3D) {
        val i = projetos.indexOfFirst { it.id == p.id }
        val projetoExistente = projetos.getOrNull(i)
        val projetoSalvo = p.copy(
            naBiblioteca = projetoExistente?.naBiblioteca ?: (p.naBiblioteca || adicionarAutomaticamenteBiblioteca)
        )

        if (i >= 0) {
            projetos[i] = projetoSalvo
        } else {
            projetos.add(projetoSalvo)
        }

        salvarProjetos(contexto, projetos)
    }

    var importandoArquivoBiblioteca by remember { mutableStateOf(false) }
    var mensagemImportacaoBiblioteca by remember { mutableStateOf<String?>(null) }
    val escopoBiblioteca = rememberCoroutineScope()
    val seletorModeloBiblioteca = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            importandoArquivoBiblioteca = true
            mensagemImportacaoBiblioteca = null
            escopoBiblioteca.launch {
                val resultado = runCatching {
                    withContext(Dispatchers.IO) {
                        val nomeOriginal = contexto.contentResolver.query(
                            uri,
                            arrayOf(OpenableColumns.DISPLAY_NAME),
                            null,
                            null,
                            null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) cursor.getString(0) else null
                        } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "modelo"
                        val mime = contexto.contentResolver.getType(uri).orEmpty()
                        val nomeComExtensao = if (nomeOriginal.contains('.')) {
                            nomeOriginal
                        } else {
                            nomeOriginal + when {
                                mime.contains("stl", ignoreCase = true) || mime == "application/sla" -> ".stl"
                                mime.contains("obj", ignoreCase = true) -> ".obj"
                                mime.contains("3mf", ignoreCase = true) -> ".3mf"
                                else -> ""
                            }
                        }
                        val entrada = contexto.contentResolver.openInputStream(uri)
                            ?: error("Não foi possível abrir o arquivo selecionado.")
                        importarModelo3D(entrada, nomeComExtensao)
                    }
                }
                importandoArquivoBiblioteca = false
                resultado.onSuccess { projetoImportado ->
                    if (tela == "editor" && projetoEdicao != null) {
                        val atual = projetoEdicao!!
                        val disponiveis = (100 - atual.pecas.size).coerceAtLeast(0)
                        val importadas = projetoImportado.pecas.take(disponiveis)
                        projetoEdicao = atual.copy(pecas = atual.pecas + importadas)
                        mensagemImportacaoBiblioteca = if (importadas.isNotEmpty()) {
                            "${importadas.size} objeto(s) importado(s) para o projeto atual."
                        } else {
                            "O projeto atual já atingiu o limite de 100 objetos."
                        }
                    } else {
                        val projetoSalvo = projetoImportado.copy(naBiblioteca = true)
                        salvar(projetoSalvo)
                        projetoAtual = projetoSalvo
                        retornoVisualizacao = "biblioteca"
                        tela = "visualizacao"
                        mensagemImportacaoBiblioteca = null
                    }
                }.onFailure { erro ->
                    mensagemImportacaoBiblioteca = "Falha ao importar: ${erro.message ?: "arquivo inválido"}"
                }
            }
        }
    }

    val voltar: () -> Unit = {
        when (tela) {
            "criacao" -> {
                tela = retornoCriacao
                if (retornoCriacao != "editor") {
                    projetoEdicao = null
                    tipoInicial = null
                }
            }

            "editor" -> {
                tela = retornoCriacao
                projetoEdicao = null
                tipoInicial = null
            }

            "visualizacao" -> tela = retornoVisualizacao
            "modelos", "criacoes", "biblioteca", "modelagemTexto", "configuracoes" -> tela = "inicio"
            "escultura" -> {
                tela = retornoEscultura
                projetoEscultura = null
                pecaEsculturaId = null
            }
            else -> tela = "inicio"
        }
    }

    BackHandler(enabled = tela != "inicio") {
        voltar()
    }

    Scaffold(
        containerColor = Fundo,
        bottomBar = {
            if (tela in setOf("inicio", "modelos", "criacoes", "biblioteca", "configuracoes")) {
                NavigationBar(containerColor = Cartao, contentColor = Texto) {
                    val destinos = listOf(
                        Triple("inicio", "⌂", "Início"),
                        Triple("modelos", "◇", "Modelos"),
                        Triple("criacoes", "▤", "Projetos"),
                        Triple("biblioteca", "▦", "Biblioteca"),
                        Triple("configuracoes", "⚙", "Ajustes")
                    )
                    destinos.forEach { (destino, simbolo, rotulo) ->
                        NavigationBarItem(
                            selected = tela == destino,
                            onClick = { tela = destino },
                            icon = { Text(simbolo, fontSize = 20.sp) },
                            label = { Text(rotulo, fontSize = 9.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Destaque,
                                selectedTextColor = Destaque,
                                indicatorColor = Destaque.copy(alpha = 0.13f),
                                unselectedIconColor = Secundario,
                                unselectedTextColor = Secundario
                            )
                        )
                    }
                }
            }
        }
    ) { preenchimento ->
        Surface(Modifier.fillMaxSize().padding(preenchimento), color = Fundo) {
        when (tela) {
            "inicio" -> TelaInicial(
                onNovoProjeto = {
                    projetoEdicao = null
                    tipoInicial = null
                    retornoCriacao = "inicio"
                    tela = "editor"
                },
                onModelos = {
                    tela = "modelos"
                },
                onCriacoes = {
                    tela = "criacoes"
                },
                onModelagemPorTexto = {
                    tela = "modelagemTexto"
                },
                onEscultura = {
                    projetoEscultura = null
                    pecaEsculturaId = null
                    retornoEscultura = "inicio"
                    tela = "escultura"
                },
                onBiblioteca = {
                    tela = "biblioteca"
                }
            )

            "modelagemTexto" -> TelaAssistenteEspecificacao(
                onVoltar = voltar,
                unidadePadrao = unidadeMedida,
                configuracaoIA = configuracaoIA,
                onConfirmar = { projeto ->
                    projetoEdicao = projeto
                    tipoInicial = null
                    retornoCriacao = "modelagemTexto"
                    tela = "editor"
                }
            )

            "configuracoes" -> TelaConfiguracoes(
                unidadeMedida = unidadeMedida,
                onUnidadeChange = { novaUnidade ->
                    unidadeMedida = novaUnidade
                    preferencias.edit().putString("unidade_medida", novaUnidade).apply()
                },
                configuracaoIA = configuracaoIA,
                onConfiguracaoIAChange = { novaConfiguracao ->
                    configuracaoIA = novaConfiguracao
                    CofreConfiguracaoIA.salvar(contexto, novaConfiguracao)
                },
                onVoltar = voltar
            )

            "escultura" -> TelaEscultura(
                projetoInicial = projetoEscultura,
                pecaInicialId = pecaEsculturaId,
                onVoltar = voltar,
                onSalvar = { nome, malha, camadas ->
                    val projetoBase = projetoEscultura
                    val projeto = if (projetoBase != null && pecaEsculturaId != null) {
                        projetoBase.copy(
                            pecas = projetoBase.pecas.map { peca ->
                                if (peca.id == pecaEsculturaId) {
                                    peca.copy(
                                        nome = nome,
                                        malhaPersonalizada = peca.malhaPersonalizada ?: malha,
                                        camadasEscultura = camadas
                                    )
                                } else {
                                    peca
                                }
                            }
                        )
                    } else {
                        val peca = Peca3D(
                            nome = nome,
                            tipo = "Escultura",
                            largura = 20f,
                            profundidade = 20f,
                            altura = 20f,
                            malhaPersonalizada = malha,
                            camadasEscultura = camadas
                        )
                        Projeto3D(
                            nome = nome,
                            pecas = listOf(peca)
                        )
                    }

                    salvar(projeto)
                    projetoAtual = projeto
                    if (retornoEscultura == "editor") {
                        projetoEdicao = projeto
                        tipoInicial = null
                        tela = "editor"
                    } else {
                        retornoVisualizacao = if (projetoBase != null) {
                            "visualizacao"
                        } else {
                            "criacoes"
                        }
                        tela = "visualizacao"
                    }
                    projetoEscultura = null
                    pecaEsculturaId = null
                }
            )

            "editor" -> EditorIntegrado(
                projetoInicial = projetoEdicao,
                tipoInicial = tipoInicial,
                onVoltar = voltar,
                onSalvar = { p ->
                    salvar(p)
                    projetoAtual = p
                    projetoEdicao = null
                    tipoInicial = null
                    retornoVisualizacao = retornoCriacao
                    tela = "visualizacao"
                },
                onEditarEscultura = { projeto, pecaId ->
                    projetoEscultura = projeto
                    pecaEsculturaId = pecaId
                    retornoEscultura = "editor"
                    tela = "escultura"
                },
                onImportarModelo = { projetoAtualDoEditor ->
                    projetoEdicao = projetoAtualDoEditor
                    seletorModeloBiblioteca.launch(arrayOf("*/*"))
                },
                onCriarPelaFoto = { projeto ->
                    projetoEdicao = projeto
                    tipoInicial = null
                    retornoCriacao = "editor"
                    tela = "criacao"
                },
                mensagemImportacao = mensagemImportacaoBiblioteca
            )

            "criacao" -> TelaCriacao(
                projetoEdicao,
                tipoInicial,
                onVoltar = voltar
            ) { p ->
                salvar(p)
                if (retornoCriacao == "editor") {
                    projetoEdicao = p
                    tipoInicial = null
                    tela = "editor"
                } else {
                    projetoAtual = p
                    projetoEdicao = null
                    retornoVisualizacao = retornoCriacao
                    tela = "visualizacao"
                }
            }

            "visualizacao" -> projetoAtual?.let { p ->
                TelaVisualizacao(
                    projeto = p,
                    onVoltar = voltar,
                    onEditar = {
                        projetoEdicao = p
                        tipoInicial = null
                        retornoCriacao = "visualizacao"
                        tela = "editor"
                    },
                    onEditarEscultura = { pecaId ->
                        projetoEscultura = p
                        pecaEsculturaId = pecaId
                        retornoEscultura = "visualizacao"
                        tela = "escultura"
                    }
                )
            } ?: TelaInicial(
                { tela = "criacao" },
                { tela = "modelos" },
                { tela = "criacoes" },
                { tela = "modelagemTexto" },
                { tela = "escultura" },
                { tela = "biblioteca" }
            )

            "modelos" -> TelaModelos({ tela = "inicio" }) { tipo ->
                projetoEdicao = null
                tipoInicial = tipo
                retornoCriacao = "modelos"
                tela = "editor"
            }

            "biblioteca" -> TelaBiblioteca(
                projetos = projetos,
                adicionarAutomaticamente = adicionarAutomaticamenteBiblioteca,
                onAlterarAdicaoAutomatica = { ativado ->
                    adicionarAutomaticamenteBiblioteca = ativado
                    preferenciasBiblioteca.edit()
                        .putBoolean("adicionar_automaticamente", ativado)
                        .apply()
                },
                onVoltar = { tela = "inicio" },
                importandoArquivo = importandoArquivoBiblioteca,
                mensagemImportacao = mensagemImportacaoBiblioteca,
                onImportarArquivo = {
                    seletorModeloBiblioteca.launch(arrayOf("*/*"))
                },
                onVisualizarModelo = { modelo ->
                    projetoAtual = modelo
                    retornoVisualizacao = "biblioteca"
                    tela = "visualizacao"
                },
                onUsarModelo = { modelo ->
                    projetoEdicao = modelo
                    tipoInicial = null
                    retornoCriacao = "biblioteca"
                    tela = "editor"
                },
                onAbrirCriacao = { projeto ->
                    projetoEdicao = projeto
                    tipoInicial = null
                    retornoCriacao = "biblioteca"
                    tela = "editor"
                }
            )

            "criacoes" -> TelaCriacoes(
                projetos,
                { tela = "inicio" },
                onAbrir = {
                    projetoAtual = it
                    retornoVisualizacao = "criacoes"
                    tela = "visualizacao"
                },
                onEditar = {
                    projetoEdicao = it
                    tipoInicial = null
                    retornoCriacao = "criacoes"
                    tela = "editor"
                },
                onExcluir = {
                    projetos.removeAll { p -> p.id == it.id }
                    salvarProjetos(contexto, projetos)

                    if (projetoAtual?.id == it.id) {
                        projetoAtual = null
                    }
                }
            )
        }
    }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Destaque,
                    onPrimary = Fundo,
                    secondary = Laranja,
                    background = Fundo,
                    surface = Cartao,
                    onSurface = Texto,
                    onBackground = Texto,
                    surfaceVariant = Color(0xFF1B2939),
                    onSurfaceVariant = Secundario,
                    tertiary = Laranja,
                    outline = Color(0xFF2B3A4D)
                )
            ) {
                var mostrarAbertura by remember { mutableStateOf(true) }
                if (mostrarAbertura) {
                    AberturaImpressiona3D(onConcluir = { mostrarAbertura = false })
                } else {
                    TelaPrincipal()
                }
            }
        }
    }
}

/* VISUALIZADOR OPENGL DOS PROJETOS */

internal class Visualizador3D(context: Context) : GLSurfaceView(context) {
    private val renderizador = Renderizador3D()

    private var toqueX = 0f
    private var toqueY = 0f
    private var distanciaAnterior = 0f
    private var centroAnteriorX = 0f
    private var centroAnteriorY = 0f
    private var centroAnteriorValido = false
    // Depois que um segundo dedo entra, o restante do gesto pertence à câmera.
    // Isso impede que o dedo remanescente transforme o objeto ao terminar o pinch/pan.
    private var gestoMultitoque = false
    private var anguloGizmoAnterior: Float? = null
    private var modoManipulacao = "Selecionar"
    private var eixoManipulacao = "X"
    private var objetoBloqueado = false
    private var onManipular: ((String, Float) -> Unit)? = null
    private var onManipulacaoIniciada: (() -> Unit)? = null
    private var onManipulacaoFinalizada: (() -> Unit)? = null
    private var onElementoSelecionado: ((String, ResultadoSelecaoMalha) -> Unit)? = null
    @Volatile
    private var modoSelecaoMalha = ModoSelecaoMalha.FACE
    private var toqueInicialX = 0f
    private var toqueInicialY = 0f

    fun configurarSelecaoDeMalha(
        modo: ModoSelecaoMalha,
        aoSelecionar: (String, ResultadoSelecaoMalha) -> Unit
    ) {
        modoSelecaoMalha = modo
        onElementoSelecionado = aoSelecionar
    }

    fun configurarManipulacao(
        modo: String,
        eixo: String,
        bloqueado: Boolean,
        aoManipular: (String, Float) -> Unit,
        aoIniciar: () -> Unit = {},
        aoFinalizar: () -> Unit = {}
    ) {
        modoManipulacao = modo
        eixoManipulacao = eixo
        objetoBloqueado = bloqueado
        onManipular = aoManipular
        onManipulacaoIniciada = aoIniciar
        onManipulacaoFinalizada = aoFinalizar
    }

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderizador)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun definirProjeto(projeto: Projeto3D) {
        renderizador.definirProjeto(projeto)
    }

    fun definirVisaoCamera(orientacao: String) {
        queueEvent { renderizador.definirVisaoCamera(orientacao) }
    }

    fun ajustarZoomCamera(fator: Float) {
        if (!fator.isFinite() || fator <= 0f) return
        queueEvent { renderizador.ajustarZoom(fator) }
    }

    fun configurarExibicao(mostrarGrade: Boolean, mostrarEixos: Boolean, mostrarWireframe: Boolean) {
        queueEvent { renderizador.configurarExibicao(mostrarGrade, mostrarEixos, mostrarWireframe) }
    }

    fun definirProjecaoOrtografica(ativar: Boolean) {
        queueEvent { renderizador.definirProjecaoOrtografica(ativar) }
    }

    fun configurarGizmo(idSelecionado: String?, modo: String, eixo: String) {
        renderizador.configurarGizmo(idSelecionado, modo, eixo)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        parent?.requestDisallowInterceptTouchEvent(
            event.actionMasked != MotionEvent.ACTION_UP &&
                event.actionMasked != MotionEvent.ACTION_CANCEL
        )
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                gestoMultitoque = false
                toqueX = event.x
                toqueY = event.y
                toqueInicialX = event.x
                toqueInicialY = event.y
                if (modoManipulacao != "Selecionar" && !objetoBloqueado) {
                    val eixoDetectado = renderizador.detectarEixoGizmo(event.x, event.y, width, height)
                    if (eixoDetectado != null) eixoManipulacao = eixoDetectado
                    anguloGizmoAnterior = if (modoManipulacao == "Girar") {
                        renderizador.anguloNoAnel(eixoManipulacao, event.x, event.y, width, height)
                    } else null
                    onManipulacaoIniciada?.invoke()
                }
                return true
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2) {
                    gestoMultitoque = true
                    anguloGizmoAnterior = null
                    distanciaAnterior = distancia(event)
                    val centro = centro(event)
                    centroAnteriorX = centro.first
                    centroAnteriorY = centro.second
                    centroAnteriorValido = true
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val nova = distancia(event)
                    val centroAtual = centro(event)

                    if (centroAnteriorValido) {
                        renderizador.deslocarCamera(
                            centroAtual.first - centroAnteriorX,
                            centroAtual.second - centroAnteriorY,
                            height
                        )
                    }
                    centroAnteriorX = centroAtual.first
                    centroAnteriorY = centroAtual.second
                    centroAnteriorValido = true

                    if (distanciaAnterior > 0f && nova > 0f) {
                        renderizador.ajustarZoom(distanciaAnterior / nova)
                    }
                    distanciaAnterior = nova
                } else {
                    val deltaX = event.x - toqueX
                    val deltaY = event.y - toqueY
                    if (!gestoMultitoque && modoManipulacao != "Selecionar" && !objetoBloqueado) {
                        val deslocamento = if (modoManipulacao == "Girar") {
                            val anguloAtual = renderizador.anguloNoAnel(
                                eixoManipulacao, event.x, event.y, width, height
                            )
                            val anterior = anguloGizmoAnterior
                            anguloGizmoAnterior = anguloAtual
                            if (anguloAtual != null && anterior != null) {
                                CalculoRotacaoGizmo.diferencaAngular(anterior, anguloAtual)
                            } else 0f
                        } else {
                            renderizador.calcularDeslocamentoFisicoNoEixo(deltaX, deltaY)
                        }
                        onManipular?.invoke(eixoManipulacao, deslocamento)
                    } else if (!gestoMultitoque && modoManipulacao == "Selecionar") {
                        renderizador.girar(deltaX, deltaY)
                    }

                    toqueX = event.x
                    toqueY = event.y
                }

                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                distanciaAnterior = 0f

                val indiceLiberado = event.actionIndex
                val centroRestante = centro(event, indiceLiberado)
                centroAnteriorX = centroRestante.first
                centroAnteriorY = centroRestante.second
                centroAnteriorValido = event.pointerCount > 2

                val indiceRestante = if (indiceLiberado == 0) 1 else 0
                if (indiceRestante < event.pointerCount) {
                    toqueX = event.getX(indiceRestante)
                    toqueY = event.getY(indiceRestante)
                }

                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                if (event.actionMasked == MotionEvent.ACTION_UP && !gestoMultitoque && modoManipulacao == "Selecionar" &&
                    kotlin.math.hypot((event.x - toqueInicialX).toDouble(), (event.y - toqueInicialY).toDouble()) < 12.0
                ) {
                    queueEvent {
                        val resultado = renderizador.selecionarElementoNaTela(
                            event.x, event.y, width, height, modoSelecaoMalha
                        )
                        post {
                            resultado?.let { (id, elemento) ->
                                onElementoSelecionado?.invoke(id, elemento)
                            }
                        }
                    }
                }
                distanciaAnterior = 0f
                centroAnteriorValido = false
                gestoMultitoque = false
                anguloGizmoAnterior = null
                onManipulacaoFinalizada?.invoke()
                return true
            }
        }

        return true
    }

    private fun distancia(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return sqrt(dx * dx + dy * dy)
    }

    private fun centro(event: MotionEvent, ignorarIndice: Int = -1): Pair<Float, Float> {
        var somaX = 0f
        var somaY = 0f
        var quantidade = 0
        for (indice in 0 until event.pointerCount) {
            if (indice == ignorarIndice) continue
            somaX += event.getX(indice)
            somaY += event.getY(indice)
            quantidade++
        }
        if (quantidade == 0) return 0f to 0f
        return (somaX / quantidade) to (somaY / quantidade)
    }
}

private class Renderizador3D : GLSurfaceView.Renderer {

    @Volatile
    private var projeto = Projeto3D(
        nome = "Visualização",
        pecas = listOf(
            Peca3D(
                nome = "Cubo",
                tipo = "Cubo",
                largura = 20f,
                profundidade = 20f,
                altura = 20f
            )
        )
    )

    @Volatile
    private var rotacaoX = -20f

    @Volatile
    private var rotacaoY = 25f

    @Volatile
    private var zoom = 3.2f
    @Volatile
    private var mostrarGrade = true
    @Volatile
    private var mostrarEixos = true
    @Volatile
    private var mostrarWireframe = false
    @Volatile
    private var projecaoOrtografica = false
    @Volatile
    private var larguraViewport = 1
    @Volatile
    private var alturaViewport = 1
    @Volatile
    private var panCameraX = 0f

    @Volatile
    private var panCameraY = 0f

    @Volatile
    private var milimetrosPorPixelArrasto = 0.1f

    @Volatile
    private var idPecaSelecionada: String? = null

    @Volatile
    private var modoGizmo = "Selecionar"

    @Volatile
    private var eixoGizmo = "X"

    @Volatile
    private var idPecaFaceSelecionada: String? = null

    @Volatile
    private var indiceFaceSelecionada: Int = -1

    @Volatile
    private var idPecaElementoSelecionado: String? = null

    @Volatile
    private var elementoSelecionado: ResultadoSelecaoMalha? = null

    @Volatile
    private var malhaElementoSelecionado: com.rplfeliciano.impressiona3d.models.Malha3D? = null

    @Volatile
    private var direcaoArrastoTelaX = 1f

    @Volatile
    private var direcaoArrastoTelaY = 0f

    private var programa = 0

    private val matrizProjecao = FloatArray(16)
    private val matrizCamera = FloatArray(16)
    private val matrizModelo = FloatArray(16)
    private val matrizMvp = FloatArray(16)
    private val matrizRotacaoGlobal = FloatArray(16)
    private val matrizCameraRotacionada = FloatArray(16)

    private val geometriaCubo by lazy { criarCubo() }
    private val geometriaCilindro by lazy { criarCilindro() }
    private val geometriasPersonalizadas = HashMap<String, FloatArray>()
    private val geometriaGradeViewport by lazy {
        val dados = FloatArray(21 * 2 * 2 * 6)
        var indice = 0
        for (passo in 0..20) {
            val p = -2.5f + passo * 0.25f
            val linha = floatArrayOf(
                -2.5f, -1.02f, p, 0f, 1f, 0f, 2.5f, -1.02f, p, 0f, 1f, 0f,
                p, -1.02f, -2.5f, 0f, 1f, 0f, p, -1.02f, 2.5f, 0f, 1f, 0f
            )
            linha.forEach { dados[indice++] = it }
        }
        dados
    }
    private val geometriaEixoX = floatArrayOf(-2.7f, 0f, 0f, 0f, 0f, 1f, 2.7f, 0f, 0f, 0f, 0f, 1f)
    private val geometriaEixoY = floatArrayOf(0f, -2.7f, 0f, 0f, 0f, 1f, 0f, 2.7f, 0f, 0f, 0f, 1f)
    private val geometriaEixoZ = floatArrayOf(0f, 0f, -2.7f, 0f, 0f, 1f, 0f, 0f, 2.7f, 0f, 0f, 1f)

    private fun malhaParaSelecao(peca: Peca3D): com.rplfeliciano.impressiona3d.models.Malha3D =
        when {
            peca.malhaPersonalizada != null -> MalhaPecaEditor.obterMalha(peca).let { m ->
                m.copy(vertices = m.vertices.map { Vertice3D(it.x * 0.5f, it.y * 0.5f, it.z * 0.5f) })
            }
            peca.tipo == "Cilindro" -> MalhaPecaEditor.obterMalha(peca).let { m ->
                m.copy(vertices = m.vertices.map { Vertice3D(it.x * 0.5f, it.y * 0.5f, it.z * 0.5f) })
            }
            else -> FabricaMalhas3D.criarCubo(nome = peca.nome, largura = 1f, altura = 1f, profundidade = 1f)
        }

    fun selecionarElementoNaTela(
        x: Float, y: Float, largura: Int, altura: Int, modo: ModoSelecaoMalha
    ): Pair<String, ResultadoSelecaoMalha>? {
        if (largura <= 0 || altura <= 0) return null
        val pecasVisiveis = projeto.pecas.filter { it.visivel }
        if (pecasVisiveis.isEmpty()) return null
        val extensao = pecasVisiveis.maxOf {
            maxOf(it.largura + kotlin.math.abs(it.x) * 2f,
                it.profundidade + kotlin.math.abs(it.z) * 2f,
                it.altura + kotlin.math.abs(it.y) * 2f)
        }.coerceAtLeast(20f)
        // Matrizes locais evitam disputa com a thread OpenGL durante o toque.
        val projecaoLocal = FloatArray(16)
        val cameraLocal = FloatArray(16)
        val rotacaoGlobalLocal = FloatArray(16)
        val cameraRotacionadaLocal = FloatArray(16)
        val modeloLocal = FloatArray(16)
        if (projecaoOrtografica) {
            val meiaAltura = (zoom * 0.78f).coerceIn(0.8f, 12f)
            val aspecto = largura.toFloat() / altura.toFloat()
            Matrix.orthoM(projecaoLocal, 0, -meiaAltura * aspecto, meiaAltura * aspecto, -meiaAltura, meiaAltura, 0.1f, 200f)
        } else {
            Matrix.perspectiveM(projecaoLocal, 0, 42f, largura.toFloat() / altura.toFloat(), 0.1f, 200f)
        }
        Matrix.setLookAtM(cameraLocal, 0, 0f, 0f, zoom, 0f, 0f, 0f, 0f, 1f, 0f)
        aplicarPanCamera(cameraLocal)
        Matrix.setIdentityM(rotacaoGlobalLocal, 0)
        Matrix.rotateM(rotacaoGlobalLocal, 0, rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(rotacaoGlobalLocal, 0, rotacaoY, 0f, 1f, 0f)
        Matrix.multiplyMM(cameraRotacionadaLocal, 0, cameraLocal, 0, rotacaoGlobalLocal, 0)
        val matrizVistaProjecao = FloatArray(16)
        Matrix.multiplyMM(matrizVistaProjecao, 0, projecaoLocal, 0, cameraRotacionadaLocal, 0)
        val inversaVistaProjecao = FloatArray(16)
        if (!Matrix.invertM(inversaVistaProjecao, 0, matrizVistaProjecao, 0)) return null
        val ndcX = 2f * x / largura - 1f
        val ndcY = 1f - 2f * y / altura
        fun pontoMundo(z: Float): FloatArray? {
            val saida = FloatArray(4)
            Matrix.multiplyMV(saida, 0, inversaVistaProjecao, 0, floatArrayOf(ndcX, ndcY, z, 1f), 0)
            if (kotlin.math.abs(saida[3]) < 1e-7f) return null
            return floatArrayOf(saida[0] / saida[3], saida[1] / saida[3], saida[2] / saida[3])
        }
        val perto = pontoMundo(-1f) ?: return null
        val longe = pontoMundo(1f) ?: return null
        val dxRaio = longe[0] - perto[0]
        val dyRaio = longe[1] - perto[1]
        val dzRaio = longe[2] - perto[2]
        val tamanhoRaio = sqrt(dxRaio * dxRaio + dyRaio * dyRaio + dzRaio * dzRaio)
        if (tamanhoRaio < 1e-7f) return null
        val raioMundo = RaioSelecao3D(
            perto[0], perto[1], perto[2],
            dxRaio / tamanhoRaio, dyRaio / tamanhoRaio, dzRaio / tamanhoRaio
        )
        var melhor: Pair<String, ResultadoSelecaoMalha>? = null
        var melhorMalha: com.rplfeliciano.impressiona3d.models.Malha3D? = null
        pecasVisiveis.forEach { peca ->
            val malhaLocal = malhaParaSelecao(peca)
            Matrix.setIdentityM(modeloLocal, 0)
            Matrix.translateM(modeloLocal, 0, peca.x / extensao * 2f, peca.y / extensao * 2f, peca.z / extensao * 2f)
            Matrix.rotateM(modeloLocal, 0, peca.rotacaoX, 1f, 0f, 0f)
            Matrix.rotateM(modeloLocal, 0, peca.rotacaoY, 0f, 1f, 0f)
            Matrix.rotateM(modeloLocal, 0, peca.rotacaoZ, 0f, 0f, 1f)
            Matrix.scaleM(modeloLocal, 0, peca.largura / extensao * 2f, peca.altura / extensao * 2f, peca.profundidade / extensao * 2f)
            val verticesMundo = malhaLocal.vertices.map { vertice ->
                val transformado = FloatArray(4)
                Matrix.multiplyMV(
                    transformado, 0, modeloLocal, 0,
                    floatArrayOf(vertice.x, vertice.y, vertice.z, 1f), 0
                )
                val w = if (kotlin.math.abs(transformado[3]) < 1e-7f) 1f else transformado[3]
                Vertice3D(transformado[0] / w, transformado[1] / w, transformado[2] / w)
            }
            val malhaMundo = malhaLocal.copy(vertices = verticesMundo)
            val resultado = SeletorMalha3D.selecionar(malhaMundo, raioMundo, modo) ?: return@forEach
            val anterior = melhor?.second
            if (anterior == null ||
                resultado.profundidade < anterior.profundidade - 1e-6f ||
                (kotlin.math.abs(resultado.profundidade - anterior.profundidade) <= 1e-6f &&
                    resultado.distancia < anterior.distancia)
            ) {
                melhor = peca.id to resultado
                melhorMalha = malhaLocal
            }
        }
        idPecaElementoSelecionado = melhor?.first
        elementoSelecionado = melhor?.second
        malhaElementoSelecionado = melhorMalha
        idPecaFaceSelecionada = melhor?.first?.takeIf { modo == ModoSelecaoMalha.FACE }
        indiceFaceSelecionada = melhor?.second?.indiceFace ?: -1
        return melhor
    }

    fun definirProjeto(novo: Projeto3D) {
        projeto = novo
        val idSelecionado = idPecaElementoSelecionado
        if (idSelecionado != null) {
            val novaMalha = novo.pecas.firstOrNull { it.id == idSelecionado }?.let(::malhaParaSelecao)
            val malhaAnterior = malhaElementoSelecionado
            val topologiaMudou = malhaAnterior != null && novaMalha != null &&
                (malhaAnterior.vertices != novaMalha.vertices || malhaAnterior.faces != novaMalha.faces)
            if (topologiaMudou || novaMalha == null) {
                idPecaElementoSelecionado = null
                elementoSelecionado = null
                idPecaFaceSelecionada = null
                indiceFaceSelecionada = -1
                malhaElementoSelecionado = null
            } else {
                malhaElementoSelecionado = novaMalha
            }
        }
    }

    fun configurarGizmo(idSelecionado: String?, modo: String, eixo: String) {
        idPecaSelecionada = idSelecionado
        modoGizmo = modo
        eixoGizmo = eixo
    }

    /**
     * Seleciona o eixo pelo toque direto nos manipuladores projetados.
     * Retorna null quando o toque não atingiu uma alça.
     */
    fun detectarEixoGizmo(telaX: Float, telaY: Float, larguraTela: Int, alturaTela: Int): String? {
        val peca = projeto.pecas.firstOrNull { it.id == idPecaSelecionada && it.visivel } ?: return null
        if (larguraTela <= 0 || alturaTela <= 0) return null
        val pecasVisiveis = projeto.pecas.filter { it.visivel }
        val extensao = pecasVisiveis.maxOfOrNull {
            maxOf(it.largura + kotlin.math.abs(it.x) * 2f,
                it.profundidade + kotlin.math.abs(it.z) * 2f,
                it.altura + kotlin.math.abs(it.y) * 2f)
        }?.coerceAtLeast(20f) ?: 20f

        val camera = FloatArray(16)
        val rotacaoGlobal = FloatArray(16)
        val cameraRotacionada = FloatArray(16)
        val modelo = FloatArray(16)
        val mvp = FloatArray(16)
        Matrix.setLookAtM(camera, 0, 0f, 0f, zoom, 0f, 0f, 0f, 0f, 1f, 0f)
        aplicarPanCamera(camera)
        Matrix.setIdentityM(rotacaoGlobal, 0)
        Matrix.rotateM(rotacaoGlobal, 0, rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(rotacaoGlobal, 0, rotacaoY, 0f, 1f, 0f)
        Matrix.multiplyMM(cameraRotacionada, 0, camera, 0, rotacaoGlobal, 0)
        Matrix.setIdentityM(modelo, 0)
        Matrix.translateM(modelo, 0, peca.x / extensao * 2f, peca.y / extensao * 2f, peca.z / extensao * 2f)
        Matrix.rotateM(modelo, 0, peca.rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(modelo, 0, peca.rotacaoY, 0f, 1f, 0f)
        Matrix.rotateM(modelo, 0, peca.rotacaoZ, 0f, 0f, 1f)
        Matrix.scaleM(modelo, 0, 0.82f, 0.82f, 0.82f)
        Matrix.multiplyMM(mvp, 0, cameraRotacionada, 0, modelo, 0)
        Matrix.multiplyMM(mvp, 0, matrizProjecao, 0, mvp, 0)

        fun projetar(x: Float, y: Float, z: Float): Pair<Float, Float>? {
            val clip = FloatArray(4)
            Matrix.multiplyMV(clip, 0, mvp, 0, floatArrayOf(x, y, z, 1f), 0)
            if (clip[3] <= 0.0001f) return null
            return Pair((clip[0] / clip[3] + 1f) * larguraTela / 2f,
                (1f - clip[1] / clip[3]) * alturaTela / 2f)
        }
        fun distanciaSegmento(a: Pair<Float, Float>, b: Pair<Float, Float>): Float {
            val dx = b.first - a.first
            val dy = b.second - a.second
            val l2 = dx * dx + dy * dy
            val t = if (l2 < 0.0001f) 0f else
                (((telaX - a.first) * dx + (telaY - a.second) * dy) / l2).coerceIn(0f, 1f)
            val px = a.first + t * dx
            val py = a.second + t * dy
            return sqrt((telaX - px) * (telaX - px) + (telaY - py) * (telaY - py))
        }

        var eixoEscolhido: String? = null
        var menorDistancia = 30f
        if (modoGizmo == "Girar") {
            val planos = listOf(Triple("X", 1, 2), Triple("Y", 0, 2), Triple("Z", 0, 1))
            planos.forEach { (nome, a, b) ->
                var anterior: Pair<Float, Float>? = null
                for (i in 0..64) {
                    val angulo = (2.0 * Math.PI * i / 64.0).toFloat()
                    val coords = FloatArray(3)
                    coords[a] = 0.72f * cos(angulo)
                    coords[b] = 0.72f * sin(angulo)
                    val atual = projetar(coords[0], coords[1], coords[2])
                    if (anterior != null && atual != null) {
                        val d = distanciaSegmento(anterior, atual)
                        if (d < menorDistancia) { menorDistancia = d; eixoEscolhido = nome }
                    }
                    anterior = atual
                }
            }
        } else {
            val eixos = listOf(Triple("X", 0.95f, 0), Triple("Y", 0.95f, 1), Triple("Z", 0.95f, 2))
            eixos.forEach { (nome, fim, indice) ->
                val inicio = projetar(0f, 0f, 0f)
                val coordenadas = FloatArray(3)
                coordenadas[indice] = fim
                val final = projetar(coordenadas[0], coordenadas[1], coordenadas[2])
                if (inicio != null && final != null) {
                    val d = distanciaSegmento(inicio, final)
                    if (d < menorDistancia) { menorDistancia = d; eixoEscolhido = nome }
                }
            }
        }
        if (eixoEscolhido != null) eixoGizmo = eixoEscolhido!!
        val eixoParaArrasto = eixoEscolhido ?: eixoGizmo
        val indiceEixo = when (eixoParaArrasto) {
            "X" -> 0
            "Y" -> 1
            else -> 2
        }
        val coordenadasEixo = FloatArray(3)
        coordenadasEixo[indiceEixo] = 0.95f
        val origemProjetada = projetar(0f, 0f, 0f)
        val fimProjetado = projetar(coordenadasEixo[0], coordenadasEixo[1], coordenadasEixo[2])
        if (origemProjetada != null && fimProjetado != null) {
            val dx = fimProjetado.first - origemProjetada.first
            val dy = fimProjetado.second - origemProjetada.second
            val comprimento = sqrt(dx * dx + dy * dy)
            if (comprimento > 0.5f) {
                direcaoArrastoTelaX = dx / comprimento
                direcaoArrastoTelaY = dy / comprimento
                // O comprimento projetado do gizmo converte pixels em milímetros
                // reais, levando em conta zoom, perspectiva e escala da cena.
                milimetrosPorPixelArrasto = (
                    0.95f * 0.82f * extensao * 0.5f / comprimento
                ).coerceIn(0.001f, 25f)
            } else {
                direcaoArrastoTelaX = if (eixoParaArrasto == "Y") 0f else 1f
                direcaoArrastoTelaY = if (eixoParaArrasto == "Y") -1f else 0f
                // Próximo de uma vista de ponta, o eixo quase não tem projeção.
                // Mantém uma sensibilidade conservadora para evitar saltos.
                milimetrosPorPixelArrasto = 0.1f
            }
        }
        return eixoEscolhido
    }

    fun calcularDeslocamentoFisicoNoEixo(deltaX: Float, deltaY: Float): Float {
        val deslocamentoNaTela = deltaX * direcaoArrastoTelaX + deltaY * direcaoArrastoTelaY
        val deslocamentoMm = deslocamentoNaTela * milimetrosPorPixelArrasto
        return deslocamentoMm.takeIf { it.isFinite() } ?: 0f
    }
    /**
     * Retorna o parâmetro angular do ponto mais próximo no anel projetado.
     * A amostragem considera a perspectiva e a inclinação atual da câmera.
     */
    fun anguloNoAnel(eixo: String, telaX: Float, telaY: Float, larguraTela: Int, alturaTela: Int): Float? {
        val peca = projeto.pecas.firstOrNull { it.id == idPecaSelecionada && it.visivel } ?: return null
        if (larguraTela <= 0 || alturaTela <= 0) return null
        val pecasVisiveis = projeto.pecas.filter { it.visivel }
        val extensao = pecasVisiveis.maxOfOrNull {
            maxOf(it.largura + kotlin.math.abs(it.x) * 2f,
                it.profundidade + kotlin.math.abs(it.z) * 2f,
                it.altura + kotlin.math.abs(it.y) * 2f)
        }?.coerceAtLeast(20f) ?: 20f
        val camera = FloatArray(16)
        val rotacaoGlobal = FloatArray(16)
        val cameraRotacionada = FloatArray(16)
        val modelo = FloatArray(16)
        val mvp = FloatArray(16)
        Matrix.setLookAtM(camera, 0, 0f, 0f, zoom, 0f, 0f, 0f, 0f, 1f, 0f)
        aplicarPanCamera(camera)
        Matrix.setIdentityM(rotacaoGlobal, 0)
        Matrix.rotateM(rotacaoGlobal, 0, rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(rotacaoGlobal, 0, rotacaoY, 0f, 1f, 0f)
        Matrix.multiplyMM(cameraRotacionada, 0, camera, 0, rotacaoGlobal, 0)
        Matrix.setIdentityM(modelo, 0)
        Matrix.translateM(modelo, 0, peca.x / extensao * 2f, peca.y / extensao * 2f, peca.z / extensao * 2f)
        Matrix.rotateM(modelo, 0, peca.rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(modelo, 0, peca.rotacaoY, 0f, 1f, 0f)
        Matrix.rotateM(modelo, 0, peca.rotacaoZ, 0f, 0f, 1f)
        Matrix.scaleM(modelo, 0, 0.82f, 0.82f, 0.82f)
        Matrix.multiplyMM(mvp, 0, cameraRotacionada, 0, modelo, 0)
        Matrix.multiplyMM(mvp, 0, matrizProjecao, 0, mvp, 0)

        fun projetar(x: Float, y: Float, z: Float): Pair<Float, Float>? {
            val clip = FloatArray(4)
            Matrix.multiplyMV(clip, 0, mvp, 0, floatArrayOf(x, y, z, 1f), 0)
            if (clip[3] <= 0.0001f) return null
            return Pair((clip[0] / clip[3] + 1f) * larguraTela / 2f,
                (1f - clip[1] / clip[3]) * alturaTela / 2f)
        }

        val indices = when (eixo) {
            "X" -> 1 to 2
            "Y" -> 0 to 2
            else -> 0 to 1
        }
        var melhorAngulo: Float? = null
        var menorDistancia = Float.MAX_VALUE
        for (i in 0 until 360) {
            val angulo = (2.0 * Math.PI * i / 360.0).toFloat()
            val coords = FloatArray(3)
            coords[indices.first] = 0.72f * cos(angulo)
            coords[indices.second] = 0.72f * sin(angulo)
            val ponto = projetar(coords[0], coords[1], coords[2]) ?: continue
            val dx = ponto.first - telaX
            val dy = ponto.second - telaY
            val distancia = dx * dx + dy * dy
            if (distancia < menorDistancia) {
                menorDistancia = distancia
                melhorAngulo = Math.toDegrees(angulo.toDouble()).toFloat()
            }
        }
        return if (menorDistancia <= 70f * 70f) melhorAngulo else null
    }


    fun girar(dx: Float, dy: Float) {
        rotacaoY += dx * 0.6f
        rotacaoX = (rotacaoX + dy * 0.6f).coerceIn(-89f, 89f)
    }

    fun ajustarZoom(fator: Float) {
        if (!fator.isFinite() || fator <= 0f) return
        zoom = (zoom * fator).coerceIn(1.5f, 12f)
        if (projecaoOrtografica) atualizarMatrizProjecao()
    }

    fun configurarExibicao(grade: Boolean, eixos: Boolean, wireframe: Boolean) {
        mostrarGrade = grade
        mostrarEixos = eixos
        mostrarWireframe = wireframe
    }

    fun definirProjecaoOrtografica(ativar: Boolean) {
        projecaoOrtografica = ativar
        atualizarMatrizProjecao()
    }

    private fun atualizarMatrizProjecao() {
        val w = larguraViewport.coerceAtLeast(1)
        val h = alturaViewport.coerceAtLeast(1)
        val aspecto = w.toFloat() / h.toFloat()
        if (projecaoOrtografica) {
            val meiaAltura = (zoom * 0.78f).coerceIn(0.8f, 12f)
            Matrix.orthoM(matrizProjecao, 0, -meiaAltura * aspecto, meiaAltura * aspecto, -meiaAltura, meiaAltura, 0.1f, 200f)
        } else {
            Matrix.perspectiveM(matrizProjecao, 0, 42f, aspecto, 0.1f, 200f)
        }
    }

    private fun desenharLinhasViewport(
        linhas: FloatArray,
        cor: FloatArray,
        atributoPosicao: Int,
        atributoNormal: Int,
        uniformeMvp: Int
    ) {
        if (linhas.isEmpty()) return
        val buffer = ByteBuffer.allocateDirect(linhas.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(linhas); position(0) }
        GLES20.glUniformMatrix4fv(uniformeMvp, 1, false, matrizMvp, 0)
        val corUniforme = GLES20.glGetUniformLocation(programa, "uColor")
        GLES20.glUniform4f(corUniforme, cor[0], cor[1], cor[2], cor[3])
        GLES20.glEnableVertexAttribArray(atributoPosicao)
        GLES20.glEnableVertexAttribArray(atributoNormal)
        buffer.position(0)
        GLES20.glVertexAttribPointer(atributoPosicao, 3, GLES20.GL_FLOAT, false, 24, buffer)
        buffer.position(3)
        GLES20.glVertexAttribPointer(atributoNormal, 3, GLES20.GL_FLOAT, false, 24, buffer)
        GLES20.glLineWidth(1f)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, linhas.size / 6)
        GLES20.glDisableVertexAttribArray(atributoPosicao)
        GLES20.glDisableVertexAttribArray(atributoNormal)
    }

    private fun desenharGradeEixos(
        atributoPosicao: Int,
        atributoNormal: Int,
        uniformeMvp: Int
    ) {
        Matrix.setIdentityM(matrizModelo, 0)
        Matrix.multiplyMM(matrizMvp, 0, matrizCameraRotacionada, 0, matrizModelo, 0)
        Matrix.multiplyMM(matrizMvp, 0, matrizProjecao, 0, matrizMvp, 0)

        if (mostrarGrade) {
            desenharLinhasViewport(geometriaGradeViewport, floatArrayOf(0.25f, 0.39f, 0.34f, 0.48f), atributoPosicao, atributoNormal, uniformeMvp)
        }
        if (mostrarEixos) {
            desenharLinhasViewport(geometriaEixoX, floatArrayOf(1f, 0.25f, 0.22f, 1f), atributoPosicao, atributoNormal, uniformeMvp)
            desenharLinhasViewport(geometriaEixoY, floatArrayOf(0.25f, 0.9f, 0.4f, 1f), atributoPosicao, atributoNormal, uniformeMvp)
            desenharLinhasViewport(geometriaEixoZ, floatArrayOf(0.25f, 0.55f, 1f, 1f), atributoPosicao, atributoNormal, uniformeMvp)
        }
    }

    fun definirVisaoCamera(orientacao: String) {
        val angulos = when (orientacao.trim().lowercase(Locale.ROOT)) {
            "frente" -> 0f to 0f
            "trás", "tras" -> 0f to 180f
            "direita" -> 0f to 90f
            "esquerda" -> 0f to -90f
            "topo" -> -89f to 0f
            "base" -> 89f to 0f
            "isométrica", "isometrica", "perspectiva" -> -20f to 25f
            else -> return
        }
        rotacaoX = angulos.first
        rotacaoY = angulos.second
        panCameraX = 0f
        panCameraY = 0f
        zoom = 3.2f
        if (projecaoOrtografica) atualizarMatrizProjecao()
    }

    fun deslocarCamera(deltaX: Float, deltaY: Float, alturaViewport: Int) {
        val novoPan = PanCamera3D.calcular(
            panCameraX, panCameraY, deltaX, deltaY, alturaViewport, zoom
        )
        panCameraX = novoPan.first
        panCameraY = novoPan.second
    }

    private fun aplicarPanCamera(matrizCamera: FloatArray) {
        Matrix.translateM(matrizCamera, 0, panCameraX, panCameraY, 0f)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.055f, 0.10f, 0.16f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        programa = criarPrograma(VERTEX_SHADER, FRAGMENT_SHADER)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        larguraViewport = width.coerceAtLeast(1)
        alturaViewport = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, larguraViewport, alturaViewport)
        atualizarMatrizProjecao()
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT
        )

        if (programa == 0) return

        val pecasVisiveis = projeto.pecas.filter { it.visivel }
        if (pecasVisiveis.isEmpty()) return

        val extensao = pecasVisiveis.maxOf {
            maxOf(
                it.largura + kotlin.math.abs(it.x) * 2f,
                it.profundidade + kotlin.math.abs(it.z) * 2f,
                it.altura + kotlin.math.abs(it.y) * 2f
            )
        }.coerceAtLeast(20f)

        Matrix.setLookAtM(
            matrizCamera,
            0,
            0f, 0f, zoom,
            0f, 0f, 0f,
            0f, 1f, 0f
        )
        aplicarPanCamera(matrizCamera)

        Matrix.setIdentityM(matrizRotacaoGlobal, 0)

        Matrix.rotateM(matrizRotacaoGlobal, 0, rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(matrizRotacaoGlobal, 0, rotacaoY, 0f, 1f, 0f)

        Matrix.multiplyMM(
            matrizCameraRotacionada,
            0,
            matrizCamera,
            0,
            matrizRotacaoGlobal,
            0
        )

        GLES20.glUseProgram(programa)

        val posicao = GLES20.glGetAttribLocation(programa, "aPosition")
        val normal = GLES20.glGetAttribLocation(programa, "aNormal")
        val localMvp = GLES20.glGetUniformLocation(programa, "uMVP")
        val localCor = GLES20.glGetUniformLocation(programa, "uColor")

        desenharGradeEixos(posicao, normal, localMvp)

        pecasVisiveis.forEachIndexed { indice, peca ->
            val vertices = when {
                peca.malhaPersonalizada != null ->
                    geometriasPersonalizadas.getOrPut(
                        "${peca.id}:${peca.malhaPersonalizada.hashCode()}"
                    ) {
                        criarGeometriaPersonalizada(peca)
                    }
                peca.tipo == "Cilindro" -> geometriaCilindro
                else -> geometriaCubo
            }

            val buffer = ByteBuffer.allocateDirect(vertices.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(vertices)
                    position(0)
                }

            Matrix.setIdentityM(matrizModelo, 0)

            Matrix.translateM(
                matrizModelo,
                0,
                peca.x / extensao * 2f,
                peca.y / extensao * 2f,
                peca.z / extensao * 2f
            )

            Matrix.rotateM(matrizModelo, 0, peca.rotacaoX, 1f, 0f, 0f)
            Matrix.rotateM(matrizModelo, 0, peca.rotacaoY, 0f, 1f, 0f)
            Matrix.rotateM(matrizModelo, 0, peca.rotacaoZ, 0f, 0f, 1f)

            Matrix.scaleM(
                matrizModelo,
                0,
                peca.largura / extensao * 2f,
                peca.altura / extensao * 2f,
                peca.profundidade / extensao * 2f
            )

            Matrix.multiplyMM(
                matrizMvp,
                0,
                matrizCameraRotacionada,
                0,
                matrizModelo,
                0
            )

            Matrix.multiplyMM(
                matrizMvp,
                0,
                matrizProjecao,
                0,
                matrizMvp,
                0
            )

            GLES20.glUniformMatrix4fv(localMvp, 1, false, matrizMvp, 0)

            val cor = if (indice % 2 == 0) {
                floatArrayOf(0f, 0.78f, 0.96f, 1f)
            } else {
                floatArrayOf(1f, 0.48f, 0.12f, 1f)
            }

            GLES20.glUniform4f(localCor, cor[0], cor[1], cor[2], cor[3])

            buffer.position(0)
            GLES20.glEnableVertexAttribArray(posicao)
            GLES20.glVertexAttribPointer(
                posicao, 3, GLES20.GL_FLOAT, false, 24, buffer
            )

            buffer.position(3)
            GLES20.glEnableVertexAttribArray(normal)
            GLES20.glVertexAttribPointer(
                normal, 3, GLES20.GL_FLOAT, false, 24, buffer
            )

            GLES20.glDrawArrays(
                GLES20.GL_TRIANGLES,
                0,
                vertices.size / 6
            )

            if (mostrarWireframe) {
                val linhas = FloatArray((vertices.size / 18) * 36)
                var cursor = 0
                var indiceVertice = 0
                while (indiceVertice + 17 < vertices.size) {
                    val offsets = intArrayOf(0, 6, 6, 12, 12, 0)
                    offsets.forEach { deslocamento ->
                        for (componente in 0 until 3) linhas[cursor++] = vertices[indiceVertice + deslocamento + componente]
                        for (componente in 3 until 6) linhas[cursor++] = vertices[indiceVertice + deslocamento + componente]
                    }
                    indiceVertice += 18
                }
                val bufferLinhas = ByteBuffer.allocateDirect(cursor * 4)
                    .order(ByteOrder.nativeOrder()).asFloatBuffer()
                    .apply { put(linhas, 0, cursor); position(0) }
                GLES20.glUniform4f(localCor, 0.025f, 0.055f, 0.045f, 1f)
                GLES20.glLineWidth(1.2f)
                GLES20.glEnableVertexAttribArray(posicao)
                GLES20.glEnableVertexAttribArray(normal)
                bufferLinhas.position(0)
                GLES20.glVertexAttribPointer(posicao, 3, GLES20.GL_FLOAT, false, 24, bufferLinhas)
                bufferLinhas.position(3)
                GLES20.glVertexAttribPointer(normal, 3, GLES20.GL_FLOAT, false, 24, bufferLinhas)
                GLES20.glDrawArrays(GLES20.GL_LINES, 0, cursor / 6)
                GLES20.glDisableVertexAttribArray(posicao)
                GLES20.glDisableVertexAttribArray(normal)
                GLES20.glLineWidth(1f)
            }

            if (peca.id == idPecaFaceSelecionada && indiceFaceSelecionada >= 0) {
                // A ordem de triângulos da malha-base do cubo é diferente
                // da ordem usada pelo buffer OpenGL do cubo primitivo.
                val trianguloRender = if (peca.malhaPersonalizada == null && peca.tipo != "Cilindro") {
                    intArrayOf(2, 3, 0, 1, 6, 7, 4, 5, 8, 9, 10, 11)
                        .getOrNull(indiceFaceSelecionada) ?: -1
                } else indiceFaceSelecionada
                val inicioFace = trianguloRender * 18
                if (trianguloRender >= 0 && inicioFace + 18 <= vertices.size) {
                    val dadosFace = vertices.copyOfRange(inicioFace, inicioFace + 18)
                    val bufferFace = ByteBuffer.allocateDirect(dadosFace.size * 4)
                        .order(ByteOrder.nativeOrder()).asFloatBuffer()
                        .apply { put(dadosFace); position(0) }
                    GLES20.glUniform4f(localCor, 1f, 0.78f, 0.12f, 1f)
                    GLES20.glEnable(GLES20.GL_POLYGON_OFFSET_FILL)
                    GLES20.glPolygonOffset(-1f, -1f)
                    bufferFace.position(0)
                    GLES20.glVertexAttribPointer(posicao, 3, GLES20.GL_FLOAT, false, 24, bufferFace)
                    bufferFace.position(3)
                    GLES20.glVertexAttribPointer(normal, 3, GLES20.GL_FLOAT, false, 24, bufferFace)
                    GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 3)
                    GLES20.glDisable(GLES20.GL_POLYGON_OFFSET_FILL)
                }
            }

            if (peca.id == idPecaElementoSelecionado) {
                val selecionado = elementoSelecionado
                val malhaSelecao = malhaElementoSelecionado ?: malhaParaSelecao(peca)
                when (selecionado?.modo) {
                    ModoSelecaoMalha.VERTICE -> {
                        val indice = selecionado.indiceVertice
                        val vertice = indice?.let { malhaSelecao.vertices.getOrNull(it) }
                        if (vertice != null) {
                            val marcador = floatArrayOf(vertice.x, vertice.y, vertice.z, 0f, 0f, 1f)
                            val bufferMarcador = ByteBuffer.allocateDirect(marcador.size * 4)
                                .order(ByteOrder.nativeOrder()).asFloatBuffer()
                                .apply { put(marcador); position(0) }
                            GLES20.glUniform4f(localCor, 1f, 0.35f, 0.12f, 1f)
                            GLES20.glVertexAttribPointer(posicao, 3, GLES20.GL_FLOAT, false, 24, bufferMarcador)
                            bufferMarcador.position(3)
                            GLES20.glVertexAttribPointer(normal, 3, GLES20.GL_FLOAT, false, 24, bufferMarcador)
                            GLES20.glDrawArrays(GLES20.GL_POINTS, 0, 1)
                        }
                    }
                    ModoSelecaoMalha.ARESTA -> {
                        val aresta = selecionado.aresta
                        val a = aresta?.first?.let { malhaSelecao.vertices.getOrNull(it) }
                        val b = aresta?.second?.let { malhaSelecao.vertices.getOrNull(it) }
                        if (a != null && b != null) {
                            val linha = floatArrayOf(
                                a.x, a.y, a.z, 0f, 0f, 1f,
                                b.x, b.y, b.z, 0f, 0f, 1f
                            )
                            val bufferLinha = ByteBuffer.allocateDirect(linha.size * 4)
                                .order(ByteOrder.nativeOrder()).asFloatBuffer()
                                .apply { put(linha); position(0) }
                            GLES20.glUniform4f(localCor, 1f, 0.72f, 0.08f, 1f)
                            GLES20.glLineWidth(4f)
                            GLES20.glVertexAttribPointer(posicao, 3, GLES20.GL_FLOAT, false, 24, bufferLinha)
                            bufferLinha.position(3)
                            GLES20.glVertexAttribPointer(normal, 3, GLES20.GL_FLOAT, false, 24, bufferLinha)
                            GLES20.glDrawArrays(GLES20.GL_LINES, 0, 2)
                            GLES20.glLineWidth(1f)
                        }
                    }
                    else -> Unit
                }
            }

            GLES20.glDisableVertexAttribArray(posicao)
            GLES20.glDisableVertexAttribArray(normal)

            if (peca.id == idPecaSelecionada && modoGizmo != "Selecionar") {
                desenharGizmo(
                    peca,
                    extensao,
                    posicao,
                    normal,
                    localMvp,
                    localCor
                )
            }
        }
    }

    /**
     * Desenha o manipulador no espaço local da peça, preservando sua posição
     * e rotação, mas sem herdar a escala da malha.
     */
    private fun desenharGizmo(
        peca: Peca3D,
        extensao: Float,
        atributoPosicao: Int,
        atributoNormal: Int,
        uniformeMvp: Int,
        uniformeCor: Int
    ) {
        Matrix.setIdentityM(matrizModelo, 0)
        Matrix.translateM(
            matrizModelo, 0,
            peca.x / extensao * 2f,
            peca.y / extensao * 2f,
            peca.z / extensao * 2f
        )
        Matrix.rotateM(matrizModelo, 0, peca.rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(matrizModelo, 0, peca.rotacaoY, 0f, 1f, 0f)
        Matrix.rotateM(matrizModelo, 0, peca.rotacaoZ, 0f, 0f, 1f)
        Matrix.scaleM(matrizModelo, 0, 0.82f, 0.82f, 0.82f)

        Matrix.multiplyMM(
            matrizMvp, 0,
            matrizCameraRotacionada, 0,
            matrizModelo, 0
        )
        Matrix.multiplyMM(
            matrizMvp, 0,
            matrizProjecao, 0,
            matrizMvp, 0
        )

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glLineWidth(4f)
        GLES20.glEnableVertexAttribArray(atributoPosicao)
        GLES20.glEnableVertexAttribArray(atributoNormal)

        fun enviarVertices(vertices: FloatArray, cor: FloatArray, modoDesenho: Int) {
            val buffer = ByteBuffer.allocateDirect(vertices.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(vertices)
                    position(0)
                }
            GLES20.glUniformMatrix4fv(uniformeMvp, 1, false, matrizMvp, 0)
            GLES20.glUniform4f(uniformeCor, cor[0], cor[1], cor[2], cor[3])
            buffer.position(0)
            GLES20.glVertexAttribPointer(
                atributoPosicao, 3, GLES20.GL_FLOAT, false, 24, buffer
            )
            buffer.position(3)
            GLES20.glVertexAttribPointer(
                atributoNormal, 3, GLES20.GL_FLOAT, false, 24, buffer
            )
            GLES20.glDrawArrays(modoDesenho, 0, vertices.size / 6)
        }

        val eixos = listOf(
            Triple("X", floatArrayOf(1f, 0.22f, 0.20f, 1f), 0),
            Triple("Y", floatArrayOf(0.20f, 1f, 0.38f, 1f), 1),
            Triple("Z", floatArrayOf(0.25f, 0.55f, 1f, 1f), 2)
        )

        eixos.forEach { (nome, corBase, indice) ->
            val cor = if (nome == eixoGizmo) floatArrayOf(1f, 0.92f, 0.30f, 1f) else corBase
            val pontos = ArrayList<Float>()

            if (modoGizmo == "Girar") {
                val segmentos = 64
                for (i in 0 until segmentos) {
                    val angulo = (2.0 * Math.PI * i / segmentos).toFloat()
                    val proximo = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()
                    fun ponto(a: Float) {
                        when (indice) {
                            0 -> { pontos.add(0f); pontos.add(0.72f * cos(a)); pontos.add(0.72f * sin(a)) }
                            1 -> { pontos.add(0.72f * cos(a)); pontos.add(0f); pontos.add(0.72f * sin(a)) }
                            else -> { pontos.add(0.72f * cos(a)); pontos.add(0.72f * sin(a)); pontos.add(0f) }
                        }
                        pontos.add(0f); pontos.add(0f); pontos.add(1f)
                    }
                    ponto(angulo)
                    ponto(proximo)
                }
                enviarVertices(pontos.toFloatArray(), cor, GLES20.GL_LINES)
            } else {
                val fim = 0.95f
                val largura = 0.11f
                fun ponto(x: Float, y: Float, z: Float) {
                    pontos.add(x); pontos.add(y); pontos.add(z)
                    pontos.add(0f); pontos.add(0f); pontos.add(1f)
                }
                when (indice) {
                    0 -> {
                        ponto(0f, 0f, 0f); ponto(fim, 0f, 0f)
                        ponto(fim, 0f, 0f); ponto(fim - largura, largura, 0f)
                        ponto(fim, 0f, 0f); ponto(fim - largura, -largura, 0f)
                    }
                    1 -> {
                        ponto(0f, 0f, 0f); ponto(0f, fim, 0f)
                        ponto(0f, fim, 0f); ponto(largura, fim - largura, 0f)
                        ponto(0f, fim, 0f); ponto(-largura, fim - largura, 0f)
                    }
                    else -> {
                        ponto(0f, 0f, 0f); ponto(0f, 0f, fim)
                        ponto(0f, 0f, fim); ponto(largura, 0f, fim - largura)
                        ponto(0f, 0f, fim); ponto(-largura, 0f, fim - largura)
                    }
                }
                enviarVertices(pontos.toFloatArray(), cor, GLES20.GL_LINES)
            }
        }

        GLES20.glDisableVertexAttribArray(atributoPosicao)
        GLES20.glDisableVertexAttribArray(atributoNormal)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun criarGeometriaPersonalizada(peca: Peca3D): FloatArray {
        val malha = peca.malhaPersonalizada ?: return geometriaCubo
        if (!malha.validar()) return geometriaCubo
        val dados = ArrayList<Float>(malha.indices.size * 6)

        for (i in malha.indices.indices step 3) {
            val ia = malha.indices[i] * 3
            val ib = malha.indices[i + 1] * 3
            val ic = malha.indices[i + 2] * 3

            val ax = malha.vertices[ia] * 0.5f
            val ay = malha.vertices[ia + 1] * 0.5f
            val az = malha.vertices[ia + 2] * 0.5f
            val bx = malha.vertices[ib] * 0.5f
            val by = malha.vertices[ib + 1] * 0.5f
            val bz = malha.vertices[ib + 2] * 0.5f
            val cx = malha.vertices[ic] * 0.5f
            val cy = malha.vertices[ic + 1] * 0.5f
            val cz = malha.vertices[ic + 2] * 0.5f

            val ux = bx - ax
            val uy = by - ay
            val uz = bz - az
            val vx = cx - ax
            val vy = cy - ay
            val vz = cz - az
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val comprimento = sqrt(nx * nx + ny * ny + nz * nz)
            if (comprimento > 0.000001f) {
                nx /= comprimento
                ny /= comprimento
                nz /= comprimento
            } else {
                nx = 0f
                ny = 1f
                nz = 0f
            }

            for (v in intArrayOf(ia, ib, ic)) {
                dados.add(malha.vertices[v] * 0.5f)
                dados.add(malha.vertices[v + 1] * 0.5f)
                dados.add(malha.vertices[v + 2] * 0.5f)
                dados.add(nx)
                dados.add(ny)
                dados.add(nz)
            }
        }
        return dados.toFloatArray().takeIf { it.isNotEmpty() } ?: geometriaCubo
    }

    private fun criarCubo(): FloatArray {
        val r = mutableListOf<Float>()

        fun face(nx: Float, ny: Float, nz: Float, pontos: FloatArray) {
            for (i in intArrayOf(0, 1, 2, 0, 2, 3)) {
                val b = i * 3
                r.add(pontos[b])
                r.add(pontos[b + 1])
                r.add(pontos[b + 2])
                r.add(nx)
                r.add(ny)
                r.add(nz)
            }
        }

        face(0f, 0f, 1f, floatArrayOf(
            -.5f, -.5f, .5f, .5f, -.5f, .5f,
            .5f, .5f, .5f, -.5f, .5f, .5f
        ))

        face(0f, 0f, -1f, floatArrayOf(
            .5f, -.5f, -.5f, -.5f, -.5f, -.5f,
            -.5f, .5f, -.5f, .5f, .5f, -.5f
        ))

        face(1f, 0f, 0f, floatArrayOf(
            .5f, -.5f, .5f, .5f, -.5f, -.5f,
            .5f, .5f, -.5f, .5f, .5f, .5f
        ))

        face(-1f, 0f, 0f, floatArrayOf(
            -.5f, -.5f, -.5f, -.5f, -.5f, .5f,
            -.5f, .5f, .5f, -.5f, .5f, -.5f
        ))

        face(0f, 1f, 0f, floatArrayOf(
            -.5f, .5f, .5f, .5f, .5f, .5f,
            .5f, .5f, -.5f, -.5f, .5f, -.5f
        ))

        face(0f, -1f, 0f, floatArrayOf(
            -.5f, -.5f, -.5f, .5f, -.5f, -.5f,
            .5f, -.5f, .5f, -.5f, -.5f, .5f
        ))

        return r.toFloatArray()
    }

    private fun criarCilindro(): FloatArray {
        val r = mutableListOf<Float>()
        val segmentos = 48

        fun v(
            x: Float, y: Float, z: Float,
            nx: Float, ny: Float, nz: Float
        ) {
            r.add(x)
            r.add(y)
            r.add(z)
            r.add(nx)
            r.add(ny)
            r.add(nz)
        }

        for (i in 0 until segmentos) {
            val a1 = (2.0 * Math.PI * i / segmentos).toFloat()
            val a2 = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()

            val x1 = .5f * cos(a1)
            val z1 = .5f * sin(a1)
            val x2 = .5f * cos(a2)
            val z2 = .5f * sin(a2)

            // Faces laterais em sentido anti-horário visto pelo exterior.
            v(x1, -.5f, z1, cos(a1), 0f, sin(a1))
            v(x1, .5f, z1, cos(a1), 0f, sin(a1))
            v(x2, .5f, z2, cos(a2), 0f, sin(a2))

            v(x1, -.5f, z1, cos(a1), 0f, sin(a1))
            v(x2, .5f, z2, cos(a2), 0f, sin(a2))
            v(x2, -.5f, z2, cos(a2), 0f, sin(a2))

            // Tampas com normais externas +Y e -Y.
            v(0f, .5f, 0f, 0f, 1f, 0f)
            v(x2, .5f, z2, 0f, 1f, 0f)
            v(x1, .5f, z1, 0f, 1f, 0f)

            v(0f, -.5f, 0f, 0f, -1f, 0f)
            v(x1, -.5f, z1, 0f, -1f, 0f)
            v(x2, -.5f, z2, 0f, -1f, 0f)
        }

        return r.toFloatArray()
    }

    private fun criarPrograma(vertex: String, fragment: String): Int {
        val vs = compilarShader(GLES20.GL_VERTEX_SHADER, vertex)
        val fs = compilarShader(GLES20.GL_FRAGMENT_SHADER, fragment)

        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, vs)
        GLES20.glAttachShader(p, fs)
        GLES20.glLinkProgram(p)

        val status = IntArray(1)
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, status, 0)

        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(p)
            GLES20.glDeleteProgram(p)
            throw RuntimeException("Falha ao vincular shaders: $log")
        }

        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return p
    }

    private fun compilarShader(tipo: Int, codigo: String): Int {
        val shader = GLES20.glCreateShader(tipo)
        GLES20.glShaderSource(shader, codigo)
        GLES20.glCompileShader(shader)

        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)

        if (status[0] == 0) {
            val log = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw RuntimeException("Falha ao compilar shader: $log")
        }

        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            uniform mat4 uMVP;
            varying float vLight;

            void main() {
                gl_Position = uMVP * vec4(aPosition, 1.0);
                gl_PointSize = 18.0;
                vec3 lightDirection = normalize(vec3(0.4, 0.8, 0.7));
                vLight = 0.35 + 0.65 *
                    max(dot(normalize(aNormal), lightDirection), 0.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            varying float vLight;

            void main() {
                gl_FragColor = vec4(uColor.rgb * vLight, uColor.a);
            }
        """
    }
}
