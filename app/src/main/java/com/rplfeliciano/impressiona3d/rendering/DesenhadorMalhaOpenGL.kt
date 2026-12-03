
package com.rplfeliciano.impressiona3d.rendering

import android.opengl.GLES20
import android.opengl.Matrix
import com.rplfeliciano.impressiona3d.models.Malha3D
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class DesenhadorMalhaOpenGL(malha: Malha3D) {

    private val geometria =
        ConversorMalhaOpenGL.converter(malha)

    private val buffer: FloatBuffer =
        ByteBuffer.allocateDirect(
            geometria.vertices.size * Float.SIZE_BYTES
        )
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(geometria.vertices)
                position(0)
            }

    private val matrizModelo = FloatArray(16)
    private val matrizFinal = FloatArray(16)

    /**
     * Desenha a malha utilizando o programa OpenGL informado.
     *
     * A matriz recebida deve conter a transformação de câmera
     * e projeção, como no visualizador atual.
     */
    fun desenhar(
        programa: Int,
        matrizVisualizacao: FloatArray,
        escala: Float = 1f,
        cor: FloatArray = floatArrayOf(
            0f, 0.78f, 0.96f, 1f
        ),
        posicaoX: Float = 0f,
        posicaoY: Float = 0f,
        posicaoZ: Float = 0f
    ) {
        require(cor.size >= 4) {
            "A cor precisa possuir quatro componentes."
        }

        GLES20.glUseProgram(programa)

        val atributoPosicao =
            GLES20.glGetAttribLocation(programa, "aPosition")

        val atributoNormal =
            GLES20.glGetAttribLocation(programa, "aNormal")

        val uniformeMvp =
            GLES20.glGetUniformLocation(programa, "uMVP")

        val uniformeCor =
            GLES20.glGetUniformLocation(programa, "uColor")

        if (
            atributoPosicao < 0 ||
            atributoNormal < 0 ||
            uniformeMvp < 0 ||
            uniformeCor < 0
        ) {
            return
        }

        Matrix.setIdentityM(matrizModelo, 0)

        Matrix.translateM(
            matrizModelo,
            0,
            posicaoX,
            posicaoY,
            posicaoZ
        )

        Matrix.scaleM(
            matrizModelo,
            0,
            escala,
            escala,
            escala
        )

        Matrix.multiplyMM(
            matrizFinal,
            0,
            matrizVisualizacao,
            0,
            matrizModelo,
            0
        )

        GLES20.glUniformMatrix4fv(
            uniformeMvp,
            1,
            false,
            matrizFinal,
            0
        )

        GLES20.glUniform4f(
            uniformeCor,
            cor[0],
            cor[1],
            cor[2],
            cor[3]
        )

        buffer.position(0)

        GLES20.glEnableVertexAttribArray(atributoPosicao)

        GLES20.glVertexAttribPointer(
            atributoPosicao,
            3,
            GLES20.GL_FLOAT,
            false,
            6 * Float.SIZE_BYTES,
            buffer
        )

        buffer.position(3)

        GLES20.glEnableVertexAttribArray(atributoNormal)

        GLES20.glVertexAttribPointer(
            atributoNormal,
            3,
            GLES20.GL_FLOAT,
            false,
            6 * Float.SIZE_BYTES,
            buffer
        )

        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLES,
            0,
            geometria.quantidadeVertices
        )

        GLES20.glDisableVertexAttribArray(atributoPosicao)
        GLES20.glDisableVertexAttribArray(atributoNormal)
    }
}
