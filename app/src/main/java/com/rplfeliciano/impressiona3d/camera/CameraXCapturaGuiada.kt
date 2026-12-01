package com.rplfeliciano.impressiona3d.camera

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AnguloReferencia(val titulo: String, val orientacao: String, val dica: String) {
    FRENTE("Frente", "0°", "Centralize o objeto e mantenha a câmera na altura do centro."),
    LADO_DIREITO("Lado direito", "90°", "Gire o objeto aproximadamente um quarto de volta."),
    TRASEIRA("Traseira", "180°", "Mostre a parte oposta à primeira fotografia."),
    LADO_ESQUERDO("Lado esquerdo", "270°", "Complete a volta mostrando o lado que falta."),
    SUPERIOR("Parte superior", "De cima", "Incline a câmera para mostrar o topo e os detalhes superiores.")
}

/** Câmera integrada. O chamador recebe a URI e o ângulo para importar e catalogar a foto. */
@Composable
fun CameraXCapturaGuiada(
    onFotoCapturada: (Uri, AnguloReferencia) -> Unit,
    onFechar: () -> Unit,
    modifier: Modifier = Modifier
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
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setJpegQuality(95)
            .build()
    }
    val roteiro = remember { AnguloReferencia.values().toList() }
    var indice by remember { mutableIntStateOf(0) }
    var permitido by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var provider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var capturando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    val permissaoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permitido = it
        if (!it) erro = "Permita o acesso à câmera para fotografar o objeto."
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
                cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
            }.onFailure { erro = "Não foi possível abrir a câmera: ${it.message}" }
        }
        onDispose { runCatching { cameraProvider?.unbindAll() } }
    }

    val angulo = roteiro[indice.coerceIn(roteiro.indices)]
    Column(
        modifier.fillMaxSize().background(Color(0xFF071522)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CAPTURA MULTIÂNGULO", color = Color(0xFF62D7F5), style = MaterialTheme.typography.labelMedium)
                Text("Fotografe o objeto por todos os lados", color = Color.White, style = MaterialTheme.typography.titleLarge)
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
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("FOTO ${indice + 1} DE ${roteiro.size}  •  ${angulo.orientacao}", color = Color(0xFF62D7F5), style = MaterialTheme.typography.labelMedium)
                Text(angulo.titulo, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(angulo.dica, color = Color(0xFFB8C9D5), style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    roteiro.forEachIndexed { index, _ ->
                        Box(Modifier.weight(1f).height(5.dp).background(if (index <= indice) Color(0xFF62D7F5) else Color(0xFF345064), CircleShape))
                    }
                }
            }
        }
        erro?.let { Text(it, color = Color(0xFFFFB4A9), style = MaterialTheme.typography.bodySmall) }
        Button(
            onClick = {
                if (!permitido || capturando) return@Button
                capturando = true
                erro = null
                val pasta = File(context.filesDir, "referencias").apply { mkdirs() }
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
                val arquivo = File(pasta, "captura_${stamp}_${angulo.name.lowercase()}.jpg")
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
                        indice = (indice + 1).coerceAtMost(roteiro.lastIndex)
                        capturando = false
                        if (indice == roteiro.lastIndex && angulo == roteiro.last()) {
                            erro = "Roteiro concluído. Você pode repetir a foto superior ou fechar."
                        }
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
            } else Text("Fotografar ${angulo.titulo.lowercase()}", color = Color(0xFF071522))
        }
    }
}
