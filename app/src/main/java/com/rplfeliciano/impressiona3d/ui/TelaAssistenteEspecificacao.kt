package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.editor.MotorEspecificacao
import com.rplfeliciano.impressiona3d.models.Projeto3D

private val FundoEsp=Color(0xFF101722)
private val CartaoEsp=Color(0xFF1C2938)
private val CianoEsp=Color(0xFF36D6E8)
private val TextoEsp=Color(0xFFF5F5FA)
private val ApoioEsp=Color(0xFFA7ADBD)

@Composable
fun TelaAssistenteEspecificacao(onVoltar:()->Unit,onConfirmar:(Projeto3D)->Unit,unidadePadrao:String="mm"){
    var descricao by remember{mutableStateOf("")}
    var nome by remember{mutableStateOf("Novo projeto")}
    var iniciado by remember{mutableStateOf(false)}
    var etapa by remember{mutableIntStateOf(0)}
    var revisao by remember{mutableStateOf(false)}
    val respostas=remember{mutableStateMapOf<String,String>()}
    val perguntas=remember(descricao,iniciado){if(iniciado)MotorEspecificacao.perguntasPara(descricao) else emptyList()}
    val pergunta=perguntas.getOrNull(etapa)
    Column(Modifier.fillMaxSize().background(FundoEsp).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
        TextButton(onClick=onVoltar){Text("← Voltar",color=CianoEsp)}
        Text("ASSISTENTE DE ESPECIFICAÇÃO",color=CianoEsp,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
        Text("Vamos definir seu projeto.",color=TextoEsp,fontSize=26.sp,fontWeight=FontWeight.ExtraBold)
        Text("Vou identificar o que falta na descrição e perguntar apenas os detalhes que ajudam a definir a peça antes de modelar.",color=ApoioEsp,fontSize=13.sp,lineHeight=19.sp)
        if(!iniciado){
            OutlinedTextField(nome,{nome=it},label={Text("Nome do projeto")},modifier=Modifier.fillMaxWidth(),singleLine=true)
            OutlinedTextField(descricao,{descricao=it},label={Text("O que você deseja criar?")},placeholder={Text("Ex.: suporte de parede para ferramentas")},modifier=Modifier.fillMaxWidth(),minLines=3,maxLines=5)
            Button(onClick={iniciado=true},enabled=descricao.isNotBlank(),modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=CianoEsp)){Text("Analisar descrição e começar",color=FundoEsp,fontWeight=FontWeight.Bold)}
        }else if(!revisao && pergunta!=null){
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                LinearProgressIndicator(progress=(etapa+1).toFloat()/perguntas.size.coerceAtLeast(1),modifier=Modifier.weight(1f),color=CianoEsp,trackColor=CartaoEsp)
                Text("${etapa+1}/${perguntas.size}",color=ApoioEsp,fontSize=12.sp)
            }
            Card(colors=CardDefaults.cardColors(containerColor=CartaoEsp),shape=RoundedCornerShape(20.dp)){
                Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Text("PERGUNTA ${etapa+1}",color=CianoEsp,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    Text(pergunta.titulo,color=TextoEsp,fontSize=20.sp,fontWeight=FontWeight.Bold)
                    Text(pergunta.ajuda,color=ApoioEsp,fontSize=12.sp,lineHeight=17.sp)
                    when(pergunta.id){
                        "dimensoes"->OutlinedTextField(value=respostas[pergunta.id].orEmpty(),onValueChange={respostas[pergunta.id]=it},label={Text("Largura × altura × profundidade ($unidadePadrao)")},placeholder={Text(if(unidadePadrao=="cm")"30 × 8 × 1,2" else "300 × 80 × 12")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),supportingText={Text("Se só souber uma medida, informe-a. As demais serão marcadas como estimadas.")})
                        "quantidade"->OutlinedTextField(value=respostas[pergunta.id].orEmpty(),onValueChange={respostas[pergunta.id]=it.filter(Char::isDigit).take(2)},label={Text("Quantidade")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
                        else->{
                            pergunta.opcoes.forEach{opcao->
                                val selecionada=respostas[pergunta.id]==opcao
                                Surface(onClick={respostas[pergunta.id]=opcao},color=if(selecionada)CianoEsp.copy(alpha=.16f) else Color(0xFF263548),shape=RoundedCornerShape(12.dp),border=if(selecionada)BorderStroke(1.dp,CianoEsp) else null){
                                    Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selecionada,{respostas[pergunta.id]=opcao});Text(opcao,color=TextoEsp,fontSize=14.sp)}
                                }
                            }
                            OutlinedTextField(value=respostas[pergunta.id].orEmpty().takeIf{it !in pergunta.opcoes}.orEmpty(),onValueChange={respostas[pergunta.id]=it},label={Text("Ou escreva outra resposta")},modifier=Modifier.fillMaxWidth(),maxLines=2)
                        }
                    }
                    if(!pergunta.obrigatoria)TextButton(onClick={respostas[pergunta.id]="A IA pode sugerir"}){Text("Não sei. Deixe a IA sugerir.",color=CianoEsp)}
                }
            }
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                OutlinedButton(onClick={if(etapa>0)etapa-- else iniciado=false},modifier=Modifier.weight(1f)){Text("Anterior")}
                Button(onClick={if(etapa<perguntas.lastIndex)etapa++ else revisao=true},enabled=!pergunta.obrigatoria || !respostas[pergunta.id].isNullOrBlank(),modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=CianoEsp)){Text(if(etapa==perguntas.lastIndex)"Ver ficha técnica" else "Próxima",color=FundoEsp)}
            }
        }else{
            Card(colors=CardDefaults.cardColors(containerColor=CartaoEsp),shape=RoundedCornerShape(20.dp)){
                Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Text("FICHA TÉCNICA PRELIMINAR",color=CianoEsp,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    Text(nome,color=TextoEsp,fontSize=21.sp,fontWeight=FontWeight.Bold)
                    Text(descricao,color=ApoioEsp,fontSize=13.sp)
                    perguntas.forEach{q->respostas[q.id]?.takeIf{it.isNotBlank()}?.let{v->Column{Text(q.titulo,color=ApoioEsp,fontSize=11.sp);Text(v,color=TextoEsp,fontSize=14.sp)}}}
                    Text("A prévia 3D é um rascunho volumétrico simplificado. Encaixes, resistência, fixação e dimensões estimadas precisam ser revisados antes de imprimir ou instalar.",color=Color(0xFFFFC078),fontSize=12.sp,lineHeight=17.sp)
                }
            }
            Button(onClick={onConfirmar(MotorEspecificacao.criarProjeto(nome,descricao,respostas.toMap(),unidadePadrao))},modifier=Modifier.fillMaxWidth().height(54.dp),colors=ButtonDefaults.buttonColors(containerColor=CianoEsp)){Text("Confirmar ficha e abrir rascunho 3D",color=FundoEsp,fontWeight=FontWeight.Bold)}
            OutlinedButton(onClick={revisao=false;etapa=perguntas.lastIndex},modifier=Modifier.fillMaxWidth()){Text("Voltar e corrigir respostas")}
        }
    }
}
