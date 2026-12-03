package com.rplfeliciano.impressiona3d.editor

/**
 * Ponte isolada para o motor geométrico nativo Manifold.
 *
 * O carregamento é feito sob demanda pela primeira utilização desta classe.
 * O motor executa operações booleanas em sólidos fechados e oferece um autoteste
 * de integridade para a biblioteca Manifold.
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
