
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Malha3D

class HistoricoEdicao(
    malhaInicial: Malha3D,
    private val limite: Int = 50
) {
    private val anteriores = mutableListOf<Malha3D>()
    private val posteriores = mutableListOf<Malha3D>()

    var estadoAtual: Malha3D = malhaInicial
        private set

    val podeDesfazer: Boolean
        get() = anteriores.isNotEmpty()

    val podeRefazer: Boolean
        get() = posteriores.isNotEmpty()

    fun registrar(novaMalha: Malha3D) {
        if (novaMalha == estadoAtual) return

        anteriores.add(estadoAtual)

        if (anteriores.size > limite.coerceAtLeast(1)) {
            anteriores.removeAt(0)
        }

        estadoAtual = novaMalha
        posteriores.clear()
    }

    fun desfazer(): Malha3D? {
        if (!podeDesfazer) return null

        posteriores.add(estadoAtual)
        estadoAtual = anteriores.removeAt(anteriores.lastIndex)

        return estadoAtual
    }

    fun refazer(): Malha3D? {
        if (!podeRefazer) return null

        anteriores.add(estadoAtual)

        if (anteriores.size > limite.coerceAtLeast(1)) {
            anteriores.removeAt(0)
        }

        estadoAtual = posteriores.removeAt(posteriores.lastIndex)

        return estadoAtual
    }

    fun limpar(novaMalhaInicial: Malha3D) {
        anteriores.clear()
        posteriores.clear()
        estadoAtual = novaMalhaInicial
    }
}
