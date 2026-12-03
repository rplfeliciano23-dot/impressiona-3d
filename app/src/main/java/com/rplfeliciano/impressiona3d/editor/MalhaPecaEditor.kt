package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.FabricaMalhas3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Vertice3D

/**
 * Ponte entre as peças do editor (coordenadas normalizadas) e as operações
 * topológicas. A malha personalizada continua armazenada na própria peça.
 */
object MalhaPecaEditor {

    fun obterMalha(peca: Peca3D): Malha3D {
        val dados = peca.malhaPersonalizada
        if (dados != null && dados.vertices.size % 3 == 0 && dados.indices.size % 3 == 0) {
            return Malha3D(
                nome = peca.nome,
                vertices = dados.vertices.chunked(3).map { Vertice3D(it[0], it[1], it[2]) },
                faces = dados.indices.chunked(3).map { Face3D(it[0], it[1], it[2]) }
            )
        }
        val cubo = FabricaMalhas3D.criarCubo(
            nome = peca.nome,
            largura = 1f,
            altura = 1f,
            profundidade = 1f
        )
        return cubo
    }

    fun salvarNaPeca(peca: Peca3D, malha: Malha3D): Peca3D {
        val dados = DadosMalha3D(
            vertices = malha.vertices.flatMap { listOf(it.x, it.y, it.z) },
            indices = malha.faces.flatMap { listOf(it.a, it.b, it.c) }
        )
        return peca.copy(malhaPersonalizada = dados)
    }

    /** Subdivide todos os triângulos compartilhando um único ponto médio por aresta. */
    fun subdividirTodas(malha: Malha3D): Malha3D {
        val vertices = malha.vertices.toMutableList()
        val meios = HashMap<Pair<Int, Int>, Int>()

        fun meio(a: Int, b: Int): Int {
            val chave = minOf(a, b) to maxOf(a, b)
            return meios.getOrPut(chave) {
                val va = malha.vertices[a]
                val vb = malha.vertices[b]
                vertices.add(
                    Vertice3D(
                        (va.x + vb.x) / 2f,
                        (va.y + vb.y) / 2f,
                        (va.z + vb.z) / 2f
                    )
                )
                vertices.lastIndex
            }
        }

        val faces = mutableListOf<Face3D>()
        malha.faces.forEach { face ->
            require(face.a in malha.vertices.indices && face.b in malha.vertices.indices && face.c in malha.vertices.indices) {
                "A malha possui uma face com índices inválidos."
            }
            val ab = meio(face.a, face.b)
            val bc = meio(face.b, face.c)
            val ca = meio(face.c, face.a)
            faces += Face3D(face.a, ab, ca)
            faces += Face3D(ab, face.b, bc)
            faces += Face3D(ca, bc, face.c)
            faces += Face3D(ab, bc, ca)
        }
        return malha.copy(vertices = vertices, faces = faces)
    }

    fun suavizar(malha: Malha3D): Malha3D =
        FerramentasTopologicas3D.suavizar(malha, iteracoes = 1, intensidade = 0.25f)

    fun inverterNormais(malha: Malha3D): Malha3D =
        malha.copy(faces = malha.faces.map { Face3D(it.a, it.c, it.b) })

    fun diagnosticar(malha: Malha3D): List<String> {
        val basicos = FerramentasTopologicas3D.run {
            val dados = DadosMalha3D(
                vertices = malha.vertices.flatMap { listOf(it.x, it.y, it.z) },
                indices = malha.faces.flatMap { listOf(it.a, it.b, it.c) }
            )
            dados.diagnosticar() + dados.diagnosticarTopologia()
        }
        return basicos.distinct()
    }
}
