package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Executa uma operação booleana em coordenadas globais e retorna uma única peça. */
object OperacoesBooleanasProjeto {
    fun executar(
        projeto: Projeto3D,
        idPrimeira: String,
        idSegunda: String,
        operacao: OperacaoBooleana3D
    ): Projeto3D {
        require(idPrimeira != idSegunda) { "Selecione dois objetos diferentes." }
        val primeira = projeto.pecas.firstOrNull { it.id == idPrimeira }
            ?: error("O primeiro objeto não foi encontrado.")
        val segunda = projeto.pecas.firstOrNull { it.id == idSegunda }
            ?: error("O segundo objeto não foi encontrado.")
        require(!primeira.bloqueada && !segunda.bloqueada) {
            "Desbloqueie os dois objetos antes de executar a operação."
        }
        require(primeira.visivel && segunda.visivel) {
            "Os dois objetos precisam estar visíveis para a operação."
        }
        val malhaA = transformarParaMundo(primeira)
        val malhaB = transformarParaMundo(segunda)
        val resultado = OperacoesBooleanas3D.executar(malhaA, malhaB, operacao)
        require(resultado.vertices.isNotEmpty() && resultado.faces.isNotEmpty()) {
            "A operação ${operacao.name.lowercase()} não produziu volume (resultado vazio). As peças originais foram mantidas."
        }
        val minX = resultado.vertices.minOf { it.x }
        val minY = resultado.vertices.minOf { it.y }
        val minZ = resultado.vertices.minOf { it.z }
        val maxX = resultado.vertices.maxOf { it.x }
        val maxY = resultado.vertices.maxOf { it.y }
        val maxZ = resultado.vertices.maxOf { it.z }
        val largura = max(0.1f, maxX - minX)
        val altura = max(0.1f, maxY - minY)
        val profundidade = max(0.1f, maxZ - minZ)
        val centroX = (minX + maxX) * 0.5f
        val centroY = (minY + maxY) * 0.5f
        val centroZ = (minZ + maxZ) * 0.5f
        val dados = DadosMalha3D(
            vertices = resultado.vertices.flatMap { v ->
                listOf(
                    ((v.x - centroX) / (largura * 0.5f)).coerceIn(-1.0001f, 1.0001f),
                    ((v.y - centroY) / (altura * 0.5f)).coerceIn(-1.0001f, 1.0001f),
                    ((v.z - centroZ) / (profundidade * 0.5f)).coerceIn(-1.0001f, 1.0001f)
                )
            },
            indices = resultado.faces.flatMap { listOf(it.a, it.b, it.c) }
        )
        require(dados.validar()) {
            "O resultado da operação não passou na validação básica: ${dados.diagnosticar().joinToString(" ")}"
        }
        val nomeOperacao = when (operacao) {
            OperacaoBooleana3D.UNIAO -> "União"
            OperacaoBooleana3D.DIFERENCA -> "Diferença"
            OperacaoBooleana3D.INTERSECAO -> "Interseção"
        }
        val novaPeca = Peca3D(
            nome = "$nomeOperacao de ${primeira.nome} e ${segunda.nome}".take(80),
            tipo = "Malha booleana",
            largura = largura,
            altura = altura,
            profundidade = profundidade,
            x = centroX,
            y = centroY,
            z = centroZ,
            malhaPersonalizada = dados
        )
        val indiceInsercao = min(
            projeto.pecas.indexOfFirst { it.id == idPrimeira },
            projeto.pecas.indexOfFirst { it.id == idSegunda }
        )
        val restantes = projeto.pecas.filterNot { it.id == idPrimeira || it.id == idSegunda }
            .toMutableList()
        restantes.add(indiceInsercao.coerceIn(0, restantes.size), novaPeca)
        return projeto.copy(pecas = restantes)
    }

    private fun transformarParaMundo(peca: Peca3D) =
        MalhaPecaEditor.obterMalha(peca).let { malha ->
            val rx = Math.toRadians(peca.rotacaoX.toDouble())
            val ry = Math.toRadians(peca.rotacaoY.toDouble())
            val rz = Math.toRadians(peca.rotacaoZ.toDouble())
            val sx = sin(rx).toFloat(); val cx = cos(rx).toFloat()
            val sy = sin(ry).toFloat(); val cy = cos(ry).toFloat()
            val sz = sin(rz).toFloat(); val cz = cos(rz).toFloat()
            malha.copy(vertices = malha.vertices.map { v ->
                val x = v.x * peca.largura * 0.5f
                val y = v.y * peca.altura * 0.5f
                val z = v.z * peca.profundidade * 0.5f
                val y1 = y * cx - z * sx
                val z1 = y * sx + z * cx
                val x2 = x * cy + z1 * sy
                val z2 = -x * sy + z1 * cy
                val x3 = x2 * cz - y1 * sz
                val y3 = x2 * sz + y1 * cz
                Vertice3D(x3 + peca.x, y3 + peca.y, z2 + peca.z)
            })
        }
}
