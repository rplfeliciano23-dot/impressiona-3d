
package com.rplfeliciano.impressiona3d.models

import java.util.UUID

data class Vertice3D(
    val x: Float,
    val y: Float,
    val z: Float
)

data class Face3D(
    val a: Int,
    val b: Int,
    val c: Int
)

data class Malha3D(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val vertices: List<Vertice3D>,
    val faces: List<Face3D>
)

object FabricaMalhas3D {

    fun criarCubo(
        nome: String = "Cubo",
        largura: Float = 20f,
        altura: Float = 20f,
        profundidade: Float = 20f
    ): Malha3D {
        require(largura > 0f && altura > 0f && profundidade > 0f) {
            "As dimensões devem ser maiores que zero."
        }

        val x = largura / 2f
        val y = altura / 2f
        val z = profundidade / 2f

        val vertices = listOf(
            Vertice3D(-x, -y, -z), // 0
            Vertice3D(x, -y, -z),  // 1
            Vertice3D(x, y, -z),   // 2
            Vertice3D(-x, y, -z),  // 3
            Vertice3D(-x, -y, z),  // 4
            Vertice3D(x, -y, z),   // 5
            Vertice3D(x, y, z),    // 6
            Vertice3D(-x, y, z)    // 7
        )

        val faces = listOf(
            Face3D(0, 2, 1),
            Face3D(0, 3, 2),

            Face3D(4, 5, 6),
            Face3D(4, 6, 7),

            Face3D(0, 4, 7),
            Face3D(0, 7, 3),

            Face3D(1, 2, 6),
            Face3D(1, 6, 5),

            Face3D(3, 7, 6),
            Face3D(3, 6, 2),

            Face3D(0, 1, 5),
            Face3D(0, 5, 4)
        )

        return Malha3D(
            nome = nome,
            vertices = vertices,
            faces = faces
        )
    }
}
