package com.rplfeliciano.impressiona3d

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rplfeliciano.impressiona3d.editor.MalhaPecaEditor
import com.rplfeliciano.impressiona3d.editor.OperacoesMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D

private val TopologiaDestaque = Color(0xFF36E6A5)
private val TopologiaTexto = Color(0xFFF0FFF4)
private val TopologiaSecundario = Color(0xFFA7C3B1)
private val TopologiaCartao = Color(0xFF14291F)

/**
 * Painel funcional de edição por face. A face é escolhida pelo índice da malha;
 * a seleção direta por toque no viewport será conectada quando o renderizador
 * expuser os identificadores de triângulo para picking.
 */
@Composable
fun PainelEdicaoTopologica(
    peca: Peca3D,
    faceSelecionadaViewport: Int = -1,
    aoAplicar: (Peca3D, String) -> Unit
) {
    val malha = remember(peca.malhaPersonalizada, peca.nome) {
        MalhaPecaEditor.obterMalha(peca)
    }
    var indiceFace by remember(peca.id, malha.faces.size) { mutableStateOf(0) }
    var menuFaces by remember { mutableStateOf(false) }
    var deslocamentoZ by remember(peca.id) { mutableStateOf("0.25") }
    var erro by remember(peca.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(faceSelecionadaViewport, malha.faces.size) {
        if (faceSelecionadaViewport in malha.faces.indices) indiceFace = faceSelecionadaViewport
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TopologiaCartao)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("FERRAMENTAS DE FACE", color = TopologiaDestaque, fontSize = 10.sp)
            Text(
                "Toque em uma face no modelo para selecioná-la ou escolha pelo índice. As alterações entram no histórico do editor.",
                color = TopologiaSecundario,
                fontSize = 10.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { menuFaces = true }, modifier = Modifier.weight(1f)) {
                    Text("Face ${if (malha.faces.isEmpty()) "0/0" else "${indiceFace + 1}/${malha.faces.size}"}")
                }
                DropdownMenu(expanded = menuFaces, onDismissRequest = { menuFaces = false }) {
                    malha.faces.indices.forEach { indice ->
                        DropdownMenuItem(
                            text = { Text("Face ${indice + 1}") },
                            onClick = { indiceFace = indice; menuFaces = false }
                        )
                    }
                }
                OutlinedTextField(
                    value = deslocamentoZ,
                    onValueChange = { deslocamentoZ = it.replace(',', '.') },
                    label = { Text("Altura") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val altura = deslocamentoZ.toFloatOrNull()
                        if (altura == null || !altura.isFinite() || altura == 0f) {
                            erro = "Informe uma altura válida diferente de zero."
                        } else {
                            runCatching {
                                val atualizada = OperacoesMalha3D.extrudarFace(malha, indiceFace, 0f, 0f, altura)
                                aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face extrudada em Z.")
                                erro = null
                            }.onFailure { erro = it.message ?: "Não foi possível extrudar a face." }
                        }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Extrudar") }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val atualizada = OperacoesMalha3D.removerFace(malha, indiceFace)
                            aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Face removida. A abertura foi mantida.")
                            indiceFace = (indiceFace - 1).coerceAtLeast(0)
                            erro = null
                        }.onFailure { erro = it.message ?: "Não foi possível remover a face." }
                    },
                    enabled = malha.faces.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Remover face") }
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        val atualizada = OperacoesMalha3D.removerFacesDegeneradas(malha)
                        aoAplicar(MalhaPecaEditor.salvarNaPeca(peca, atualizada), "Limpeza de faces inválidas concluída.")
                        erro = null
                    }.onFailure { erro = it.message ?: "Falha ao limpar a malha." }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Limpar faces inválidas e duplicadas") }
            erro?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 10.sp) }
            Text(
                "A face selecionada pelo toque é sincronizada com este painel. A extrusão cria paredes laterais e uma nova face superior.",
                color = TopologiaSecundario,
                fontSize = 9.sp
            )
        }
    }
}
