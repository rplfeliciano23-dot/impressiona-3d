package com.rplfeliciano.impressiona3d.reconstrucao

import java.io.File
import java.security.MessageDigest

data class ResultadoValidacaoPacote(
    val erros: List<String>
) {
    val valido: Boolean
        get() = erros.isEmpty()
}

/**
 * Valida o manifesto e os arquivos antes de empacotar ou enviar uma captura.
 * O cálculo de SHA-256 é feito em streaming para não carregar imagens inteiras na RAM.
 */
object ValidadorPacoteCaptura {
    const val VERSAO_ESQUEMA = 1
    const val MINIMO_IMAGENS = 3
    const val MAXIMO_IMAGENS = 60
    const val MAXIMO_IMAGEM_BYTES = 64L * 1024L * 1024L
    const val MAXIMO_PACOTE_BYTES = 512L * 1024L * 1024L

    private val nomeSeguro = Regex(
        pattern = "images/[A-Za-z0-9][A-Za-z0-9._-]{0,127}\\.(jpg|jpeg|png|webp)",
        option = RegexOption.IGNORE_CASE
    )
    private val sha256Valido = Regex("^[a-fA-F0-9]{64}$")

    fun validar(
        manifesto: ManifestoPacoteCaptura,
        arquivosPorNome: Map<String, File>
    ): ResultadoValidacaoPacote {
        val erros = mutableListOf<String>()

        if (manifesto.schemaVersion != VERSAO_ESQUEMA) {
            erros += "Versão de manifesto não suportada."
        }
        if (manifesto.projectId.isBlank() || manifesto.projectId.length > 128) {
            erros += "Identificador do projeto inválido."
        }
        if (manifesto.createdAtEpochMs <= 0L) {
            erros += "Data de criação do pacote inválida."
        }
        if (manifesto.imagens.size !in MINIMO_IMAGENS..MAXIMO_IMAGENS) {
            erros += "O pacote deve conter de ${MINIMO_IMAGENS} a ${MAXIMO_IMAGENS} imagens."
        }

        val nomes = manifesto.imagens.map { it.fileName }
        if (nomes.distinct().size != nomes.size) {
            erros += "O manifesto contém nomes de arquivo duplicados."
        }
        if (arquivosPorNome.keys != nomes.toSet()) {
            erros += "Os arquivos disponíveis não correspondem exatamente ao manifesto."
        }

        var totalBytes = 0L
        manifesto.imagens.forEachIndexed { indice, imagem ->
            val prefixo = "Imagem ${indice + 1}"

            if (!nomeSeguro.matches(imagem.fileName)) {
                erros += "$prefixo possui nome ou caminho inválido."
            }
            if (!sha256Valido.matches(imagem.sha256)) {
                erros += "$prefixo possui SHA-256 inválido."
            }
            if (imagem.width <= 0 || imagem.height <= 0 ||
                imagem.width > 100_000 || imagem.height > 100_000
            ) {
                erros += "$prefixo possui dimensões inválidas."
            }
            if (imagem.byteCount <= 0L || imagem.byteCount > MAXIMO_IMAGEM_BYTES) {
                erros += "$prefixo excede o tamanho permitido ou está vazio."
            } else {
                totalBytes += imagem.byteCount
            }
            if (imagem.capturedAtEpochMs != null && imagem.capturedAtEpochMs <= 0L) {
                erros += "$prefixo possui data de captura inválida."
            }
            if (imagem.posicaoCapturaId != null &&
                (imagem.posicaoCapturaId.isBlank() || imagem.posicaoCapturaId.length > 128)
            ) {
                erros += "$prefixo possui identificador de posição inválido."
            }
            if (imagem.azimuteGraus != null && imagem.azimuteGraus !in 0..359) {
                erros += "$prefixo possui azimute inválido."
            }
            if (imagem.elevacaoGraus != null && imagem.elevacaoGraus !in -90..90) {
                erros += "$prefixo possui elevação inválida."
            }

            val arquivo = arquivosPorNome[imagem.fileName]
            if (arquivo == null) {
                erros += "$prefixo não foi encontrado."
            } else {
                if (!arquivo.exists() || !arquivo.isFile || !arquivo.canRead()) {
                    erros += "$prefixo não pode ser lido."
                } else {
                    if (arquivo.length() != imagem.byteCount) {
                        erros += "$prefixo possui tamanho diferente do manifesto."
                    }
                    if (sha256Valido.matches(imagem.sha256)) {
                        val hashCalculado = runCatching { calcularSha256(arquivo) }.getOrNull()
                        if (hashCalculado == null || !hashCalculado.equals(imagem.sha256, ignoreCase = true)) {
                            erros += "$prefixo possui hash diferente do manifesto."
                        }
                    }
                }
            }
        }

        if (totalBytes > MAXIMO_PACOTE_BYTES) {
            erros += "O pacote excede 512 MiB."
        }

        return ResultadoValidacaoPacote(erros.distinct())
    }

    private fun calcularSha256(arquivo: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        arquivo.inputStream().buffered().use { entrada ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val lidos = entrada.read(buffer)
                if (lidos < 0) break
                digest.update(buffer, 0, lidos)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }
}
