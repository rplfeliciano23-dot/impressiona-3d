package com.rplfeliciano.impressiona3d.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BibliotecaModelosTest {

    @Test
    fun catalogoTemModelosComIdentificadoresUnicos() {
        val modelos = modelosProntosBiblioteca()
        assertTrue(modelos.size >= 20)
        assertEquals(modelos.size, modelos.map { it.id }.toSet().size)
    }

    @Test
    fun todosOsModelosTemPecasEditaveis() {
        val modelos = modelosProntosBiblioteca()
        assertFalse(modelos.isEmpty())
        modelos.forEach { modelo ->
            assertTrue(modelo.nome.isNotBlank())
            assertTrue(modelo.descricao.isNotBlank())
            assertTrue(modelo.projeto.pecas.isNotEmpty())
            assertTrue(modelo.projeto.pecas.all { it.largura > 0f && it.profundidade > 0f && it.altura > 0f })
        }
    }

    @Test
    fun catalogoInicialNaoMisturaModelosProntosComCriacoesDoUsuario() {
        assertTrue(modelosProntosBiblioteca().all { !it.projeto.naBiblioteca })
    }
}
