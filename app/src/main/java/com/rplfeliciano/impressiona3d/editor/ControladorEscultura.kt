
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
                if (escolhido != null) verticesSelecionados.add(escolhido)
            }
        }
    }

    fun limparSelecao() {
        verticesSelecionados.clear()
        facesSelecionadas.clear()
    }

    fun definirSimetriaX(ativa: Boolean) {
        configuracaoPincel = configuracaoPincel.copy(simetriaX = ativa)
    }

    fun extrudarFacesSelecionadas(distancia: Float): Boolean {
        finalizarOperacao()
        val nova = OperacoesTopologia.extrudarFaces(malhaAtual, facesSelecionadas, distancia) ?: return false
        malhaAtual = nova
        historico.registrar(malhaAtual)
        limparSelecao()
        possuiAlteracoes = false
        return true
    }

    fun chanfrarFacesSelecionadas(largura: Float): Boolean {
        finalizarOperacao()
        val nova = OperacoesTopologia.chanfrarFaces(malhaAtual, facesSelecionadas, largura) ?: return false
        malhaAtual = nova
        historico.registrar(malhaAtual)
        limparSelecao()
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
