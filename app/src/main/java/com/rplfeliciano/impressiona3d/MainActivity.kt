
package com.rplfeliciano.impressiona3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.Locale
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val Fundo = Color(0xFF0E1A2B)
private val Cartao = Color(0xFF13283A)
private val Destaque = Color(0xFF00D2FF)
private val Laranja = Color(0xFFFF7A00)
private val Texto = Color(0xFFF5F5FA)
private val Secundario = Color(0xFFA7ADBD)

/* MODELOS DE DADOS */

data class Parte3D(
    val nome: String,
    val tipo: String,
    val largura: Float,
    val profundidade: Float,
    val altura: Float,
    val posicaoX: Float = 0f,
    val posicaoY: Float = 0f,
    val posicaoZ: Float = 0f,
    val rotacaoX: Float = 0f,
    val rotacaoY: Float = 0f,
    val rotacaoZ: Float = 0f,
    val id: String = UUID.randomUUID().toString()
)

data class Objeto3D(
    val nome: String,
    val tipo: String,
    val largura: Float,
    val profundidade: Float,
    val altura: Float,
    val id: String = UUID.randomUUID().toString(),
    val partes: List<Parte3D> = listOf(
        Parte3D(
            nome = nome,
            tipo = tipo,
            largura = largura,
            profundidade = profundidade,
            altura = altura,
            id = id
        )
    )
)

/* UTILITÁRIOS DE PROJETO */

private fun atualizarProjetoComPartes(
    projeto: Objeto3D,
    partes: List<Parte3D>
): Objeto3D {
    val lista = partes.ifEmpty {
        listOf(
            Parte3D(
                nome = projeto.nome,
                tipo = projeto.tipo,
                largura = projeto.largura,
                profundidade = projeto.profundidade,
                altura = projeto.altura,
                id = projeto.id
            )
        )
    }

    val principal = lista.first()

    return projeto.copy(
        nome = principal.nome,
        tipo = principal.tipo,
        largura = principal.largura,
        profundidade = principal.profundidade,
        altura = principal.altura,
        partes = lista
    )
}

/* TELA INICIAL */

@Composable
fun TelaInicial(
    onNovoProjeto: () -> Unit,
    onModelos: () -> Unit,
    onCriacoes: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "IMPRESSIONA",
                    color = Destaque,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Text(
                    "3D STUDIO",
                    color = Texto,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }

            Box(
                modifier = Modifier
                    .background(Cartao, RoundedCornerShape(16.dp))
                    .padding(horizontal = 17.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "◇",
                    color = Destaque,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                "SEU ESTÚDIO DE CRIAÇÃO",
                color = Laranja,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Text(
                "Suas ideias.\nEm três dimensões.",
                color = Texto,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 36.sp
            )

            Text(
                "Crie, visualize e prepare seus projetos para impressão 3D.",
                color = Secundario,
                fontSize = 14.sp
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "＋",
                    color = Destaque,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Vamos criar algo novo?",
                    color = Texto,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Comece um projeto e transforme sua ideia em um objeto tridimensional.",
                    color = Secundario,
                    fontSize = 13.sp
                )

                Button(
                    onClick = onNovoProjeto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Destaque
                    )
                ) {
                    Text(
                        "CRIAR NOVO PROJETO",
                        color = Fundo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text(
                "ESPAÇO DE TRABALHO",
                color = Texto,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CartaoFerramenta(
                    simbolo = "◇",
                    titulo = "Biblioteca 3D",
                    descricao = "Explore formas e modelos básicos.",
                    modifier = Modifier.weight(1f),
                    onClick = onModelos
                )

                CartaoFerramenta(
                    simbolo = "▦",
                    titulo = "Meus projetos",
                    descricao = "Acesse e organize suas criações.",
                    modifier = Modifier.weight(1f),
                    onClick = onCriacoes
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "FERRAMENTAS DISPONÍVEIS",
                color = Texto,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Cartao)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LinhaRecurso("Modelagem de cubos e cilindros")
                    LinhaRecurso("Montagem com várias peças")
                    LinhaRecurso("Posicionamento e rotação individuais")
                    LinhaRecurso("Visualização tridimensional interativa")
                    LinhaRecurso("Salvamento local dos projetos")
                    LinhaRecurso("Exportação de montagens em STL")
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "IMPRESSIONA 3D • SEU ESTÚDIO DE MODELAGEM",
            color = Secundario,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 10.sp,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun LinhaRecurso(texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "✓",
            color = Destaque,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            texto,
            color = Secundario,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun CartaoFerramenta(
    simbolo: String,
    titulo: String,
    descricao: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Cartao)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                simbolo,
                color = Destaque,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                titulo,
                color = Texto,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                descricao,
                color = Secundario,
                fontSize = 11.sp
            )

            Text(
                "ACESSAR  →",
                color = Destaque,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* TELA DE CRIAÇÃO DO PROJETO */

@Composable
fun TelaCriacao(
    onVoltar: () -> Unit,
    onCriar: (Objeto3D) -> Unit,
    objetoInicial: Objeto3D? = null
) {
    var nome by remember(objetoInicial?.id) {
        mutableStateOf(objetoInicial?.nome ?: "Meu projeto")
    }

    var tipo by remember(objetoInicial?.id) {
        mutableStateOf(objetoInicial?.tipo ?: "Cubo")
    }

    var largura by remember(objetoInicial?.id) {
        mutableStateOf(objetoInicial?.largura?.toString() ?: "20")
    }

    var profundidade by remember(objetoInicial?.id) {
        mutableStateOf(objetoInicial?.profundidade?.toString() ?: "20")
    }

    var altura by remember(objetoInicial?.id) {
        mutableStateOf(objetoInicial?.altura?.toString() ?: "20")
    }

    var mensagemErro by remember(objetoInicial?.id) {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BotaoVoltar(onVoltar)

        Text(
            if (objetoInicial == null) "Novo projeto" else "Editar projeto",
            color = Texto,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = nome,
            onValueChange = {
                nome = it
                mensagemErro = null
            },
            label = { Text("Nome do projeto") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Sentences
            )
        )

        Text("Tipo de objeto principal", color = Texto)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Cubo", "Cilindro").forEach { opcao ->
                if (tipo == opcao) {
                    Button(
                        onClick = { tipo = opcao },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Destaque
                        )
                    ) {
                        Text(opcao, color = Fundo)
                    }
                } else {
                    OutlinedButton(
                        onClick = { tipo = opcao },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(opcao)
                    }
                }
            }
        }

        Text("Dimensões em milímetros", color = Texto)

        CampoTexto("Largura", largura, KeyboardType.Decimal) {
            largura = it
            mensagemErro = null
        }

        CampoTexto("Profundidade", profundidade, KeyboardType.Decimal) {
            profundidade = it
            mensagemErro = null
        }

        CampoTexto("Altura", altura, KeyboardType.Decimal) {
            altura = it
            mensagemErro = null
        }

        Card(colors = CardDefaults.cardColors(containerColor = Cartao)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    "Resumo",
                    color = Texto,
                    fontWeight = FontWeight.Bold
                )

                Text("Projeto: $nome", color = Secundario)
                Text("Objeto principal: $tipo", color = Secundario)

                Text(
                    "$largura × $profundidade × $altura mm",
                    color = Secundario
                )

                if ((objetoInicial?.partes?.size ?: 1) > 1) {
                    Text(
                        "As demais peças serão preservadas.",
                        color = Destaque,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Button(
            onClick = {
                val larguraValor = largura.replace(',', '.').toFloatOrNull()
                val profundidadeValor =
                    profundidade.replace(',', '.').toFloatOrNull()
                val alturaValor = altura.replace(',', '.').toFloatOrNull()

                mensagemErro = when {
                    nome.isBlank() ->
                        "Informe o nome do projeto."

                    larguraValor == null ||
                        profundidadeValor == null ||
                        alturaValor == null ->
                        "Informe dimensões numéricas válidas."

                    larguraValor <= 0f ||
                        profundidadeValor <= 0f ||
                        alturaValor <= 0f ->
                        "As dimensões devem ser maiores que zero."

                    larguraValor > 500f ||
                        profundidadeValor > 500f ||
                        alturaValor > 500f ->
                        "Use dimensões de até 500 mm neste teste."

                    else -> null
                }

                if (
                    mensagemErro == null &&
                    larguraValor != null &&
                    profundidadeValor != null &&
                    alturaValor != null
                ) {
                    val idProjeto = objetoInicial?.id
                        ?: UUID.randomUUID().toString()

                    val partesAtualizadas =
                        if (objetoInicial == null ||
                            objetoInicial.partes.isEmpty()
                        ) {
                            listOf(
                                Parte3D(
                                    nome = nome.trim(),
                                    tipo = tipo,
                                    largura = larguraValor,
                                    profundidade = profundidadeValor,
                                    altura = alturaValor,
                                    id = idProjeto
                                )
                            )
                        } else {
                            objetoInicial.partes.mapIndexed { indice, parte ->
                                if (indice == 0) {
                                    parte.copy(
                                        nome = nome.trim(),
                                        tipo = tipo,
                                        largura = larguraValor,
                                        profundidade = profundidadeValor,
                                        altura = alturaValor
                                    )
                                } else {
                                    parte
                                }
                            }
                        }

                    onCriar(
                        Objeto3D(
                            nome = nome.trim(),
                            tipo = tipo,
                            largura = larguraValor,
                            profundidade = profundidadeValor,
                            altura = alturaValor,
                            id = idProjeto,
                            partes = partesAtualizadas
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Destaque
            )
        ) {
            Text(
                if (objetoInicial == null) {
                    "Criar objeto 3D"
                } else {
                    "Salvar alterações"
                },
                color = Fundo
            )
        }

        mensagemErro?.let {
            Text(it, color = Color(0xFFFF7777))
        }
    }
}

@Composable
private fun CampoTexto(
    titulo: String,
    valor: String,
    tipoTeclado: KeyboardType,
    aoAlterar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoAlterar,
        label = { Text(titulo) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = tipoTeclado
        )
    )
}

/* EDITOR INDIVIDUAL DE PEÇAS */

@Composable
private fun EditorParteDialog(
    parteInicial: Parte3D?,
    onFechar: () -> Unit,
    onSalvar: (Parte3D) -> Unit
) {
    var nome by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.nome ?: "Nova peça")
    }

    var tipo by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.tipo ?: "Cubo")
    }

    var largura by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.largura?.toString() ?: "10")
    }

    var profundidade by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.profundidade?.toString() ?: "10")
    }

    var altura by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.altura?.toString() ?: "10")
    }

    var x by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.posicaoX?.toString() ?: "0")
    }

    var y by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.posicaoY?.toString() ?: "0")
    }

    var z by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.posicaoZ?.toString() ?: "0")
    }

    var rx by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.rotacaoX?.toString() ?: "0")
    }

    var ry by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.rotacaoY?.toString() ?: "0")
    }

    var rz by remember(parteInicial?.id) {
        mutableStateOf(parteInicial?.rotacaoZ?.toString() ?: "0")
    }

    var erro by remember(parteInicial?.id) {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onFechar,
        title = {
            Text(
                if (parteInicial == null) "Adicionar peça" else "Editar peça",
                color = Texto
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it; erro = null },
                    label = { Text("Nome da peça") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Formato", color = Texto)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Cubo", "Cilindro").forEach { opcao ->
                        if (tipo == opcao) {
                            Button(
                                onClick = { tipo = opcao },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Destaque
                                )
                            ) {
                                Text(opcao, color = Fundo)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { tipo = opcao },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(opcao)
                            }
                        }
                    }
                }

                Text("Dimensões (mm)", color = Destaque)

                CampoTexto("Largura", largura, KeyboardType.Decimal) {
                    largura = it
                    erro = null
                }

                CampoTexto("Profundidade", profundidade, KeyboardType.Decimal) {
                    profundidade = it
                    erro = null
                }

                CampoTexto("Altura", altura, KeyboardType.Decimal) {
                    altura = it
                    erro = null
                }

                Text("Posição em relação ao centro (mm)", color = Destaque)

                CampoTexto("Posição X", x, KeyboardType.Decimal) { x = it }
                CampoTexto("Posição Y", y, KeyboardType.Decimal) { y = it }
                CampoTexto("Posição Z", z, KeyboardType.Decimal) { z = it }

                Text("Rotação em graus", color = Destaque)

                CampoTexto("Rotação X", rx, KeyboardType.Decimal) { rx = it }
                CampoTexto("Rotação Y", ry, KeyboardType.Decimal) { ry = it }
                CampoTexto("Rotação Z", rz, KeyboardType.Decimal) { rz = it }

                erro?.let {
                    Text(it, color = Color(0xFFFF7777))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    fun numero(valor: String): Float? {
                        return valor.replace(',', '.').toFloatOrNull()
                    }

                    val w = numero(largura)
                    val d = numero(profundidade)
                    val h = numero(altura)
                    val px = numero(x)
                    val py = numero(y)
                    val pz = numero(z)
                    val rotX = numero(rx)
                    val rotY = numero(ry)
                    val rotZ = numero(rz)

                    erro = when {
                        nome.isBlank() ->
                            "Informe o nome da peça."

                        w == null || d == null || h == null ||
                            px == null || py == null || pz == null ||
                            rotX == null || rotY == null || rotZ == null ->
                            "Preencha todos os campos com números válidos."

                        w <= 0f || d <= 0f || h <= 0f ->
                            "As dimensões devem ser maiores que zero."

                        w > 500f || d > 500f || h > 500f ->
                            "As dimensões máximas são de 500 mm."

                        listOf(px, py, pz).any { kotlin.math.abs(it) > 1000f } ->
                            "A posição máxima permitida é de 1000 mm."

                        else -> null
                    }

                    if (erro == null) {
                        onSalvar(
                            Parte3D(
                                nome = nome.trim(),
                                tipo = tipo,
                                largura = w!!,
                                profundidade = d!!,
                                altura = h!!,
                                posicaoX = px!!,
                                posicaoY = py!!,
                                posicaoZ = pz!!,
                                rotacaoX = rotX!!,
                                rotacaoY = rotY!!,
                                rotacaoZ = rotZ!!,
                                id = parteInicial?.id
                                    ?: UUID.randomUUID().toString()
                            )
                        )
                    }
                }
            ) {
                Text("Salvar", color = Destaque)
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text("Cancelar")
            }
        },
        containerColor = Cartao
    )
}

/* TELA DE VISUALIZAÇÃO E MONTAGEM */

@Composable
fun TelaVisualizacao(
    objeto: Objeto3D?,
    onVoltar: () -> Unit,
    onEditar: (Objeto3D) -> Unit,
    onAtualizarProjeto: (Objeto3D) -> Unit
) {
    val contexto = LocalContext.current

    var mensagemExportacao by remember {
        mutableStateOf<String?>(null)
    }

    var mostrarNovaParte by remember {
        mutableStateOf(false)
    }

    var parteEmEdicao by remember {
        mutableStateOf<Parte3D?>(null)
    }

    var parteParaExcluir by remember {
        mutableStateOf<Parte3D?>(null)
    }

    val exportadorStl = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("model/stl")
    ) { uri ->
        if (uri == null) {
            mensagemExportacao = "Exportação cancelada."
        } else {
            val projeto = objeto

            val resultado = runCatching {
                val projetoValido = requireNotNull(projeto) {
                    "Nenhum projeto selecionado."
                }

                val conteudo = gerarStlAscii(projetoValido)

                val saida = contexto.contentResolver.openOutputStream(uri)
                    ?: error("Não foi possível abrir o destino do arquivo.")

                saida.bufferedWriter(Charsets.UTF_8).use {
                    it.write(conteudo)
                }
            }

            mensagemExportacao = resultado.fold(
                onSuccess = {
                    "Montagem STL exportada com sucesso."
                },
                onFailure = {
                    "Falha ao exportar STL: ${it.message ?: "erro desconhecido"}"
                }
            )
        }
    }

    if (objeto == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BotaoVoltar(onVoltar)
            Text("Nenhum projeto selecionado.", color = Secundario)
        }
        return
    }

    val partes = objeto.partes.ifEmpty {
        listOf(
            Parte3D(
                nome = objeto.nome,
                tipo = objeto.tipo,
                largura = objeto.largura,
                profundidade = objeto.profundidade,
                altura = objeto.altura,
                id = objeto.id
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BotaoVoltar(onVoltar)

        Text(
            "Estúdio de montagem 3D",
            color = Texto,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            objeto.nome,
            color = Secundario,
            fontSize = 14.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .background(
                    Color(0xFF101F31),
                    RoundedCornerShape(18.dp)
                )
        ) {
            AndroidView(
                factory = { contextoView ->
                    Visualizador3D(contextoView).apply {
                        definirObjeto(objeto)
                    }
                },
                update = { visualizador ->
                    visualizador.definirObjeto(objeto)
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Text(
            "Arraste para girar. Use dois dedos para aproximar ou afastar.",
            color = Secundario,
            fontSize = 11.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "COMPONENTES (${partes.size})",
                color = Texto,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = {
                mostrarNovaParte = true
            }) {
                Text("+ Adicionar peça", color = Destaque)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            partes.forEachIndexed { indice, parte ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Cartao
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${indice + 1}. ${parte.nome}",
                                color = Texto,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                parte.tipo,
                                color = Destaque,
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            "${parte.largura} × ${parte.profundidade} × ${parte.altura} mm",
                            color = Secundario,
                            fontSize = 12.sp
                        )

                        Text(
                            "Posição: X ${parte.posicaoX} | Y ${parte.posicaoY} | Z ${parte.posicaoZ}",
                            color = Secundario,
                            fontSize = 10.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    parteEmEdicao = parte
                                }
                            ) {
                                Text("Editar", color = Destaque)
                            }

                            if (partes.size > 1) {
                                TextButton(
                                    onClick = {
                                        parteParaExcluir = parte
                                    }
                                ) {
                                    Text("Excluir", color = Laranja)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onEditar(objeto) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Projeto")
            }

            Button(
                onClick = {
                    val nomeArquivo = objeto.nome
                        .trim()
                        .replace(Regex("[^A-Za-z0-9._-]"), "_")
                        .ifBlank { "montagem_3d" } + ".stl"

                    exportadorStl.launch(nomeArquivo)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Destaque
                )
            ) {
                Text("Exportar STL", color = Fundo)
            }
        }

        mensagemExportacao?.let {
            Text(
                it,
                color = if (it.startsWith("Falha")) Laranja else Destaque,
                fontSize = 12.sp
            )
        }
    }

    if (mostrarNovaParte) {
        EditorParteDialog(
            parteInicial = null,
            onFechar = {
                mostrarNovaParte = false
            },
            onSalvar = { novaParte ->
                val atualizadas = objeto.partes + novaParte
                onAtualizarProjeto(
                    atualizarProjetoComPartes(objeto, atualizadas)
                )
                mostrarNovaParte = false
                mensagemExportacao = null
            }
        )
    }

    parteEmEdicao?.let { selecionada ->
        EditorParteDialog(
            parteInicial = selecionada,
            onFechar = {
                parteEmEdicao = null
            },
            onSalvar = { atualizada ->
                val novasPartes = objeto.partes.map {
                    if (it.id == atualizada.id) atualizada else it
                }

                onAtualizarProjeto(
                    atualizarProjetoComPartes(objeto, novasPartes)
                )

                parteEmEdicao = null
                mensagemExportacao = null
            }
        )
    }

    parteParaExcluir?.let { selecionada ->
        AlertDialog(
            onDismissRequest = {
                parteParaExcluir = null
            },
            title = {
                Text("Excluir componente?")
            },
            text = {
                Text(
                    "A peça \"${selecionada.nome}\" será removida desta montagem."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val novasPartes = objeto.partes.filter {
                            it.id != selecionada.id
                        }

                        if (novasPartes.isNotEmpty()) {
                            onAtualizarProjeto(
                                atualizarProjetoComPartes(objeto, novasPartes)
                            )
                        }

                        parteParaExcluir = null
                    }
                ) {
                    Text("Excluir", color = Laranja)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        parteParaExcluir = null
                    }
                ) {
                    Text("Cancelar")
                }
            },
            containerColor = Cartao
        )
    }
}

@Composable
private fun BotaoVoltar(onVoltar: () -> Unit) {
    TextButton(onClick = onVoltar) {
        Text("← Voltar", color = Destaque)
    }
}

/* BIBLIOTECA DE MODELOS */

@Composable
fun TelaModelos(
    onVoltar: () -> Unit,
    onEscolher: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BotaoVoltar(onVoltar)

        Text(
            "Modelos básicos",
            color = Texto,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        listOf("Cubo", "Cilindro").forEach { modelo ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEscolher(modelo) },
                colors = CardDefaults.cardColors(
                    containerColor = Cartao
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(modelo, color = Texto)
                    Text("Criar →", color = Destaque)
                }
            }
        }
    }
}

/* MINHAS CRIAÇÕES */

@Composable
fun TelaCriacoes(
    objetos: List<Objeto3D>,
    onVoltar: () -> Unit,
    onAbrir: (Objeto3D) -> Unit,
    onEditar: (Objeto3D) -> Unit,
    onExcluir: (Objeto3D) -> Unit
) {
    var objetoParaExcluir by remember {
        mutableStateOf<Objeto3D?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BotaoVoltar(onVoltar)

        Text(
            "Minhas criações",
            color = Texto,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        if (objetos.isEmpty()) {
            Text(
                "Seus projetos aparecerão aqui após criar um objeto.",
                color = Secundario
            )
        } else {
            objetos.forEach { objeto ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Cartao
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            objeto.nome,
                            color = Texto,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "${objeto.partes.size} componente(s)",
                            color = Destaque,
                            fontSize = 12.sp
                        )

                        Text(
                            "${objeto.tipo} • ${objeto.largura} × ${objeto.profundidade} × ${objeto.altura} mm",
                            color = Secundario
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(onClick = { onAbrir(objeto) }) {
                                Text("Abrir", color = Destaque)
                            }

                            TextButton(onClick = { onEditar(objeto) }) {
                                Text("Editar", color = Destaque)
                            }

                            TextButton(onClick = {
                                objetoParaExcluir = objeto
                            }) {
                                Text("Excluir", color = Laranja)
                            }
                        }
                    }
                }
            }
        }
    }

    objetoParaExcluir?.let { selecionado ->
        AlertDialog(
            onDismissRequest = {
                objetoParaExcluir = null
            },
            title = {
                Text("Excluir projeto?")
            },
            text = {
                Text(
                    "O projeto \"${selecionado.nome}\" será removido do aparelho."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onExcluir(selecionado)
                        objetoParaExcluir = null
                    }
                ) {
                    Text("Excluir", color = Laranja)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        objetoParaExcluir = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/* PERSISTÊNCIA DOS PROJETOS */

private const val PREFERENCIAS_PROJETOS = "impressiona3d_projetos"
private const val CHAVE_LISTA_PROJETOS = "lista_projetos"

private fun carregarProjetos(contexto: Context): List<Objeto3D> {
    val texto = contexto.getSharedPreferences(
        PREFERENCIAS_PROJETOS,
        Context.MODE_PRIVATE
    ).getString(CHAVE_LISTA_PROJETOS, null) ?: return emptyList()

    return runCatching {
        val array = JSONArray(texto)

        buildList {
            for (indice in 0 until array.length()) {
                val item = array.optJSONObject(indice) ?: continue

                val nome = item.optString("nome", "").trim()
                val tipo = item.optString("tipo", "Cubo")
                val largura = item.optDouble("largura", 0.0).toFloat()
                val profundidade =
                    item.optDouble("profundidade", 0.0).toFloat()
                val altura = item.optDouble("altura", 0.0).toFloat()
                val id = item.optString("id")
                    .ifBlank { UUID.randomUUID().toString() }

                if (
                    nome.isBlank() ||
                    largura <= 0f ||
                    profundidade <= 0f ||
                    altura <= 0f
                ) {
                    continue
                }

                val partesJson = item.optJSONArray("partes")
                val partes = mutableListOf<Parte3D>()

                if (partesJson != null) {
                    for (p in 0 until partesJson.length()) {
                        val parte = partesJson.optJSONObject(p) ?: continue

                        val nomeParte = parte.optString("nome", "").trim()
                        val larguraParte =
                            parte.optDouble("largura", 0.0).toFloat()
                        val profundidadeParte =
                            parte.optDouble("profundidade", 0.0).toFloat()
                        val alturaParte =
                            parte.optDouble("altura", 0.0).toFloat()

                        if (
                            nomeParte.isBlank() ||
                            larguraParte <= 0f ||
                            profundidadeParte <= 0f ||
                            alturaParte <= 0f
                        ) {
                            continue
                        }

                        partes.add(
                            Parte3D(
                                nome = nomeParte,
                                tipo = if (
                                    parte.optString("tipo") == "Cilindro"
                                ) "Cilindro" else "Cubo",
                                largura = larguraParte,
                                profundidade = profundidadeParte,
                                altura = alturaParte,
                                posicaoX = parte.optDouble("x", 0.0).toFloat(),
                                posicaoY = parte.optDouble("y", 0.0).toFloat(),
                                posicaoZ = parte.optDouble("z", 0.0).toFloat(),
                                rotacaoX = parte.optDouble("rx", 0.0).toFloat(),
                                rotacaoY = parte.optDouble("ry", 0.0).toFloat(),
                                rotacaoZ = parte.optDouble("rz", 0.0).toFloat(),
                                id = parte.optString("id")
                                    .ifBlank { UUID.randomUUID().toString() }
                            )
                        )
                    }
                }

                if (partes.isEmpty()) {
                    partes.add(
                        Parte3D(
                            nome = nome,
                            tipo = if (tipo == "Cilindro") "Cilindro" else "Cubo",
                            largura = largura,
                            profundidade = profundidade,
                            altura = altura,
                            id = id
                        )
                    )
                }

                val principal = partes.first()

                add(
                    Objeto3D(
                        nome = nome,
                        tipo = principal.tipo,
                        largura = principal.largura,
                        profundidade = principal.profundidade,
                        altura = principal.altura,
                        id = id,
                        partes = partes
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

private fun salvarProjetos(
    contexto: Context,
    objetos: List<Objeto3D>
) {
    val array = JSONArray()

    objetos.forEach { objeto ->
        val partesJson = JSONArray()

        objeto.partes.forEach { parte ->
            partesJson.put(
                JSONObject()
                    .put("id", parte.id)
                    .put("nome", parte.nome)
                    .put("tipo", parte.tipo)
                    .put("largura", parte.largura.toDouble())
                    .put("profundidade", parte.profundidade.toDouble())
                    .put("altura", parte.altura.toDouble())
                    .put("x", parte.posicaoX.toDouble())
                    .put("y", parte.posicaoY.toDouble())
                    .put("z", parte.posicaoZ.toDouble())
                    .put("rx", parte.rotacaoX.toDouble())
                    .put("ry", parte.rotacaoY.toDouble())
                    .put("rz", parte.rotacaoZ.toDouble())
            )
        }

        array.put(
            JSONObject()
                .put("id", objeto.id)
                .put("nome", objeto.nome)
                .put("tipo", objeto.tipo)
                .put("largura", objeto.largura.toDouble())
                .put("profundidade", objeto.profundidade.toDouble())
                .put("altura", objeto.altura.toDouble())
                .put("partes", partesJson)
        )
    }

    contexto.getSharedPreferences(
        PREFERENCIAS_PROJETOS,
        Context.MODE_PRIVATE
    )
        .edit()
        .putString(CHAVE_LISTA_PROJETOS, array.toString())
        .apply()
}

/* NAVEGAÇÃO ENTRE AS TELAS */

@Composable
private fun TelaPrincipal() {
    val contexto = LocalContext.current

    var telaAtual by remember {
        mutableStateOf("inicio")
    }

    var telaAntesDaCriacao by remember {
        mutableStateOf("inicio")
    }

    var telaAntesDaVisualizacao by remember {
        mutableStateOf("inicio")
    }

    var objetoAtual by remember {
        mutableStateOf<Objeto3D?>(null)
    }

    var objetoEmEdicao by remember {
        mutableStateOf<Objeto3D?>(null)
    }

    val objetosSalvos = remember(contexto) {
        mutableStateListOf<Objeto3D>().apply {
            addAll(carregarProjetos(contexto))
        }
    }

    fun voltarTela() {
        when (telaAtual) {
            "criacao" -> {
                telaAtual = telaAntesDaCriacao
                objetoEmEdicao = null
            }

            "visualizacao" -> {
                telaAtual = telaAntesDaVisualizacao
            }

            "modelos", "criacoes" -> {
                telaAtual = "inicio"
            }

            else -> {
                telaAtual = "inicio"
            }
        }
    }

    BackHandler(enabled = telaAtual != "inicio") {
        voltarTela()
    }

    fun salvarOuAtualizarObjeto(objeto: Objeto3D) {
        val indice = objetosSalvos.indexOfFirst {
            it.id == objeto.id
        }

        if (indice >= 0) {
            objetosSalvos[indice] = objeto
        } else {
            objetosSalvos.add(objeto)
        }

        salvarProjetos(contexto, objetosSalvos)
    }

    fun atualizarProjeto(objeto: Objeto3D) {
        salvarOuAtualizarObjeto(objeto)
        objetoAtual = objeto
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Fundo
    ) {
        when (telaAtual) {
            "inicio" -> TelaInicial(
                onNovoProjeto = {
                    objetoEmEdicao = null
                    telaAntesDaCriacao = "inicio"
                    telaAtual = "criacao"
                },
                onModelos = {
                    telaAtual = "modelos"
                },
                onCriacoes = {
                    telaAtual = "criacoes"
                }
            )

            "criacao" -> TelaCriacao(
                objetoInicial = objetoEmEdicao,
                onVoltar = {
                    voltarTela()
                },
                onCriar = { novoObjeto ->
                    salvarOuAtualizarObjeto(novoObjeto)
                    objetoAtual = novoObjeto
                    objetoEmEdicao = null

                    if (telaAntesDaCriacao != "visualizacao") {
                        telaAntesDaVisualizacao = telaAntesDaCriacao
                    }

                    telaAtual = "visualizacao"
                }
            )

            "visualizacao" -> TelaVisualizacao(
                objeto = objetoAtual,
                onVoltar = {
                    voltarTela()
                },
                onEditar = { objeto ->
                    objetoEmEdicao = objeto
                    telaAntesDaCriacao = "visualizacao"
                    telaAtual = "criacao"
                },
                onAtualizarProjeto = { atualizado ->
                    atualizarProjeto(atualizado)
                }
            )

            "modelos" -> TelaModelos(
                onVoltar = {
                    voltarTela()
                },
                onEscolher = { tipo ->
                    val novoObjeto = Objeto3D(
                        nome = "Meu $tipo",
                        tipo = tipo,
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f
                    )

                    salvarOuAtualizarObjeto(novoObjeto)
                    objetoAtual = novoObjeto
                    telaAntesDaVisualizacao = "modelos"
                    telaAtual = "visualizacao"
                }
            )

            "criacoes" -> TelaCriacoes(
                objetos = objetosSalvos,
                onVoltar = {
                    voltarTela()
                },
                onAbrir = { objeto ->
                    objetoAtual = objeto
                    telaAntesDaVisualizacao = "criacoes"
                    telaAtual = "visualizacao"
                },
                onEditar = { objeto ->
                    objetoEmEdicao = objeto
                    telaAntesDaCriacao = "criacoes"
                    telaAtual = "criacao"
                },
                onExcluir = { objeto ->
                    objetosSalvos.removeAll {
                        it.id == objeto.id
                    }

                    salvarProjetos(contexto, objetosSalvos)

                    if (objetoAtual?.id == objeto.id) {
                        objetoAtual = null
                    }
                }
            )

            else -> TelaInicial(
                onNovoProjeto = {
                    objetoEmEdicao = null
                    telaAntesDaCriacao = "inicio"
                    telaAtual = "criacao"
                },
                onModelos = {
                    telaAtual = "modelos"
                },
                onCriacoes = {
                    telaAtual = "criacoes"
                }
            )
        }
    }
}

/* ATIVIDADE PRINCIPAL E SPLASH SCREEN */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Destaque,
                    onPrimary = Fundo,
                    secondary = Laranja,
                    background = Fundo,
                    surface = Cartao,
                    onSurface = Texto
                )
            ) {
                TelaPrincipal()
            }
        }
    }
}

/* EXPORTAÇÃO STL DE TODA A MONTAGEM */

private data class PontoSTL(
    val x: Float,
    val y: Float,
    val z: Float
)

private data class TrianguloSTL(
    val a: PontoSTL,
    val b: PontoSTL,
    val c: PontoSTL
)

private fun transformarPonto(
    ponto: PontoSTL,
    parte: Parte3D
): PontoSTL {
    val rx = Math.toRadians(parte.rotacaoX.toDouble())
    val ry = Math.toRadians(parte.rotacaoY.toDouble())
    val rz = Math.toRadians(parte.rotacaoZ.toDouble())

    val cosX = cos(rx).toFloat()
    val sinX = sin(rx).toFloat()
    val cosY = cos(ry).toFloat()
    val sinY = sin(ry).toFloat()
    val cosZ = cos(rz).toFloat()
    val sinZ = sin(rz).toFloat()

    val y1 = ponto.y * cosX - ponto.z * sinX
    val z1 = ponto.y * sinX + ponto.z * cosX
    val x1 = ponto.x

    val x2 = x1 * cosY + z1 * sinY
    val z2 = -x1 * sinY + z1 * cosY
    val y2 = y1

    val x3 = x2 * cosZ - y2 * sinZ
    val y3 = x2 * sinZ + y2 * cosZ

    return PontoSTL(
        x3 + parte.posicaoX,
        y3 + parte.posicaoY,
        z2 + parte.posicaoZ
    )
}

private fun gerarTriangulosParte(parte: Parte3D): List<TrianguloSTL> {
    val triangulos = mutableListOf<TrianguloSTL>()

    val meioX = parte.largura / 2f
    val meioY = parte.altura / 2f
    val meioZ = parte.profundidade / 2f

    fun adicionarFace(
        a: PontoSTL,
        b: PontoSTL,
        c: PontoSTL,
        d: PontoSTL
    ) {
        triangulos += TrianguloSTL(a, b, c)
        triangulos += TrianguloSTL(a, c, d)
    }

    when (parte.tipo) {
        "Cilindro" -> {
            val segmentos = 64
            val centroSuperior = PontoSTL(0f, meioY, 0f)
            val centroInferior = PontoSTL(0f, -meioY, 0f)

            for (i in 0 until segmentos) {
                val angulo1 =
                    (2.0 * Math.PI * i / segmentos).toFloat()

                val angulo2 =
                    (2.0 * Math.PI * (i + 1) / segmentos).toFloat()

                val baixo1 = PontoSTL(
                    meioX * cos(angulo1),
                    -meioY,
                    meioZ * sin(angulo1)
                )

                val baixo2 = PontoSTL(
                    meioX * cos(angulo2),
                    -meioY,
                    meioZ * sin(angulo2)
                )

                val cima1 = PontoSTL(
                    meioX * cos(angulo1),
                    meioY,
                    meioZ * sin(angulo1)
                )

                val cima2 = PontoSTL(
                    meioX * cos(angulo2),
                    meioY,
                    meioZ * sin(angulo2)
                )

                triangulos += TrianguloSTL(baixo1, cima1, cima2)
                triangulos += TrianguloSTL(baixo1, cima2, baixo2)
                triangulos += TrianguloSTL(centroSuperior, cima2, cima1)
                triangulos += TrianguloSTL(centroInferior, baixo1, baixo2)
            }
        }

        else -> {
            val x = meioX
            val y = meioY
            val z = meioZ

            adicionarFace(
                PontoSTL(-x, -y, z),
                PontoSTL(x, -y, z),
                PontoSTL(x, y, z),
                PontoSTL(-x, y, z)
            )

            adicionarFace(
                PontoSTL(x, -y, -z),
                PontoSTL(-x, -y, -z),
                PontoSTL(-x, y, -z),
                PontoSTL(x, y, -z)
            )

            adicionarFace(
                PontoSTL(x, -y, z),
                PontoSTL(x, -y, -z),
                PontoSTL(x, y, -z),
                PontoSTL(x, y, z)
            )

            adicionarFace(
                PontoSTL(-x, -y, -z),
                PontoSTL(-x, -y, z),
                PontoSTL(-x, y, z),
                PontoSTL(-x, y, -z)
            )

            adicionarFace(
                PontoSTL(-x, y, z),
                PontoSTL(x, y, z),
                PontoSTL(x, y, -z),
                PontoSTL(-x, y, -z)
            )

            adicionarFace(
                PontoSTL(-x, -y, -z),
                PontoSTL(x, -y, -z),
                PontoSTL(x, -y, z),
                PontoSTL(-x, -y, z)
            )
        }
    }

    return triangulos.map {
        TrianguloSTL(
            transformarPonto(it.a, parte),
            transformarPonto(it.b, parte),
            transformarPonto(it.c, parte)
        )
    }
}

private fun gerarStlAscii(objeto: Objeto3D): String {
    val triangulos = objeto.partes.flatMap {
        gerarTriangulosParte(it)
    }

    fun normal(triangulo: TrianguloSTL): PontoSTL {
        val ux = triangulo.b.x - triangulo.a.x
        val uy = triangulo.b.y - triangulo.a.y
        val uz = triangulo.b.z - triangulo.a.z

        val vx = triangulo.c.x - triangulo.a.x
        val vy = triangulo.c.y - triangulo.a.y
        val vz = triangulo.c.z - triangulo.a.z

        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx

        val comprimento = sqrt(nx * nx + ny * ny + nz * nz)

        if (comprimento <= 0.000001f) {
            return PontoSTL(0f, 0f, 0f)
        }

        return PontoSTL(
            nx / comprimento,
            ny / comprimento,
            nz / comprimento
        )
    }

    fun Float.stlNumero(): String {
        return String.format(Locale.US, "%.6f", this)
    }

    val nomeSolido = objeto.nome
        .replace(Regex("[^A-Za-z0-9_-]"), "_")
        .ifBlank { "montagem_3d" }

    return buildString {
        appendLine("solid $nomeSolido")

        triangulos.forEach { triangulo ->
            val n = normal(triangulo)

            appendLine(
                "  facet normal ${n.x.stlNumero()} ${n.y.stlNumero()} ${n.z.stlNumero()}"
            )

            appendLine("    outer loop")

            appendLine(
                "      vertex ${triangulo.a.x.stlNumero()} ${triangulo.a.y.stlNumero()} ${triangulo.a.z.stlNumero()}"
            )

            appendLine(
                "      vertex ${triangulo.b.x.stlNumero()} ${triangulo.b.y.stlNumero()} ${triangulo.b.z.stlNumero()}"
            )

            appendLine(
                "      vertex ${triangulo.c.x.stlNumero()} ${triangulo.c.y.stlNumero()} ${triangulo.c.z.stlNumero()}"
            )

            appendLine("    endloop")
            appendLine("  endfacet")
        }

        appendLine("endsolid $nomeSolido")
    }
}

/* VISUALIZADOR OPENGL */

private class Visualizador3D(context: Context) : GLSurfaceView(context) {
    private val renderizador = Renderizador3D()

    private var toqueX = 0f
    private var toqueY = 0f
    private var distanciaAnterior = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderizador)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun definirObjeto(objeto: Objeto3D) {
        renderizador.definirObjeto(objeto)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                toqueX = event.x
                toqueY = event.y
                return true
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2) {
                    distanciaAnterior = calcularDistancia(event)
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val novaDistancia = calcularDistancia(event)

                    if (distanciaAnterior > 0f && novaDistancia > 0f) {
                        renderizador.ajustarZoom(
                            distanciaAnterior / novaDistancia
                        )
                    }

                    distanciaAnterior = novaDistancia
                } else {
                    val deltaX = event.x - toqueX
                    val deltaY = event.y - toqueY

                    renderizador.girar(deltaX, deltaY)

                    toqueX = event.x
                    toqueY = event.y
                }

                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                distanciaAnterior = 0f
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                distanciaAnterior = 0f
                return true
            }
        }

        return true
    }

    private fun calcularDistancia(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val deltaX = event.getX(0) - event.getX(1)
        val deltaY = event.getY(0) - event.getY(1)

        return sqrt(
            (deltaX * deltaX + deltaY * deltaY).toDouble()
        ).toFloat()
    }
}

/* RENDERIZADOR DE MONTAGEM 3D */

private class Renderizador3D : GLSurfaceView.Renderer {

    @Volatile
    private var objeto = Objeto3D(
        "Cubo",
        "Cubo",
        20f,
        20f,
        20f
    )

    @Volatile
    private var geometriaAtualizada = true

    @Volatile
    private var rotacaoX = -20f

    @Volatile
    private var rotacaoY = 25f

    @Volatile
    private var zoom = 3.2f

    private var programa = 0

    private data class Malha(
        val buffer: FloatBuffer,
        val quantidade: Int
    )

    private var malhas: List<Malha> = emptyList()

    private val matrizProjecao = FloatArray(16)
    private val matrizModelo = FloatArray(16)
    private val matrizCamera = FloatArray(16)
    private val matrizMvp = FloatArray(16)

    fun definirObjeto(novoObjeto: Objeto3D) {
        objeto = novoObjeto
        geometriaAtualizada = true
    }

    fun girar(deltaX: Float, deltaY: Float) {
        rotacaoY += deltaX * 0.6f

        rotacaoX = (rotacaoX + deltaY * 0.6f)
            .coerceIn(-89f, 89f)
    }

    fun ajustarZoom(fator: Float) {
        zoom = (zoom * fator).coerceIn(1.5f, 8f)
    }

    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    ) {
        GLES20.glClearColor(
            0.055f,
            0.10f,
            0.16f,
            1f
        )

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        programa = criarPrograma(
            VERTEX_SHADER,
            FRAGMENT_SHADER
        )
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    ) {
        val larguraSegura = width.coerceAtLeast(1)
        val alturaSegura = height.coerceAtLeast(1)

        GLES20.glViewport(
            0,
            0,
            larguraSegura,
            alturaSegura
        )

        Matrix.perspectiveM(
            matrizProjecao,
            0,
            42f,
            larguraSegura.toFloat() / alturaSegura.toFloat(),
            0.1f,
            100f
        )
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT or
                GLES20.GL_DEPTH_BUFFER_BIT
        )

        if (programa == 0) return

        val partes = objeto.partes.ifEmpty {
            listOf(
                Parte3D(
                    nome = objeto.nome,
                    tipo = objeto.tipo,
                    largura = objeto.largura,
                    profundidade = objeto.profundidade,
                    altura = objeto.altura,
                    id = objeto.id
                )
            )
        }

        if (geometriaAtualizada || malhas.size != partes.size) {
            malhas = partes.map { parte ->
                val vertices = when (parte.tipo) {
                    "Cilindro" -> criarCilindro()
                    else -> criarCubo()
                }

                val buffer = ByteBuffer
                    .allocateDirect(vertices.size * 4)
                    .order(ByteOrder.nativeOrder())
                    .asFloatBuffer()
                    .apply {
                        put(vertices)
                        position(0)
                    }

                Malha(
                    buffer = buffer,
                    quantidade = vertices.size / 6
                )
            }

            geometriaAtualizada = false
        }

        val maiorExtensao = partes.maxOf { parte ->
            maxOf(
                kotlin.math.abs(parte.posicaoX) + parte.largura / 2f,
                kotlin.math.abs(parte.posicaoY) + parte.altura / 2f,
                kotlin.math.abs(parte.posicaoZ) + parte.profundidade / 2f
            )
        }.coerceAtLeast(10f)

        val maxDimensao = (maiorExtensao * 2f).coerceAtLeast(20f)

        Matrix.setIdentityM(matrizModelo, 0)

        Matrix.rotateM(
            matrizModelo,
            0,
            rotacaoX,
            1f,
            0f,
            0f
        )

        Matrix.rotateM(
            matrizModelo,
            0,
            rotacaoY,
            0f,
            1f,
            0f
        )

        Matrix.setLookAtM(
            matrizCamera,
            0,
            0f, 0f, zoom,
            0f, 0f, 0f,
            0f, 1f, 0f
        )

        GLES20.glUseProgram(programa)

        val posicao = GLES20.glGetAttribLocation(
            programa,
            "aPosition"
        )

        val normal = GLES20.glGetAttribLocation(
            programa,
            "aNormal"
        )

        val localMvp = GLES20.glGetUniformLocation(
            programa,
            "uMVP"
        )

        val localCor = GLES20.glGetUniformLocation(
            programa,
            "uColor"
        )

        for (indice in partes.indices) {
            val parte = partes[indice]
            val malha = malhas.getOrNull(indice) ?: continue

            Matrix.setIdentityM(matrizModelo, 0)

            Matrix.translateM(
                matrizModelo,
                0,
                parte.posicaoX * 2f / maxDimensao,
                parte.posicaoY * 2f / maxDimensao,
                parte.posicaoZ * 2f / maxDimensao
            )

            Matrix.rotateM(
                matrizModelo,
                0,
                parte.rotacaoX,
                1f,
                0f,
                0f
            )

            Matrix.rotateM(
                matrizModelo,
                0,
                parte.rotacaoY,
                0f,
                1f,
                0f
            )

            Matrix.rotateM(
                matrizModelo,
                0,
                parte.rotacaoZ,
                0f,
                0f,
                1f
            )

            Matrix.scaleM(
                matrizModelo,
                0,
                parte.largura * 2f / maxDimensao,
                parte.altura * 2f / maxDimensao,
                parte.profundidade * 2f / maxDimensao
            )

            val matrizRotacionada = FloatArray(16)

            Matrix.multiplyMM(
                matrizRotacionada,
                0,
                matrizModelo,
                0,
                matrizModelo,
                0
            )

            val matrizGlobal = FloatArray(16)

            Matrix.setIdentityM(matrizGlobal, 0)

            Matrix.rotateM(
                matrizGlobal,
                0,
                rotacaoX,
                1f,
                0f,
                0f
            )

            Matrix.rotateM(
                matrizGlobal,
                0,
                rotacaoY,
                0f,
                1f,
                0f
            )

            Matrix.multiplyMM(
                matrizGlobal,
                0,
                matrizGlobal,
                0,
                matrizModelo,
                0
            )

            Matrix.multiplyMM(
                matrizMvp,
                0,
                matrizCamera,
                0,
                matrizGlobal,
                0
            )

            Matrix.multiplyMM(
                matrizMvp,
                0,
                matrizProjecao,
                0,
                matrizMvp,
                0
            )

            GLES20.glUniformMatrix4fv(
                localMvp,
                1,
                false,
                matrizMvp,
                0
            )

            if (indice % 2 == 0) {
                GLES20.glUniform4f(
                    localCor,
                    0.0f,
                    0.78f,
                    0.96f,
                    1f
                )
            } else {
                GLES20.glUniform4f(
                    localCor,
                    1.0f,
                    0.48f,
                    0.08f,
                    1f
                )
            }

            val dados = malha.buffer

            dados.position(0)

            GLES20.glEnableVertexAttribArray(posicao)

            GLES20.glVertexAttribPointer(
                posicao,
                3,
                GLES20.GL_FLOAT,
                false,
                24,
                dados
            )

            dados.position(3)

            GLES20.glEnableVertexAttribArray(normal)

            GLES20.glVertexAttribPointer(
                normal,
                3,
                GLES20.GL_FLOAT,
                false,
                24,
                dados
            )

            GLES20.glDrawArrays(
                GLES20.GL_TRIANGLES,
                0,
                malha.quantidade
            )

            GLES20.glDisableVertexAttribArray(posicao)
            GLES20.glDisableVertexAttribArray(normal)
        }
    }

    private fun criarCubo(): FloatArray {
        val resultado = ArrayList<Float>()

        fun face(
            nx: Float,
            ny: Float,
            nz: Float,
            pontos: FloatArray
        ) {
            val triangulos = intArrayOf(
                0, 1, 2,
                0, 2, 3
            )

            for (indice in triangulos) {
                val base = indice * 3

                resultado.add(pontos[base])
                resultado.add(pontos[base + 1])
                resultado.add(pontos[base + 2])

                resultado.add(nx)
                resultado.add(ny)
                resultado.add(nz)
            }
        }

        face(
            0f, 0f, 1f,
            floatArrayOf(
                -0.5f, -0.5f, 0.5f,
                0.5f, -0.5f, 0.5f,
                0.5f, 0.5f, 0.5f,
                -0.5f, 0.5f, 0.5f
            )
        )

        face(
            0f, 0f, -1f,
            floatArrayOf(
                0.5f, -0.5f, -0.5f,
                -0.5f, -0.5f, -0.5f,
                -0.5f, 0.5f, -0.5f,
                0.5f, 0.5f, -0.5f
            )
        )

        face(
            1f, 0f, 0f,
            floatArrayOf(
                0.5f, -0.5f, 0.5f,
                0.5f, -0.5f, -0.5f,
                0.5f, 0.5f, -0.5f,
                0.5f, 0.5f, 0.5f
            )
        )

        face(
            -1f, 0f, 0f,
            floatArrayOf(
                -0.5f, -0.5f, -0.5f,
                -0.5f, -0.5f, 0.5f,
                -0.5f, 0.5f, 0.5f,
                -0.5f, 0.5f, -0.5f
            )
        )

        face(
            0f, 1f, 0f,
            floatArrayOf(
                -0.5f, 0.5f, 0.5f,
                0.5f, 0.5f, 0.5f,
                0.5f, 0.5f, -0.5f,
                -0.5f, 0.5f, -0.5f
            )
        )

        face(
            0f, -1f, 0f,
            floatArrayOf(
                -0.5f, -0.5f, -0.5f,
                0.5f, -0.5f, -0.5f,
                0.5f, -0.5f, 0.5f,
                -0.5f, -0.5f, 0.5f
            )
        )

        return resultado.toFloatArray()
    }

    private fun criarCilindro(): FloatArray {
        val resultado = ArrayList<Float>()
        val segmentos = 48

        fun vertice(
            x: Float,
            y: Float,
            z: Float,
            nx: Float,
            ny: Float,
            nz: Float
        ) {
            resultado.add(x)
            resultado.add(y)
            resultado.add(z)
            resultado.add(nx)
            resultado.add(ny)
            resultado.add(nz)
        }

        for (i in 0 until segmentos) {
            val angulo1 =
                (2.0 * Math.PI * i / segmentos).toFloat()

            val angulo2 =
                (2.0 * Math.PI * (i + 1) / segmentos).toFloat()

            val x1 = 0.5f * cos(angulo1)
            val z1 = 0.5f * sin(angulo1)

            val x2 = 0.5f * cos(angulo2)
            val z2 = 0.5f * sin(angulo2)

            vertice(
                x1, -0.5f, z1,
                cos(angulo1), 0f, sin(angulo1)
            )

            vertice(
                x2, -0.5f, z2,
                cos(angulo2), 0f, sin(angulo2)
            )

            vertice(
                x2, 0.5f, z2,
                cos(angulo2), 0f, sin(angulo2)
            )

            vertice(
                x1, -0.5f, z1,
                cos(angulo1), 0f, sin(angulo1)
            )

            vertice(
                x2, 0.5f, z2,
                cos(angulo2), 0f, sin(angulo2)
            )

            vertice(
                x1, 0.5f, z1,
                cos(angulo1), 0f, sin(angulo1)
            )

            vertice(
                0f, 0.5f, 0f,
                0f, 1f, 0f
            )

            vertice(
                x1, 0.5f, z1,
                0f, 1f, 0f
            )

            vertice(
                x2, 0.5f, z2,
                0f, 1f, 0f
            )

            vertice(
                0f, -0.5f, 0f,
                0f, -1f, 0f
            )

            vertice(
                x2, -0.5f, z2,
                0f, -1f, 0f
            )

            vertice(
                x1, -0.5f, z1,
                0f, -1f, 0f
            )
        }

        return resultado.toFloatArray()
    }

    private fun criarPrograma(
        vertexSource: String,
        fragmentSource: String
    ): Int {
        val vertexShader = compilarShader(
            GLES20.GL_VERTEX_SHADER,
            vertexSource
        )

        val fragmentShader = compilarShader(
            GLES20.GL_FRAGMENT_SHADER,
            fragmentSource
        )

        val programaGl = GLES20.glCreateProgram()

        GLES20.glAttachShader(programaGl, vertexShader)
        GLES20.glAttachShader(programaGl, fragmentShader)
        GLES20.glLinkProgram(programaGl)

        val status = IntArray(1)

        GLES20.glGetProgramiv(
            programaGl,
            GLES20.GL_LINK_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(programaGl)
            GLES20.glDeleteProgram(programaGl)

            throw RuntimeException(
                "Falha ao vincular shaders: $log"
            )
        }

        GLES20.glDeleteShader(vertexShader)
        GLES20.glDeleteShader(fragmentShader)

        return programaGl
    }

    private fun compilarShader(
        tipo: Int,
        source: String
    ): Int {
        val shader = GLES20.glCreateShader(tipo)

        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)

        val status = IntArray(1)

        GLES20.glGetShaderiv(
            shader,
            GLES20.GL_COMPILE_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val log = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)

            throw RuntimeException(
                "Falha ao compilar shader: $log"
            )
        }

        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            uniform mat4 uMVP;
            varying float vLight;

            void main() {
                gl_Position = uMVP * vec4(aPosition, 1.0);
                vec3 lightDirection = normalize(vec3(0.4, 0.8, 0.7));
                vLight = 0.35 + 0.65 * max(
                    dot(normalize(aNormal), lightDirection),
                    0.0
                );
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            varying float vLight;

            void main() {
                gl_FragColor = vec4(
                    uColor.rgb * vLight,
                    uColor.a
                );
            }
        """
    }
}
