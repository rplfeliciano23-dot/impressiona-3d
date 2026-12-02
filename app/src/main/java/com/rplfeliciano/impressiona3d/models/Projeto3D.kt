package com.rplfeliciano.impressiona3d.models

import java.util.UUID

/**
 * Camada independente de escultura. Cada camada guarda sua própria malha,
 * visibilidade e bloqueio. O formato é compatível com projetos antigos:
 * peças sem camadas continuam usando malhaPersonalizada.
 */
data class CamadaEsculturaDados(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val visivel: Boolean = true,
    val bloqueada: Boolean = false,
    val malha: DadosMalha3D
) {
    fun validar(): Boolean = nome.isNotBlank() && malha.validar()
}

/**
 * Peça de um projeto, com dimensões físicas em milímetros e transformação
 * em relação ao centro da montagem.
 */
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
    /** Camadas independentes da escultura; vazio em peças legadas. */
    val camadasEscultura: List<CamadaEsculturaDados> = emptyList()
)

/**
 * Projeto salvo localmente. As URIs das fotos dependem das permissões
 * concedidas pelo seletor de documentos do Android.
 */
data class Projeto3D(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val pecas: List<Peca3D>,
    val fotoReferenciaUri: String? = null,
    val fotosReferenciaUris: List<String> = emptyList(),
    /** Indica se o projeto também aparece na biblioteca pessoal do usuário. */
    val naBiblioteca: Boolean = true,
    /** Respostas e requisitos capturados pelo assistente de especificação. */
    val especificacao: Map<String, String> = emptyMap()
)
