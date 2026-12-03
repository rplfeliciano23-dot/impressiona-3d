package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.models.CamadaEsculturaDados

@Composable
fun PainelCamadasEscultura(
    camadas: List<CamadaEsculturaDados>,
    selecionadaId: String?,
    onSelecionar: (String) -> Unit,
    onCriar: () -> Unit,
    onDuplicar: (String) -> Unit,
    onRenomear: (String, String) -> Unit,
    onVisibilidade: (String, Boolean) -> Unit,
    onBloqueio: (String, Boolean) -> Unit,
    onExcluir: (String) -> Unit
) {
    var renomeandoId by remember { mutableStateOf<String?>(null) }
    var novoNome by remember { mutableStateOf("") }
    val selecionada = camadas.firstOrNull { it.id == selecionadaId }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151F2D)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("CAMADAS DE ESCULTURA", color = Color(0xFF43D8F2), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Edições independentes", color = Color(0xFFF2F6FC), fontWeight = FontWeight.Bold)
                }
                Button(onClick = onCriar) { Text("+ Nova") }
            }
            if (camadas.isEmpty()) {
                Text("Nenhuma camada salva. Crie uma para guardar uma etapa da escultura.", color = Color(0xFFA8B6C8), fontSize = 12.sp)
            }
            camadas.forEachIndexed { index, camada ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(
                            if (camada.id == selecionadaId) Color(0xFF1D4058) else Color(0xFF111B29),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onSelecionar(camada.id) }, modifier = Modifier.weight(1f)) {
                        Column(Modifier.fillMaxWidth()) {
                            Text("${index + 1}. ${camada.nome}", color = Color(0xFFF2F6FC), fontWeight = FontWeight.SemiBold)
                            Text(
                                if (camada.bloqueada) "Bloqueada" else if (camada.visivel) "Visível • editável" else "Oculta",
                                color = Color(0xFFA8B6C8), fontSize = 10.sp
                            )
                        }
                    }
                    TextButton(onClick = { onVisibilidade(camada.id, !camada.visivel) }) {
                        Text(if (camada.visivel) "◉" else "◎", color = Color(0xFF43D8F2))
                    }
                    TextButton(onClick = { onBloqueio(camada.id, !camada.bloqueada) }) {
                        Text(if (camada.bloqueada) "🔒" else "🔓")
                    }
                    TextButton(onClick = {
                        renomeandoId = camada.id
                        novoNome = camada.nome
                    }) { Text("✎") }
                    TextButton(onClick = { onDuplicar(camada.id) }) { Text("⧉") }
                    TextButton(onClick = { onExcluir(camada.id) }) { Text("×", color = Color(0xFFFFA34D)) }
                }
            }
            if (selecionada?.bloqueada == true) {
                Text("Esta camada está bloqueada. Desbloqueie-a para continuar esculpindo.", color = Color(0xFFFFC078), fontSize = 12.sp)
            }
        }
    }

    if (renomeandoId != null) {
        AlertDialog(
            onDismissRequest = { renomeandoId = null },
            title = { Text("Renomear camada") },
            text = {
                OutlinedTextField(
                    value = novoNome,
                    onValueChange = { novoNome = it },
                    singleLine = true,
                    label = { Text("Nome") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    renomeandoId?.let { onRenomear(it, novoNome) }
                    renomeandoId = null
                }, enabled = novoNome.isNotBlank()) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { renomeandoId = null }) { Text("Cancelar") } }
        )
    }
}
