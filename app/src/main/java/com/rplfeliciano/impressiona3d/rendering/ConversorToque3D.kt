
package com.rplfeliciano.impressiona3d.rendering

import android.opengl.Matrix
import com.rplfeliciano.impressiona3d.models.Ray
import com.rplfeliciano.impressiona3d.models.Vec3

/**
 * Converte coordenadas de toque da tela em raios 3D.
 *
 * Utiliza as matrizes de projeção e visualização
 * do OpenGL para localizar pontos no espaço.
 */
object ConversorToque3D {

    /**
     * Cria um raio 3D a partir de um toque na tela.
     *
     * @param x Coordenada horizontal do toque em pixels.
     * @param y Coordenada vertical do toque em pixels.
     * @param largura Largura da área OpenGL.
     * @param altura Altura da área OpenGL.
     * @param matrizProjecao Matriz de projeção OpenGL.
     * @param matrizVisualizacao Matriz de visualização OpenGL.
     */
    fun criarRaio(
        x: Float,
        y: Float,
        largura: Int,
        altura: Int,
        matrizProjecao: FloatArray,
        matrizVisualizacao: FloatArray
    ): Ray? {
        if (largura <= 0 || altura <= 0) return null

        if (matrizProjecao.size != 16 ||
            matrizVisualizacao.size != 16
        ) {
            return null
        }

        val ndcX = (2f * x / largura) - 1f
        val ndcY = 1f - (2f * y / altura)

        val inversaProjecao = FloatArray(16)
        val inversaVisualizacao = FloatArray(16)
        val inversaCombinada = FloatArray(16)

        if (!Matrix.invertM(
                inversaProjecao,
                0,
                matrizProjecao,
                0
            )
        ) {
            return null
        }

        if (!Matrix.invertM(
                inversaVisualizacao,
                0,
                matrizVisualizacao,
                0
            )
        ) {
            return null
        }

        Matrix.multiplyMM(
            inversaCombinada,
            0,
            inversaVisualizacao,
            0,
            inversaProjecao,
            0
        )

        val pontoProximo = transformarPonto(
            inversaCombinada,
            ndcX,
            ndcY,
            -1f
        ) ?: return null

        val pontoDistante = transformarPonto(
            inversaCombinada,
            ndcX,
            ndcY,
            1f
        ) ?: return null

        val origem = pontoProximo

        val direcao = (pontoDistante - pontoProximo)
            .normalized()

        if (direcao.lengthSquared() < 0.000001f) {
            return null
        }

        return Ray(
            origin = origem,
            direction = direcao
        )
    }

    /**
     * Transforma um ponto do espaço NDC para o mundo 3D.
     */
    private fun transformarPonto(
        matriz: FloatArray,
        x: Float,
        y: Float,
        z: Float
    ): Vec3? {
        val entrada = floatArrayOf(
            x,
            y,
            z,
            1f
        )

        val saida = FloatArray(4)

        Matrix.multiplyMV(
            saida,
            0,
            matriz,
            0,
            entrada,
            0
        )

        val w = saida[3]

        if (kotlin.math.abs(w) < 0.000001f) {
            return null
        }

        return Vec3(
            saida[0] / w,
            saida[1] / w,
            saida[2] / w
        )
    }
}
