package com.rplfeliciano.impressiona3d.editor

/**
 * Ponte isolada para o motor geométrico nativo Manifold.
 *
 * O carregamento é feito sob demanda pela primeira utilização desta classe.
 * A interface ainda não depende deste motor: primeiro validamos o binário
 * nativo e os resultados geométricos no CI.
 */
class MotorGeometricoNativo {

    external fun executarAutoteste(): String

    external fun executarOperacaoBooleana(
        verticesA: FloatArray,
        indicesA: IntArray,
        verticesB: FloatArray,
        indicesB: IntArray,
        operacao: Int
    ): FloatArray

    companion object {
        init {
            System.loadLibrary("impressiona3d_native")
        }
    }
}
