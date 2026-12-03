package com.rplfeliciano.impressiona3d.reconstrucao

import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorPacoteCapturaTest {
    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun arquivosEManifesto(
        diretorio: File,
        quantidade: Int = 3
    ): Pair<ManifestoPacoteCaptura, Map<String, File>> {
        val bytes = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        val arquivos = linkedMapOf<String, File>()
        val imagens = (1..quantidade).map { indice ->
            val nome = "images/%04d.jpg".format(indice)
            val arquivo = File(diretorio, "foto_$indice.jpg").apply { writeBytes(bytes) }
            arquivos[nome] = arquivo
            ImagemCapturaManifesto(
                fileName = nome,
                sha256 = sha256(bytes),
                width = 640,
                height = 480,
                byteCount = bytes.size.toLong(),
                capturedAtEpochMs = 1_798_000_000_000L,
                posicaoCapturaId = "anel_$indice",
                azimuteGraus = indice * 30,
                elevacaoGraus = 25
            )
        }
        return ManifestoPacoteCaptura(
            schemaVersion = 1,
            projectId = "projeto-123",
            createdAtEpochMs = 1_798_000_000_000L,
            imagens = imagens
        ) to arquivos
    }

    private fun tempDir(): File = Files.createTempDirectory("manifesto-captura").toFile()

    @Test
    fun aceitaManifestoValidoComTresFotos() {
        val (manifesto, arquivos) = arquivosEManifesto(tempDir())

        assertTrue(ValidadorPacoteCaptura.validar(manifesto, arquivos).valido)
    }

    @Test
    fun rejeitaMenosDeTresFotosEMaisDeSessenta() {
        val diretorio = tempDir()
        val (duas, duasArquivos) = arquivosEManifesto(diretorio, 2)
        val (sessentaUma, sessentaUmaArquivos) = arquivosEManifesto(diretorio, 61)

        assertFalse(ValidadorPacoteCaptura.validar(duas, duasArquivos).valido)
        assertFalse(ValidadorPacoteCaptura.validar(sessentaUma, sessentaUmaArquivos).valido)
    }

    @Test
    fun rejeitaVersaoDesconhecidaNomeDuplicadoEPathTraversal() {
        val diretorio = tempDir()
        val (manifesto, arquivos) = arquivosEManifesto(diretorio)
        assertFalse(ValidadorPacoteCaptura.validar(manifesto.copy(schemaVersion = 9), arquivos).valido)

        val duplicado = manifesto.copy(imagens = manifesto.imagens + manifesto.imagens.first())
        assertFalse(ValidadorPacoteCaptura.validar(duplicado, arquivos).valido)

        val perigoso = manifesto.copy(
            imagens = manifesto.imagens.mapIndexed { index, imagem ->
                if (index == 0) imagem.copy(fileName = "../foto.jpg") else imagem
            }
        )
        assertFalse(ValidadorPacoteCaptura.validar(perigoso, arquivos).valido)
    }

    @Test
    fun rejeitaDimensoesBytesHashEArquivoInconsistentes() {
        val diretorio = tempDir()
        val (manifesto, arquivos) = arquivosEManifesto(diretorio)
        val primeira = manifesto.imagens.first()

        assertFalse(
            ValidadorPacoteCaptura.validar(
                manifesto.copy(imagens = listOf(primeira.copy(width = 0)) + manifesto.imagens.drop(1)),
                arquivos
            ).valido
        )
        assertFalse(
            ValidadorPacoteCaptura.validar(
                manifesto.copy(imagens = listOf(primeira.copy(byteCount = -1)) + manifesto.imagens.drop(1)),
                arquivos
            ).valido
        )
        assertFalse(
            ValidadorPacoteCaptura.validar(
                manifesto.copy(imagens = listOf(primeira.copy(sha256 = "xyz")) + manifesto.imagens.drop(1)),
                arquivos
            ).valido
        )
        assertFalse(
            ValidadorPacoteCaptura.validar(
                manifesto.copy(imagens = listOf(primeira.copy(sha256 = "0".repeat(64))) + manifesto.imagens.drop(1)),
                arquivos
            ).valido
        )
        assertFalse(
            ValidadorPacoteCaptura.validar(manifesto, arquivos - primeira.fileName).valido
        )
    }
}
