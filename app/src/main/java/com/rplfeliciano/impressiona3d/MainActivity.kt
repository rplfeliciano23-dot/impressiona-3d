
package com.rplfeliciano.impressiona3d

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.rplfeliciano.impressiona3d.editor.AssistenteImpressaoDialog
import com.rplfeliciano.impressiona3d.editor.ControladorEscultura
import com.rplfeliciano.impressiona3d.editor.TipoPincelEscultura
import com.rplfeliciano.impressiona3d.models.FabricaMalhasEscultura
import com.rplfeliciano.impressiona3d.models.GeradorRelevoFoto
import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.rendering.VisualizadorEscultura3D
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import org.json.JSONArray
import org.json.JSONObject

private val Fundo = Color(0xFF101722)
private val Cartao = Color(0xFF1C2938)
private val Destaque = Color(0xFF36D6E8)
private val Laranja = Color(0xFFFFA34D)
private val Texto = Color(0xFFF5F5FA)
private val Secundario = Color(0xFFA7ADBD)

data class Peca3D(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val tipo: String,
    val largura: Float,
    val profundidade: Float,
    val altura: Float,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val rotacaoX: Float = 0f,
    val rotacaoY: Float = 0f,
    val rotacaoZ: Float = 0f,
    val malhaPersonalizada: DadosMalha3D? = null,
    val diametroFuroMm: Float = 4.4f
)

data class Projeto3D(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val pecas: List<Peca3D>,
    val fotoReferenciaUri: String? = null,
    val fotosReferenciaUris: List<String> = emptyList()
)

@Composable
fun TelaInicial(
    onNovoProjeto: () -> Unit,
    onModelos: () -> Unit,
    onCriacoes: () -> Unit,
    onEscultura: () -> Unit
) {
    Column(
        Modifier.fillMaxSize()
            .background(Fundo)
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
                        .background(Destaque.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("3D", color = Destaque, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("IMPRESSIONA", color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Text("ESTÚDIO 3D", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
            Box(
                Modifier.background(Color(0xFF1B3043), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("ANDROID • BETA", color = Secundario, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("SEU ESPAÇO DE CRIAÇÃO", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text(
                "Ideias que ganham\nforma em 3D.",
                color = Texto,
                fontSize = 32.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Modele, esculpa e prepare suas criações para impressão.",
                color = Secundario,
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
                    Text("✦", color = Laranja, fontSize = 23.sp)
                }
                Text(
                    "Tire sua ideia do papel.",
                    color = Texto,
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
                    colors = ButtonDefaults.buttonColors(containerColor = Destaque)
                ) {
                    Text("＋  Criar novo projeto", color = Fundo, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("FERRAMENTAS DE CRIAÇÃO", color = Texto, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            Text("EXPLORE", color = Secundario, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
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
                    Text("✦", color = Destaque, fontSize = 27.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Escultura 3D", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Modele volumes livremente com os dedos.", color = Secundario, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Text("›", color = Destaque, fontSize = 30.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Ferramenta("◇", "Modelos básicos", Modifier.weight(1f), onModelos)
            Ferramenta("▦", "Minhas criações", Modifier.weight(1f), onCriacoes)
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
                Text("ⓘ", color = Laranja, fontSize = 22.sp)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Seu estúdio, suas possibilidades", color = Texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Crie com calma. Você pode salvar e continuar depois.", color = Secundario, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }

        Text(
            "IMPRESSIONA 3D  •  CRIATIVIDADE SEM LIMITES",
            color = Secundario.copy(alpha = 0.65f),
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
            Modifier.size(38.dp).background(Destaque.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(simbolo, color = Destaque, fontSize = 23.sp)
        }
        Text(nome, color = Texto, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp)
        Text("Abrir  →", color = Destaque, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Campo(
    titulo: String,
    valor: String,
    teclado: KeyboardType = KeyboardType.Decimal,
    alterar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alterar,
        label = { Text(titulo) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado)
    )
}

@Composable
private fun Voltar(acao: () -> Unit) {
    TextButton(onClick = acao) {
        Text("← Voltar", color = Destaque)
    }
}

/* ÁREA DE ESCULTURA DIGITAL */

@Composable
private fun TelaEscultura(
    projetoInicial: Projeto3D? = null,
    pecaInicialId: String? = null,
    onVoltar: () -> Unit,
    onSalvar: (String, DadosMalha3D) -> Unit
) {
    val pecaInicial = projetoInicial?.pecas?.firstOrNull {
        it.id == pecaInicialId
    }

    val controlador = remember(projetoInicial?.id, pecaInicial?.id) {
        val malhaSalva = pecaInicial?.malhaPersonalizada
            ?.takeIf { it.validar() }

        val malhaInicial = if (malhaSalva != null) {
            SculptMesh(
                vertices = malhaSalva.vertices.toFloatArray(),
                indices = malhaSalva.indices.toIntArray()
            )
        } else {
            FabricaMalhasEscultura.criarEsferaDetalhada(
                nivel = 2,
                radius = 1f
            )
        }

        ControladorEscultura(malhaInicial)
    }

    var visualizador by remember {
        mutableStateOf<VisualizadorEscultura3D?>(null)
    }

    var revisaoHistorico by remember { mutableIntStateOf(0) }
    val quantidadeOperacoes = remember(revisaoHistorico) {
        controlador.quantidadeOperacoes
    }
    val podeDesfazer = remember(revisaoHistorico) {
        controlador.podeDesfazer
    }
    val podeRefazer = remember(revisaoHistorico) {
        controlador.podeRefazer
    }

    var pincelSelecionado by remember {
        mutableStateOf(TipoPincelEscultura.INFLAR)
    }

    var raio by remember { mutableFloatStateOf(0.25f) }
    var intensidade by remember { mutableFloatStateOf(0.35f) }
    var suavidade by remember { mutableFloatStateOf(0.5f) }
    var modoGirar by remember { mutableStateOf(false) }
    var nomeObjeto by remember(pecaInicial?.id) {
        mutableStateOf(pecaInicial?.nome ?: "Minha escultura")
    }

    fun selecionarPincel(tipo: TipoPincelEscultura) {
        pincelSelecionado = tipo
        controlador.selecionarPincel(tipo)
        visualizador?.definirModoEscultura(true)
        modoGirar = false
    }

    Column(
        Modifier.fillMaxSize()
            .background(Fundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Voltar(onVoltar)

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "OFICINA DE MODELAGEM ORGÂNICA",
                color = Destaque,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                "Escultura 3D",
                color = Texto,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Dê forma ao seu modelo com pincéis digitais. Você pode desfazer etapas e continuar de qualquer ponto do histórico.",
                color = Secundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        Box(
            Modifier.fillMaxWidth()
                .height(340.dp)
                 .background(
                    Color(0xFF0C1724),
                    RoundedCornerShape(24.dp)
                )
        ) {
            AndroidView(
                factory = { contexto ->
                    VisualizadorEscultura3D(
                        contexto,
                        controlador
                    ) {
                        revisaoHistorico++
                    }.also {
                        visualizador = it
                        it.definirModoEscultura(!modoGirar)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    modoGirar = false
                    visualizador?.definirModoEscultura(true)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (!modoGirar) {
                        Color(0xFF20445A)
                    } else {
                        Color.Transparent
                    }
                )
            ) {
                Text("✦ Esculpir")
            }

            OutlinedButton(
                onClick = {
                    modoGirar = true
                    visualizador?.definirModoEscultura(false)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (modoGirar) {
                        Color(0xFF20445A)
                    } else {
                        Color.Transparent
                    }
                )
            ) {
                Text("↻ Girar objeto")
            }
        }

        Text(
            "FERRAMENTAS DE ESCULTURA",
            color = Destaque,
            fontSize = 10.sp,
            letterSpacing = 1.3.sp,
            fontWeight = FontWeight.Bold
        )

        val pinceladas = listOf(
            TipoPincelEscultura.INFLAR to "Inflar",
            TipoPincelEscultura.EMPURRAR to "Empurrar",
            TipoPincelEscultura.SUAVIZAR to "Suavizar",
            TipoPincelEscultura.PUXAR to "Puxar",
            TipoPincelEscultura.ARGILA to "Argila"
        )

        pinceladas.chunked(3).forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                linha.forEach { (tipo, nome) ->
                    val selecionado = pincelSelecionado == tipo

                    Button(
                        onClick = { selecionarPincel(tipo) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 5.dp,
                            vertical = 9.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selecionado) {
                                Destaque
                            } else {
                                Cartao
                            },
                            contentColor = if (selecionado) {
                                Fundo
                            } else {
                                Texto
                            }
                        )
                    ) {
                        Text(
                            nome,
                            fontSize = 12.sp,
                            fontWeight = if (selecionado) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    }
                }

                if (linha.size < 3) {
                    Spacer(Modifier.weight((3 - linha.size).toFloat()))
                }
            }
        }

        Divider(color = Secundario.copy(alpha = 0.2f))

        Text(
            "TAMANHO DO PINCEL",
            color = Texto,
            fontWeight = FontWeight.Medium
        )

        Text(
            String.format(Locale.getDefault(), "%.2f", raio),
            color = Destaque
        )

        Slider(
            value = raio,
            onValueChange = {
                raio = it
                controlador.definirRaio(it)
            },
            valueRange = 0.05f..0.8f
        )

        Text(
            "INTENSIDADE",
            color = Texto,
            fontWeight = FontWeight.Medium
        )

        Text(
            "${(intensidade * 100).toInt()}%",
            color = Destaque
        )

        Slider(
            value = intensidade,
            onValueChange = {
                intensidade = it
                controlador.definirIntensidade(it)
            },
            valueRange = 0.05f..1f
        )

        Text(
            "SUAVIDADE DO PINCEL",
            color = Texto,
            fontWeight = FontWeight.Medium
        )

        Text(
            "${(suavidade * 100).toInt()}%",
            color = Destaque
        )

        Slider(
            value = suavidade,
            onValueChange = {
                suavidade = it
                controlador.definirSuavidade(it)
            },
            valueRange = 0f..1f
        )

        Text(
            if (quantidadeOperacoes == 0) {
                "Nenhuma etapa de escultura registrada ainda."
            } else {
                "$quantidadeOperacoes etapas de escultura no histórico."
            },
            color = Secundario,
            fontSize = 12.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    visualizador?.desfazer()
                },
                enabled = podeDesfazer,
                modifier = Modifier.weight(1f)
            ) {
                Text("↶ Desfazer")
            }

            OutlinedButton(
                onClick = {
                    visualizador?.refazer()
                },
                enabled = podeRefazer,
                modifier = Modifier.weight(1f)
            ) {
                Text("↷ Refazer")
            }
        }

        OutlinedTextField(
            value = nomeObjeto,
            onValueChange = { nomeObjeto = it },
            label = { Text("Nome da escultura") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                controlador.finalizarOperacao()
                val copia = controlador.obterCopiaMalha()
                val dados = DadosMalha3D(
                    vertices = copia.vertices.toList(),
                    indices = copia.indices.toList()
                )
                if (nomeObjeto.isNotBlank() && dados.validar()) {
                    onSalvar(nomeObjeto.trim(), dados)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Destaque)
        ) {
            Text("Salvar escultura no projeto", color = Fundo)
        }

        Text(
            "A escultura será salva como uma peça editável do projeto e poderá ser visualizada e exportada em STL.",
            color = Secundario,
            fontSize = 12.sp
        )

        Text(
            "Dica: use um dedo para esculpir e dois dedos para controlar o zoom. Para girar o objeto com um dedo, selecione Girar objeto.",
            color = Secundario,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ControleRotacao(
    eixo: String,
    valor: Float,
    onAlterar: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(eixo, color = Texto, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(
                "${"%.0f".format(valor)}°",
                color = Destaque,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        listOf(-15f, -5f, 5f, 15f).forEach { passo ->
            OutlinedButton(
                onClick = { onAlterar(valor + passo) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(if (passo > 0) "+${passo.toInt()}" else passo.toInt().toString())
            }
        }
    }
}

@Composable
private fun ControleEixo(
    eixo: String,
    valor: Float,
    onAlterar: (Float) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            "$eixo: ${"%.2f".format(valor)} mm",
            color = Texto,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        listOf(
            listOf(-10f, -1f, -0.1f),
            listOf(0.1f, 1f, 10f)
        ).forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                linha.forEach { passo ->
                    OutlinedButton(
                        onClick = { onAlterar(valor + passo) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 5.dp)
                    ) {
                        val rotulo = when (passo) {
                            -0.1f -> "−0,1"
                            0.1f -> "+0,1"
                            else -> if (passo > 0f) "+${passo.toInt()}" else passo.toInt().toString()
                        }
                        Text(rotulo, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun criarMalhaTubo(
    largura: Float = 20f,
    profundidade: Float = 20f,
    diametroFuroMm: Float = 4.4f
): DadosMalha3D {
    val vertices = mutableListOf<Float>()
    val indices = mutableListOf<Int>()

    fun ponto(x: Float, y: Float, z: Float): Int {
        val indice = vertices.size / 3
        vertices.add(x)
        vertices.add(y)
        vertices.add(z)
        return indice
    }

    fun face(a: Int, b: Int, c: Int, d: Int) {
        indices.addAll(listOf(a, b, c, a, c, d))
    }

    val segmentos = 64
    val raioExterno = 1f
    val raioInternoX = (diametroFuroMm / largura).coerceIn(0.01f, 0.98f)
    val raioInternoZ = (diametroFuroMm / profundidade).coerceIn(0.01f, 0.98f)

    for (i in 0 until segmentos) {
        val a1 = (2.0 * Math.PI * i / segmentos).toFloat()
        val a2 = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()
        val c1 = kotlin.math.cos(a1)
        val s1 = kotlin.math.sin(a1)
        val c2 = kotlin.math.cos(a2)
        val s2 = kotlin.math.sin(a2)

        val externoBase1 = ponto(raioExterno * c1, -0.5f, raioExterno * s1)
        val externoTopo1 = ponto(raioExterno * c1, 0.5f, raioExterno * s1)
        val externoTopo2 = ponto(raioExterno * c2, 0.5f, raioExterno * s2)
        val externoBase2 = ponto(raioExterno * c2, -0.5f, raioExterno * s2)
        face(externoBase1, externoTopo1, externoTopo2, externoBase2)

        val internoBase1 = ponto(raioInternoX * c1, -0.5f, raioInternoZ * s1)
        val internoBase2 = ponto(raioInternoX * c2, -0.5f, raioInternoZ * s2)
        val internoTopo2 = ponto(raioInternoX * c2, 0.5f, raioInternoZ * s2)
        val internoTopo1 = ponto(raioInternoX * c1, 0.5f, raioInternoZ * s1)
        face(internoBase1, internoBase2, internoTopo2, internoTopo1)

        val anelTopoExterno1 = ponto(raioExterno * c1, 0.5f, raioExterno * s1)
        val anelTopoInterno1 = ponto(raioInternoX * c1, 0.5f, raioInternoZ * s1)
        val anelTopoInterno2 = ponto(raioInternoX * c2, 0.5f, raioInternoZ * s2)
        val anelTopoExterno2 = ponto(raioExterno * c2, 0.5f, raioExterno * s2)
        face(anelTopoExterno1, anelTopoInterno1, anelTopoInterno2, anelTopoExterno2)

        val anelBaseExterno1 = ponto(raioExterno * c1, -0.5f, raioExterno * s1)
        val anelBaseExterno2 = ponto(raioExterno * c2, -0.5f, raioExterno * s2)
        val anelBaseInterno2 = ponto(raioInternoX * c2, -0.5f, raioInternoZ * s2)
        val anelBaseInterno1 = ponto(raioInternoX * c1, -0.5f, raioInternoZ * s1)
        face(anelBaseExterno1, anelBaseExterno2, anelBaseInterno2, anelBaseInterno1)
    }

    return DadosMalha3D(vertices, indices)
}

@Composable
fun TelaCriacao(
    projetoInicial: Projeto3D?,
    tipoInicial: String?,
    onVoltar: () -> Unit,
    onSalvar: (Projeto3D) -> Unit
) {
    val contexto = LocalContext.current
    var nome by remember(projetoInicial?.id) {
        mutableStateOf(projetoInicial?.nome ?: "Meu projeto")
    }
    var fotoReferenciaUri by remember(projetoInicial?.id) {
        mutableStateOf(projetoInicial?.fotoReferenciaUri)
    }
    val fotosReferencia = remember(projetoInicial?.id) {
        mutableStateListOf<String>().apply {
            val salvas = projetoInicial?.fotosReferenciaUris.orEmpty()
            if (salvas.isNotEmpty()) addAll(salvas)
            else projetoInicial?.fotoReferenciaUri?.let { add(it) }
        }
    }
    val seletorFotos = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                contexto.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            if (uri.toString() !in fotosReferencia) fotosReferencia.add(uri.toString())
        }
        fotoReferenciaUri = fotosReferencia.firstOrNull()
    }

    val pecas = remember(projetoInicial?.id) {
        mutableStateListOf<Peca3D>().apply {
            addAll(projetoInicial?.pecas ?: emptyList())

            if (isEmpty() && tipoInicial != null) {
                add(
                    Peca3D(
                        nome = tipoInicial,
                        tipo = tipoInicial,
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f
                    )
                )
            }
        }
    }

    var selecionadaId by remember(projetoInicial?.id) {
        mutableStateOf(pecas.firstOrNull()?.id)
    }

    var erro by remember { mutableStateOf<String?>(null) }
    var gerandoRelevo by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()
    var filtroPecas by remember { mutableStateOf("") }
    var alinhamentoAlvoId by remember(projetoInicial?.id) {
        mutableStateOf(pecas.firstOrNull { it.id != selecionadaId }?.id)
    }

    val selecionada = pecas.firstOrNull { it.id == selecionadaId }
    val alvoAlinhamento = pecas.firstOrNull { it.id == alinhamentoAlvoId && it.id != selecionadaId }

    fun atualizarPeca(nova: Peca3D) {
        val indice = pecas.indexOfFirst { it.id == nova.id }
        if (indice >= 0) pecas[indice] = nova
    }

    Column(
        Modifier.fillMaxSize()
            .background(Fundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Voltar(onVoltar)

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                if (projetoInicial == null) "COMECE A CONSTRUIR" else "EDIÇÃO DE PROJETO",
                color = Destaque,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                if (projetoInicial == null) "Novo projeto" else "Editar projeto",
                color = Texto,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Adicione peças, ajuste medidas e organize sua montagem em milímetros.",
                color = Secundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        Campo("Nome do projeto", nome, KeyboardType.Text) {
            nome = it
            erro = null
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    "FOTO DE REFERÊNCIA",
                    color = Destaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    "Adicione fotos de vários ângulos para documentar o objeto que deseja modelar. As imagens ficam vinculadas ao projeto.",
                    color = Secundario,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                OutlinedButton(
                    onClick = { seletorFotos.launch(arrayOf("image/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("＋  Adicionar fotos do dispositivo")
                }
                if (fotosReferencia.isNotEmpty()) {
                    Text(
                        "${fotosReferencia.size} foto(s) vinculada(s)",
                        color = Texto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    fotosReferencia.toList().forEachIndexed { indice, uri ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AndroidView(
                                factory = { contextoImagem ->
                                    ImageView(contextoImagem).apply {
                                        scaleType = ImageView.ScaleType.CENTER_CROP
                                        contentDescription = "Foto de referência ${indice + 1}"
                                    }
                                },
                                update = { imagem ->
                                    runCatching { imagem.setImageURI(Uri.parse(uri)) }
                                },
                                modifier = Modifier.size(58.dp)
                            )
                            Text(
                                "Imagem ${indice + 1}",
                                color = Secundario,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                fotosReferencia.remove(uri)
                                fotoReferenciaUri = fotosReferencia.firstOrNull()
                            }) {
                                Text("Remover", color = Laranja)
                            }
                        }
                    }
                }
                if (fotosReferencia.isNotEmpty()) {
                    Button(
                        onClick = {
                            if (pecas.size >= 100) {
                                erro = "O projeto atingiu o limite de 100 peças."
                            } else if (!gerandoRelevo) {
                                gerandoRelevo = true
                                erro = null
                                val uriFoto = fotosReferencia.first()
                                escopo.launch {
                                    val resultado = runCatching {
                                        withContext(Dispatchers.IO) {
                                            val bitmap = decodificarFotoParaRelevo(contexto, Uri.parse(uriFoto))
                                            try {
                                                GeradorRelevoFoto.gerar(bitmap)
                                            } finally {
                                                bitmap.recycle()
                                            }
                                        }
                                    }
                                    resultado.onSuccess { malha ->
                                        val peca = Peca3D(
                                            nome = "Relevo de foto ${pecas.size + 1}",
                                            tipo = "Relevo de foto",
                                            largura = 80f,
                                            profundidade = 5f,
                                            altura = 80f,
                                            malhaPersonalizada = malha
                                        )
                                        pecas.add(peca)
                                        selecionadaId = peca.id
                                        erro = "Relevo 3D criado a partir da primeira foto. Ajuste as dimensões e confira a malha."
                                    }.onFailure { falha ->
                                        erro = "Não foi possível gerar o relevo: ${falha.message ?: "erro desconhecido"}"
                                    }
                                    gerandoRelevo = false
                                }
                            }
                        },
                        enabled = !gerandoRelevo && pecas.size < 100,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Destaque)
                    ) {
                        if (gerandoRelevo) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Fundo
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Gerando relevo...")
                        } else {
                            Text("Criar relevo 3D da primeira foto", color = Fundo, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    "O relevo local cria uma placa 2.5D em tons de altura. Não reconstrói o objeto fotografado por todos os lados nem substitui a futura geração 3D por IA.",
                    color = Secundario,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }

        Text(
            "PEÇAS DO PROJETO  •  ${pecas.size}",
            color = Destaque,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val p = Peca3D(
                        nome = "Cubo ${pecas.size + 1}",
                        tipo = "Cubo",
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f,
                        x = pecas.size * 5f
                    )
                    pecas.add(p)
                    selecionadaId = p.id
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Destaque)
            ) {
                Text("+ Cubo", color = Fundo)
            }

            OutlinedButton(
                onClick = {
                    val p = Peca3D(
                        nome = "Cilindro ${pecas.size + 1}",
                        tipo = "Cilindro",
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f,
                        x = pecas.size * 5f
                    )
                    pecas.add(p)
                    selecionadaId = p.id
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("+ Cilindro")
            }
        }

        OutlinedButton(
            onClick = {
                if (pecas.size >= 100) {
                    erro = "O projeto atingiu o limite de 100 peças."
                } else {
                    val tubo = Peca3D(
                        nome = "Tubo com furo ${pecas.size + 1}",
                        tipo = "Tubo com furo",
                        largura = 20f,
                        profundidade = 20f,
                        altura = 20f,
                        x = pecas.size * 5f,
                        malhaPersonalizada = criarMalhaTubo(),
                        diametroFuroMm = 4.4f
                    )
                    pecas.add(tubo)
                    selecionadaId = tubo.id
                    erro = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Tubo com furo central")
        }

        Campo("Buscar peça por nome ou tipo", filtroPecas, KeyboardType.Text) {
            filtroPecas = it
        }

        if (pecas.isEmpty()) {
            Text("Adicione um cubo ou cilindro para começar.", color = Secundario)
        } else if (pecas.none {
                it.nome.contains(filtroPecas.trim(), ignoreCase = true) ||
                    it.tipo.contains(filtroPecas.trim(), ignoreCase = true)
            }) {
            Text("Nenhuma peça encontrada para essa busca.", color = Secundario)
        } else if (filtroPecas.isNotBlank()) {
            Text(
                "${pecas.count {
                    it.nome.contains(filtroPecas.trim(), ignoreCase = true) ||
                        it.tipo.contains(filtroPecas.trim(), ignoreCase = true)
                }} resultado(s) de ${pecas.size} peças",
                color = Secundario,
                fontSize = 11.sp
            )
        }

        pecas.mapIndexed { indice, peca -> indice to peca }
            .filter { (_, peca) ->
                filtroPecas.isBlank() ||
                    peca.nome.contains(filtroPecas.trim(), ignoreCase = true) ||
                    peca.tipo.contains(filtroPecas.trim(), ignoreCase = true)
            }
            .forEach { (indice, peca) ->
            val estaSelecionada = peca.id == selecionadaId
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    selecionadaId = peca.id
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (estaSelecionada) {
                        Color(0xFF20445A)
                    } else {
                        Cartao
                    }
                ),
                border = if (estaSelecionada) {
                    androidx.compose.foundation.BorderStroke(1.dp, Destaque.copy(alpha = 0.75f))
                } else null,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                "${indice + 1}.",
                                color = Destaque,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                peca.nome,
                                color = Texto,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (estaSelecionada) {
                                Text(
                                    "EM EDIÇÃO",
                                    color = Destaque,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Text(
                            "${peca.tipo}  •  ${peca.largura} × ${peca.profundidade} × ${peca.altura} mm",
                            color = Secundario,
                            fontSize = 11.sp
                        )
                        Text(
                            "Posição: X ${peca.x}  Y ${peca.y}  Z ${peca.z} mm",
                            color = Secundario.copy(alpha = 0.82f),
                            fontSize = 10.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        TextButton(
                            onClick = {
                                if (indice > 0) {
                                    val item = pecas.removeAt(indice)
                                    pecas.add(indice - 1, item)
                                }
                            },
                            enabled = indice > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("↑", color = if (indice > 0) Destaque else Secundario)
                        }
                        TextButton(
                            onClick = {
                                if (indice < pecas.lastIndex) {
                                    val item = pecas.removeAt(indice)
                                    pecas.add(indice + 1, item)
                                }
                            },
                            enabled = indice < pecas.lastIndex,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("↓", color = if (indice < pecas.lastIndex) Destaque else Secundario)
                        }

                        TextButton(
                            onClick = {
                                if (pecas.size < 100) {
                                    val nomeBase = "${peca.nome} (cópia)"
                                    var nomeCopia = nomeBase
                                    var numeroCopia = 2
                                    while (pecas.any { it.nome.equals(nomeCopia, ignoreCase = true) }) {
                                        nomeCopia = "$nomeBase $numeroCopia"
                                        numeroCopia++
                                    }

                                    val copia = peca.copy(
                                        id = UUID.randomUUID().toString(),
                                        nome = nomeCopia,
                                        x = peca.x + maxOf(5f, peca.largura * 0.6f)
                                    )
                                    pecas.add(indice + 1, copia)
                                    selecionadaId = copia.id
                                }
                            },
                            enabled = pecas.size < 100,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("Duplicar", color = if (pecas.size < 100) Destaque else Secundario, fontSize = 10.sp)
                        }
                    }

                    TextButton(
                        onClick = {
                            pecas.removeAll { it.id == peca.id }
                            if (selecionadaId == peca.id) {
                                selecionadaId = pecas.firstOrNull()?.id
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Text("Excluir", color = Laranja, fontSize = 11.sp)
                    }
                }
            }
        }

        if (selecionada != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cartao),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "PAINEL DE EDIÇÃO",
                                color = Destaque,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                selecionada.nome,
                                color = Texto,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            selecionada.tipo.uppercase(),
                            color = Laranja,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Divider(color = Secundario.copy(alpha = 0.3f))

            Text(
                "EDITAR PEÇA: ${selecionada.nome}",
                color = Destaque,
                fontWeight = FontWeight.Bold
            )

            Campo("Nome da peça", selecionada.nome, KeyboardType.Text) {
                atualizarPeca(selecionada.copy(nome = it))
            }

            Text("Dimensões (mm)", color = Texto, fontWeight = FontWeight.Medium)

            Campo("Largura", selecionada.largura.toString()) {
                it.numero()?.takeIf { v ->
                    v > 0f && (selecionada.tipo != "Tubo com furo" || v >= 0.5264f)
                }?.let { v ->
                    val novoDiametro = if (selecionada.tipo == "Tubo com furo") {
                        minOf(selecionada.diametroFuroMm, minOf(v, selecionada.profundidade) * 0.95f)
                    } else selecionada.diametroFuroMm
                    val malha = if (selecionada.tipo == "Tubo com furo") {
                        criarMalhaTubo(v, selecionada.profundidade, novoDiametro)
                    } else selecionada.malhaPersonalizada
                    atualizarPeca(
                        selecionada.copy(
                            largura = v,
                            diametroFuroMm = novoDiametro,
                            malhaPersonalizada = malha
                        )
                    )
                }
            }

            Campo("Profundidade", selecionada.profundidade.toString()) {
                it.numero()?.takeIf { v ->
                    v > 0f && (selecionada.tipo != "Tubo com furo" || v >= 0.5264f)
                }?.let { v ->
                    val novoDiametro = if (selecionada.tipo == "Tubo com furo") {
                        minOf(selecionada.diametroFuroMm, minOf(selecionada.largura, v) * 0.95f)
                    } else selecionada.diametroFuroMm
                    val malha = if (selecionada.tipo == "Tubo com furo") {
                        criarMalhaTubo(selecionada.largura, v, novoDiametro)
                    } else selecionada.malhaPersonalizada
                    atualizarPeca(
                        selecionada.copy(
                            profundidade = v,
                            diametroFuroMm = novoDiametro,
                            malhaPersonalizada = malha
                        )
                    )
                }
            }

            Campo("Altura", selecionada.altura.toString()) {
                it.numero()?.takeIf { v -> v > 0f }?.let { v ->
                    atualizarPeca(selecionada.copy(altura = v))
                }
            }

            if (selecionada.tipo == "Tubo com furo") {
                Campo("Diâmetro interno do furo (mm)", selecionada.diametroFuroMm.toString()) {
                    it.numero()?.let { v ->
                        val limite = minOf(selecionada.largura, selecionada.profundidade) * 0.95f
                        if (v >= 0.5f && v < limite) {
                            atualizarPeca(
                                selecionada.copy(
                                    diametroFuroMm = v,
                                    malhaPersonalizada = criarMalhaTubo(
                                        selecionada.largura,
                                        selecionada.profundidade,
                                        v
                                    )
                                )
                            )
                            erro = null
                        } else {
                            erro = "O furo deve ter pelo menos 0,5 mm e ser menor que ${"%.1f".format(limite)} mm."
                        }
                    }
                }
                Text("O diâmetro é mantido em milímetros mesmo quando você altera a largura ou a profundidade.", color = Secundario, fontSize = 12.sp)
            }

            Text("Posição no projeto (mm)", color = Texto, fontWeight = FontWeight.Medium)

            Campo("Posição X", selecionada.x.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(x = v))
                }
            }

            Campo("Posição Y", selecionada.y.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(y = v))
                }
            }

            Campo("Posição Z", selecionada.z.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(z = v))
                }
            }

            Text("Ajuste rápido de posição", color = Texto, fontWeight = FontWeight.Medium)
            Text(
                "Use os botões para mover a peça em milímetros.",
                color = Secundario,
                fontSize = 12.sp
            )
            ControleEixo("Eixo X", selecionada.x) { novoValor ->
                atualizarPeca(selecionada.copy(x = novoValor))
            }
            ControleEixo("Eixo Y", selecionada.y) { novoValor ->
                atualizarPeca(selecionada.copy(y = novoValor))
            }
            ControleEixo("Eixo Z", selecionada.z) { novoValor ->
                atualizarPeca(selecionada.copy(z = novoValor))
            }

            if (pecas.size > 1) {
                Spacer(Modifier.height(8.dp))
                Divider(color = Secundario.copy(alpha = 0.22f))
                Text("ALINHAMENTO ENTRE PEÇAS", color = Destaque, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                Text(
                    "Escolha uma peça de referência. O alinhamento ajusta a posição da peça selecionada sem alterar tamanho ou rotação.",
                    color = Secundario,
                    fontSize = 12.sp
                )
                pecas.filter { it.id != selecionada.id }.forEach { referencia ->
                    OutlinedButton(
                        onClick = { alinhamentoAlvoId = referencia.id },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (alinhamentoAlvoId == referencia.id) Destaque.copy(alpha = 0.16f) else Color.Transparent
                        )
                    ) {
                        Text(
                            if (alinhamentoAlvoId == referencia.id) "✓ ${referencia.nome} (referência)" else "Usar ${referencia.nome} como referência",
                            color = if (alinhamentoAlvoId == referencia.id) Destaque else Texto,
                            fontSize = 12.sp
                        )
                    }
                }

                if (alvoAlinhamento != null) {
                    Text("Alinhar eixo X (esquerda / centro / direita)", color = Texto, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Esquerda" to -1f, "Centro" to 0f, "Direita" to 1f).forEach { (rotulo, lado) ->
                            OutlinedButton(
                                onClick = {
                                    val novaPosicao = alvoAlinhamento.x + lado * (alvoAlinhamento.largura - selecionada.largura) / 2f
                                    atualizarPeca(selecionada.copy(x = novaPosicao))
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                            ) { Text(rotulo, fontSize = 10.sp, color = Texto) }
                        }
                    }

                    Text("Alinhar eixo Y (base / centro / topo)", color = Texto, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Base" to -1f, "Centro" to 0f, "Topo" to 1f).forEach { (rotulo, lado) ->
                            OutlinedButton(
                                onClick = {
                                    val novaPosicao = alvoAlinhamento.y + lado * (alvoAlinhamento.altura - selecionada.altura) / 2f
                                    atualizarPeca(selecionada.copy(y = novaPosicao))
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                            ) { Text(rotulo, fontSize = 10.sp, color = Texto) }
                        }
                    }

                    Text("Alinhar eixo Z (frente / centro / trás)", color = Texto, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Frente" to -1f, "Centro" to 0f, "Trás" to 1f).forEach { (rotulo, lado) ->
                            OutlinedButton(
                                onClick = {
                                    val novaPosicao = alvoAlinhamento.z + lado * (alvoAlinhamento.profundidade - selecionada.profundidade) / 2f
                                    atualizarPeca(selecionada.copy(z = novaPosicao))
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                            ) { Text(rotulo, fontSize = 10.sp, color = Texto) }
                        }
                    }
                    Text(
                        "Alinhamento calculado pelas dimensões nominais das peças. A rotação e a malha esculpida não são usadas para calcular as faces.",
                        color = Secundario,
                        fontSize = 10.sp
                    )
                }
            }

            Text("Rotação (graus)", color = Texto, fontWeight = FontWeight.Medium)

            Campo("Rotação X", selecionada.rotacaoX.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(rotacaoX = v))
                }
            }

            Campo("Rotação Y", selecionada.rotacaoY.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(rotacaoY = v))
                }
            }

            Campo("Rotação Z", selecionada.rotacaoZ.toString()) {
                it.numero()?.let { v ->
                    atualizarPeca(selecionada.copy(rotacaoZ = v))
                }
            }

            Text(
                "Ajuste rápido de rotação",
                color = Texto,
                fontWeight = FontWeight.Medium
            )
            Text(
                "Gire a peça em passos de 5 ou 15 graus.",
                color = Secundario,
                fontSize = 12.sp
            )
            ControleRotacao("Eixo X", selecionada.rotacaoX) { valor ->
                atualizarPeca(selecionada.copy(rotacaoX = valor))
            }
            ControleRotacao("Eixo Y", selecionada.rotacaoY) { valor ->
                atualizarPeca(selecionada.copy(rotacaoY = valor))
            }
            ControleRotacao("Eixo Z", selecionada.rotacaoZ) { valor ->
                atualizarPeca(selecionada.copy(rotacaoZ = valor))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (pecas.size >= 100) {
                            erro = "O projeto atingiu o limite de 100 peças."
                        } else {
                            val copia = selecionada.copy(
                                id = UUID.randomUUID().toString(),
                                nome = "${selecionada.nome} (cópia)",
                                x = selecionada.x + 10f
                            )
                            pecas.add(copia)
                            selecionadaId = copia.id
                            erro = null
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Duplicar peça")
                }

                OutlinedButton(
                    onClick = {
                        atualizarPeca(
                            selecionada.copy(x = 0f, y = 0f, z = 0f)
                        )
                        erro = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Centralizar")
                }
            }
                }
            }
        }

        erro?.let {
            Text(it, color = Color(0xFFFF7777))
        }

        Button(
            onClick = {
                erro = when {
                    nome.isBlank() -> "Informe o nome do projeto."
                    pecas.size > 100 -> "O projeto pode ter no máximo 100 peças."
                    pecas.isEmpty() -> "Adicione pelo menos uma peça."
                    pecas.any { it.nome.isBlank() } -> "Todas as peças precisam ter um nome."
                    pecas.any {
                        it.largura <= 0f || it.profundidade <= 0f || it.altura <= 0f
                    } -> "As dimensões devem ser maiores que zero."
                    pecas.any {
                        maxOf(it.largura, it.profundidade, it.altura) > 500f
                    } -> "Cada dimensão deve ter no máximo 500 mm."
                    else -> null
                }

                if (erro == null) {
                    onSalvar(
                        Projeto3D(
                            id = projetoInicial?.id ?: UUID.randomUUID().toString(),
                            nome = nome.trim(),
                            pecas = pecas.toList(),
                            fotoReferenciaUri = fotosReferencia.firstOrNull(),
                            fotosReferenciaUris = fotosReferencia.toList()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Destaque)
        ) {
            Text("Salvar projeto e visualizar", color = Fundo)
        }
    }
}

private fun decodificarFotoParaRelevo(contexto: Context, uri: Uri): android.graphics.Bitmap {
    val opcoesLimites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val fluxoLimites = contexto.contentResolver.openInputStream(uri)
        ?: error("Não foi possível ler a foto selecionada.")
    fluxoLimites.use { BitmapFactory.decodeStream(it, null, opcoesLimites) }
    if (opcoesLimites.outWidth <= 0 || opcoesLimites.outHeight <= 0) {
        error("O arquivo selecionado não contém uma imagem válida.")
    }

    var amostra = 1
    while (opcoesLimites.outWidth / amostra > 1200 || opcoesLimites.outHeight / amostra > 1200) {
        amostra *= 2
    }
    val opcoes = BitmapFactory.Options().apply {
        inSampleSize = amostra
        inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
    }
    return contexto.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opcoes)
    } ?: error("O formato da imagem não pôde ser decodificado.")
}

private fun String.numero(): Float? =
    replace(',', '.').toFloatOrNull()

@Composable
fun TelaVisualizacao(
    projeto: Projeto3D,
    onVoltar: () -> Unit,
    onEditar: () -> Unit,
    onEditarEscultura: (String) -> Unit
) {
    val contexto = LocalContext.current
    var mensagem by remember { mutableStateOf<String?>(null) }
    var mostrarAssistenteImpressao by remember(projeto.id) { mutableStateOf(false) }
    val pecaEsculpida = projeto.pecas.firstOrNull {
        it.malhaPersonalizada?.validar() == true
    }

    val exportadorObj = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("model/obj")
    ) { uri ->
        if (uri == null) {
            mensagem = "Exportação OBJ cancelada."
        } else {
            mensagem = runCatching {
                val stream = contexto.contentResolver.openOutputStream(uri)
                    ?: error("Não foi possível abrir o arquivo.")
                stream.bufferedWriter(Charsets.UTF_8).use { it.write(gerarObj(projeto)) }
                "Arquivo OBJ exportado com sucesso."
            }.getOrElse { "Falha ao exportar OBJ: ${it.message}" }
        }
    }

    val exportador = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("model/stl")
    ) { uri ->
        if (uri == null) {
            mensagem = "Exportação cancelada."
        } else {
            mensagem = runCatching {
                val stream = contexto.contentResolver.openOutputStream(uri)
                    ?: error("Não foi possível abrir o arquivo.")
                stream.bufferedWriter(Charsets.UTF_8).use {
                    it.write(gerarStlAscii(projeto))
                }
                "Arquivo STL exportado com sucesso."
            }.getOrElse {
                "Falha ao exportar: ${it.message}"
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Fundo).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Voltar(onVoltar)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("VISUALIZAÇÃO DO PROJETO", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(projeto.nome, color = Texto, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Confira sua montagem antes de exportar.", color = Secundario, fontSize = 13.sp)
            if (!projeto.fotoReferenciaUri.isNullOrBlank() || projeto.fotosReferenciaUris.isNotEmpty()) {
                Text(
                    "✓ ${(projeto.fotosReferenciaUris.ifEmpty { listOfNotNull(projeto.fotoReferenciaUri) }).size} foto(s) de referência anexada(s)",
                    color = Destaque,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Box(
            Modifier.fillMaxWidth().weight(1f)
                .background(Color(0xFF0C1724), RoundedCornerShape(24.dp))
                .padding(1.dp)
        ) {
            AndroidView(
                factory = { Visualizador3D(it).apply { definirProjeto(projeto) } },
                update = { it.definirProjeto(projeto) },
                modifier = Modifier.fillMaxSize()
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("MONTAGEM", color = Secundario, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("${projeto.pecas.size} peça(s)", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Text("STL • 3D", color = Destaque, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text("Arraste para girar. Use dois dedos para aproximar ou afastar.", color = Secundario, fontSize = 11.sp)

        if (pecaEsculpida != null) {
            OutlinedButton(
                onClick = { onEditarEscultura(pecaEsculpida.id) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Continuar esculpindo")
            }
        }

        OutlinedButton(
            onClick = { mostrarAssistenteImpressao = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("✦  Preparar impressão")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedButton(
                onClick = onEditar,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("Editar")
            }
            OutlinedButton(
                onClick = {
                    val nome = projeto.nome.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "projeto_3d" }
                    exportadorObj.launch("$nome.obj")
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("Exportar OBJ")
            }
            Button(
                onClick = {
                    val nome = projeto.nome.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "projeto_3d" }
                    exportador.launch("$nome.stl")
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Destaque)
            ) {
                Text("Exportar STL", color = Fundo, fontWeight = FontWeight.Bold)
            }
        }
        mensagem?.let { Text(it, color = Destaque, fontSize = 12.sp) }
    }

    if (mostrarAssistenteImpressao) {
        AssistenteImpressaoDialog(
            projeto = projeto,
            onFechar = { mostrarAssistenteImpressao = false }
        )
    }
}

@Composable
fun TelaModelos(
    onVoltar: () -> Unit,
    onEscolher: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Fundo).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Voltar(onVoltar)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("BIBLIOTECA DE FORMAS", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Modelos básicos", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("Escolha uma base para começar a construir sua peça.", color = Secundario, fontSize = 13.sp, lineHeight = 19.sp)
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { onEscolher("Cubo") },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(Modifier.size(62.dp).background(Color(0xFF234052), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Text("▧", color = Destaque, fontSize = 34.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cubo", color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Base para blocos, suportes e peças retas.", color = Secundario, fontSize = 12.sp, lineHeight = 17.sp)
                    Text("CRIAR MODELO  →", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { onEscolher("Cilindro") },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Cartao)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(Modifier.size(62.dp).background(Color(0xFF3A3028), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Text("◉", color = Laranja, fontSize = 34.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cilindro", color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Ideal para eixos, colunas e componentes circulares.", color = Secundario, fontSize = 12.sp, lineHeight = 17.sp)
                    Text("CRIAR MODELO  →", color = Laranja, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF172535))
        ) {
            Text(
                "Dica: depois de criar a forma, você poderá ajustar as dimensões em milímetros e adicionar outras peças ao projeto.",
                Modifier.padding(16.dp),
                color = Secundario,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun TelaCriacoes(
    projetos: List<Projeto3D>,
    onVoltar: () -> Unit,
    onAbrir: (Projeto3D) -> Unit,
    onEditar: (Projeto3D) -> Unit,
    onExcluir: (Projeto3D) -> Unit
) {
    var excluir by remember { mutableStateOf<Projeto3D?>(null) }

    Column(
        Modifier.fillMaxSize().background(Fundo).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Voltar(onVoltar)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("SUA BIBLIOTECA", color = Destaque, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Minhas criações", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("${projetos.size} projeto(s) salvo(s) neste aparelho.", color = Secundario, fontSize = 13.sp)
        }

        if (projetos.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Cartao)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("◇", color = Destaque, fontSize = 38.sp)
                    Text("Sua bancada está vazia", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Quando você salvar um projeto, ele aparecerá aqui para abrir, editar ou excluir.", color = Secundario, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }

        projetos.forEachIndexed { indice, projeto ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Cartao)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.size(46.dp).background(Color(0xFF234052), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("3D", color = Destaque, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(projeto.nome, color = Texto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("PROJETO ${indice + 1}  •  ${projeto.pecas.size} peça(s)", color = Secundario, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                        }
                    }
                    Divider(color = Secundario.copy(alpha = 0.16f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { onAbrir(projeto) }) {
                            Text("Visualizar", color = Destaque, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = { onEditar(projeto) }) {
                            Text("Editar", color = Texto, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { excluir = projeto }) {
                            Text("Excluir", color = Laranja, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    excluir?.let { p ->
        AlertDialog(
            onDismissRequest = { excluir = null },
            title = { Text("Excluir projeto?") },
            text = { Text("O projeto \"${p.nome}\" será removido do aparelho.") },
            confirmButton = {
                TextButton(onClick = {
                    onExcluir(p)
                    excluir = null
                }) {
                    Text("Excluir", color = Laranja)
                }
            },
            dismissButton = {
                TextButton(onClick = { excluir = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private const val PREFS = "impressiona3d_projetos"
private const val CHAVE = "lista_projetos"

private fun carregarProjetos(contexto: Context): List<Projeto3D> {
    val texto = contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(CHAVE, null) ?: return emptyList()

    return runCatching {
        val array = JSONArray(texto)

        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val pecasJson = item.optJSONArray("pecas")
                val pecas = mutableListOf<Peca3D>()

                if (pecasJson != null) {
                    for (j in 0 until pecasJson.length()) {
                        val p = pecasJson.optJSONObject(j) ?: continue

                        pecas.add(
                            Peca3D(
                                id = p.optString("id").ifBlank {
                                    UUID.randomUUID().toString()
                                },
                                nome = p.optString("nome", "Peça"),
                                tipo = p.optString("tipo", "Cubo"),
                                largura = p.optDouble("largura", 20.0).toFloat(),
                                profundidade = p.optDouble("profundidade", 20.0).toFloat(),
                                altura = p.optDouble("altura", 20.0).toFloat(),
                                x = p.optDouble("x", 0.0).toFloat(),
                                y = p.optDouble("y", 0.0).toFloat(),
                                z = p.optDouble("z", 0.0).toFloat(),
                                rotacaoX = p.optDouble("rotacaoX", 0.0).toFloat(),
                                rotacaoY = p.optDouble("rotacaoY", 0.0).toFloat(),
                                rotacaoZ = p.optDouble("rotacaoZ", 0.0).toFloat(),
                                diametroFuroMm = p.optDouble("diametroFuroMm", 4.4).toFloat(),
                                malhaPersonalizada = p.optJSONObject("malhaPersonalizada")?.let { malhaJson ->
                                    val verticesJson = malhaJson.optJSONArray("vertices")
                                    val indicesJson = malhaJson.optJSONArray("indices")
                                    if (verticesJson == null || indicesJson == null) null else {
                                        val vertices = buildList {
                                            for (k in 0 until verticesJson.length()) add(verticesJson.optDouble(k).toFloat())
                                        }
                                        val indices = buildList {
                                            for (k in 0 until indicesJson.length()) add(indicesJson.optInt(k))
                                        }
                                        DadosMalha3D(vertices, indices).takeIf { it.validar() }
                                    }
                                }
                            )
                        )
                    }
                } else {
                    val largura = item.optDouble("largura", 20.0).toFloat()
                    val profundidade = item.optDouble("profundidade", 20.0).toFloat()
                    val altura = item.optDouble("altura", 20.0).toFloat()

                    pecas.add(
                        Peca3D(
                            nome = item.optString("tipo", "Cubo"),
                            tipo = item.optString("tipo", "Cubo"),
                            largura = largura,
                            profundidade = profundidade,
                            altura = altura
                        )
                    )
                }

                if (pecas.isNotEmpty()) {
                    add(
                        Projeto3D(
                            item.optString("id").ifBlank {
                                UUID.randomUUID().toString()
                            },
                            item.optString("nome", "Meu projeto"),
                            pecas,
                            item.optString("fotoReferenciaUri").takeIf {
                                it.isNotBlank() && it != "null"
                            },
                            item.optJSONArray("fotosReferenciaUris")?.let { fotos ->
                                buildList {
                                    for (indice in 0 until fotos.length()) {
                                        fotos.optString(indice).takeIf { it.isNotBlank() && it != "null" }?.let(::add)
                                    }
                                }
                            }.orEmpty()
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}

private fun salvarProjetos(
    contexto: Context,
    projetos: List<Projeto3D>
) {
    val array = JSONArray()

    projetos.forEach { projeto ->
        val pecasJson = JSONArray()

        projeto.pecas.forEach { p ->
            pecasJson.put(
                JSONObject()
                    .put("id", p.id)
                    .put("nome", p.nome)
                    .put("tipo", p.tipo)
                    .put("largura", p.largura)
                    .put("profundidade", p.profundidade)
                    .put("altura", p.altura)
                    .put("x", p.x)
                    .put("y", p.y)
                    .put("z", p.z)
                    .put("rotacaoX", p.rotacaoX)
                    .put("rotacaoY", p.rotacaoY)
                    .put("rotacaoZ", p.rotacaoZ)
                    .put("diametroFuroMm", p.diametroFuroMm)
                    .put("malhaPersonalizada", p.malhaPersonalizada?.let { malha ->
                        JSONObject()
                            .put("vertices", JSONArray(malha.vertices))
                            .put("indices", JSONArray(malha.indices))
                    })
            )
        }

        array.put(
            JSONObject()
                .put("id", projeto.id)
                .put("nome", projeto.nome)
                .put("fotoReferenciaUri", projeto.fotoReferenciaUri)
                .put("fotosReferenciaUris", JSONArray(projeto.fotosReferenciaUris))
                .put("pecas", pecasJson)
        )
    }

    contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(CHAVE, array.toString())
        .apply()
}

@Composable
private fun TelaPrincipal() {
    val contexto = LocalContext.current

    var tela by remember { mutableStateOf("inicio") }
    var retornoCriacao by remember { mutableStateOf("inicio") }
    var retornoVisualizacao by remember { mutableStateOf("inicio") }
    var projetoAtual by remember { mutableStateOf<Projeto3D?>(null) }
    var projetoEdicao by remember { mutableStateOf<Projeto3D?>(null) }
    var projetoEscultura by remember { mutableStateOf<Projeto3D?>(null) }
    var pecaEsculturaId by remember { mutableStateOf<String?>(null) }
    var tipoInicial by remember { mutableStateOf<String?>(null) }

    val projetos = remember(contexto) {
        mutableStateListOf<Projeto3D>().apply {
            addAll(carregarProjetos(contexto))
        }
    }

    fun salvar(p: Projeto3D) {
        val i = projetos.indexOfFirst { it.id == p.id }

        if (i >= 0) {
            projetos[i] = p
        } else {
            projetos.add(p)
        }

        salvarProjetos(contexto, projetos)
    }

    val voltar: () -> Unit = {
        when (tela) {
            "criacao" -> {
                tela = retornoCriacao
                projetoEdicao = null
                tipoInicial = null
            }

            "visualizacao" -> tela = retornoVisualizacao
            "modelos", "criacoes" -> tela = "inicio"
            "escultura" -> tela = if (projetoEscultura != null) {
                "visualizacao"
            } else {
                "inicio"
            }
            else -> tela = "inicio"
        }
    }

    BackHandler(enabled = tela != "inicio") {
        voltar()
    }

    Surface(Modifier.fillMaxSize(), color = Fundo) {
        when (tela) {
            "inicio" -> TelaInicial(
                onNovoProjeto = {
                    projetoEdicao = null
                    tipoInicial = null
                    retornoCriacao = "inicio"
                    tela = "criacao"
                },
                onModelos = {
                    tela = "modelos"
                },
                onCriacoes = {
                    tela = "criacoes"
                },
                onEscultura = {
                    projetoEscultura = null
                    pecaEsculturaId = null
                    tela = "escultura"
                }
            )

            "escultura" -> TelaEscultura(
                projetoInicial = projetoEscultura,
                pecaInicialId = pecaEsculturaId,
                onVoltar = voltar,
                onSalvar = { nome, malha ->
                    val projetoBase = projetoEscultura
                    val projeto = if (projetoBase != null && pecaEsculturaId != null) {
                        projetoBase.copy(
                            pecas = projetoBase.pecas.map { peca ->
                                if (peca.id == pecaEsculturaId) {
                                    peca.copy(
                                        nome = nome,
                                        malhaPersonalizada = malha
                                    )
                                } else {
                                    peca
                                }
                            }
                        )
                    } else {
                        val peca = Peca3D(
                            nome = nome,
                            tipo = "Escultura",
                            largura = 20f,
                            profundidade = 20f,
                            altura = 20f,
                            malhaPersonalizada = malha
                        )
                        Projeto3D(
                            nome = nome,
                            pecas = listOf(peca)
                        )
                    }

                    salvar(projeto)
                    projetoAtual = projeto
                    retornoVisualizacao = if (projetoBase != null) {
                        "visualizacao"
                    } else {
                        "criacoes"
                    }
                    projetoEscultura = null
                    pecaEsculturaId = null
                    tela = "visualizacao"
                }
            )

            "criacao" -> TelaCriacao(
                projetoEdicao,
                tipoInicial,
                onVoltar = voltar
            ) { p ->
                salvar(p)
                projetoAtual = p
                projetoEdicao = null
                retornoVisualizacao = retornoCriacao
                tela = "visualizacao"
            }

            "visualizacao" -> projetoAtual?.let { p ->
                TelaVisualizacao(
                    projeto = p,
                    onVoltar = voltar,
                    onEditar = {
                        projetoEdicao = p
                        retornoCriacao = "visualizacao"
                        tela = "criacao"
                    },
                    onEditarEscultura = { pecaId ->
                        projetoEscultura = p
                        pecaEsculturaId = pecaId
                        tela = "escultura"
                    }
                )
            } ?: TelaInicial(
                { tela = "criacao" },
                { tela = "modelos" },
                { tela = "criacoes" },
                { tela = "escultura" }
            )

            "modelos" -> TelaModelos({ tela = "inicio" }) { tipo ->
                projetoEdicao = null
                tipoInicial = tipo
                retornoCriacao = "modelos"
                tela = "criacao"
            }

            "criacoes" -> TelaCriacoes(
                projetos,
                { tela = "inicio" },
                onAbrir = {
                    projetoAtual = it
                    retornoVisualizacao = "criacoes"
                    tela = "visualizacao"
                },
                onEditar = {
                    projetoEdicao = it
                    tipoInicial = null
                    retornoCriacao = "criacoes"
                    tela = "criacao"
                },
                onExcluir = {
                    projetos.removeAll { p -> p.id == it.id }
                    salvarProjetos(contexto, projetos)

                    if (projetoAtual?.id == it.id) {
                        projetoAtual = null
                    }
                }
            )
        }
    }
}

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

/* EXPORTAÇÃO STL DA MONTAGEM COMPLETA */

private data class Vetor3(
    val x: Float,
    val y: Float,
    val z: Float
)

private data class Triangulo3D(
    val a: Vetor3,
    val b: Vetor3,
    val c: Vetor3
)

private fun transformarPonto(
    p: Vetor3,
    peca: Peca3D
): Vetor3 {
    val rx = Math.toRadians(peca.rotacaoX.toDouble())
    val ry = Math.toRadians(peca.rotacaoY.toDouble())
    val rz = Math.toRadians(peca.rotacaoZ.toDouble())

    val y1 = p.y * cos(rx).toFloat() - p.z * sin(rx).toFloat()
    val z1 = p.y * sin(rx).toFloat() + p.z * cos(rx).toFloat()

    val x2 = p.x * cos(ry).toFloat() + z1 * sin(ry).toFloat()
    val z2 = -p.x * sin(ry).toFloat() + z1 * cos(ry).toFloat()

    val x3 = x2 * cos(rz).toFloat() - y1 * sin(rz).toFloat()
    val y3 = x2 * sin(rz).toFloat() + y1 * cos(rz).toFloat()

    return Vetor3(
        x3 + peca.x,
        y3 + peca.y,
        z2 + peca.z
    )
}

private fun triangulosDaPeca(peca: Peca3D): List<Triangulo3D> {
    val resultado = mutableListOf<Triangulo3D>()

    val x = peca.largura / 2f
    val y = peca.altura / 2f
    val z = peca.profundidade / 2f

    fun face(a: Vetor3, b: Vetor3, c: Vetor3, d: Vetor3) {
        resultado.add(Triangulo3D(a, b, c))
        resultado.add(Triangulo3D(a, c, d))
    }

    val malha = peca.malhaPersonalizada
    if (malha != null && malha.validar()) {
        fun ponto(indice: Int): Vetor3 {
            val offset = indice * 3
            return Vetor3(
                malha.vertices[offset] * peca.largura / 2f,
                malha.vertices[offset + 1] * peca.altura / 2f,
                malha.vertices[offset + 2] * peca.profundidade / 2f
            )
        }
        for (i in malha.indices.indices step 3) {
            resultado.add(
                Triangulo3D(
                    transformarPonto(ponto(malha.indices[i]), peca),
                    transformarPonto(ponto(malha.indices[i + 1]), peca),
                    transformarPonto(ponto(malha.indices[i + 2]), peca)
                )
            )
        }
    } else if (peca.tipo == "Cilindro") {
        val segmentos = 64
        val topo = Vetor3(0f, y, 0f)
        val base = Vetor3(0f, -y, 0f)

        for (i in 0 until segmentos) {
            val a1 = (2.0 * Math.PI * i / segmentos).toFloat()
            val a2 = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()

            val b1 = Vetor3(x * cos(a1), -y, z * sin(a1))
            val b2 = Vetor3(x * cos(a2), -y, z * sin(a2))
            val t1 = Vetor3(x * cos(a1), y, z * sin(a1))
            val t2 = Vetor3(x * cos(a2), y, z * sin(a2))

            resultado.add(Triangulo3D(b1, t1, t2))
            resultado.add(Triangulo3D(b1, t2, b2))
            resultado.add(Triangulo3D(topo, t2, t1))
            resultado.add(Triangulo3D(base, b1, b2))
        }
    } else {
        face(
            Vetor3(-x, -y, z),
            Vetor3(x, -y, z),
            Vetor3(x, y, z),
            Vetor3(-x, y, z)
        )

        face(
            Vetor3(x, -y, -z),
            Vetor3(-x, -y, -z),
            Vetor3(-x, y, -z),
            Vetor3(x, y, -z)
        )

        face(
            Vetor3(x, -y, z),
            Vetor3(x, -y, -z),
            Vetor3(x, y, -z),
            Vetor3(x, y, z)
        )

        face(
            Vetor3(-x, -y, -z),
            Vetor3(-x, -y, z),
            Vetor3(-x, y, z),
            Vetor3(-x, y, -z)
        )

        face(
            Vetor3(-x, y, z),
            Vetor3(x, y, z),
            Vetor3(x, y, -z),
            Vetor3(-x, y, -z)
        )

        face(
            Vetor3(-x, -y, -z),
            Vetor3(x, -y, -z),
            Vetor3(x, -y, z),
            Vetor3(-x, -y, z)
        )
    }

    return resultado.map {
        Triangulo3D(
            transformarPonto(it.a, peca),
            transformarPonto(it.b, peca),
            transformarPonto(it.c, peca)
        )
    }
}

private fun gerarObj(projeto: Projeto3D): String {
    fun Float.objFormato(): String = String.format(Locale.US, "%.6f", this)
    return buildString {
        appendLine("# Impressiona 3D")
        appendLine("# Projeto: ${projeto.nome.replace(Regex("[\\r\\n]"), " ")}")
        var indiceGlobal = 1
        projeto.pecas.forEach { peca ->
            appendLine("o ${peca.nome.replace(Regex("[^A-Za-z0-9_-]"), "_")}")
            triangulosDaPeca(peca).forEach { triangulo ->
                appendLine("v ${triangulo.a.x.objFormato()} ${triangulo.a.y.objFormato()} ${triangulo.a.z.objFormato()}")
                appendLine("v ${triangulo.b.x.objFormato()} ${triangulo.b.y.objFormato()} ${triangulo.b.z.objFormato()}")
                appendLine("v ${triangulo.c.x.objFormato()} ${triangulo.c.y.objFormato()} ${triangulo.c.z.objFormato()}")
                appendLine("f $indiceGlobal ${indiceGlobal + 1} ${indiceGlobal + 2}")
                indiceGlobal += 3
            }
        }
    }
}

private fun gerarStlAscii(projeto: Projeto3D): String {
    val nome = projeto.nome
        .replace(Regex("[^A-Za-z0-9_-]"), "_")
        .ifBlank { "projeto_3d" }

    fun normal(t: Triangulo3D): Vetor3 {
        val ux = t.b.x - t.a.x
        val uy = t.b.y - t.a.y
        val uz = t.b.z - t.a.z

        val vx = t.c.x - t.a.x
        val vy = t.c.y - t.a.y
        val vz = t.c.z - t.a.z

        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx

        val tamanho = sqrt(nx * nx + ny * ny + nz * nz)

        if (tamanho < 0.000001f) {
            return Vetor3(0f, 0f, 0f)
        }

        return Vetor3(
            nx / tamanho,
            ny / tamanho,
            nz / tamanho
        )
    }

    fun Float.formato(): String =
        String.format(Locale.US, "%.6f", this)

    return buildString {
        appendLine("solid $nome")

        projeto.pecas.forEach { peca ->
            triangulosDaPeca(peca).forEach { t ->
                val n = normal(t)

                appendLine(
                    "  facet normal ${n.x.formato()} ${n.y.formato()} ${n.z.formato()}"
                )
                appendLine("    outer loop")
                appendLine(
                    "      vertex ${t.a.x.formato()} ${t.a.y.formato()} ${t.a.z.formato()}"
                )
                appendLine(
                    "      vertex ${t.b.x.formato()} ${t.b.y.formato()} ${t.b.z.formato()}"
                )
                appendLine(
                    "      vertex ${t.c.x.formato()} ${t.c.y.formato()} ${t.c.z.formato()}"
                )
                appendLine("    endloop")
                appendLine("  endfacet")
            }
        }

        appendLine("endsolid $nome")
    }
}

/* VISUALIZADOR OPENGL DOS PROJETOS */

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

    fun definirProjeto(projeto: Projeto3D) {
        renderizador.definirProjeto(projeto)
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
                    distanciaAnterior = distancia(event)
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val nova = distancia(event)

                    if (distanciaAnterior > 0f && nova > 0f) {
                        renderizador.ajustarZoom(distanciaAnterior / nova)
                    }

                    distanciaAnterior = nova
                } else {
                    renderizador.girar(
                        event.x - toqueX,
                        event.y - toqueY
                    )

                    toqueX = event.x
                    toqueY = event.y
                }

                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                distanciaAnterior = 0f

                val indiceLiberado = event.actionIndex
                val indiceRestante = if (indiceLiberado == 0) 1 else 0

                if (indiceRestante < event.pointerCount) {
                    toqueX = event.getX(indiceRestante)
                    toqueY = event.getY(indiceRestante)
                }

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

    private fun distancia(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return sqrt(dx * dx + dy * dy)
    }
}

private class Renderizador3D : GLSurfaceView.Renderer {

    @Volatile
    private var projeto = Projeto3D(
        nome = "Visualização",
        pecas = listOf(
            Peca3D(
                nome = "Cubo",
                tipo = "Cubo",
                largura = 20f,
                profundidade = 20f,
                altura = 20f
            )
        )
    )

    @Volatile
    private var rotacaoX = -20f

    @Volatile
    private var rotacaoY = 25f

    @Volatile
    private var zoom = 3.2f

    private var programa = 0

    private val matrizProjecao = FloatArray(16)
    private val matrizCamera = FloatArray(16)
    private val matrizModelo = FloatArray(16)
    private val matrizMvp = FloatArray(16)
    private val matrizRotacaoGlobal = FloatArray(16)
    private val matrizCameraRotacionada = FloatArray(16)

    private val geometriaCubo by lazy { criarCubo() }
    private val geometriaCilindro by lazy { criarCilindro() }
    private val geometriasPersonalizadas = HashMap<String, FloatArray>()

    fun definirProjeto(novo: Projeto3D) {
        projeto = novo
    }

    fun girar(dx: Float, dy: Float) {
        rotacaoY += dx * 0.6f
        rotacaoX = (rotacaoX + dy * 0.6f).coerceIn(-89f, 89f)
    }

    fun ajustarZoom(fator: Float) {
        zoom = (zoom * fator).coerceIn(1.5f, 12f)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.055f, 0.10f, 0.16f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        programa = criarPrograma(VERTEX_SHADER, FRAGMENT_SHADER)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)

        GLES20.glViewport(0, 0, w, h)

        Matrix.perspectiveM(
            matrizProjecao,
            0,
            42f,
            w.toFloat() / h.toFloat(),
            0.1f,
            200f
        )
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT
        )

        if (programa == 0) return

        val pecas = projeto.pecas
        if (pecas.isEmpty()) return

        val extensao = pecas.maxOf {
            maxOf(
                it.largura + kotlin.math.abs(it.x) * 2f,
                it.profundidade + kotlin.math.abs(it.z) * 2f,
                it.altura + kotlin.math.abs(it.y) * 2f
            )
        }.coerceAtLeast(20f)

        Matrix.setLookAtM(
            matrizCamera,
            0,
            0f, 0f, zoom,
            0f, 0f, 0f,
            0f, 1f, 0f
        )

        Matrix.setIdentityM(matrizRotacaoGlobal, 0)

        Matrix.rotateM(matrizRotacaoGlobal, 0, rotacaoX, 1f, 0f, 0f)
        Matrix.rotateM(matrizRotacaoGlobal, 0, rotacaoY, 0f, 1f, 0f)

        Matrix.multiplyMM(
            matrizCameraRotacionada,
            0,
            matrizCamera,
            0,
            matrizRotacaoGlobal,
            0
        )

        GLES20.glUseProgram(programa)

        val posicao = GLES20.glGetAttribLocation(programa, "aPosition")
        val normal = GLES20.glGetAttribLocation(programa, "aNormal")
        val localMvp = GLES20.glGetUniformLocation(programa, "uMVP")
        val localCor = GLES20.glGetUniformLocation(programa, "uColor")

        pecas.forEachIndexed { indice, peca ->
            val vertices = when {
                peca.malhaPersonalizada != null ->
                    geometriasPersonalizadas.getOrPut(
                        "${peca.id}:${peca.malhaPersonalizada.hashCode()}"
                    ) {
                        criarGeometriaPersonalizada(peca)
                    }
                peca.tipo == "Cilindro" -> geometriaCilindro
                else -> geometriaCubo
            }

            val buffer = ByteBuffer.allocateDirect(vertices.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(vertices)
                    position(0)
                }

            Matrix.setIdentityM(matrizModelo, 0)

            Matrix.translateM(
                matrizModelo,
                0,
                peca.x / extensao * 2f,
                peca.y / extensao * 2f,
                peca.z / extensao * 2f
            )

            Matrix.rotateM(matrizModelo, 0, peca.rotacaoX, 1f, 0f, 0f)
            Matrix.rotateM(matrizModelo, 0, peca.rotacaoY, 0f, 1f, 0f)
            Matrix.rotateM(matrizModelo, 0, peca.rotacaoZ, 0f, 0f, 1f)

            Matrix.scaleM(
                matrizModelo,
                0,
                peca.largura / extensao * 2f,
                peca.altura / extensao * 2f,
                peca.profundidade / extensao * 2f
            )

            Matrix.multiplyMM(
                matrizMvp,
                0,
                matrizCameraRotacionada,
                0,
                matrizModelo,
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

            GLES20.glUniformMatrix4fv(localMvp, 1, false, matrizMvp, 0)

            val cor = if (indice % 2 == 0) {
                floatArrayOf(0f, 0.78f, 0.96f, 1f)
            } else {
                floatArrayOf(1f, 0.48f, 0.12f, 1f)
            }

            GLES20.glUniform4f(localCor, cor[0], cor[1], cor[2], cor[3])

            buffer.position(0)
            GLES20.glEnableVertexAttribArray(posicao)
            GLES20.glVertexAttribPointer(
                posicao, 3, GLES20.GL_FLOAT, false, 24, buffer
            )

            buffer.position(3)
            GLES20.glEnableVertexAttribArray(normal)
            GLES20.glVertexAttribPointer(
                normal, 3, GLES20.GL_FLOAT, false, 24, buffer
            )

            GLES20.glDrawArrays(
                GLES20.GL_TRIANGLES,
                0,
                vertices.size / 6
            )

            GLES20.glDisableVertexAttribArray(posicao)
            GLES20.glDisableVertexAttribArray(normal)
        }
    }

    private fun criarGeometriaPersonalizada(peca: Peca3D): FloatArray {
        val malha = peca.malhaPersonalizada ?: return geometriaCubo
        if (!malha.validar()) return geometriaCubo
        val dados = ArrayList<Float>(malha.indices.size * 6)

        for (i in malha.indices.indices step 3) {
            val ia = malha.indices[i] * 3
            val ib = malha.indices[i + 1] * 3
            val ic = malha.indices[i + 2] * 3

            val ax = malha.vertices[ia] * 0.5f
            val ay = malha.vertices[ia + 1] * 0.5f
            val az = malha.vertices[ia + 2] * 0.5f
            val bx = malha.vertices[ib] * 0.5f
            val by = malha.vertices[ib + 1] * 0.5f
            val bz = malha.vertices[ib + 2] * 0.5f
            val cx = malha.vertices[ic] * 0.5f
            val cy = malha.vertices[ic + 1] * 0.5f
            val cz = malha.vertices[ic + 2] * 0.5f

            val ux = bx - ax
            val uy = by - ay
            val uz = bz - az
            val vx = cx - ax
            val vy = cy - ay
            val vz = cz - az
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val comprimento = sqrt(nx * nx + ny * ny + nz * nz)
            if (comprimento > 0.000001f) {
                nx /= comprimento
                ny /= comprimento
                nz /= comprimento
            } else {
                nx = 0f
                ny = 1f
                nz = 0f
            }

            for (v in intArrayOf(ia, ib, ic)) {
                dados.add(malha.vertices[v] * 0.5f)
                dados.add(malha.vertices[v + 1] * 0.5f)
                dados.add(malha.vertices[v + 2] * 0.5f)
                dados.add(nx)
                dados.add(ny)
                dados.add(nz)
            }
        }
        return dados.toFloatArray().takeIf { it.isNotEmpty() } ?: geometriaCubo
    }

    private fun criarCubo(): FloatArray {
        val r = mutableListOf<Float>()

        fun face(nx: Float, ny: Float, nz: Float, pontos: FloatArray) {
            for (i in intArrayOf(0, 1, 2, 0, 2, 3)) {
                val b = i * 3
                r.add(pontos[b])
                r.add(pontos[b + 1])
                r.add(pontos[b + 2])
                r.add(nx)
                r.add(ny)
                r.add(nz)
            }
        }

        face(0f, 0f, 1f, floatArrayOf(
            -.5f, -.5f, .5f, .5f, -.5f, .5f,
            .5f, .5f, .5f, -.5f, .5f, .5f
        ))

        face(0f, 0f, -1f, floatArrayOf(
            .5f, -.5f, -.5f, -.5f, -.5f, -.5f,
            -.5f, .5f, -.5f, .5f, .5f, -.5f
        ))

        face(1f, 0f, 0f, floatArrayOf(
            .5f, -.5f, .5f, .5f, -.5f, -.5f,
            .5f, .5f, -.5f, .5f, .5f, .5f
        ))

        face(-1f, 0f, 0f, floatArrayOf(
            -.5f, -.5f, -.5f, -.5f, -.5f, .5f,
            -.5f, .5f, .5f, -.5f, .5f, -.5f
        ))

        face(0f, 1f, 0f, floatArrayOf(
            -.5f, .5f, .5f, .5f, .5f, .5f,
            .5f, .5f, -.5f, -.5f, .5f, -.5f
        ))

        face(0f, -1f, 0f, floatArrayOf(
            -.5f, -.5f, -.5f, .5f, -.5f, -.5f,
            .5f, -.5f, .5f, -.5f, -.5f, .5f
        ))

        return r.toFloatArray()
    }

    private fun criarCilindro(): FloatArray {
        val r = mutableListOf<Float>()
        val segmentos = 48

        fun v(
            x: Float, y: Float, z: Float,
            nx: Float, ny: Float, nz: Float
        ) {
            r.add(x)
            r.add(y)
            r.add(z)
            r.add(nx)
            r.add(ny)
            r.add(nz)
        }

        for (i in 0 until segmentos) {
            val a1 = (2.0 * Math.PI * i / segmentos).toFloat()
            val a2 = (2.0 * Math.PI * (i + 1) / segmentos).toFloat()

            val x1 = .5f * cos(a1)
            val z1 = .5f * sin(a1)
            val x2 = .5f * cos(a2)
            val z2 = .5f * sin(a2)

            v(x1, -.5f, z1, cos(a1), 0f, sin(a1))
            v(x2, -.5f, z2, cos(a2), 0f, sin(a2))
            v(x2, .5f, z2, cos(a2), 0f, sin(a2))

            v(x1, -.5f, z1, cos(a1), 0f, sin(a1))
            v(x2, .5f, z2, cos(a2), 0f, sin(a2))
            v(x1, .5f, z1, cos(a1), 0f, sin(a1))

            v(0f, .5f, 0f, 0f, 1f, 0f)
            v(x1, .5f, z1, 0f, 1f, 0f)
            v(x2, .5f, z2, 0f, 1f, 0f)

            v(0f, -.5f, 0f, 0f, -1f, 0f)
            v(x2, -.5f, z2, 0f, -1f, 0f)
            v(x1, -.5f, z1, 0f, -1f, 0f)
        }

        return r.toFloatArray()
    }

    private fun criarPrograma(vertex: String, fragment: String): Int {
        val vs = compilarShader(GLES20.GL_VERTEX_SHADER, vertex)
        val fs = compilarShader(GLES20.GL_FRAGMENT_SHADER, fragment)

        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, vs)
        GLES20.glAttachShader(p, fs)
        GLES20.glLinkProgram(p)

        val status = IntArray(1)
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, status, 0)

        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(p)
            GLES20.glDeleteProgram(p)
            throw RuntimeException("Falha ao vincular shaders: $log")
        }

        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return p
    }

    private fun compilarShader(tipo: Int, codigo: String): Int {
        val shader = GLES20.glCreateShader(tipo)
        GLES20.glShaderSource(shader, codigo)
        GLES20.glCompileShader(shader)

        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)

        if (status[0] == 0) {
            val log = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw RuntimeException("Falha ao compilar shader: $log")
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
                vLight = 0.35 + 0.65 *
                    max(dot(normalize(aNormal), lightDirection), 0.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            varying float vLight;

            void main() {
                gl_FragColor = vec4(uColor.rgb * vLight, uColor.a);
            }
        """
    }
}
