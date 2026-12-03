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
    modelo("escultura-organica-ondulada", "Escultura orgânica ondulada", "Decoração", "Peça escultórica sólida com bojo, gargalo e ondulação suave. Malha personalizada editável e exportável.", "❋",
        pecaMalha("Corpo escultórico", 82f, 82f, 112f, FabricaMalhasOrganicas.criarVasoOndulado())
    ),
    modelo("vaso-organico-oco", "Vaso orgânico oco", "Decoração", "Vaso com cavidade aberta, parede lateral e fundo com espessura configurável. Malha personalizada pronta para fatiamento.", "🏺",
        pecaMalha("Vaso oco", 82f, 82f, 112f, FabricaMalhasOrganicas.criarVasoOco())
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
    ),
    modelo("robo-de-mesa", "Robô de mesa", "Personagens e miniaturas", "Miniatura geométrica modular para personalizar.", "🤖",
        peca("Pé esquerdo", "Cubo", 38f, 22f, 9f, -13f, -37f),
        peca("Perna esquerda", "Cubo", 12f, 14f, 28f, -13f, -18f),
        peca("Pé direito", "Cubo", 38f, 22f, 9f, 13f, -37f),
        peca("Perna direita", "Cubo", 12f, 14f, 28f, 13f, -18f),
        peca("Corpo", "Cubo", 48f, 25f, 48f, 0f, 12f),
        peca("Cabeça", "Cubo", 42f, 35f, 34f, 0f, 55f),
        peca("Antena", "Cilindro", 7f, 7f, 18f, 0f, 82f),
        peca("Braço esquerdo", "Cilindro", 11f, 11f, 40f, -32f, 13f, 0f, 0f, 0f, -18f),
        peca("Braço direito", "Cilindro", 11f, 11f, 40f, 32f, 13f, 0f, 0f, 0f, 18f)
    ),
    modelo("corujinha-escultura", "Corujinha escultórica", "Personagens e miniaturas", "Escultura orgânica com corpo arredondado, asas, barriga, discos faciais, olhos, bico e pés. Malha personalizada offline.", "🦉",
        pecaMalha("Escultura completa", 96f, 82f, 118f, FabricaEsculturasBiblioteca.criarCorujinha())
    ),
    modelo("pinguim-miniatura", "Pinguim miniatura", "Personagens e miniaturas", "Personagem decorativo em módulos geométricos editáveis.", "🐧",
        peca("Corpo", "Cilindro", 48f, 42f, 78f),
        peca("Barriga", "Cubo", 30f, 8f, 46f, 0f, -2f, 22f),
        peca("Cabeça", "Cilindro", 42f, 40f, 36f, 0f, 54f),
        peca("Bico", "Cubo", 14f, 14f, 9f, 0f, 51f, 23f),
        peca("Asa esquerda", "Cilindro", 12f, 12f, 42f, -28f, 1f, 0f, 0f, 0f, -12f),
        peca("Asa direita", "Cilindro", 12f, 12f, 42f, 28f, 1f, 0f, 0f, 0f, 12f),
        peca("Base", "Cilindro", 55f, 50f, 7f, 0f, -42f)
    ),
    modelo("foguete-decorativo", "Foguete decorativo", "Personagens e miniaturas", "Foguete de mesa com corpo, ponta e aletas modulares.", "🚀",
        peca("Corpo", "Cilindro", 34f, 34f, 92f),
        peca("Ponta", "Cilindro", 34f, 34f, 28f, 0f, 59f),
        peca("Aleta esquerda", "Cubo", 8f, 24f, 34f, -18f, -31f, 0f, 0f, 0f, -15f),
        peca("Aleta direita", "Cubo", 8f, 24f, 34f, 18f, -31f, 0f, 0f, 0f, 15f),
        peca("Aleta traseira", "Cubo", 24f, 8f, 34f, 0f, -31f, -18f),
        peca("Bocal", "Cilindro", 24f, 24f, 12f, 0f, -52f)
    ),
    modelo("castelo-miniatura", "Castelo miniatura", "Personagens e miniaturas", "Pequeno castelo modular para decoração e dioramas.", "🏰",
        peca("Base", "Cubo", 100f, 80f, 8f, 0f, -34f),
        peca("Torre esquerda", "Cubo", 25f, 25f, 62f, -34f, 1f),
        peca("Torre direita", "Cubo", 25f, 25f, 62f, 34f, 1f),
        peca("Muralha", "Cubo", 48f, 18f, 43f, 0f, -8f),
        peca("Torre central", "Cubo", 28f, 28f, 78f, 0f, 9f),
        peca("Topo central", "Cilindro", 38f, 38f, 12f, 0f, 54f)
    ),
    modelo("luminaria-mesa", "Luminária geométrica", "Casa e escritório", "Base, haste e cúpula como ponto de partida para uma luminária decorativa.", "◐",
        peca("Base", "Cilindro", 78f, 78f, 12f, 0f, -48f),
        peca("Haste", "Cilindro", 12f, 12f, 88f),
        peca("Cúpula", "Cilindro", 92f, 92f, 48f, 0f, 57f)
    ),
    modelo("suporte-headset", "Suporte para headset", "Casa e escritório", "Suporte de mesa com base larga e apoio superior.", "🎧",
        peca("Base", "Cubo", 110f, 75f, 9f, 0f, -44f),
        peca("Coluna", "Cubo", 18f, 20f, 88f, 0f, 4f),
        peca("Apoio", "Cilindro", 90f, 24f, 18f, 0f, 53f, 0f, 0f, 0f, 90f)
    ),
    modelo("organizador-ferramentas", "Organizador de ferramentas", "Organização", "Bandeja modular com divisórias para ferramentas e acessórios.", "▤",
        peca("Fundo", "Cubo", 120f, 85f, 5f, 0f, -18f),
        peca("Parede frontal", "Cubo", 120f, 5f, 35f, 0f, -38f),
        peca("Parede traseira", "Cubo", 120f, 5f, 35f, 0f, 2f),
        peca("Parede esquerda", "Cubo", 5f, 85f, 35f, -58f, -18f),
        peca("Parede direita", "Cubo", 5f, 85f, 35f, 58f, -18f),
        peca("Divisória 1", "Cubo", 5f, 75f, 28f, -20f, -18f),
        peca("Divisória 2", "Cubo", 5f, 75f, 28f, 20f, -18f)
    ),
    modelo("mini-cadeira", "Cadeira miniatura", "Personagens e miniaturas", "Miniatura decorativa de cadeira em peças editáveis.", "♧",
        peca("Assento", "Cubo", 48f, 45f, 8f),
        peca("Encosto", "Cubo", 48f, 8f, 58f, 0f, 30f, -18f),
        peca("Pé frontal esquerdo", "Cubo", 7f, 7f, 42f, -18f, -25f, 18f),
        peca("Pé frontal direito", "Cubo", 7f, 7f, 42f, 18f, -25f, 18f),
        peca("Pé traseiro esquerdo", "Cubo", 7f, 7f, 65f, -18f, -12f, -18f),
        peca("Pé traseiro direito", "Cubo", 7f, 7f, 65f, 18f, -12f, -18f)
    ),
    modelo("gancho-parede", "Gancho de parede", "Peças de reposição", "Base e haste para criar um gancho de parede personalizado.", "⌁",
        peca("Placa de fixação", "Cubo", 42f, 8f, 58f),
        peca("Haste", "Cilindro", 14f, 14f, 48f, 0f, -2f, 23f, 90f),
        peca("Ponta de retenção", "Cilindro", 18f, 18f, 12f, 0f, 20f, 23f, 90f)
    ),
    modelo("calco-dobradica", "Calço de dobradiça", "Peças de reposição", "Calço plano para adaptar folgas e alinhamento de dobradiças.", "▰",
        peca("Placa", "Cubo", 55f, 32f, 3f),
        peca("Reforço", "Cubo", 18f, 32f, 5f, 0f, 4f, 0f)
    ),
    modelo("batente-porta", "Batente de porta", "Peças de reposição", "Batente compacto de referência para ajustar ao local de instalação.", "▣",
        peca("Base", "Cubo", 48f, 38f, 10f),
        peca("Corpo", "Cilindro", 28f, 28f, 24f, 0f, 16f, 0f),
        peca("Topo", "Cilindro", 34f, 34f, 7f, 0f, 31f, 0f)
    ),
    modelo("guia-cabos", "Guia de cabos", "Peças de reposição", "Peça de organização para conduzir cabos em uma rota definida.", "⌁",
        peca("Base", "Cubo", 38f, 22f, 4f),
        peca("Lateral esquerda", "Cubo", 4f, 22f, 18f, -17f, 9f, 0f),
        peca("Lateral direita", "Cubo", 4f, 22f, 18f, 17f, 9f, 0f)
    ),
    modelo("pe-nivelador", "Pé nivelador", "Peças de reposição", "Base cilíndrica ajustável como ponto de partida para um apoio.", "◉",
        peca("Base", "Cilindro", 42f, 42f, 8f, 0f, -18f, 0f),
        peca("Haste", "Cilindro", 16f, 16f, 30f, 0f, 1f, 0f)
    ),
    modelo("tampa-protetora", "Tampa protetora", "Peças de reposição", "Tampa sólida de referência para adaptar a dimensões de um componente.", "◉",
        peca("Corpo", "Cilindro", 34f, 34f, 18f),
        peca("Aba", "Cilindro", 42f, 42f, 4f, 0f, 8f, 0f)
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
    z: Float = 0f,
    rotacaoX: Float = 0f,
    rotacaoY: Float = 0f,
    rotacaoZ: Float = 0f
) = Peca3D(
    nome = nome,
    tipo = tipo,
    largura = largura,
    profundidade = profundidade,
    altura = altura,
    x = x,
    y = y,
    z = z,
    rotacaoX = rotacaoX,
    rotacaoY = rotacaoY,
    rotacaoZ = rotacaoZ
)

private fun pecaMalha(
    nome: String,
    largura: Float,
    profundidade: Float,
    altura: Float,
    malha: com.rplfeliciano.impressiona3d.models.DadosMalha3D
) = Peca3D(
    nome = nome,
    tipo = "Malha personalizada",
    largura = largura,
    profundidade = profundidade,
    altura = altura,
    malhaPersonalizada = malha
)
