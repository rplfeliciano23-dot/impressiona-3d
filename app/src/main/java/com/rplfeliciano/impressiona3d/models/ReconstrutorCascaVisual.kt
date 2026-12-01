package com.rplfeliciano.impressiona3d.models

/**
 * Silhueta binária retangular produzida após remover o fundo de uma fotografia.
 * Os pixels são armazenados por linha, da esquerda para a direita e de cima para baixo.
 */
data class SilhuetaBinaria(
    val largura: Int,
    val altura: Int,
    val pixels: BooleanArray
) {
    init {
        require(largura >= 2 && altura >= 2) { "A silhueta precisa ter ao menos 2 x 2 pixels." }
        require(pixels.size == largura * altura) { "A quantidade de pixels não corresponde às dimensões." }
    }

    operator fun get(x: Int, y: Int): Boolean {
        require(x in 0 until largura && y in 0 until altura)
        return pixels[y * largura + x]
    }
}

/**
 * Reconstrução volumétrica aproximada por interseção de silhuetas (visual hull).
 *
 * Entradas esperadas:
 * - frente: eixo horizontal = largura X; vertical = altura Y;
 * - lateral: eixo horizontal = profundidade Z; vertical = altura Y;
 * - superior: eixo horizontal = largura X; vertical = profundidade Z.
 *
 * Este algoritmo não é fotogrametria: não recupera concavidades invisíveis nas
 * silhuetas, textura, detalhes internos nem perspectiva calibrada. Ele produz
 * uma casca volumétrica aproximada e fechada, adequada como ponto de partida
 * editável. A qualidade depende de máscaras limpas e vistas alinhadas.
 */
object ReconstrutorCascaVisual {

    data class Resultado(
        val malha: DadosMalha3D,
        val voxelsOcupados: Int,
        val resolucao: Int
    ) {
        /** Cria uma peça editável com a malha e dimensões físicas em milímetros. */
        fun paraPeca3D(
            nome: String,
            larguraMm: Float,
            profundidadeMm: Float,
            alturaMm: Float
        ): Peca3D {
            require(nome.isNotBlank()) { "Informe um nome para o objeto reconstruído." }
            require(larguraMm > 0f && profundidadeMm > 0f && alturaMm > 0f) {
                "As dimensões físicas devem ser maiores que zero."
            }
            return Peca3D(
                nome = nome,
                tipo = "Reconstrução por silhuetas",
                largura = larguraMm,
                profundidade = profundidadeMm,
                altura = alturaMm,
                malhaPersonalizada = malha
            )
        }
    }

    fun reconstruir(
        frente: SilhuetaBinaria,
        lateral: SilhuetaBinaria,
        superior: SilhuetaBinaria,
        resolucao: Int = 48
    ): Resultado {
        require(resolucao in 8..96) { "A resolução deve ficar entre 8 e 96." }
        require(frente.largura == resolucao && frente.altura == resolucao) {
            "A silhueta frontal precisa ter a resolução escolhida."
        }
        require(lateral.largura == resolucao && lateral.altura == resolucao) {
            "A silhueta lateral precisa ter a resolução escolhida."
        }
        require(superior.largura == resolucao && superior.altura == resolucao) {
            "A silhueta superior precisa ter a resolução escolhida."
        }

        val n = resolucao
        val ocupados = BooleanArray(n * n * n)
        fun indice(x: Int, y: Int, z: Int) = (y * n + z) * n + x
        fun pixelVertical(y: Int) = n - 1 - y

        var quantidade = 0
        for (y in 0 until n) {
            val py = pixelVertical(y)
            for (z in 0 until n) {
                for (x in 0 until n) {
                    val dentroDasTresVistas =
                        frente[x, py] &&
                        lateral[z, py] &&
                        superior[x, z]
                    if (dentroDasTresVistas) {
                        ocupados[indice(x, y, z)] = true
                        quantidade++
                    }
                }
            }
        }
        require(quantidade > 0) {
            "As silhuetas não possuem uma região volumétrica comum. Confira o alinhamento das fotos."
        }

        val vertices = ArrayList<Float>()
        val indices = ArrayList<Int>()
        val mapaVertices = HashMap<Long, Int>()

        fun coordenada(chave: Int): Float = -1f + 2f * chave / n.toFloat()
        fun chaveVertice(x: Int, y: Int, z: Int): Long =
            (x.toLong() shl 42) or (y.toLong() shl 21) or z.toLong()

        fun vertice(x: Int, y: Int, z: Int): Int {
            val chave = chaveVertice(x, y, z)
            return mapaVertices.getOrPut(chave) {
                val novo = vertices.size / 3
                vertices.add(coordenada(x))
                vertices.add(coordenada(y))
                vertices.add(coordenada(z))
                novo
            }
        }

        fun dentro(x: Int, y: Int, z: Int): Boolean =
            x in 0 until n && y in 0 until n && z in 0 until n &&
                ocupados[indice(x, y, z)]

        fun face(a: IntArray, b: IntArray, c: IntArray, d: IntArray) {
            val ia = vertice(a[0], a[1], a[2])
            val ib = vertice(b[0], b[1], b[2])
            val ic = vertice(c[0], c[1], c[2])
            val id = vertice(d[0], d[1], d[2])
            indices.add(ia); indices.add(ib); indices.add(ic)
            indices.add(ia); indices.add(ic); indices.add(id)
        }

        for (y in 0 until n) {
            for (z in 0 until n) {
                for (x in 0 until n) {
                    if (!dentro(x, y, z)) continue

                    if (!dentro(x - 1, y, z)) face(
                        intArrayOf(x,y,z), intArrayOf(x,y,z+1),
                        intArrayOf(x,y+1,z+1), intArrayOf(x,y+1,z)
                    )
                    if (!dentro(x + 1, y, z)) face(
                        intArrayOf(x+1,y,z), intArrayOf(x+1,y+1,z),
                        intArrayOf(x+1,y+1,z+1), intArrayOf(x+1,y,z+1)
                    )
                    if (!dentro(x, y - 1, z)) face(
                        intArrayOf(x,y,z), intArrayOf(x+1,y,z),
                        intArrayOf(x+1,y,z+1), intArrayOf(x,y,z+1)
                    )
                    if (!dentro(x, y + 1, z)) face(
                        intArrayOf(x,y+1,z), intArrayOf(x,y+1,z+1),
                        intArrayOf(x+1,y+1,z+1), intArrayOf(x+1,y+1,z)
                    )
                    if (!dentro(x, y, z - 1)) face(
                        intArrayOf(x,y,z), intArrayOf(x,y+1,z),
                        intArrayOf(x+1,y+1,z), intArrayOf(x+1,y,z)
                    )
                    if (!dentro(x, y, z + 1)) face(
                        intArrayOf(x,y,z+1), intArrayOf(x+1,y,z+1),
                        intArrayOf(x+1,y+1,z+1), intArrayOf(x,y+1,z+1)
                    )
                }
            }
        }

        val malha = DadosMalha3D(vertices, indices)
        require(malha.validar()) {
            "A casca visual gerada contém erros geométricos: ${malha.diagnosticar().joinToString()}"
        }
        return Resultado(malha, quantidade, n)
    }
}
