package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import java.util.Locale

data class PerguntaEspecificacao(val id:String,val titulo:String,val ajuda:String,val opcoes:List<String> = emptyList(),val obrigatoria:Boolean = false)

object MotorEspecificacao {
    fun perguntasPara(descricao:String):List<PerguntaEspecificacao> {
        val t=descricao.lowercase(Locale("pt","BR"))
        val suporte=listOf("suporte","ferramenta","chave","alicate","martelo").any { t.contains(it) }
        val decorativo=listOf("vaso","escultura","enfeite","decoração","miniatura").any { t.contains(it) }
        val mecanico=listOf("engrenagem","eixo","rolamento","mecânico","mecanico","encaixe").any { t.contains(it) }
        val p=mutableListOf<PerguntaEspecificacao>()
        if(suporte){
            p+=PerguntaEspecificacao("quantidade","Quantas ferramentas o suporte deve acomodar?","Informe a quantidade total. Ex.: 10",obrigatoria=true)
            p+=PerguntaEspecificacao("ferramentas","Quais ferramentas serão guardadas?","Isso define o formato dos apoios.",listOf("Chaves de fenda e Philips","Alicates","Martelos","Ferramentas variadas","Outra / descrever"))
            p+=PerguntaEspecificacao("organizacao","Como prefere distribuir as ferramentas?","A disposição altera o espaço necessário.",listOf("Uma única fileira","Duas fileiras","Organização personalizada"))
            p+=PerguntaEspecificacao("apoio","Como cada ferramenta deve ficar presa?","Escolha o conceito de apoio.",listOf("Ganchos","Encaixes individuais","Apoios tipo berço","Pinos/haste","A IA pode sugerir"))
        } else if(decorativo) {
            p+=PerguntaEspecificacao("estilo","Qual linguagem visual deseja?","A aparência influencia curvas e detalhes.",listOf("Minimalista","Realista e detalhado","Orgânico","Geométrico","Robusto"))
            p+=PerguntaEspecificacao("uso","O objeto terá função prática?","Isso muda as exigências de resistência.",listOf("Somente decorativo","Decorativo e funcional","Peça funcional"))
        } else if(mecanico) {
            p+=PerguntaEspecificacao("funcao","Qual é a função mecânica exata?","Descreva o movimento, conexão ou trabalho.",obrigatoria=true)
            p+=PerguntaEspecificacao("encaixe","A peça precisa encaixar em outro componente?","Informe medidas e tolerâncias conhecidas.",listOf("Encaixe preciso","Encaixe com folga","Não","Ainda não sei"))
        } else {
            p+=PerguntaEspecificacao("categoria","Qual é a finalidade principal?","Isso ajuda a escolher o processo de modelagem.",listOf("Peça técnica/funcional","Objeto artístico/orgânico","Decoração","Suporte ou estrutura","Outro"))
        }
        p+=PerguntaEspecificacao("dimensoes","Quais são as dimensões externas?","Informe largura × altura × profundidade. Você pode deixar medidas desconhecidas para estimativa.",obrigatoria=true)
        p+=PerguntaEspecificacao("fixacao","Como será fixado ou conectado?","A fixação deve combinar com a superfície e a carga.",listOf("Parafusos","Encaixe","Adesivo","Apoiado, sem fixação","Não se aplica"))
        p+=PerguntaEspecificacao("carga","Qual carga ou esforço deverá suportar?","Estimativa inicial. A resistência precisa ser validada por cálculo e teste.",listOf("Leve: até 2 kg","Média: até 5 kg","Alta: até 10 kg","Acima de 10 kg","Não sei / sem carga"))
        if(suporte){
            p+=PerguntaEspecificacao("parede","Em qual superfície será instalado?","A parede define buchas e fixadores.",listOf("Alvenaria/concreto","Madeira","Drywall","Metal","Ainda não sei"))
            p+=PerguntaEspecificacao("estilo","Qual aparência deseja?","A estética não deve comprometer a resistência.",listOf("Robusto e reforçado","Compacto e discreto","Industrial","Personalizado"))
        }
        p+=PerguntaEspecificacao("impressora","Qual impressora será usada?","A dimensão da mesa pode exigir dividir o modelo.",listOf("Ainda não definida","Bambu Lab","Creality","Ender","Outra"))
        p+=PerguntaEspecificacao("material","Qual material pretende utilizar?","Se não souber, peça uma recomendação.",listOf("PLA","PETG","ABS","ASA","Recomendar para mim"))
        return p
    }

    fun dimensoesMm(resposta:String, unidadePadrao:String = "mm"):Triple<Float,Float,Float>{
        val numeros=Regex("""\d+(?:[.,]\d+)?""").findAll(resposta).mapNotNull{it.value.replace(',','.').toFloatOrNull()}.toList()
        val temUnidade=Regex("""\b(mm|cm|m)\b""",RegexOption.IGNORE_CASE).containsMatchIn(resposta)
        val fator=when{
            Regex("""\bcm\b""",RegexOption.IGNORE_CASE).containsMatchIn(resposta)->10f
            Regex("""\bm\b""",RegexOption.IGNORE_CASE).containsMatchIn(resposta)->1000f
            temUnidade->1f
            unidadePadrao=="cm"->10f
            unidadePadrao=="m"->1000f
            else->1f
        }
        return Triple((numeros.getOrNull(0)?.times(fator)?:300f).coerceIn(10f,1000f),(numeros.getOrNull(1)?.times(fator)?:80f).coerceIn(10f,1000f),(numeros.getOrNull(2)?.times(fator)?:12f).coerceIn(2f,500f))
    }

    fun criarProjeto(nome:String,descricao:String,respostas:Map<String,String>,unidadePadrao:String="mm"):Projeto3D{
        val (w,h,d)=dimensoesMm(respostas["dimensoes"].orEmpty(),unidadePadrao)
        val qtd=respostas["quantidade"]?.toIntOrNull()?.coerceIn(1,30)?:1
        val passo=w/(qtd+1)
        val base=Peca3D(nome="Placa traseira (rascunho)",tipo="Cubo",largura=w,profundidade=d,altura=h)
        val apoios=(0 until qtd).map{i->Peca3D(nome="Apoio ${i+1} (rascunho)",tipo="Cilindro",largura=12f,profundidade=12f,altura=28f,x= -w/2f+passo*(i+1),z=d/2f+14f,rotacaoX=90f)}
        return Projeto3D(nome=nome.ifBlank{descricao.take(48).ifBlank{"Projeto especificado"}},pecas=listOf(base)+apoios,especificacao=mapOf("descricao" to descricao)+respostas)
    }
}
