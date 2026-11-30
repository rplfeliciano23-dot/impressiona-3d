
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.SculptMesh

/**
 * Converte entre o formato tradicional do aplicativo
 * e o formato utilizado pelo motor de escultura.
 */
object ConversorMalhaEscultura {

    /**
     * Converte uma Malha3D para SculptMesh.
     *
     * Cada face triangular é preservada.
     * Faces com mais de três vértices não fazem
     * parte do modelo atual Face3D.
     */
    fun paraEscultura(malha: Malha3D): SculptMesh {
        val vertices = FloatArray(
            malha.vertices.size * 3
        )

        malha.vertices.forEachIndexed { index, vertice ->
            val offset = index * 3

            vertices[offset] = vertice.x
            vertices[offset + 1] = vertice.y
            vertices[offset + 2] = vertice.z
        }

        val indices = IntArray(
            malha.faces.size * 3
        )

        malha.faces.forEachIndexed { index, face ->
            val offset = index * 3

            indices[offset] = face.a
            indices[offset + 1] = face.b
            indices[offset + 2] = face.c
        }

        return SculptMesh(
            vertices = vertices,
            indices = indices
        )
    }

    /**
     * Converte uma SculptMesh para Malha3D.
     *
     * O nome pode ser informado para identificar
     * a nova malha no projeto.
     */
    fun paraMalha3D(
        malha: SculptMesh,
        nome: String = "Malha esculpida"
    ): Malha3D {
        val vertices = ArrayList<com.rplfeliciano.impressiona3d.models.Vertice3D>(
            malha.vertexCount
        )

        for (i in 0 until malha.vertexCount) {
            val offset = i * 3

            vertices.add(
                com.rplfeliciano.impressiona3d.models.Vertice3D(
                    x = malha.vertices[offset],
                    y = malha.vertices[offset + 1],
                    z = malha.vertices[offset + 2]
                )
            )
        }

        val faces = ArrayList<Face3D>(
            malha.triangleCount
        )

        for (i in 0 until malha.triangleCount) {
            val offset = i * 3

            faces.add(
                Face3D(
                    a = malha.indices[offset],
                    b = malha.indices[offset + 1],
                    c = malha.indices[offset + 2]
                )
            )
        }

        return Malha3D(
            nome = nome,
            vertices = vertices,
            faces = faces
        )
    }
}
