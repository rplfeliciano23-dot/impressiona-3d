
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.abs

object OperacoesMalha3D {

    fun moverVertice(
        malha: Malha3D,
        indice: Int,
        x: Float,
        y: Float,
        z: Float
    ): Malha3D {
        require(indice in malha.vertices.indices) {
            "Vértice não encontrado."
        }

        require(x.isFinite() && y.isFinite() && z.isFinite()) {
            "As coordenadas precisam ser números válidos."
        }

        val novosVertices = malha.vertices.toMutableList()

        novosVertices[indice] = Vertice3D(x, y, z)

        return malha.copy(vertices = novosVertices)
    }

    fun deslocarVertice(
        malha: Malha3D,
        indice: Int,
        deslocamentoX: Float,
        deslocamentoY: Float,
        deslocamentoZ: Float
    ): Malha3D {
        require(indice in malha.vertices.indices) {
            "Vértice não encontrado."
        }

        val atual = malha.vertices[indice]

        return moverVertice(
            malha = malha,
            indice = indice,
            x = atual.x + deslocamentoX,
            y = atual.y + deslocamentoY,
            z = atual.z + deslocamentoZ
        )
    }

    fun deslocarMalha(
        malha: Malha3D,
        x: Float,
        y: Float,
        z: Float
    ): Malha3D {
        require(x.isFinite() && y.isFinite() && z.isFinite()) {
            "O deslocamento precisa ser válido."
        }

        val novosVertices = malha.vertices.map { vertice ->
            Vertice3D(
                vertice.x + x,
                vertice.y + y,
                vertice.z + z
            )
        }

        return malha.copy(vertices = novosVertices)
    }

    fun escalarMalha(
        malha: Malha3D,
        escalaX: Float,
        escalaY: Float,
        escalaZ: Float
    ): Malha3D {
        require(
            escalaX > 0f &&
            escalaY > 0f &&
            escalaZ > 0f &&
            escalaX.isFinite() &&
            escalaY.isFinite() &&
            escalaZ.isFinite()
        ) {
            "Os fatores de escala precisam ser positivos e válidos."
        }

        val novosVertices = malha.vertices.map { vertice ->
            Vertice3D(
                vertice.x * escalaX,
                vertice.y * escalaY,
                vertice.z * escalaZ
            )
        }

        return malha.copy(vertices = novosVertices)
    }

    fun validarMalha(malha: Malha3D): List<String> {
        val erros = mutableListOf<String>()

        if (malha.vertices.isEmpty()) {
            erros.add("A malha não possui vértices.")
        }

        if (malha.faces.isEmpty()) {
            erros.add("A malha não possui faces.")
        }

        malha.vertices.forEachIndexed { indice, vertice ->
            if (
                !vertice.x.isFinite() ||
                !vertice.y.isFinite() ||
                !vertice.z.isFinite()
            ) {
                erros.add("O vértice $indice possui coordenadas inválidas.")
            }
        }

        malha.faces.forEachIndexed { indice, face ->
            val indices = listOf(face.a, face.b, face.c)

            if (indices.any { it !in malha.vertices.indices }) {
                erros.add("A face $indice referencia um vértice inexistente.")
                return@forEachIndexed
            }

            if (
                face.a == face.b ||
                face.b == face.c ||
                face.a == face.c
            ) {
                erros.add("A face $indice possui vértices repetidos.")
                return@forEachIndexed
            }

            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]

            val ux = b.x - a.x
            val uy = b.y - a.y
            val uz = b.z - a.z

            val vx = c.x - a.x
            val vy = c.y - a.y
            val vz = c.z - a.z

            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx

            val areaDuplicada = abs(nx) + abs(ny) + abs(nz)

            if (areaDuplicada < 0.000001f) {
                erros.add("A face $indice possui área nula.")
            }
        }

        return erros.distinct()
    }
}
