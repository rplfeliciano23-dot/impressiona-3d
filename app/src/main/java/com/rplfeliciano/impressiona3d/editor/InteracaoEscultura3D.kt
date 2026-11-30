
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Vec3
import com.rplfeliciano.impressiona3d.rendering.ConversorToque3D

/**
 * Gerencia os gestos de escultura realizados na tela.
 *
 * Converte os toques em raios 3D, identifica a superfície
 * atingida e aplica o pincel selecionado.
 */
class InteracaoEscultura3D(
    private val controlador: ControladorEscultura
) {

    private var toqueAtivo = false
    private var ultimoPonto: Vec3? = null

    /**
     * Inicia uma operação de escultura.
     */
    fun iniciarToque(
        x: Float,
        y: Float,
        largura: Int,
        altura: Int,
        matrizProjecao: FloatArray,
        matrizVisualizacao: FloatArray
    ): Boolean {
        if (toqueAtivo) {
            finalizarToque()
        }

        toqueAtivo = true
        ultimoPonto = null

        return processarToque(
            x,
            y,
            largura,
            altura,
            matrizProjecao,
            matrizVisualizacao
        )
    }

    /**
     * Continua a operação enquanto o dedo se movimenta.
     */
    fun moverToque(
        x: Float,
        y: Float,
        largura: Int,
        altura: Int,
        matrizProjecao: FloatArray,
        matrizVisualizacao: FloatArray
    ): Boolean {
        if (!toqueAtivo) return false

        return processarToque(
            x,
            y,
            largura,
            altura,
            matrizProjecao,
            matrizVisualizacao
        )
    }

    /**
     * Finaliza o gesto e registra uma única operação
     * no histórico, independentemente da quantidade
     * de movimentos realizados durante o gesto.
     */
    fun finalizarToque() {
        if (!toqueAtivo) return

        controlador.finalizarOperacao()

        toqueAtivo = false
        ultimoPonto = null
    }

    /**
     * Cancela o gesto atual.
     *
     * As deformações já realizadas permanecem e são
     * registradas como uma operação concluída.
     */
    fun cancelarToque() {
        finalizarToque()
    }

    /**
     * Processa um ponto do gesto.
     */
    private fun processarToque(
        x: Float,
        y: Float,
        largura: Int,
        altura: Int,
        matrizProjecao: FloatArray,
        matrizVisualizacao: FloatArray
    ): Boolean {

        val raio = ConversorToque3D.criarRaio(
            x = x,
            y = y,
            largura = largura,
            altura = altura,
            matrizProjecao = matrizProjecao,
            matrizVisualizacao = matrizVisualizacao
        ) ?: return false

        val malha = controlador.malha

        val impacto = SeletorSuperficie3D.selecionar(
            malha = malha,
            raio = raio
        ) ?: return false

        val direcaoPuxar = ultimoPonto?.let { anterior ->
            impacto.point - anterior
        }

        val alterou = controlador.esculpir(
            impacto = impacto,
            direcaoPuxar = direcaoPuxar
        )

        ultimoPonto = impacto.point.copy()

        return alterou
    }

    /**
     * Informa se existe um gesto em andamento.
     */
    fun existeToqueAtivo(): Boolean {
        return toqueAtivo
    }
}
