
package com.rplfeliciano.impressiona3d.rendering

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import com.rplfeliciano.impressiona3d.models.SculptMesh

class DesenhadorEsculturaOpenGL {

    private var buffer: FloatBuffer? = null
    private var quantidadeVertices = 0

    private val corPadrao = floatArrayOf(
        0.12f,
        0.72f,
        0.92f,
        1f
    )

    /**
     * Atualiza os dados da malha.
     * Deve ser chamado na thread OpenGL.
     */
    fun atualizar(malha: SculptMesh) {
        val indices = malha.indices
        val vertices = malha.vertices
        val normais = malha.normals

        if (
            indices.isEmpty() ||
            vertices.isEmpty() ||
            normais.isEmpty()
        ) {
            buffer = null
            quantidadeVertices = 0
            return
        }

        val dados = FloatArray(indices.size * 9)

        var destino = 0

        for (indice in indices) {
            val origem = indice * 3

            if (
                origem + 2 >= vertices.size ||
                origem + 2 >= normais.size
            ) {
                buffer = null
                quantidadeVertices = 0
                return
            }

            dados[destino++] = vertices[origem]
            dados[destino++] = vertices[origem + 1]
            dados[destino++] = vertices[origem + 2]

            dados[destino++] = normais[origem]
            dados[destino++] = normais[origem + 1]
            dados[destino++] = normais[origem + 2]
            val cores = malha.colors
            dados[destino++] = cores?.getOrNull(origem) ?: 1f
            dados[destino++] = cores?.getOrNull(origem + 1) ?: 1f
            dados[destino++] = cores?.getOrNull(origem + 2) ?: 1f
        }

        buffer = ByteBuffer
            .allocateDirect(dados.size * Float.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(dados)
                position(0)
            }

        quantidadeVertices = indices.size
    }

    /**
     * Desenha a malha esculpida.
     *
     * A matriz deve conter a transformação
     * de visualização e projeção da câmera.
     */
    fun desenhar(
        programa: Int,
        matrizMVP: FloatArray,
        cor: FloatArray = corPadrao
    ) {
        val dados = buffer ?: return

        if (quantidadeVertices == 0 || cor.size < 4) {
            return
        }

        GLES20.glUseProgram(programa)

        val atributoPosicao =
            GLES20.glGetAttribLocation(
                programa,
                "aPosition"
            )

        val atributoNormal =
            GLES20.glGetAttribLocation(
                programa,
                "aNormal"
            )

        val uniformeMVP =
            GLES20.glGetUniformLocation(
                programa,
                "uMVP"
            )

        val uniformeCor =
            GLES20.glGetUniformLocation(
                programa,
                "uColor"
            )

        if (
            atributoPosicao < 0 ||
            atributoNormal < 0 ||
            uniformeMVP < 0 ||
            uniformeCor < 0
        ) {
            return
        }

        GLES20.glUniformMatrix4fv(
            uniformeMVP,
            1,
            false,
            matrizMVP,
            0
        )

        GLES20.glUniform4f(
            uniformeCor,
            cor[0],
            cor[1],
            cor[2],
            cor[3]
        )

        dados.position(0)

        GLES20.glEnableVertexAttribArray(
            atributoPosicao
        )

        GLES20.glVertexAttribPointer(
            atributoPosicao,
            3,
            GLES20.GL_FLOAT,
            false,
            9 * Float.SIZE_BYTES,
            dados
        )

        dados.position(3)

        GLES20.glEnableVertexAttribArray(
            atributoNormal
        )

        GLES20.glVertexAttribPointer(
            atributoNormal,
            3,
            GLES20.GL_FLOAT,
            false,
            6 * Float.SIZE_BYTES,
            dados
        )

        val atributoCor = GLES20.glGetAttribLocation(programa, "aColor")
        if (atributoCor >= 0) {
            dados.position(6)
            GLES20.glEnableVertexAttribArray(atributoCor)
            GLES20.glVertexAttribPointer(
                atributoCor, 3, GLES20.GL_FLOAT, false,
                9 * Float.SIZE_BYTES, dados
            )
        }

        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLES,
            0,
            quantidadeVertices
        )

        GLES20.glDisableVertexAttribArray(
            atributoPosicao
        )

        GLES20.glDisableVertexAttribArray(
            atributoNormal
        )
        if (atributoCor >= 0) GLES20.glDisableVertexAttribArray(atributoCor)
    }
}
