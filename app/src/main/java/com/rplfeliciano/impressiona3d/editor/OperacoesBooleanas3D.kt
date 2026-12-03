package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D

enum class OperacaoBooleana3D(val codigoNativo: Int) {
    UNIAO(0),
    DIFERENCA(1),
    INTERSECAO(2)
}

/** Ponte de alto nível para união, diferença e interseção de sólidos fechados. */
object OperacoesBooleanas3D {
    fun executar(
        primeira: Malha3D,
        segunda: Malha3D,
        operacao: OperacaoBooleana3D
    ): Malha3D {
        validarEntrada(primeira)
        validarEntrada(segunda)
        val resposta = MotorGeometricoNativo().executarOperacaoBooleana(
            primeira.vertices.flatMap { listOf(it.x, it.y, it.z) }.toFloatArray(),
            primeira.faces.flatMap { listOf(it.a, it.b, it.c) }.toIntArray(),
            segunda.vertices.flatMap { listOf(it.x, it.y, it.z) }.toFloatArray(),
            segunda.faces.flatMap { listOf(it.a, it.b, it.c) }.toIntArray(),
            operacao.codigoNativo
        )
        return decodificarResultado(resposta, "Resultado ${operacao.name.lowercase()}")
    }

    private fun validarEntrada(malha: Malha3D) {
        require(malha.vertices.size >= 4 && malha.faces.size >= 4) {
            "Cada objeto precisa ser um sólido fechado com pelo menos quatro vértices e faces."
        }
        require(malha.vertices.all { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }) {
            "A malha contém coordenadas inválidas."
        }
        require(malha.faces.all { f ->
            listOf(f.a, f.b, f.c).all { it in malha.vertices.indices } &&
                setOf(f.a, f.b, f.c).size == 3
        }) { "A malha contém faces ou índices inválidos." }
    }

    internal fun decodificarResultado(dados: FloatArray, nome: String): Malha3D {
        require(dados.size >= 2) { "O motor geométrico retornou um resultado incompleto." }
        require(
            dados[0].isFinite() && dados[1].isFinite() &&
                dados[0] % 1f == 0f && dados[1] % 1f == 0f
        ) { "O motor geométrico retornou contagens não numéricas ou fracionárias." }
        val quantidadeVertices = dados[0].toInt()
        val quantidadeFaces = dados[1].toInt()
        require(quantidadeVertices >= 0 && quantidadeFaces >= 0) {
            "O motor geométrico retornou contagens negativas."
        }
        if (quantidadeVertices == 0 && quantidadeFaces == 0) {
            return Malha3D(nome = nome, vertices = emptyList(), faces = emptyList())
        }
        require(quantidadeVertices in 4..150_000 && quantidadeFaces in 4..50_000) {
            "O resultado geométrico contém uma malha incompleta ou excede os limites permitidos."
        }
        val tamanhoEsperado = 2L + quantidadeVertices.toLong() * 3L + quantidadeFaces.toLong() * 3L
        require(tamanhoEsperado == dados.size.toLong()) { "O motor geométrico retornou dados inconsistentes." }
        var cursor = 2
        val vertices = List(quantidadeVertices) {
            val v = Vertice3D(dados[cursor], dados[cursor + 1], dados[cursor + 2])
            cursor += 3
            require(v.x.isFinite() && v.y.isFinite() && v.z.isFinite()) {
                "O resultado contém coordenadas não finitas."
            }
            v
        }
        val faces = List(quantidadeFaces) {
            val a = dados[cursor++].toInt()
            val b = dados[cursor++].toInt()
            val c = dados[cursor++].toInt()
            require(a in vertices.indices && b in vertices.indices && c in vertices.indices &&
                a != b && b != c && a != c) {
                "O resultado contém uma face inválida."
            }
            Face3D(a, b, c)
        }
        return Malha3D(nome = nome, vertices = vertices, faces = faces)
    }
}
