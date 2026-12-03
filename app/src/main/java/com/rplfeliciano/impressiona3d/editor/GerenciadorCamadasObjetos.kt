package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import java.util.UUID

/** Operações imutáveis para a hierarquia de objetos do projeto. */
object GerenciadorCamadasObjetos {
    fun criar(projeto: Projeto3D, peca: Peca3D): Projeto3D {
        require(peca.nome.isNotBlank()) { "Informe um nome para o objeto." }
        require(projeto.pecas.none { it.id == peca.id }) { "Este objeto já existe no projeto." }
        return projeto.copy(pecas = projeto.pecas + peca)
    }

    fun duplicar(projeto: Projeto3D, pecaId: String): Projeto3D {
        val original = projeto.pecas.firstOrNull { it.id == pecaId } ?: return projeto
        val copia = original.copy(
            id = UUID.randomUUID().toString(),
            nome = "${original.nome} (cópia)",
            x = original.x + maxOf(original.largura, 5f),
            bloqueada = false
        )
        return projeto.copy(pecas = projeto.pecas + copia)
    }

    fun renomear(projeto: Projeto3D, pecaId: String, novoNome: String): Projeto3D {
        val nome = novoNome.trim()
        require(nome.isNotEmpty()) { "O nome do objeto não pode ficar vazio." }
        return atualizar(projeto, pecaId) { it.copy(nome = nome) }
    }

    fun definirVisibilidade(projeto: Projeto3D, pecaId: String, visivel: Boolean): Projeto3D =
        atualizar(projeto, pecaId) { it.copy(visivel = visivel) }

    fun definirBloqueio(projeto: Projeto3D, pecaId: String, bloqueada: Boolean): Projeto3D =
        atualizar(projeto, pecaId) { it.copy(bloqueada = bloqueada) }

    fun excluir(projeto: Projeto3D, pecaId: String): Projeto3D =
        projeto.copy(pecas = projeto.pecas.filterNot { it.id == pecaId })

    fun selecionar(projeto: Projeto3D, pecaId: String): Peca3D? =
        projeto.pecas.firstOrNull { it.id == pecaId }

    fun objetosVisiveis(projeto: Projeto3D): List<Peca3D> =
        projeto.pecas.filter { it.visivel }

    private inline fun atualizar(
        projeto: Projeto3D,
        pecaId: String,
        transformacao: (Peca3D) -> Peca3D
    ): Projeto3D {
        if (projeto.pecas.none { it.id == pecaId }) return projeto
        return projeto.copy(pecas = projeto.pecas.map {
            if (it.id == pecaId) transformacao(it) else it
        })
    }
}
