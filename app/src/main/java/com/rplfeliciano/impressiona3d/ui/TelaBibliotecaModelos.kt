package com.rplfeliciano.impressiona3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BibliotecaFundo = Color(0xFF081710)
private val BibliotecaCartao = Color(0xFF14291F)
private val BibliotecaDestaque = Color(0xFF36E6A5)
private val BibliotecaTexto = Color(0xFFF0FFF4)
private val BibliotecaSecundario = Color(0xFFA7C3B1)

private data class ModeloBiblioteca(
    val nome: String,
    val descricao: String,
    val simbolo: String,
    val categoria: String,
    val cor: Color
)

@Composable
fun TelaBibliotecaModelos(
    onVoltar: () -> Unit,
    onEscolher: (String) -> Unit
) {
    val modelos = remember {
        listOf(
            ModeloBiblioteca(
                nome = "Cubo",
                descricao = "Base para blocos, suportes, caixas e peças retas.",
                simbolo = "▧",
                categoria = "Formas básicas",
                cor = Color(0xFF234052)
            ),
            ModeloBiblioteca(
                nome = "Cilindro",
                descricao = "Ideal para eixos, colunas, espaçadores e componentes circulares.",
                simbolo = "◉",
                categoria = "Formas básicas",
                cor = Color(0xFF3A3028)
            ),
            ModeloBiblioteca(
                nome = "Tubo com furo",
                descricao = "Peça vazada para passagem de cabos, eixos e conexões.",
                simbolo = "◎",
                categoria = "Peças funcionais",
                cor = Color(0xFF263B32)
            )
        )
    }
    var busca by remember { mutableStateOf("") }
    var categoriaSelecionada by remember { mutableStateOf("Todos") }

    val filtrados = modelos.filter { modelo ->
        val correspondeBusca = busca.isBlank() ||
            modelo.nome.contains(busca, ignoreCase = true) ||
            modelo.descricao.contains(busca, ignoreCase = true)
        val correspondeCategoria = categoriaSelecionada == "Todos" ||
            modelo.categoria == categoriaSelecionada
        correspondeBusca && correspondeCategoria
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BibliotecaFundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            text = "← Voltar",
            color = BibliotecaDestaque,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onVoltar).padding(vertical = 7.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "BIBLIOTECA DE MODELOS",
                color = BibliotecaDestaque,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                "Encontre sua forma inicial",
                color = BibliotecaTexto,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Escolha um modelo para abrir diretamente no editor e ajustar as medidas em milímetros.",
                color = BibliotecaSecundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = { Text("Buscar modelo...", color = BibliotecaSecundario) },
            label = { Text("Pesquisar na biblioteca") }
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = categoriaSelecionada == "Todos",
                onClick = { categoriaSelecionada = "Todos" },
                label = { Text("Todos") }
            )
            FilterChip(
                selected = categoriaSelecionada == "Formas básicas",
                onClick = { categoriaSelecionada = "Formas básicas" },
                label = { Text("Formas básicas") }
            )
            FilterChip(
                selected = categoriaSelecionada == "Peças funcionais",
                onClick = { categoriaSelecionada = "Peças funcionais" },
                label = { Text("Peças funcionais") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "MODELOS DISPONÍVEIS",
                color = BibliotecaDestaque,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                filtrados.size.toString(),
                color = BibliotecaSecundario,
                fontSize = 12.sp
            )
        }

        if (filtrados.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BibliotecaCartao)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Nenhum modelo encontrado", color = BibliotecaTexto, fontWeight = FontWeight.Bold)
                    Text(
                        "Tente outro termo de busca. Novas famílias de modelos serão adicionadas quando estiverem ligadas a geometrias reais do editor.",
                        color = BibliotecaSecundario,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            filtrados.forEach { modelo ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onEscolher(modelo.nome) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BibliotecaCartao)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(62.dp).background(
                                modelo.cor,
                                RoundedCornerShape(16.dp)
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modelo.simbolo,
                                color = BibliotecaDestaque,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(modelo.nome, color = BibliotecaTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(modelo.descricao, color = BibliotecaSecundario, fontSize = 12.sp, lineHeight = 17.sp)
                            Text(
                                "TOQUE PARA EDITAR  →",
                                color = BibliotecaDestaque,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF172535))
        ) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("Biblioteca em expansão", color = BibliotecaTexto, fontWeight = FontWeight.Bold)
                Text(
                    "A próxima expansão incluirá peças funcionais, conectores, suportes, componentes técnicos e modelos decorativos. Cada item só será liberado quando sua geometria puder ser realmente criada e editada, sem atalhos que gerem a forma errada.",
                    color = BibliotecaSecundario,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
