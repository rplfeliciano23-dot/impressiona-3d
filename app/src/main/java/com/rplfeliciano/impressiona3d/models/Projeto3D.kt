package com.rplfeliciano.impressiona3d.models

import java.util.UUID

data class CamadaEsculturaDados(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val visivel: Boolean = true,
    val bloqueada: Boolean = false,
    val malha: DadosMalha3D
) {
    fun validar(): Boolean = nome.isNotBlank() && malha.validar()
}

/** Objeto independente da montagem, com visibilidade e bloqueio próprios. */
data class Peca3D(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val tipo: String,
    val largura: Float,
    val profundidade: Float,
    val altura: Float,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val rotacaoX: Float = 0f,
    val rotacaoY: Float = 0f,
    val rotacaoZ: Float = 0f,
    val malhaPersonalizada: DadosMalha3D? = null,
    val diametroFuroMm: Float = 4.4f,
    val camadasEscultura: List<CamadaEsculturaDados> = emptyList(),
    val visivel: Boolean = true,
    val bloqueada: Boolean = false
)

data class Projeto3D(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val pecas: List<Peca3D>,
    val fotoReferenciaUri: String? = null,
    val fotosReferenciaUris: List<String> = emptyList(),
    val naBiblioteca: Boolean = true,
    val especificacao: Map<String, String> = emptyMap()
)
