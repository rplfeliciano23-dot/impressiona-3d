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

private val FundoHome = Color(0xFF07150F)
private val DestaqueHome = Color(0xFF36E6A5)
private val TextoHome = Color(0xFFF0FFF4)
private val SecundarioHome = Color(0xFFA7C3B1)
private val CartaoHome = Color(0xFF13271D)

@Composable
fun TelaInicial(
    onNovoProjeto: () -> Unit,
    onModelos: () -> Unit,
    onCriacoes: () -> Unit,
    onModelagemPorTexto: () -> Unit,
    onEscultura: () -> Unit,
    onBiblioteca: () -> Unit
) {
    val transicaoLogo = rememberInfiniteTransition(label = "logo-cubo-3d")
    val giroLogo = transicaoLogo.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "giro-logo"
    )
    val pulsoLogo = transicaoLogo.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pulso-logo"
    )
    Column(
        Modifier.fillMaxSize().background(FundoHome).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(Modifier.size(48.dp).graphicsLayer { rotationY = giroLogo.value; scaleX = pulsoLogo.value; scaleY = pulsoLogo.value }.background(Brush.linearGradient(listOf(DestaqueHome, Color(0xFF20A66C))), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                    Text("3D", color = FundoHome, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("IMPRESSIONA", color = TextoHome, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("ESTÚDIO DE CRIAÇÃO", color = DestaqueHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                }
            }
            Surface(color = Color(0xFF1B3527), shape = RoundedCornerShape(50)) {
                Text("BETA", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = SecundarioHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("SEU PRÓXIMO PROJETO COMEÇA AQUI", color = DestaqueHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text("Do rascunho à\nimpressão.", color = TextoHome, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold)
            Text("Crie peças técnicas, explore formas e transforme ideias em modelos 3D.", color = SecundarioHome, fontSize = 13.sp, lineHeight = 19.sp)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF1B573B), Color(0xFF193A2A), Color(0xFF254332))))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("COMECE A CRIAR", color = Color(0xFFA7F5CE), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Text("✦", color = Color(0xFFFFC857), fontSize = 25.sp)
                }
                Text("Sua ideia merece\nganhar forma.", color = TextoHome, fontSize = 23.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold)
                Text("Monte um projeto do zero e adicione quantas peças precisar.", color = Color(0xFFC5DCCB), fontSize = 12.sp, lineHeight = 17.sp)
                Button(
                    onClick = onNovoProjeto,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DestaqueHome)
                ) {
                    Text("＋  Novo projeto", color = FundoHome, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("FERRAMENTAS DO ESTÚDIO", color = TextoHome, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Text("EXPLORE", color = SecundarioHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        FerramentaDestaque(
            simbolo = "✧",
            titulo = "Modelagem por descrição",
            descricao = "Converse com o assistente e refine seu modelo por texto ou medidas.",
            etiqueta = "ASSISTENTE",
            onClick = onModelagemPorTexto
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FerramentaCompacta("◈", "Escultura 3D", "Modele livremente", Modifier.weight(1f), onEscultura)
            FerramentaCompacta("▦", "Galeria de modelos", "Explore peças e modelos 3D prontos para editar", Modifier.weight(1f), onModelos)
        }
        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onCriacoes),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CartaoHome)
        ) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                Box(Modifier.size(43.dp).background(Color(0xFF244B36), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Text("▤", color = DestaqueHome, fontSize = 22.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Minha biblioteca", color = TextoHome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Abra, continue ou organize seus projetos salvos.", color = SecundarioHome, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Text("›", color = DestaqueHome, fontSize = 25.sp)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onBiblioteca),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CartaoHome)
        ) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                Box(Modifier.size(43.dp).background(Color(0xFF244B36), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Text("▦", color = DestaqueHome, fontSize = 22.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Biblioteca 3D", color = TextoHome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Modelos prontos, importados e suas criações.", color = SecundarioHome, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Text("›", color = DestaqueHome, fontSize = 25.sp)
            }
        }
        Text("IMPRESSIONA 3D  •  CRIATIVIDADE EM CONSTRUÇÃO", Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp), color = SecundarioHome.copy(alpha = 0.65f), fontSize = 9.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun FerramentaDestaque(simbolo: String, titulo: String, descricao: String, etiqueta: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF173B2B))
    ) {
        Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(52.dp).background(Color(0xFF236344), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Text(simbolo, color = DestaqueHome, fontSize = 29.sp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(etiqueta, color = DestaqueHome, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(titulo, color = TextoHome, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(descricao, color = SecundarioHome, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Text("›", color = DestaqueHome, fontSize = 27.sp)
        }
    }
}

@Composable
private fun FerramentaCompacta(simbolo: String, titulo: String, descricao: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.background(CartaoHome, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(15.dp).heightIn(min = 112.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(simbolo, color = DestaqueHome, fontSize = 25.sp)
        Text(titulo, color = TextoHome, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(descricao, color = SecundarioHome, fontSize = 10.sp, lineHeight = 14.sp)
    }
}
