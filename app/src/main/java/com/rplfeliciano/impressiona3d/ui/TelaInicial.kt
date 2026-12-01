package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FundoHome = Color(0xFF101722)
private val DestaqueHome = Color(0xFF36D6E8)
private val LaranjaHome = Color(0xFFFFA34D)
private val TextoHome = Color(0xFFF5F5FA)
private val SecundarioHome = Color(0xFFA7ADBD)

@Composable
fun TelaInicial(
    onNovoProjeto: () -> Unit,
    onModelos: () -> Unit,
    onCriacoes: () -> Unit,
    onEscultura: () -> Unit,
    onBiblioteca: () -> Unit
) {
    Column(
        Modifier.fillMaxSize()
            .background(FundoHome)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Box(
                    Modifier.size(44.dp)
                        .background(DestaqueHome.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("3D", color = DestaqueHome, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("IMPRESSIONA", color = TextoHome, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Text("ESTÚDIO 3D", color = DestaqueHome, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
            Box(
                Modifier.background(Color(0xFF1B3043), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("ANDROID • BETA", color = SecundarioHome, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("SEU ESPAÇO DE CRIAÇÃO", color = DestaqueHome, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text(
                "Ideias que ganham\nforma em 3D.",
                color = TextoHome,
                fontSize = 32.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Modele, esculpa e prepare suas criações para impressão.",
                color = SecundarioHome,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17364A))
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("COMECE UM PROJETO", color = Color(0xFF9CECF5), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("✦", color = LaranjaHome, fontSize = 23.sp)
                }
                Text(
                    "Tire sua ideia do papel.",
                    color = TextoHome,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Crie peças, combine componentes e construa seu próximo modelo.",
                    color = Color(0xFFC1D0DC),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Button(
                    onClick = onNovoProjeto,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DestaqueHome)
                ) {
                    Text("＋  Criar novo projeto", color = FundoHome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("FERRAMENTAS DE CRIAÇÃO", color = TextoHome, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            Text("EXPLORE", color = SecundarioHome, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onEscultura),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B3043))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    Modifier.size(52.dp).background(Color(0xFF254A5B), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✦", color = DestaqueHome, fontSize = 27.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Escultura 3D", color = TextoHome, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Modele volumes livremente com os dedos.", color = SecundarioHome, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Text("›", color = DestaqueHome, fontSize = 30.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Ferramenta("◇", "Modelos básicos", Modifier.weight(1f), onModelos)
            Ferramenta("▦", "Minhas criações", Modifier.weight(1f), onCriacoes)
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onBiblioteca),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17364A))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Box(
                    Modifier.size(48.dp).background(DestaqueHome.copy(alpha = 0.13f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("▦", color = DestaqueHome, fontSize = 25.sp) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Biblioteca 3D", color = TextoHome, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Modelos prontos e todas as suas criações em um só lugar.", color = SecundarioHome, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Text("›", color = DestaqueHome, fontSize = 28.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF182638))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ⓘ", color = LaranjaHome, fontSize = 22.sp)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Seu estúdio, suas possibilidades", color = TextoHome, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Crie com calma. Você pode salvar e continuar depois.", color = SecundarioHome, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }

        Text(
            "IMPRESSIONA 3D  •  CRIATIVIDADE SEM LIMITES",
            color = SecundarioHome.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontSize = 9.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun Ferramenta(
    simbolo: String,
    nome: String,
    modifier: Modifier,
    acao: () -> Unit
) {
    Column(
        modifier.background(Color(0xFF1B2B3D), RoundedCornerShape(19.dp))
            .clickable(onClick = acao)
            .padding(16.dp)
            .heightIn(min = 112.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            Modifier.size(38.dp).background(DestaqueHome.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(simbolo, color = DestaqueHome, fontSize = 23.sp)
        }
        Text(nome, color = TextoHome, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp)
        Text("Abrir  →", color = DestaqueHome, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
