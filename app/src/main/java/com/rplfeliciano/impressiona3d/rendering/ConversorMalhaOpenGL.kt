
package com.rplfeliciano.impressiona3d.rendering

import com.rplfeliciano.impressiona3d.models.Malha3D
import kotlin.math.sqrt

/**
 * Converte uma malha 3D em dados de vértices
 * compatíveis com o formato utilizado pelo OpenGL.
 *
 * Cada vértice final possui:
 * posição X, Y, Z
 * normal X, Y, Z
 */
object ConversorMalhaOpenGL {

    data class GeometriaOpenGL(
        val vertices: FloatArray,
        val quantidadeVertices: Int
    )

    private data class Vetor(
        val x: Float,
        val y: Float,
        val z: Float
    ) {
        operator fun minus(outro: Vetor) = Vetor(
            x - outro.x,
            y - outro.y,
            z - outro.z
        )

        fun cruz(outro: Vetor) = Vetor(
            y * outro.z - z * outro.y,
            z * outro.x - x * outro.z,
            x * outro.y - y * outro.x
        )

        fun normalizado(): Vetor {
            val comprimento = sqrt(
                x * x + y * y + z * z
            )

            if (comprimento < 0.000001f) {
                return Vetor(0f, 0f, 1f)
            }

            return Vetor(
                x / comprimento,
                y / comprimento,
                z / comprimento
            )
        }
    }

    fun converter(malha: Malha3D): GeometriaOpenGL {
        require(malha.vertices.isNotEmpty()) {
            "A malha não possui vértices."
        }

        require(malha.faces.isNotEmpty()) {
            "A malha não possui faces."
        }

        val resultado = ArrayList<Float>(
            malha.faces.size * 18
        )

        malha.faces.forEachIndexed { indice, face ->

            require(
                face.a in malha.vertices.indices &&
                face.b in malha.vertices.indices &&
                face.c in malha.vertices.indices
            ) {
                "A face $indice possui índices inválidos."
            }

            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]

            val pontoA = Vetor(a.x, a.y, a.z)
            val pontoB = Vetor(b.x, b.y, b.z)
            val pontoC = Vetor(c.x, c.y, c.z)

            val normal = (
                (pontoB - pontoA).cruz(pontoC - pontoA)
            ).normalizado()

            adicionarVertice(resultado, pontoA, normal)
            adicionarVertice(resultado, pontoB, normal)
            adicionarVertice(resultado, pontoC, normal)
        }

        return GeometriaOpenGL(
            vertices = resultado.toFloatArray(),
            quantidadeVertices = resultado.size / 6
        )
    }

    private fun adicionarVertice(
        destino: MutableList<Float>,
        ponto: Vetor,
        normal: Vetor
    ) {
        destino.add(ponto.x)
        destino.add(ponto.y)
        destino.add(ponto.z)

        destino.add(normal.x)
        destino.add(normal.y)
        destino.add(normal.z)
    }
}
