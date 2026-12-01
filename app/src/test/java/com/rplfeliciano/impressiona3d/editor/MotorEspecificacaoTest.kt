package com.rplfeliciano.impressiona3d.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorEspecificacaoTest {
    @Test fun suporteRecebePerguntasEspecificas(){
        val ids=MotorEspecificacao.perguntasPara("suporte de parede para ferramentas").map{it.id}
        assertTrue(ids.containsAll(listOf("quantidade","ferramentas","organizacao","apoio","parede","carga","material")))
    }
    @Test fun converteDimensoesDeCentimetros(){
        val d=MotorEspecificacao.dimensoesMm("30 x 8 x 1,2 cm")
        assertEquals(300f,d.first,0.01f);assertEquals(80f,d.second,0.01f);assertEquals(12f,d.third,0.01f)
    }
    @Test fun preservaRespostasDaEntrevistaNoProjeto(){
        val respostas=mapOf("quantidade" to "10","fixacao" to "Parafusos","dimensoes" to "30 x 8 x 1,2 cm","estilo" to "Robusto e reforçado")
        val projeto=MotorEspecificacao.criarProjeto("Suporte de ferramentas","suporte de parede para ferramentas",respostas,"cm")
        assertEquals("10",projeto.especificacao["quantidade"])
        assertEquals("Parafusos",projeto.especificacao["fixacao"])
        assertEquals("30 x 8 x 1,2 cm",projeto.especificacao["dimensoes"])
        assertEquals("Robusto e reforçado",projeto.especificacao["estilo"])
        assertEquals("suporte de parede para ferramentas",projeto.especificacao["descricao"])
    }

    @Test fun geraPlacaEUmApoioPorFerramenta(){
        val p=MotorEspecificacao.criarProjeto("Suporte","suporte para ferramentas",mapOf("quantidade" to "10","dimensoes" to "300 x 80 x 12 mm"))
        assertEquals(11,p.pecas.size);assertEquals(10,p.pecas.count{it.tipo=="Cilindro"})
    }
}
