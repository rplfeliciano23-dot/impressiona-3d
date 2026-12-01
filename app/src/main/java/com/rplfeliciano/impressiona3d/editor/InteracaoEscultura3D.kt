
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.HitResult
import com.rplfeliciano.impressiona3d.models.Vec3
import com.rplfeliciano.impressiona3d.rendering.ConversorToque3D

/**
 * Gerencia os gestos de escultura realizados na tela.
 *
 * Também disponibiliza o último impacto para que
 * o visualizador desenhe o indicador do pincel.
 */
class InteracaoEscultura3D(
    private val controlador: ControladorEscultura,
    private val aoSelecionar: (() -> Unit)? = null
) {

    private var toqueAtivo = false
    private var ultimoPonto: Vec3? = null

    var ultimoImpacto: HitResult? = null
        private set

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
        ultimoImpacto = null

        return processarToque(
            x,
            y,
            largura,
            altura,
            matrizProjecao,
            matrizVisualizacao
        )
    }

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

    fun finalizarToque(): Boolean {
        if (!toqueAtivo) return false

        val registrouOperacao = controlador.finalizarOperacao()

        toqueAtivo = false
        ultimoPonto = null
        ultimoImpacto = null
        return registrouOperacao
    }

    fun cancelarToque() {
        finalizarToque()
    }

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
        ) ?: run {
            ultimoImpacto = null
            return false
        }

        val malha = controlador.malha

        val impacto = SeletorSuperficie3D.selecionar(
            malha = malha,
            raio = raio
        ) ?: run {
            ultimoImpacto = null
            return false
        }

        ultimoImpacto = HitResult(
            distance = impacto.distance,
            point = impacto.point.copy(),
            normal = impacto.normal.copy(),
            triangleIndex = impacto.triangleIndex
        )

        if (controlador.modoEdicao != ModoEdicaoMalha.ESCULPIR) {
            controlador.selecionarImpacto(impacto)
            aoSelecionar?.invoke()
            ultimoPonto = null
            return false
        }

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

    fun existeToqueAtivo(): Boolean {
        return toqueAtivo
    }
}
