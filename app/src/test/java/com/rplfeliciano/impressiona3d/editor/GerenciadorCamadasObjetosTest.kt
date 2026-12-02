package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.junit.Assert.*
import org.junit.Test

class GerenciadorCamadasObjetosTest {
    private fun peca(nome: String = "Corpo") = Peca3D(
        nome = nome, tipo = "Cubo", largura = 20f, profundidade = 20f, altura = 30f
    )

    @Test fun duplicarCriaIdentidadeNovaSemAlterarOriginal() {
        val original = peca()
        val projeto = Projeto3D(nome = "Personagem", pecas = listOf(original))
        val atualizado = GerenciadorCamadasObjetos.duplicar(projeto, original.id)
        assertEquals(1, projeto.pecas.size)
        assertEquals(2, atualizado.pecas.size)
        assertNotEquals(original.id, atualizado.pecas.last().id)
        assertEquals("Corpo (cópia)", atualizado.pecas.last().nome)
    }

    @Test fun visibilidadeEExclusaoAfetamSomenteObjetoEscolhido() {
        val corpo = peca()
        val cabeca = peca("Cabeça")
        val projeto = Projeto3D(nome = "Personagem", pecas = listOf(corpo, cabeca))
        val oculto = GerenciadorCamadasObjetos.definirVisibilidade(projeto, cabeca.id, false)
        assertEquals(listOf(corpo), GerenciadorCamadasObjetos.objetosVisiveis(oculto))
        val excluido = GerenciadorCamadasObjetos.excluir(projeto, cabeca.id)
        assertEquals(listOf(corpo), excluido.pecas)
        assertEquals(2, projeto.pecas.size)
    }

    @Test fun renomearEBloquearPreservamOutrasPropriedades() {
        val corpo = peca()
        val projeto = Projeto3D(nome = "Personagem", pecas = listOf(corpo))
        val renomeado = GerenciadorCamadasObjetos.renomear(projeto, corpo.id, "Tronco")
        val bloqueado = GerenciadorCamadasObjetos.definirBloqueio(renomeado, corpo.id, true)
        assertEquals("Tronco", bloqueado.pecas.single().nome)
        assertTrue(bloqueado.pecas.single().bloqueada)
        assertEquals("Corpo", projeto.pecas.single().nome)
    }
}
