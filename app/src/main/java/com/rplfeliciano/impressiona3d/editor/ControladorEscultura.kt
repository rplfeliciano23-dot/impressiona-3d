
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.HitResult
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.models.Vec3

enum class ModoEdicaoMalha { ESCULPIR, VERTICES, FACES }

/**
 * Controlador central da sessão de escultura.
 *
 * Gerencia a malha, as ferramentas e o histórico.
 */
class ControladorEscultura(
    malhaInicial: SculptMesh
) {

    private var malhaAtual: SculptMesh = malhaInicial.copy()

    private val historico = HistoricoEscultura()

    var modoEdicao: ModoEdicaoMalha = ModoEdicaoMalha.ESCULPIR
        private set
    val verticesSelecionados = linkedSetOf<Int>()
    val facesSelecionadas = linkedSetOf<Int>()

    var configuracaoPincel = ConfiguracaoPincel()
        private set

    var possuiAlteracoes: Boolean = false
        private set

    val malha: SculptMesh
        get() = malhaAtual

    val podeDesfazer: Boolean
        get() = historico.podeDesfazer

    val podeRefazer: Boolean
        get() = historico.podeRefazer

    val quantidadeOperacoes: Int
        get() = (historico.quantidadeEstados - 1).coerceAtLeast(0)

    init {
        historico.iniciar(malhaAtual)
    }


    fun definirModoEdicao(modo: ModoEdicaoMalha) {
        modoEdicao = modo
    }

    fun selecionarImpacto(impacto: HitResult) {
        when (modoEdicao) {
            ModoEdicaoMalha.ESCULPIR -> Unit
            ModoEdicaoMalha.FACES -> if (impacto.triangleIndex in 0 until malhaAtual.triangleCount) {
                facesSelecionadas.add(impacto.triangleIndex)
                atualizarCoresVisualizacao()
            }
            ModoEdicaoMalha.VERTICES -> {
                val t = impacto.triangleIndex
                if (t !in 0 until malhaAtual.triangleCount) return
                val candidatos = intArrayOf(malhaAtual.indices[t * 3], malhaAtual.indices[t * 3 + 1], malhaAtual.indices[t * 3 + 2])
                val escolhido = candidatos.minByOrNull { id ->
                    val o = id * 3
                    val dx = malhaAtual.vertices[o] - impacto.point.x
                    val dy = malhaAtual.vertices[o + 1] - impacto.point.y
                    val dz = malhaAtual.vertices[o + 2] - impacto.point.z
                    dx * dx + dy * dy + dz * dz
                }
                if (escolhido != null) {
                    verticesSelecionados.add(escolhido)
                    atualizarCoresVisualizacao()
                }
            }
        }
    }

    /** Aplica uma máscara aos elementos selecionados atualmente. */
    fun protegerSelecao(): Boolean {
        val nova = malhaAtual.masks?.clone() ?: FloatArray(malhaAtual.vertexCount)
        facesSelecionadas.forEach { face ->
            if (face in 0 until malhaAtual.triangleCount) {
                for (k in 0..2) nova[malhaAtual.indices[face * 3 + k]] = 1f
            }
        }
        verticesSelecionados.forEach { if (it in nova.indices) nova[it] = 1f }
        return aplicarNovaMascara(nova)
    }

    fun inverterMascara(): Boolean =
        aplicarNovaMascara(OperacoesMascaraEscultura.inverter(malhaAtual.masks ?: FloatArray(malhaAtual.vertexCount)))

    fun expandirMascara(intensidade: Float = 1f): Boolean =
        aplicarNovaMascara(OperacoesMascaraEscultura.expandir(malhaAtual, malhaAtual.masks ?: FloatArray(malhaAtual.vertexCount), intensidade))

    fun contrairMascara(intensidade: Float = 1f): Boolean =
        aplicarNovaMascara(OperacoesMascaraEscultura.contrair(malhaAtual, malhaAtual.masks ?: FloatArray(malhaAtual.vertexCount), intensidade))

    fun suavizarMascara(intensidade: Float = 0.5f): Boolean =
        aplicarNovaMascara(OperacoesMascaraEscultura.suavizar(malhaAtual, malhaAtual.masks ?: FloatArray(malhaAtual.vertexCount), intensidade))

    fun limparMascara(): Boolean =
        aplicarNovaMascara(OperacoesMascaraEscultura.limpar(malhaAtual.vertexCount))

    private fun aplicarNovaMascara(nova: FloatArray): Boolean {
        if (nova.size != malhaAtual.vertexCount) return false
        val atual = malhaAtual.masks ?: FloatArray(malhaAtual.vertexCount)
        if (nova.indices.all { kotlin.math.abs(nova[it] - atual[it]) < 0.00001f }) return false
        malhaAtual.masks = nova
        atualizarCoresVisualizacao()
        historico.registrar(malhaAtual)
        possuiAlteracoes = false
        return true
    }

    /** Amplia a seleção para os elementos vizinhos conectados. */
    fun crescerSelecao(): Boolean {
        val antesVertices = verticesSelecionados.toSet()
        val antesFaces = facesSelecionadas.toSet()
        when (modoEdicao) {
            ModoEdicaoMalha.VERTICES -> {
                if (verticesSelecionados.isEmpty()) return false
                verticesSelecionados.clear()
                verticesSelecionados.addAll(OperacoesSelecaoMalha.crescerVertices(malhaAtual, antesVertices))
            }
            ModoEdicaoMalha.FACES -> {
                if (facesSelecionadas.isEmpty()) return false
                facesSelecionadas.clear()
                facesSelecionadas.addAll(OperacoesSelecaoMalha.crescerFaces(malhaAtual, antesFaces))
            }
            ModoEdicaoMalha.ESCULPIR -> return false
        }
        atualizarCoresVisualizacao()
        return antesVertices != verticesSelecionados || antesFaces != facesSelecionadas
    }

    /** Reduz a seleção removendo sua borda topológica. */
    fun reduzirSelecao(): Boolean {
        val antesVertices = verticesSelecionados.toSet()
        val antesFaces = facesSelecionadas.toSet()
        when (modoEdicao) {
            ModoEdicaoMalha.VERTICES -> {
                if (verticesSelecionados.isEmpty()) return false
                verticesSelecionados.clear()
                verticesSelecionados.addAll(OperacoesSelecaoMalha.reduzirVertices(malhaAtual, antesVertices))
            }
            ModoEdicaoMalha.FACES -> {
                if (facesSelecionadas.isEmpty()) return false
                facesSelecionadas.clear()
                facesSelecionadas.addAll(OperacoesSelecaoMalha.reduzirFaces(malhaAtual, antesFaces))
            }
            ModoEdicaoMalha.ESCULPIR -> return false
        }
        atualizarCoresVisualizacao()
        return antesVertices != verticesSelecionados || antesFaces != facesSelecionadas
    }

    /** Inverte a seleção no modo atual. */
    fun inverterSelecao(): Boolean {
        when (modoEdicao) {
            ModoEdicaoMalha.VERTICES -> {
                val anterior = verticesSelecionados.toSet()
                verticesSelecionados.clear()
                verticesSelecionados.addAll(OperacoesSelecaoMalha.inverterVertices(malhaAtual, anterior))
            }
            ModoEdicaoMalha.FACES -> {
                val anterior = facesSelecionadas.toSet()
                facesSelecionadas.clear()
                facesSelecionadas.addAll(OperacoesSelecaoMalha.inverterFaces(malhaAtual, anterior))
            }
            ModoEdicaoMalha.ESCULPIR -> return false
        }
        atualizarCoresVisualizacao()
        return true
    }

    fun limparSelecao() {
        verticesSelecionados.clear()
        facesSelecionadas.clear()
        atualizarCoresVisualizacao()
    }

    private fun atualizarCoresVisualizacao() {
        val cores = malhaAtual.colors ?: FloatArray(malhaAtual.vertices.size) { 1f }.also { malhaAtual.colors = it }
        for (v in 0 until malhaAtual.vertexCount) {
            val o = v * 3
            val mascara = malhaAtual.masks?.get(v)?.coerceIn(0f, 1f) ?: 0f
            cores[o] = 1f
            cores[o + 1] = 1f - mascara * 0.72f
            cores[o + 2] = 1f - mascara * 0.72f
        }
        for (face in facesSelecionadas) {
            if (face !in 0 until malhaAtual.triangleCount) continue
            for (k in 0..2) {
                val o = malhaAtual.indices[face * 3 + k] * 3
                cores[o] = 1f
                cores[o + 1] = 0.48f
                cores[o + 2] = 0.08f
            }
        }
        for (v in verticesSelecionados) {
            if (v !in 0 until malhaAtual.vertexCount) continue
            val o = v * 3
            cores[o] = 0.08f
            cores[o + 1] = 0.95f
            cores[o + 2] = 1f
        }
    }

    fun definirSimetriaX(ativa: Boolean) {
        configuracaoPincel = configuracaoPincel.copy(simetriaX = ativa)
    }

    fun extrudarFacesSelecionadas(distancia: Float): Boolean {
        finalizarOperacao()
        val nova = OperacoesTopologia.extrudarFaces(malhaAtual, facesSelecionadas, distancia) ?: return false
        malhaAtual = nova
        limparSelecao()
        historico.registrar(malhaAtual)
        possuiAlteracoes = false
        return true
    }

    fun chanfrarFacesSelecionadas(largura: Float): Boolean {
        finalizarOperacao()
        val nova = OperacoesTopologia.chanfrarFaces(malhaAtual, facesSelecionadas, largura) ?: return false
        malhaAtual = nova
        limparSelecao()
        historico.registrar(malhaAtual)
        possuiAlteracoes = false
        return true
    }

    /**
     * Altera o tipo de pincel.
     */
    fun selecionarPincel(tipo: TipoPincelEscultura) {
        configuracaoPincel =
            configuracaoPincel.copy(tipo = tipo)
    }

    /**
     * Altera o raio do pincel.
     */
    fun definirRaio(raio: Float) {
        configuracaoPincel =
            configuracaoPincel.copy(
                raio = raio.coerceIn(0.01f, 10f)
            )
    }

    /**
     * Altera a intensidade do pincel.
     */
    fun definirIntensidade(intensidade: Float) {
        configuracaoPincel =
            configuracaoPincel.copy(
                intensidade = intensidade.coerceIn(0f, 1f)
            )
    }

    /**
     * Altera a suavidade do pincel.
     */
    fun definirSuavidade(suavidade: Float) {
        configuracaoPincel =
            configuracaoPincel.copy(
                suavidade = suavidade.coerceIn(0f, 1f)
            )
    }

    /**
     * Aplica o pincel no ponto atingido.
     */
    fun esculpir(
        impacto: HitResult,
        direcaoPuxar: Vec3? = null
    ): Boolean {
        val alterou = FerramentasEscultura.aplicar(
            malha = malhaAtual,
            impacto = impacto,
            configuracao = configuracaoPincel,
            direcaoPuxar = direcaoPuxar
        )

        if (alterou) {
            possuiAlteracoes = true
        }

        return alterou
    }

    /**
     * Finaliza uma operação e registra o resultado.
     *
     * Deve ser chamado ao terminar cada movimento
     * contínuo do pincel, e não a cada quadro.
     */
    fun finalizarOperacao(): Boolean {
        if (!possuiAlteracoes) return false

        historico.registrar(malhaAtual)
        possuiAlteracoes = false
        return true
    }

    /**
     * Desfaz a última operação registrada.
     */
    fun desfazer(): Boolean {
        finalizarOperacao()

        val anterior = historico.desfazer()
            ?: return false

        malhaAtual = anterior
        return true
    }

    /**
     * Refaz uma operação desfeita.
     */
    fun refazer(): Boolean {
        finalizarOperacao()

        val proximo = historico.refazer()
            ?: return false

        malhaAtual = proximo
        return true
    }

    /**
     * Substitui a malha atual por outra.
     */
    fun substituirMalha(novaMalha: SculptMesh) {
        malhaAtual = novaMalha.copy()
        historico.iniciar(malhaAtual)
        possuiAlteracoes = false
    }

    /**
     * Retorna uma cópia independente da malha atual.
     */
    fun obterCopiaMalha(): SculptMesh {
        return malhaAtual.copy()
    }

    /**
     * Reinicia a escultura para a malha original.
     */
    fun reiniciar(novaMalhaOriginal: SculptMesh) {
        malhaAtual = novaMalhaOriginal.copy()
        historico.iniciar(malhaAtual)
        possuiAlteracoes = false
    }
}
