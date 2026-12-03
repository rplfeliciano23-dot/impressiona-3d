package com.rplfeliciano.impressiona3d.reconstrucao

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import com.rplfeliciano.impressiona3d.models.MetadadosFotoReferencia
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.json.JSONArray
import org.json.JSONObject

data class DimensoesImagem(
    val width: Int,
    val height: Int
)

interface FonteImagemCaptura {
    fun abrir(uri: String): InputStream?
    fun tipoMime(uri: String): String?
    fun dimensoes(uri: String): DimensoesImagem?
}

class FonteImagemCapturaAndroid(context: Context) : FonteImagemCaptura {
    private val resolver = context.applicationContext.contentResolver

    override fun abrir(uri: String): InputStream? =
        resolver.openInputStream(Uri.parse(uri))

    override fun tipoMime(uri: String): String? {
        val androidUri = Uri.parse(uri)
        return resolver.getType(androidUri)
            ?.takeIf { it.startsWith("image/") }
            ?: androidUri.lastPathSegment
                ?.substringAfterLast('.', "")
                ?.let { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it.lowercase()) }
    }

    override fun dimensoes(uri: String): DimensoesImagem? {
        val opcoes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(Uri.parse(uri))?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opcoes)
        } ?: return null
        if (opcoes.outWidth <= 0 || opcoes.outHeight <= 0) return null
        return DimensoesImagem(opcoes.outWidth, opcoes.outHeight)
    }
}

data class EntradaImagemCaptura(
    val uri: String,
    val metadados: MetadadosFotoReferencia? = null
)

data class PacoteCaptura(
    val arquivo: File,
    val manifesto: ManifestoPacoteCaptura,
    val sha256: String,
    val byteCount: Long
)

class PacoteCapturaException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

/** Gera o ZIP por streaming, sem carregar as fotos completas na memória. */
class CriadorPacoteCaptura(
    private val limitePacoteBytes: Long = ValidadorPacoteCaptura.MAXIMO_PACOTE_BYTES,
    private val limiteImagemBytes: Long = ValidadorPacoteCaptura.MAXIMO_IMAGEM_BYTES,
    private val limiteConteudoDescompactadoBytes: Long = 1024L * 1024L * 1024L,
    private val agoraEpochMs: () -> Long = System::currentTimeMillis
) {
    fun criar(
        projectId: String,
        fotos: List<EntradaImagemCaptura>,
        fonte: FonteImagemCaptura,
        diretorioTemporario: File
    ): PacoteCaptura {
        if (projectId.isBlank() || projectId.length > 128) {
            throw PacoteCapturaException("Identificador do projeto inválido.")
        }
        if (fotos.size !in ValidadorPacoteCaptura.MINIMO_IMAGENS..ValidadorPacoteCaptura.MAXIMO_IMAGENS) {
            throw PacoteCapturaException("A reconstrução exige de 3 a 60 fotos.")
        }
        if (fotos.any { it.uri.isBlank() } || fotos.map { it.uri }.distinct().size != fotos.size) {
            throw PacoteCapturaException("As fotos possuem URI vazia ou duplicada.")
        }
        if (!diretorioTemporario.exists() && !diretorioTemporario.mkdirs()) {
            throw PacoteCapturaException("Não foi possível criar a pasta temporária.")
        }
        if (!diretorioTemporario.isDirectory || !diretorioTemporario.canWrite()) {
            throw PacoteCapturaException("A pasta temporária não permite gravação.")
        }

        val arquivo = try {
            File.createTempFile("captura_${UUID.randomUUID()}_", ".zip", diretorioTemporario)
        } catch (falha: Exception) {
            throw PacoteCapturaException("Não foi possível criar o pacote temporário.", falha)
        }

        var concluido = false
        try {
            val imagens = mutableListOf<ImagemCapturaManifesto>()
            var totalDescompactado = 0L
            var manifestoGerado: ManifestoPacoteCaptura? = null

            FileOutputStream(arquivo).use { arquivoSaida ->
                val limitado = LimitadorBytesOutputStream(arquivoSaida, limitePacoteBytes)
                ZipOutputStream(BufferedOutputStream(limitado)).use { zip ->
                    zip.setLevel(Deflater.BEST_SPEED)

                    fotos.forEachIndexed { indice, entrada ->
                        val metadados = entrada.metadados
                        if (metadados != null && metadados.uri != entrada.uri) {
                            throw PacoteCapturaException("Os metadados não correspondem à foto ${indice + 1}.")
                        }
                        validarMetadados(metadados, indice)

                        val dimensoes = fonte.dimensoes(entrada.uri)
                            ?: throw PacoteCapturaException("Não foi possível ler as dimensões da foto ${indice + 1}.")
                        if (dimensoes.width !in 1..100_000 || dimensoes.height !in 1..100_000) {
                            throw PacoteCapturaException("Dimensões inválidas na foto ${indice + 1}.")
                        }

                        val extensao = extensaoImagem(fonte.tipoMime(entrada.uri))
                        val nomeInterno = "images/%04d.%s".format(indice + 1, extensao)
                        val fluxo = fonte.abrir(entrada.uri)
                            ?: throw PacoteCapturaException("Não foi possível abrir a foto ${indice + 1}.")

                        val digest = MessageDigest.getInstance("SHA-256")
                        var bytesImagem = 0L
                        val entradaZip = ZipEntry(nomeInterno).apply { time = 0L }
                        zip.putNextEntry(entradaZip)

                        fluxo.use { origem ->
                            val prefixo = ByteArray(16)
                            var tamanhoPrefixo = 0
                            while (tamanhoPrefixo < prefixo.size) {
                                val lidos = origem.read(prefixo, tamanhoPrefixo, prefixo.size - tamanhoPrefixo)
                                if (lidos < 0) break
                                if (lidos == 0) continue
                                tamanhoPrefixo += lidos
                            }
                            if (!assinaturaValida(extensao, prefixo, tamanhoPrefixo)) {
                                throw PacoteCapturaException("Formato de imagem inválido na foto ${indice + 1}.")
                            }
                            bytesImagem += tamanhoPrefixo
                            totalDescompactado += tamanhoPrefixo
                            if (totalDescompactado > limiteConteudoDescompactadoBytes) {
                                throw PacoteCapturaException("O conteúdo descompactado excede 1 GiB.")
                            }
                            digest.update(prefixo, 0, tamanhoPrefixo)
                            zip.write(prefixo, 0, tamanhoPrefixo)

                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val lidos = origem.read(buffer)
                                if (lidos < 0) break
                                if (lidos == 0) continue
                                bytesImagem += lidos
                                totalDescompactado += lidos
                                if (bytesImagem > limiteImagemBytes) {
                                    throw PacoteCapturaException("A foto ${indice + 1} excede 64 MiB.")
                                }
                                if (totalDescompactado > limiteConteudoDescompactadoBytes) {
                                    throw PacoteCapturaException("O conteúdo descompactado excede 1 GiB.")
                                }
                                digest.update(buffer, 0, lidos)
                                zip.write(buffer, 0, lidos)
                            }
                        }
                        zip.closeEntry()

                        if (bytesImagem <= 0L || bytesImagem > limiteImagemBytes) {
                            throw PacoteCapturaException("Tamanho inválido na foto ${indice + 1}.")
                        }
                        imagens += ImagemCapturaManifesto(
                            fileName = nomeInterno,
                            sha256 = digest.digest().toHex(),
                            width = dimensoes.width,
                            height = dimensoes.height,
                            byteCount = bytesImagem,
                            capturedAtEpochMs = metadados?.capturadaEmEpochMs,
                            posicaoCapturaId = metadados?.posicaoCapturaId,
                            azimuteGraus = metadados?.azimuteGraus,
                            elevacaoGraus = metadados?.elevacaoGraus
                        )
                    }

                    val manifesto = ManifestoPacoteCaptura(
                        schemaVersion = ValidadorPacoteCaptura.VERSAO_ESQUEMA,
                        projectId = projectId,
                        createdAtEpochMs = agoraEpochMs(),
                        imagens = imagens.toList()
                    )
                    manifestoGerado = manifesto
                    val json = CodecManifestoPacoteCaptura.serializar(manifesto)
                    val manifestoBytes = json.toByteArray(Charsets.UTF_8)
                    zip.putNextEntry(ZipEntry("manifest.json").apply { time = 0L })
                    zip.write(manifestoBytes)
                    zip.closeEntry()
                }
            }

            if (!arquivo.isFile || arquivo.length() <= 0L || arquivo.length() > limitePacoteBytes) {
                throw PacoteCapturaException("O pacote ZIP excede o limite permitido ou ficou vazio.")
            }
            val manifestoFinal = manifestoGerado
                ?: throw PacoteCapturaException("Manifesto não foi gerado.")
            val resultado = PacoteCaptura(
                arquivo = arquivo,
                manifesto = manifestoFinal,
                sha256 = arquivo.calcularSha256(),
                byteCount = arquivo.length()
            )
            concluido = true
            return resultado
        } catch (falha: PacoteCapturaException) {
            throw falha
        } catch (falha: Exception) {
            throw PacoteCapturaException("Falha ao criar o pacote de captura.", falha)
        } finally {
            if (!concluido) arquivo.delete()
        }
    }

    private fun validarMetadados(metadados: MetadadosFotoReferencia?, indice: Int) {
        if (metadados == null) return
        if (metadados.capturadaEmEpochMs != null && metadados.capturadaEmEpochMs <= 0L) {
            throw PacoteCapturaException("Data de captura inválida na foto ${indice + 1}.")
        }
        if (metadados.posicaoCapturaId != null &&
            (metadados.posicaoCapturaId.isBlank() || metadados.posicaoCapturaId.length > 128)
        ) {
            throw PacoteCapturaException("Posição inválida na foto ${indice + 1}.")
        }
        if (metadados.azimuteGraus != null && metadados.azimuteGraus !in 0..359) {
            throw PacoteCapturaException("Azimute inválido na foto ${indice + 1}.")
        }
        if (metadados.elevacaoGraus != null && metadados.elevacaoGraus !in -90..90) {
            throw PacoteCapturaException("Elevação inválida na foto ${indice + 1}.")
        }
    }

    private fun extensaoImagem(tipoMime: String?): String =
        when (tipoMime?.lowercase()) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> throw PacoteCapturaException("Formato não suportado. Use JPG, PNG ou WebP.")
        }

    private fun assinaturaValida(extensao: String, bytes: ByteArray, tamanho: Int): Boolean =
        when (extensao) {
            "jpg" -> tamanho >= 3 &&
                bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()
            "png" -> tamanho >= 8 &&
                bytes.copyOfRange(0, 8).contentEquals(
                    byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
                )
            "webp" -> tamanho >= 12 &&
                String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" &&
                String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP"
            else -> false
        }
}

/** Codec JSON alinhado ao contrato da API: o array chama-se "photos". */
object CodecManifestoPacoteCaptura {
    fun serializar(manifesto: ManifestoPacoteCaptura): String {
        val fotos = JSONArray().apply {
            manifesto.imagens.forEach { imagem ->
                val item = JSONObject()
                    .put("name", imagem.fileName)
                    .put("sha256", imagem.sha256)
                    .put("width", imagem.width)
                    .put("height", imagem.height)
                    .put("byteCount", imagem.byteCount)
                imagem.capturedAtEpochMs?.let { item.put("capturedAtEpochMs", it) }
                imagem.posicaoCapturaId?.let { item.put("posicaoCapturaId", it) }
                imagem.azimuteGraus?.let { item.put("azimuteGraus", it) }
                imagem.elevacaoGraus?.let { item.put("elevacaoGraus", it) }
                put(item)
            }
        }
        return JSONObject()
            .put("schemaVersion", manifesto.schemaVersion)
            .put("projectId", manifesto.projectId)
            .put("createdAtEpochMs", manifesto.createdAtEpochMs)
            .put("photos", fotos)
            .toString()
    }
}

private class LimitadorBytesOutputStream(
    destino: OutputStream,
    private val limite: Long
) : OutputStream() {
    private val saida = destino
    private var escritos = 0L

    override fun write(valor: Int) {
        verificar(1)
        saida.write(valor)
        escritos++
    }

    override fun write(bytes: ByteArray, deslocamento: Int, quantidade: Int) {
        verificar(quantidade.toLong())
        saida.write(bytes, deslocamento, quantidade)
        escritos += quantidade
    }

    override fun flush() = saida.flush()

    override fun close() = saida.close()

    private fun verificar(quantidade: Long) {
        if (quantidade < 0 || escritos + quantidade > limite) {
            throw PacoteCapturaException("O pacote ZIP ultrapassa o limite de ${limite} bytes.")
        }
    }
}

private fun ByteArray.toHex(): String =
    joinToString("") { byte -> "%02x".format(byte) }

private fun File.calcularSha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().buffered().use { stream ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val lidos = stream.read(buffer)
            if (lidos < 0) break
            digest.update(buffer, 0, lidos)
        }
    }
    return digest.digest().toHex()
}
