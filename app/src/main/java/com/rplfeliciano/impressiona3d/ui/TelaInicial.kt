package com.rplfeliciano.impressiona3d.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FundoHome = Color(0xFF0A1019)
private val DestaqueHome = Color(0xFF43D8F2)
private val LaranjaHome = Color(0xFFFFA45B)
private val TextoHome = Color(0xFFF2F6FC)
private val SecundarioHome = Color(0xFFA8B6C8)
private val CartaoHome = Color(0xFF151F2D)
private val BordaHome = Color(0xFF2B3A4D)

@Composable
fun TelaInicial(
    onNovoProjeto: () -> Unit,
    onModelos: () -> Unit,
    onCriacoes: () -> Unit,
    onModelagemPorTexto: () -> Unit,
    onEscultura: () -> Unit,
    onBiblioteca: () -> Unit
) {
    val movimento = rememberInfiniteTransition(label = "marca-impressiona")
    val giro = movimento.animateFloat(-8f, 8f, infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Reverse), label = "giro-marca")
    val pulso = movimento.animateFloat(.96f, 1.04f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "pulso-marca")

    Column(
        Modifier.fillMaxSize().background(FundoHome).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(21.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).graphicsLayer { rotationY = giro.value; scaleX = pulso.value; scaleY = pulso.value }
                    .background(Brush.linearGradient(listOf(DestaqueHome, Color(0xFF267CBA), LaranjaHome)), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                    Text("3D", color = FundoHome, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("IMPRESSIONA", color = TextoHome, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                    Text("ESTÚDIO DE CRIAÇÃO 3D", color = DestaqueHome, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.35.sp)
                }
            }
            Surface(color = Color(0xFF172A3B), shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, BordaHome)) {
                Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(6.dp).background(Color(0xFF67D6A5), RoundedCornerShape(50)))
                    Text("ANDROID", color = SecundarioHome, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SEU ESPAÇO CRIATIVO", color = LaranjaHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text("Ideias que ganham\nforma em 3D.", color = TextoHome, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold)
            Text("Projete peças técnicas, modele livremente e prepare suas criações para impressão.", color = SecundarioHome, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF173D56), Color(0xFF172A3C), Color(0xFF26364A)))).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("COMECE UM NOVO PROJETO", color = DestaqueHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Text("✦", color = LaranjaHome, fontSize = 24.sp)
                }
                Text("Tire sua ideia\ndo papel.", color = TextoHome, fontSize = 25.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                Text("Crie um espaço de trabalho, combine peças e explore possibilidades sem limites.", color = Color(0xFFC0CBD8), fontSize = 12.sp, lineHeight = 17.sp)
                Button(onClick = onNovoProjeto, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = DestaqueHome)) {
                    Text("＋  Criar projeto", color = FundoHome, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
        Text("FERRAMENTAS DO ESTÚDIO", color = TextoHome, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        FerramentaPremium("✧", "Modelagem por descrição", "Descreva o que precisa e refine a peça com medidas e comandos.", "ASSISTENTE INTELIGENTE", Color(0xFF21445B), onModelagemPorTexto)
        Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            FerramentaCompacta("◈", "Escultura 3D", "Modele e transforme a malha com pincéis.", Modifier.weight(1f), Color(0xFF243A54), onEscultura)
            FerramentaCompacta("▦", "Modelos prontos", "Comece com uma base paramétrica.", Modifier.weight(1f), Color(0xFF3B3442), onModelos)
        }
        Text("SEUS ARQUIVOS E REFERÊNCIAS", color = TextoHome, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        LinhaAcesso("▤", "Meus projetos", "Continue de onde parou e organize suas criações.", Color(0xFF21445B), onCriacoes)
        LinhaAcesso("▧", "Biblioteca 3D", "Explore modelos prontos, importados e salvos.", Color(0xFF3B3442), onBiblioteca)
        Text("IMPRESSIONA 3D  •  PROJETE. MODELE. FABRIQUE.", Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 8.dp), color = SecundarioHome.copy(alpha = .65f), fontSize = 8.sp, letterSpacing = 1.15.sp)
    }
}

@Composable
private fun FerramentaPremium(simbolo: String, titulo: String, descricao: String, etiqueta: String, corIcone: Color, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = CartaoHome), border = androidx.compose.foundation.BorderStroke(1.dp, BordaHome)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(50.dp).background(corIcone, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { Text(simbolo, color = DestaqueHome, fontSize = 27.sp) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(etiqueta, color = DestaqueHome, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(titulo, color = TextoHome, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(descricao, color = SecundarioHome, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Text("›", color = LaranjaHome, fontSize = 27.sp)
        }
    }
}

@Composable
private fun FerramentaCompacta(simbolo: String, titulo: String, descricao: String, modifier: Modifier, corIcone: Color, onClick: () -> Unit) {
    Column(modifier.background(CartaoHome, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(15.dp).heightIn(min = 126.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(39.dp).background(corIcone, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(simbolo, color = DestaqueHome, fontSize = 22.sp) }
        Text(titulo, color = TextoHome, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(descricao, color = SecundarioHome, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun LinhaAcesso(simbolo: String, titulo: String, descricao: String, cor: Color, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CartaoHome), border = androidx.compose.foundation.BorderStroke(1.dp, BordaHome)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(42.dp).background(cor, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Text(simbolo, color = DestaqueHome, fontSize = 21.sp) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(titulo, color = TextoHome, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(descricao, color = SecundarioHome, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Text("›", color = DestaqueHome, fontSize = 24.sp)
        }
    }
}
