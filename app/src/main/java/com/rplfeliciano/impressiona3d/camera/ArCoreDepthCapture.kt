package com.rplfeliciano.impressiona3d.camera

import android.content.Context
import android.media.Image
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Session
import java.nio.ByteOrder

enum class EstadoDisponibilidadeArCore {
    DISPONIVEL_INSTALADO,
    DISPONIVEL_PARA_INSTALAR,
    ATUALIZACAO_NECESSARIA,
    DISPOSITIVO_NAO_COMPATIVEL,
    VERIFICANDO,
    INDISPONIVEL
}

data class ResultadoDisponibilidadeArCore(
    val estado: EstadoDisponibilidadeArCore,
    val mensagem: String
)

data class CapturaNuvemProfundidade(
    val pontosCamera: FloatArray,
    val larguraImagem: Int,
    val alturaImagem: Int,
    val quantidadePontos: Int
)

/**
 * Camada isolada para a prova de conceito ARCore Depth.
 * Deve ser usada em uma tela/superfície AR própria, sem CameraX ativo ao mesmo tempo.
 * A sessão é controlada pelo ciclo de vida da Activity e atualizada na thread de renderização.
 */
class ArCoreDepthCapture(private val context: Context) {

    fun verificarDisponibilidade(): ResultadoDisponibilidadeArCore {
        val disponibilidade = ArCoreApk.getInstance().checkAvailability(context)
        return when (disponibilidade) {
            ArCoreApk.Availability.SUPPORTED_INSTALLED ->
                ResultadoDisponibilidadeArCore(EstadoDisponibilidadeArCore.DISPONIVEL_INSTALADO, "ARCore instalado e disponível.")
            ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED ->
                ResultadoDisponibilidadeArCore(EstadoDisponibilidadeArCore.DISPONIVEL_PARA_INSTALAR, "ARCore compatível, mas precisa ser instalado.")
            ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD ->
                ResultadoDisponibilidadeArCore(EstadoDisponibilidadeArCore.ATUALIZACAO_NECESSARIA, "Atualize o Google Play Services para RA.")
            ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE ->
                ResultadoDisponibilidadeArCore(EstadoDisponibilidadeArCore.DISPOSITIVO_NAO_COMPATIVEL, "Este aparelho não oferece suporte ao ARCore.")
            ArCoreApk.Availability.UNKNOWN_CHECKING ->
                ResultadoDisponibilidadeArCore(EstadoDisponibilidadeArCore.VERIFICANDO, "Verificando compatibilidade com ARCore…")
            else ->
                ResultadoDisponibilidadeArCore(EstadoDisponibilidadeArCore.INDISPONIVEL, "Não foi possível confirmar a disponibilidade do ARCore.")
        }
    }

    fun criarSessaoComProfundidade(): Session {
        val session = Session(context)
        if (!session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
            session.close()
            throw UnsupportedOperationException("Este aparelho não oferece suporte à API Depth do ARCore.")
        }
        return try {
            val config = Config(session)
            config.depthMode = Config.DepthMode.AUTOMATIC
            session.configure(config)
            session
        } catch (erro: Exception) {
            session.close()
            throw erro
        }
    }

    /**
     * Deve ser chamada após Session.update(), em uma thread adequada ao ARCore.
     * Os buffers de profundidade e confiança são copiados e as imagens são fechadas aqui.
     */
    fun capturarNuvem(frame: Frame, passoAmostragem: Int = 3, confiancaMinima: Int = 160): CapturaNuvemProfundidade {
        val depthImage = frame.acquireRawDepthImage16Bits()
        var confidenceImage: Image? = null
        try {
            val acquiredConfidenceImage = frame.acquireRawDepthConfidenceImage()
            confidenceImage = acquiredConfidenceImage
            val depthPixels = lerProfundidade(depthImage)
            val confidencePixels = lerConfianca(acquiredConfidenceImage, depthImage.width, depthImage.height)
            val intrinsics = frame.camera.imageIntrinsics
            val dimensoes = intrinsics.imageDimensions
            val escalaX = depthImage.width.toFloat() / dimensoes[0]
            val escalaY = depthImage.height.toFloat() / dimensoes[1]
            val focal = intrinsics.focalLength
            val principal = intrinsics.principalPoint
            val pontosCamera = DepthPointCloudProjector.project(
                width = depthImage.width,
                height = depthImage.height,
                depthMillimeters = depthPixels,
                confidence = confidencePixels,
                fx = focal[0] * escalaX,
                fy = focal[1] * escalaY,
                cx = principal[0] * escalaX,
                cy = principal[1] * escalaY,
                confidenceThreshold = confiancaMinima,
                sampleStep = passoAmostragem
            )
            return CapturaNuvemProfundidade(
                pontosCamera = pontosCamera,
                larguraImagem = depthImage.width,
                alturaImagem = depthImage.height,
                quantidadePontos = pontosCamera.size / 3
            )
        } finally {
            confidenceImage?.close()
            depthImage.close()
        }
    }

    /** Transforma a nuvem do referencial da câmera para o referencial mundial do ARCore. */
    fun transformarParaMundo(frame: Frame, pontosCamera: FloatArray): FloatArray {
        require(pontosCamera.size % 3 == 0)
        val pose = frame.camera.pose
        val mundo = FloatArray(pontosCamera.size)
        val ponto = FloatArray(3)
        val destino = FloatArray(3)
        var i = 0
        while (i < pontosCamera.size) {
            ponto[0] = pontosCamera[i]
            ponto[1] = pontosCamera[i + 1]
            ponto[2] = pontosCamera[i + 2]
            pose.transformPoint(ponto, 0, destino, 0)
            mundo[i] = destino[0]
            mundo[i + 1] = destino[1]
            mundo[i + 2] = destino[2]
            i += 3
        }
        return mundo
    }

    private fun lerProfundidade(image: Image): IntArray {
        val plane = image.planes[0]
        val buffer = plane.buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        val pixels = IntArray(image.width * image.height)
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                val offset = y * plane.rowStride + x * plane.pixelStride
                pixels[y * image.width + x] = buffer.getShort(offset).toInt() and 0xFFFF
            }
        }
        return pixels
    }

    private fun lerConfianca(image: Image, width: Int, height: Int): ByteArray {
        require(image.width == width && image.height == height) {
            "A imagem de confiança não corresponde à resolução da profundidade."
        }
        val plane = image.planes[0]
        val buffer = plane.buffer.duplicate()
        val pixels = ByteArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val offset = y * plane.rowStride + x * plane.pixelStride
                pixels[y * width + x] = buffer.get(offset)
            }
        }
        return pixels
    }
}
