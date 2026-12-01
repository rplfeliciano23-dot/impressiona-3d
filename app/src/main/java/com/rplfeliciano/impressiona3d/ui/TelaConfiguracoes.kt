package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FundoAjustes = Color(0xFF0C1420)
private val CartaoAjustes = Color(0xFF172536)
private val DestaqueAjustes = Color(0xFF48D9E8)
private val TextoAjustes = Color(0xFFF4F7FB)
private val SecundarioAjustes = Color(0xFFA7B4C4)

@Composable
fun TelaConfiguracoes(
    unidadeMedida: String,
    onUnidadeChange: (String) -> Unit,
    onVoltar: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(FundoAjustes).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("PREFERÊNCIAS DO ESTÚDIO", color = DestaqueAjustes, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Configurações", color = TextoAjustes, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("Ajuste o Impressiona 3D ao seu jeito.", color = SecundarioAjustes, fontSize = 13.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = CartaoAjustes), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(color = DestaqueAjustes.copy(alpha = 0.13f), shape = RoundedCornerShape(13.dp)) {
                        Text("↔", Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = DestaqueAjustes, fontSize = 23.sp)
                    }
                    Column {
                        Text("Unidade de medida", color = TextoAjustes, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Preferência dos campos manuais da modelagem por descrição", color = SecundarioAjustes, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = unidadeMedida == "mm",
                        onClick = { onUnidadeChange("mm") },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("Milímetros (mm)") }
                    SegmentedButton(
                        selected = unidadeMedida == "cm",
                        onClick = { onUnidadeChange("cm") },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("Centímetros (cm)") }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = CartaoAjustes), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SOBRE O APLICATIVO", color = DestaqueAjustes, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                LinhaInformacao("Aplicativo", "Impressiona 3D")
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                LinhaInformacao("Plataforma", "Android")
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                LinhaInformacao("Armazenamento", "Projetos salvos neste aparelho")
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                LinhaInformacao("Versão", "1.0 • desenvolvimento")
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1A3545)), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("✦", color = DestaqueAjustes, fontSize = 23.sp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Seu estúdio está em evolução", color = TextoAjustes, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Novas ferramentas, recursos de IA e opções de personalização serão adicionados gradualmente.", color = SecundarioAjustes, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onVoltar, modifier = Modifier.fillMaxWidth()) {
            Text("Voltar ao início", color = DestaqueAjustes, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LinhaInformacao(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(rotulo, color = SecundarioAjustes, fontSize = 12.sp)
        Text(valor, color = TextoAjustes, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
