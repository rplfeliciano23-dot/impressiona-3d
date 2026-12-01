package com.rplfeliciano.impressiona3d.reconstrucao

import com.rplfeliciano.impressiona3d.models.MetadadosFotoReferencia
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CriadorPacoteCapturaTest {
    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private class FonteFake(
        private val conteudos: Map<String, ByteArray>,
        private val fluxosPersonalizados: Map<String, () -> InputStream> = emptyMap()
    ) : FonteImagemCaptura {
        override fun abrir(uri: String): InputStream? =
            fluxosPersonalizados[uri]?.invoke() ?: conteudos[uri]?.let(::ByteArrayInputStream)

        override fun tipoMime(uri: String): String? = "image/jpeg"

        override fun dimensoes(uri: String): DimensoesImagem? = DimensoesImagem(640, 480)
    }

    private fun entradas(quantidade: Int = 3): Pair<List<EntradaImagemCaptura>, Map<String, ByteArray>> {
        val conteudos = (1..quantidade).associate { "content://foto/$it" to byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), it.toByte(), 0x10, 0x20
        ) }
        val fotos = conteudos.keys.mapIndexed { index, uri ->
            EntradaImagemCaptura(
                uri = uri,
                metadados = MetadadosFotoReferencia(
                    uri = uri,
                    posicaoCapturaId = "posicao_$index",
                    azimuteGraus = index * 45,
                    elevacaoGraus = 25,
                    capturadaEmEpochMs = 1_798_000_000_000L
                )
            )
        }
        return fotos to conteudos
    }

    private fun tempDir(): File = Files.createTempDirectory("pacote-captura").toFile()

    @Test
    fun criaZipComManifestoHashesEArquivosSemVazarUris() {
        val diretorio = tempDir()
        val (fotos, conteudos) = entradas()
        val fonte = FonteFake(conteudos)

        val pacote = CriadorPacoteCaptura(agoraEpochMs = { 1_798_000_000_100L })
            .criar("projeto-123", fotos, fonte, diretorio)

        assertTrue(pacote.arquivo.isFile)
        assertEquals(pacote.arquivo.length(), pacote.byteCount)
        assertEquals(sha256(pacote.arquivo.readBytes()), pacote.sha256)
        assertEquals(3, pacote.manifesto.imagens.size)

        ZipFile(pacote.arquivo).use { zip ->
            val nomes = zip.entries().asSequence().map { it.name }.toSet()
            assertEquals(setOf("manifest.json", "images/0001.jpg", "images/0002.jpg", "images/0003.jpg"), nomes)
            val manifestoJson = zip.getInputStream(zip.getEntry("manifest.json"))
                .bufferedReader().use { it.readText() }
            assertFalse(manifestoJson.contains("content://"))
            assertFalse(manifestoJson.contains(diretorio.absolutePath))
            val manifesto = JSONObject(manifestoJson)
            assertEquals(1, manifesto.getInt("schemaVersion"))
            assertEquals("projeto-123", manifesto.getString("projectId"))
            val imagens = manifesto.getJSONArray("imagens")
            for (indice in 0 until imagens.length()) {
                val item = imagens.getJSONObject(indice)
                val nome = item.getString("fileName")
                val bytes = zip.getInputStream(zip.getEntry(nome)).use { it.readBytes() }
                assertEquals(sha256(bytes), item.getString("sha256"))
                assertEquals(bytes.size.toLong(), item.getLong("byteCount"))
                assertEquals(640, item.getInt("width"))
                assertEquals(480, item.getInt("height"))
            }
        }
    }

    @Test
    fun preservaArquivosOriginais() {
        val diretorio = tempDir()
        val (fotos, conteudos) = entradas()
        val originais = conteudos.mapValues { it.value.copyOf() }

        CriadorPacoteCaptura().criar("projeto", fotos, FonteFake(conteudos), diretorio)

        originais.forEach { (uri, bytes) -> assertTrue(conteudos.getValue(uri).contentEquals(bytes)) }
    }

    @Test
    fun rejeitaMenosDeTresFotosSemCriarZip() {
        val diretorio = tempDir()
        val (fotos, conteudos) = entradas(2)

        runCatching {
            CriadorPacoteCaptura().criar("projeto", fotos, FonteFake(conteudos), diretorio)
        }.onSuccess { throw AssertionError("Esperava falha para duas fotos.") }

        assertTrue(diretorio.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun falhaDeLeituraRemoveZipParcial() {
        val diretorio = tempDir()
        val (fotos, conteudos) = entradas()
        val fonte = FonteFake(
            conteudos = conteudos,
            fluxosPersonalizados = mapOf(
                fotos[1].uri to {
                    object : InputStream() {
                        private var lidos = 0
                        override fun read(): Int {
                            if (lidos >= 3) throw IOException("falha simulada")
                            lidos++
                            return 0x41
                        }
                    }
                }
            )
        )

        runCatching {
            CriadorPacoteCaptura().criar("projeto", fotos, fonte, diretorio)
        }.onSuccess { throw AssertionError("Esperava falha de leitura.") }

        assertTrue(diretorio.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun limiteDePacoteRemoveArquivoParcial() {
        val diretorio = tempDir()
        val (fotos, conteudos) = entradas()

        runCatching {
            CriadorPacoteCaptura(limitePacoteBytes = 100)
                .criar("projeto", fotos, FonteFake(conteudos), diretorio)
        }.onSuccess { throw AssertionError("Esperava limite de pacote excedido.") }

        assertTrue(diretorio.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun rejeitaUriSemStreamOuImagemSemDimensoes() {
        val diretorio = tempDir()
        val (fotos, _) = entradas()
        val fonte = object : FonteImagemCaptura {
            override fun abrir(uri: String): InputStream? = null
            override fun tipoMime(uri: String): String? = "image/jpeg"
            override fun dimensoes(uri: String): DimensoesImagem? = null
        }

        runCatching {
            CriadorPacoteCaptura().criar("projeto", fotos, fonte, diretorio)
        }.onSuccess { throw AssertionError("Esperava falha por fonte indisponível.") }

        assertTrue(diretorio.listFiles().orEmpty().isEmpty())
    }
}
