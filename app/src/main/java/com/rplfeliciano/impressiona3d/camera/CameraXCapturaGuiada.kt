package com.rplfeliciano.impressiona3d.camera

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageAnalysis
import android.util.Size
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Limite de fotografias por projeto para uma sessão de digitalização multiângulo. */
const val LIMITE_FOTOS_DIGITALIZACAO = 60

/**
 * Posição de captura no espaço ao redor do objeto.
 * Azimute é medido ao redor do objeto; elevação é o ângulo vertical da câmera.
 */
data class AnguloReferencia(
    val id: String,
    val titulo: String,
    val orientacao: String,
    val dica: String,
    val azimuteGraus: Int? = null,
    val elevacaoGraus: Int? = null
) {
    companion object {
        val FRENTE = AnguloReferencia(
            "frente", "Frente", "0°",
            "Centralize o objeto e mantenha a câmera na altura do centro.", 0, 0
        )
        val LADO_DIREITO = AnguloReferencia(
            "lado_direito", "Lado direito", "90°",
            "Mostre a lateral direita do objeto.", 90, 0
        )
        val TRASEIRA = AnguloReferencia(
            "traseira", "Traseira", "180°",
            "Mostre a parte oposta à primeira fotografia.", 180, 0
        )
        val LADO_ESQUERDO = AnguloReferencia(
            "lado_esquerdo", "Lado esquerdo", "270°",
            "Mostre o lado que falta para completar a volta.", 270, 0
        )
        val SUPERIOR = AnguloReferencia(
            "superior", "Parte superior", "De cima",
            "Incline a câmera para mostrar o topo e os detalhes superiores.", null, 75
        )

        /**
         * Plano de cobertura inicial: dois anéis de 18 posições, mais topo e base.
         * O plano é determinístico para permitir retomar a posição pelo identificador.
         */
        fun roteiroCompleto(): List<AnguloReferencia> {
            val roteiro = mutableListOf<AnguloReferencia>()
            val posicoesPorAnel = 18
            for ((nomeAnel, elevacao) in listOf("inferior" to -20, "superior" to 25)) {
                repeat(posicoesPorAnel) { indice ->
                    val azimute = indice * 360 / posicoesPorAnel
                    roteiro += AnguloReferencia(
                        id = "anel_${nomeAnel}_${indice.toString().padStart(2, '0')}",
                        titulo = "Anel ${nomeAnel} • ${indice + 1}/$posicoesPorAnel",
                        orientacao = "${azimute}° / ${elevacao}°",
                        dica = "Movimente-se ao redor do objeto até aproximadamente ${azimute}° e mantenha a câmera na elevação de ${elevacao}°. Sobreponha esta imagem à anterior.",
                        azimuteGraus = azimute,
                        elevacaoGraus = elevacao
                    )
                }
            }
            roteiro += SUPERIOR
            roteiro += AnguloReferencia(
                "base", "Parte inferior", "De baixo",
                "Se for seguro, incline a câmera para registrar a base do objeto.", null, -65
            )
            return roteiro
        }
    }
}

/** Câmera integrada. O chamador recebe a URI e a posição espacial da fotografia. */
@Composable
fun CameraXCapturaGuiada(
    onFotoCapturada: (Uri, AnguloReferencia) -> Unit,
    onFechar: () -> Unit,
    modifier: Modifier = Modifier,
    sessionKey: String = "sessao_padrao"
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember(context) { ContextCompat.getMainExecutor(context) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val executorAnalise = remember { Executors.newSingleThreadExecutor() }
    val avaliador = remember { AvaliadorQualidadeFoto() }
    var qualidade by remember { mutableStateOf(ResultadoQualidadeFoto(0.0, 0.0, 0.0, 0.0, EstadoQualidadeFoto.ANALISANDO, "Analisando imagem…")) }
    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setTargetResolution(Size(640, 480))
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setJpegQuality(95)
            .build()
    }
    val roteiro = remember { AnguloReferencia.roteiroCompleto() }
    var indice by rememberSaveable { mutableIntStateOf(0) }
    val preferenciasSessao = remember(context, sessionKey) {
        context.getSharedPreferences("scanner_captura", android.content.Context.MODE_PRIVATE)
    }
    var concluidos by remember(sessionKey) {
        mutableStateOf(preferenciasSessao.getStringSet(sessionKey, emptySet()).orEmpty().toList())
    }
    var permitido by rememberSaveable {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var provider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var capturando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    val permissaoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permitido = it
        if (!it) erro = "Permita o acesso à câmera para fotografar o objeto."
    }
    DisposableEffect(imageAnalysis, executorAnalise, avaliador) {
        imageAnalysis.setAnalyzer(executorAnalise) { image ->
            try {
                val plane = image.planes.first()
                val buffer = plane.buffer
                val pixels = ByteArray(image.width * image.height)
                for (y in 0 until image.height) {
                    for (x in 0 until image.width) {
                        val posicao = y * plane.rowStride + x * plane.pixelStride
                        pixels[y * image.width + x] = buffer.get(posicao)
                    }
                }
                val resultado = avaliador.avaliar(image.width, image.height, pixels)
                executor.execute { qualidade = resultado }
            } catch (_: Exception) {
                // Uma falha de análise não pode interromper a prévia nem a captura.
            } finally {
                image.close()
            }
        }
        onDispose {
            imageAnalysis.clearAnalyzer()
            executorAnalise.shutdown()
            avaliador.reiniciar()
        }
    }

    LaunchedEffect(Unit) {
        if (!permitido) permissaoLauncher.launch(Manifest.permission.CAMERA)
    }
    LaunchedEffect(permitido) {
        if (permitido) {
            val future = withContext(Dispatchers.IO) { ProcessCameraProvider.getInstance(context) }
            future.addListener({
                runCatching { provider = future.get() }
                    .onFailure { erro = "Falha ao iniciar a câmera: ${it.message}" }
            }, executor)
        }
    }
    DisposableEffect(provider, permitido, lifecycleOwner) {
        val cameraProvider = provider
        if (cameraProvider != null && permitido) {
            runCatching {
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture, imageAnalysis)
            }.onFailure { erro = "Não foi possível abrir a câmera: ${it.message}" }
        }
        onDispose { runCatching { cameraProvider?.unbindAll() } }
    }

    val angulo = roteiro[indice.coerceIn(roteiro.indices)]
    val progresso = concluidos.size
    Column(
        modifier.fillMaxSize().background(Color(0xFF071522)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SCANNER 3D • CAPTURA MULTIÂNGULO", color = Color(0xFF62D7F5), style = MaterialTheme.typography.labelMedium)
                Text("Registre o objeto por todos os lados", color = Color.White, style = MaterialTheme.typography.titleLarge)
            }
            OutlinedButton(onClick = onFechar) { Text("Fechar") }
        }
        if (permitido && provider != null) {
            AndroidView({ previewView }, Modifier.weight(1f).fillMaxWidth())
        } else {
            Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFF10283A), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                if (!permitido) Text("Aguardando permissão da câmera…", color = Color.White)
                else CircularProgressIndicator(color = Color(0xFF62D7F5))
            }
        }
        Surface(Modifier.fillMaxWidth(), color = Color(0xFF10283A), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("CAPTURAS $progresso DE ${roteiro.size} • POSIÇÃO ${indice + 1}", color = Color(0xFF62D7F5), style = MaterialTheme.typography.labelMedium)
                Text(angulo.titulo, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text("Azimute: ${angulo.azimuteGraus?.let { "${it}°" } ?: "livre"}  •  Elevação: ${angulo.elevacaoGraus?.let { "${it}°" } ?: "livre"}", color = Color(0xFFB8C9D5), style = MaterialTheme.typography.labelSmall)
                Text(angulo.dica, color = Color(0xFFB8C9D5), style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(
                    progress = { progresso.toFloat() / roteiro.size },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF62D7F5),
                    trackColor = Color(0xFF345064)
                )
                Text("${concluidos.size} posições registradas • ${roteiro.size - concluidos.size} restantes", color = Color(0xFFB8C9D5), style = MaterialTheme.typography.labelSmall)
            }
        }
        val corQualidade = when (qualidade.estado) {
            EstadoQualidadeFoto.BOA -> Color(0xFF8DE0B0)
            EstadoQualidadeFoto.ANALISANDO -> Color(0xFFB8C9D5)
            else -> Color(0xFFFFC078)
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFF10283A), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ANÁLISE AUTOMÁTICA DA FOTO", color = Color(0xFF62D7F5), style = MaterialTheme.typography.labelMedium)
                Text(qualidade.orientacao, color = corQualidade, style = MaterialTheme.typography.bodyMedium)
                Text("Nitidez: " + qualidade.nitidez.toInt() + " • Movimento: " + qualidade.movimento.toInt(), color = Color(0xFFB8C9D5), style = MaterialTheme.typography.labelSmall)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { indice = (indice - 1).coerceAtLeast(0) },
                enabled = indice > 0 && !capturando,
                modifier = Modifier.weight(1f)
            ) { Text("Anterior") }
            OutlinedButton(
                onClick = { indice = (indice + 1).coerceAtMost(roteiro.lastIndex) },
                enabled = indice < roteiro.lastIndex && !capturando,
                modifier = Modifier.weight(1f)
            ) { Text("Pular posição") }
        }
        erro?.let { Text(it, color = Color(0xFFFFB4A9), style = MaterialTheme.typography.bodySmall) }
        Button(
            onClick = {
                if (!permitido || capturando) return@Button
                capturando = true
                erro = null
                val pasta = File(context.filesDir, "referencias").apply { mkdirs() }
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
                val arquivo = File(pasta, "captura_${stamp}_${angulo.id}.jpg")
                val options = ImageCapture.OutputFileOptions.Builder(arquivo).build()
                imageCapture.takePicture(options, executor, object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        val uri = runCatching {
                            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", arquivo)
                        }.getOrElse {
                            arquivo.delete()
                            erro = "A foto foi capturada, mas não pôde ser preparada: ${it.message}"
                            capturando = false
                            return
                        }
                        onFotoCapturada(uri, angulo)
                        val atualizados = (concluidos + angulo.id).distinct()
                        concluidos = atualizados
                        preferenciasSessao.edit().putStringSet(sessionKey, atualizados.toSet()).apply()
                        val proximaPendente = roteiro.indexOfFirst { it.id !in atualizados }
                        if (proximaPendente >= 0) indice = proximaPendente
                        capturando = false
                        if (proximaPendente < 0) erro = "Cobertura concluída. Você pode selecionar uma posição e refazer a foto."
                    }
                    override fun onError(exception: ImageCaptureException) {
                        erro = "Falha ao capturar: ${exception.message ?: "tente novamente"}"
                        capturando = false
                    }
                })
            },
            enabled = permitido && provider != null && !capturando,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF62D7F5))
        ) {
            if (capturando) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color(0xFF071522), strokeWidth = 2.dp)
                Text("  Salvando foto…", color = Color(0xFF071522))
            } else Text("Fotografar posição atual", color = Color(0xFF071522))
        }
    }
}
