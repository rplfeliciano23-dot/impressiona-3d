
package com.rplfeliciano.impressiona3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val Fundo = Color(0xFF101722)
private val Cartao = Color(0xFF1C2938)
private val Ciano = Color(0xFF36D6E8)
private val Laranja = Color(0xFFFFA34D)
private val Texto = Color(0xFFF3F6FA)
private val Secundario = Color(0xFFAAB7C6)

data class Objeto3D(
    val nome: String,
    val tipo: String,
    val largura: Float,
    val profundidade: Float,
    val altura: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ImpressionaApp()
        }
    }
}

@Composable
fun ImpressionaApp() {
    var tela by remember { mutableStateOf("inicio") }
    var objetos by remember { mutableStateOf(listOf<Objeto3D>()) }
    var objetoSelecionado by remember { mutableStateOf<Objeto3D?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Fundo,
            surface = Cartao,
            primary = Ciano,
            secondary = Laranja
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Fundo
        ) {
            when (tela) {
                "inicio" -> TelaInicial(
                    quantidade = objetos.size,
                    criar = { tela = "criar" },
                    modelos = { tela = "modelos" },
                    projetos = { tela = "projetos" }
                )

                "criar" -> TelaCriacao(
                    voltar = { tela = "inicio" },
                    salvar = { objeto ->
                        objetos = objetos + objeto
                        objetoSelecionado = objeto
                        tela = "visualizar"
                    }
                )

                "modelos" -> TelaModelos(
                    voltar = { tela = "inicio" },
                    selecionar = { tipo ->
                        objetoSelecionado = Objeto3D(
                            nome = "Novo $tipo",
                            tipo = tipo,
                            largura = 20f,
                            profundidade = 20f,
                            altura = 20f
                        )
                        tela = "visualizar"
                    }
                )

                "projetos" -> TelaProjetos(
                    objetos = objetos,
                    voltar = { tela = "inicio" },
                    abrir = { objeto ->
                        objetoSelecionado = objeto
                        tela = "visualizar"
                    }
                )

                "visualizar" -> TelaVisualizacao(
                    objeto = objetoSelecionado,
                    voltar = { tela = "projetos" }
                )
            }
        }
    }
}

@Composable
fun TelaInicial(
    quantidade: Int,
    criar: () -> Unit,
    modelos: () -> Unit,
    projetos: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(22.dp)
    ) {
        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "IMPRESSIONA",
            color = Texto,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "3D",
            color = Ciano,
            fontSize = 38.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Seu estúdio inteligente de modelagem 3D",
            color = Secundario,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(35.dp))

        CartaoAcao(
            titulo = "Criar objeto 3D",
            descricao = "Modele peças com medidas personalizadas",
            simbolo = "+",
            cor = Ciano,
            acao = criar
        )

        Spacer(modifier = Modifier.height(14.dp))

        CartaoAcao(
            titulo = "Biblioteca de modelos",
            descricao = "Comece com formas e modelos básicos",
            simbolo = "◇",
            cor = Laranja,
            acao = modelos
        )

        Spacer(modifier = Modifier.height(14.dp))

        CartaoAcao(
            titulo = "Meus projetos",
            descricao = "$quantidade projeto(s) nesta sessão",
            simbolo = "▣",
            cor = Ciano,
            acao = projetos
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "IMPRESSIONA 3D • VERSÃO 1.0",
            color = Secundario,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun CartaoAcao(
    titulo: String,
    descricao: String,
    simbolo: String,
    cor: Color,
    acao: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Cartao, RoundedCornerShape(18.dp))
            .clickable { acao() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = simbolo,
            color = cor,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = titulo,
                color = Texto,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = descricao,
                color = Secundario,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun TelaCriacao(
    voltar: () -> Unit,
    salvar: (Objeto3D) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Cubo") }
    var largura by remember { mutableStateOf("20") }
    var profundidade by remember { mutableStateOf("20") }
    var altura by remember { mutableStateOf("20") }
    var erro by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(20.dp)
    ) {
        Cabecalho("Criar objeto", voltar)

        Spacer(modifier = Modifier.height(20.dp))

        CampoMedida("Nome do objeto", nome) {
            nome = it
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Formato", color = Texto, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Cubo", "Cilindro").forEach { formato ->
                FilterChip(
                    selected = tipo == formato,
                    onClick = { tipo = formato },
                    label = { Text(formato) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        CampoMedida("Largura (mm)", largura) {
            largura = it
        }

        Spacer(modifier = Modifier.height(12.dp))

        CampoMedida("Profundidade (mm)", profundidade) {
            profundidade = it
        }

        Spacer(modifier = Modifier.height(12.dp))

        CampoMedida("Altura (mm)", altura) {
            altura = it
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (erro.isNotBlank()) {
            Text(erro, color = Color(0xFFFF7777))
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val l = largura.toFloatOrNull()
                val p = profundidade.toFloatOrNull()
                val a = altura.toFloatOrNull()

                if (nome.isBlank()) {
                    erro = "Digite um nome para o objeto."
                } else if (
                    l == null || p == null || a == null ||
                    l <= 0f || p <= 0f || a <= 0f
                ) {
                    erro = "Informe medidas válidas maiores que zero."
                } else {
                    erro = ""
                    salvar(
                        Objeto3D(
                            nome = nome.trim(),
                            tipo = tipo,
                            largura = l,
                            profundidade = p,
                            altura = a
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ciano,
                contentColor = Fundo
            )
        ) {
            Text("GERAR OBJETO", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CampoMedida(
    titulo: String,
    valor: String,
    alterar: (String) -> Unit
) {
    Column {
        Text(
            text = titulo,
            color = Secundario,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        OutlinedTextField(
            value = valor,
            onValueChange = alterar,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Texto,
                unfocusedTextColor = Texto,
                focusedBorderColor = Ciano,
                unfocusedBorderColor = Secundario,
                focusedLabelColor = Ciano
            )
        )
    }
}

@Composable
fun TelaModelos(
    voltar: () -> Unit,
    selecionar: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(20.dp)
    ) {
        Cabecalho("Biblioteca de modelos", voltar)

        Spacer(modifier = Modifier.height(20.dp))

        listOf("Cubo", "Cilindro").forEach { tipo ->
            CartaoAcao(
                titulo = tipo,
                descricao = "Criar um modelo básico de $tipo",
                simbolo = "◇",
                cor = Ciano,
                acao = { selecionar(tipo) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun TelaProjetos(
    objetos: List<Objeto3D>,
    voltar: () -> Unit,
    abrir: (Objeto3D) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(20.dp)
    ) {
        Cabecalho("Meus projetos", voltar)

        Spacer(modifier = Modifier.height(18.dp))

        if (objetos.isEmpty()) {
            Text(
                text = "Você ainda não criou nenhum objeto.",
                color = Secundario
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(objetos.size) { indice ->
                    val objeto = objetos[indice]

                    CartaoAcao(
                        titulo = objeto.nome,
                        descricao = "${objeto.tipo} • ${objeto.largura} × ${objeto.profundidade} × ${objeto.altura} mm",
                        simbolo = "▣",
                        cor = Ciano,
                        acao = { abrir(objeto) }
                    )
                }
            }
        }
    }
}

@Composable
fun TelaVisualizacao(
    objeto: Objeto3D?,
    voltar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(20.dp)
    ) {
        Cabecalho("Detalhes do objeto", voltar)

        Spacer(modifier = Modifier.height(24.dp))

        if (objeto != null) {
            Text(
                text = objeto.nome,
                color = Texto,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Formato: ${objeto.tipo}", color = Secundario)
            Text("Largura: ${objeto.largura} mm", color = Secundario)
            Text("Profundidade: ${objeto.profundidade} mm", color = Secundario)
            Text("Altura: ${objeto.altura} mm", color = Secundario)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Objeto cadastrado. A visualização 3D interativa e a exportação STL serão integradas nas próximas etapas.",
                color = Ciano,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun Cabecalho(
    titulo: String,
    voltar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "‹",
            color = Ciano,
            fontSize = 34.sp,
            modifier = Modifier.clickable { voltar() }
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = titulo,
            color = Texto,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
