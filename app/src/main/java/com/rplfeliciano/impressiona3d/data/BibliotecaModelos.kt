package com.rplfeliciano.impressiona3d.data

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D

data class ModeloBiblioteca(
    val id: String,
    val nome: String,
    val categoria: String,
    val descricao: String,
    val simbolo: String,
    val projeto: Projeto3D
)

/**
 * Catálogo inicial offline. São projetos paramétricos editáveis montados
 * com sólidos já suportados pelo editor, não arquivos de terceiros.
 */
fun modelosProntosBiblioteca(): List<ModeloBiblioteca> = listOf(
    modelo("suporte-celular", "Suporte de celular", "Casa e escritório", "Base inclinada simplificada para adaptar ao aparelho.", "▱",
        peca("Base", "Cubo", 82f, 70f, 8f, 0f, 0f, 0f),
        peca("Encosto", "Cubo", 82f, 8f, 75f, 0f, 32f, -18f),
        peca("Apoio inferior", "Cubo", 82f, 12f, 12f, 0f, -28f, 10f)
    ),
    modelo("porta-canetas", "Porta-canetas", "Casa e escritório", "Organizador cilíndrico para mesa.", "▥",
        peca("Corpo", "Cilindro", 70f, 70f, 90f),
        peca("Base", "Cilindro", 74f, 74f, 5f, 0f, -45f, 0f)
    ),
    modelo("caixa-organizadora", "Caixa organizadora", "Organização", "Base e quatro paredes para guardar pequenos objetos.", "▣",
        peca("Fundo", "Cubo", 100f, 75f, 4f),
        peca("Parede frontal", "Cubo", 100f, 4f, 35f, 0f, 19f, 0f),
        peca("Parede traseira", "Cubo", 100f, 4f, 35f, 0f, -19f, 0f),
        peca("Parede esquerda", "Cubo", 4f, 75f, 35f, -48f, 0f, 0f),
        peca("Parede direita", "Cubo", 4f, 75f, 35f, 48f, 0f, 0f)
    ),
    modelo("vaso-decorativo", "Vaso decorativo", "Decoração", "Corpo cilíndrico de referência para personalização.", "♧",
        peca("Corpo", "Cilindro", 80f, 80f, 110f)
    ),
    modelo("base-redonda", "Base redonda", "Peças técnicas", "Plataforma circular para protótipos e suportes.", "◉",
        peca("Base", "Cilindro", 90f, 90f, 8f)
    ),
    modelo("calco-nivelador", "Calço nivelador", "Peças técnicas", "Calço retangular para adaptar dimensões.", "▰",
        peca("Calço", "Cubo", 60f, 35f, 12f)
    ),
    modelo("organizador-cabos", "Organizador de cabos", "Organização", "Pequena base com corpo elevado para organizar cabos.", "⌁",
        peca("Base", "Cubo", 48f, 24f, 5f),
        peca("Coluna", "Cubo", 12f, 24f, 18f, 0f, 11f, 0f)
    ),
    modelo("pe-de-movel", "Pé para móvel", "Peças técnicas", "Pé cilíndrico de referência para ajustar à carga e fixação.", "▥",
        peca("Pé", "Cilindro", 35f, 35f, 45f),
        peca("Flange", "Cilindro", 55f, 55f, 6f, 0f, -25f, 0f)
    ),
    modelo("torre-empilhavel", "Torre modular", "Organização", "Módulos cilíndricos de referência para empilhamento.", "▤",
        peca("Módulo inferior", "Cilindro", 55f, 55f, 25f, 0f, -14f, 0f),
        peca("Módulo superior", "Cilindro", 45f, 45f, 25f, 0f, 14f, 0f)
    ),
    modelo("bloco-fixacao", "Bloco de fixação", "Peças técnicas", "Bloco retangular para iniciar um suporte ou gabarito.", "▧",
        peca("Bloco", "Cubo", 60f, 35f, 20f)
    ),
    modelo("pedestal-decorativo", "Pedestal decorativo", "Decoração", "Composição de base e coluna para miniaturas.", "♜",
        peca("Base", "Cubo", 65f, 65f, 8f, 0f, -25f, 0f),
        peca("Coluna", "Cilindro", 30f, 30f, 42f, 0f, 0f, 0f),
        peca("Topo", "Cilindro", 55f, 55f, 8f, 0f, 25f, 0f)
    ),
    modelo("puxador", "Puxador simples", "Casa e escritório", "Modelo inicial de puxador para personalizar medidas.", "⊙",
        peca("Base", "Cilindro", 28f, 28f, 6f, 0f, -12f, 0f),
        peca("Haste", "Cilindro", 10f, 10f, 24f, 0f, 3f, 0f),
        peca("Pegador", "Cilindro", 38f, 14f, 12f, 0f, 20f, 0f)
    )
)

private fun modelo(
    id: String,
    nome: String,
    categoria: String,
    descricao: String,
    simbolo: String,
    vararg pecas: Peca3D
) = ModeloBiblioteca(
    id = id,
    nome = nome,
    categoria = categoria,
    descricao = descricao,
    simbolo = simbolo,
    projeto = Projeto3D(nome = nome, pecas = pecas.toList(), naBiblioteca = false)
)

private fun peca(
    nome: String,
    tipo: String,
    largura: Float,
    profundidade: Float,
    altura: Float,
    x: Float = 0f,
    y: Float = 0f,
    z: Float = 0f
) = Peca3D(
    nome = nome,
    tipo = tipo,
    largura = largura,
    profundidade = profundidade,
    altura = altura,
    x = x,
    y = y,
    z = z
)
