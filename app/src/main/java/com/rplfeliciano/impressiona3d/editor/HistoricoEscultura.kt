
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.SculptMesh

/**
 * Histórico independente para operações de escultura.
 *
 * Mantém cópias da malha para permitir desfazer e refazer.
 */
class HistoricoEscultura(
    private val limite: Int = 80
) {

    private val estados = mutableListOf<SculptMesh>()

    private var indiceAtual = -1

    val podeDesfazer: Boolean
        get() = indiceAtual > 0

    val podeRefazer: Boolean
        get() = indiceAtual >= 0 &&
            indiceAtual < estados.lastIndex

    val quantidadeEstados: Int
        get() = estados.size

    /**
     * Registra uma nova versão da malha.
     */
    fun registrar(malha: SculptMesh) {
        if (limite <= 0) return

        // Remove os estados posteriores ao atual.
        while (estados.size > indiceAtual + 1) {
            estados.removeAt(estados.lastIndex)
        }

        // Guarda uma cópia independente.
        estados.add(malha.copy())

        // Limita a quantidade de estados.
        while (estados.size > limite) {
            estados.removeAt(0)
        }

        indiceAtual = estados.lastIndex
    }

    /**
     * Recupera o estado anterior.
     */
    fun desfazer(): SculptMesh? {
        if (!podeDesfazer) return null

        indiceAtual--

        return estados[indiceAtual].copy()
    }

    /**
     * Recupera o próximo estado.
     */
    fun refazer(): SculptMesh? {
        if (!podeRefazer) return null

        indiceAtual++

        return estados[indiceAtual].copy()
    }

    /**
     * Apaga o histórico e registra a malha inicial.
     */
    fun iniciar(malha: SculptMesh) {
        estados.clear()
        indiceAtual = -1
        registrar(malha)
    }

    /**
     * Limpa completamente o histórico.
     */
    fun limpar() {
        estados.clear()
        indiceAtual = -1
    }

    /**
     * Retorna uma cópia do estado atual.
     */
    fun obterEstadoAtual(): SculptMesh? {
        if (indiceAtual !in estados.indices) {
            return null
        }

        return estados[indiceAtual].copy()
    }
}
