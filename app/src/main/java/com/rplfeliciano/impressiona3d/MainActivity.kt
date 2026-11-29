package com.rplfeliciano.impressiona3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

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
                        val modelo = Objeto3D(
                            nome = "Novo $tipo",
                            tipo = tipo,
                            largura = 20f,
                            profundidade = 20f,
                            altura = 20f
                        )
                        objetos = objetos + modelo
                        objetoSelecionado = modelo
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
            text = "IMPRESSIONA 3D • VERSÃO 1.1",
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

        Text(
            "Formato",
            color = Texto,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Cubo", "Cilindro", "Esfera").forEach { formato ->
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
            Text(
                text = erro,
                color = Color(0xFFFF7777)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val l = largura.replace(",", ".").toFloatOrNull()
                val p = profundidade.replace(",", ".").toFloatOrNull()
                val a = altura.replace(",", ".").toFloatOrNull()

                if (nome.isBlank()) {
                    erro = "Digite um nome para o objeto."
                } else if (
                    l == null || p == null || a == null ||
                    !l.isFinite() || !p.isFinite() || !a.isFinite() ||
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
            Text(
                "GERAR OBJETO",
                fontWeight = FontWeight.Bold
            )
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

        listOf("Cubo", "Cilindro", "Esfera").forEach { tipo ->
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
                        descricao = "${objeto.tipo} • " +
                            "${objeto.largura} × " +
                            "${objeto.profundidade} × " +
                            "${objeto.altura} mm",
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
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Cabecalho("Visualizador 3D", voltar)

        Spacer(modifier = Modifier.height(20.dp))

        if (objeto != null) {
            Text(
                text = objeto.nome,
                color = Texto,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(
                        Color(0xFF0B121C),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Visualizador3D(
                    objeto = objeto,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "CONTROLES",
                color = Ciano,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Text(
                text = "• Arraste um dedo para girar o objeto.\n" +
                    "• Use dois dedos para aproximar ou afastar.\n" +
                    "• O modelo é construído em 3D com as medidas informadas.",
                color = Secundario,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "DIMENSÕES",
                color = Ciano,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Formato: ${objeto.tipo}",
                color = Texto
            )

            Text(
                text = "Largura: ${objeto.largura} mm",
                color = Texto
            )

            Text(
                text = "Profundidade: ${objeto.profundidade} mm",
                color = Texto
            )

            Text(
                text = "Altura: ${objeto.altura} mm",
                color = Texto
            )
        } else {
            Text(
                text = "Nenhum objeto selecionado.",
                color = Secundario
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun Visualizador3D(
    objeto: Objeto3D,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current

    AndroidView(
        factory = { context ->
            VisualizadorGL(context, objeto)
        },
        modifier = modifier
    )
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

/* ---------------------------------------------------------
   MOTOR DE GEOMETRIA 3D
   --------------------------------------------------------- */

private data class Malha3D(
    val vertices: FloatArray,
    val cores: FloatArray
)

private class ConstrutorMalha {
    private val vertices = ArrayList<Float>()
    private val cores = ArrayList<Float>()

    private fun adicionarVertice(
        ponto: FloatArray,
        cor: FloatArray
    ) {
        vertices.add(ponto[0])
        vertices.add(ponto[1])
        vertices.add(ponto[2])

        cores.add(cor[0])
        cores.add(cor[1])
        cores.add(cor[2])
        cores.add(cor[3])
    }

    fun triangulo(
        a: FloatArray,
        b: FloatArray,
        c: FloatArray,
        cor: FloatArray
    ) {
        adicionarVertice(a, cor)
        adicionarVertice(b, cor)
        adicionarVertice(c, cor)
    }

    fun quadrilatero(
        a: FloatArray,
        b: FloatArray,
        c: FloatArray,
        d: FloatArray,
        cor: FloatArray
    ) {
        triangulo(a, b, c, cor)
        triangulo(a, c, d, cor)
    }

    fun construir(): Malha3D {
        return Malha3D(
            vertices = vertices.toFloatArray(),
            cores = cores.toFloatArray()
        )
    }
}

private fun corObjeto(fator: Float): FloatArray {
    return floatArrayOf(
        (0.10f * fator).coerceIn(0f, 1f),
        (0.76f * fator).coerceIn(0f, 1f),
        (0.88f * fator).coerceIn(0f, 1f),
        1f
    )
}

private fun criarMalha(objeto: Objeto3D): Malha3D {
    val maiorMedida = maxOf(
        objeto.largura,
        objeto.profundidade,
        objeto.altura
    ).coerceAtLeast(0.001f)

    val largura = objeto.largura / maiorMedida * 1.7f
    val profundidade = objeto.profundidade / maiorMedida * 1.7f
    val altura = objeto.altura / maiorMedida * 1.7f

    val rx = largura / 2f
    val ry = altura / 2f
    val rz = profundidade / 2f

    val construtor = ConstrutorMalha()

    when (objeto.tipo.lowercase()) {
        "cilindro" -> criarCilindro(
            construtor,
            rx,
            ry,
            rz
        )

        "esfera" -> criarEsfera(
            construtor,
            rx,
            ry,
            rz
        )

        else -> criarCubo(
            construtor,
            rx,
            ry,
            rz
        )
    }

    return construtor.construir()
}

private fun criarCubo(
    construtor: ConstrutorMalha,
    rx: Float,
    ry: Float,
    rz: Float
) {
    val frenteA = floatArrayOf(-rx, -ry, rz)
    val frenteB = floatArrayOf(rx, -ry, rz)
    val frenteC = floatArrayOf(rx, ry, rz)
    val frenteD = floatArrayOf(-rx, ry, rz)

    val trasA = floatArrayOf(-rx, -ry, -rz)
    val trasB = floatArrayOf(rx, -ry, -rz)
    val trasC = floatArrayOf(rx, ry, -rz)
    val trasD = floatArrayOf(-rx, ry, -rz)

    construtor.quadrilatero(
        frenteA, frenteB, frenteC, frenteD,
        corObjeto(1f)
    )

    construtor.quadrilatero(
        trasB, trasA, trasD, trasC,
        corObjeto(0.62f)
    )

    construtor.quadrilatero(
        frenteB, trasB, trasC, frenteC,
        corObjeto(0.82f)
    )

    construtor.quadrilatero(
        trasA, frenteA, frenteD, trasD,
        corObjeto(0.72f)
    )

    construtor.quadrilatero(
        frenteD, frenteC, trasC, trasD,
        corObjeto(1.08f)
    )

    construtor.quadrilatero(
        trasA, trasB, frenteB, frenteA,
        corObjeto(0.55f)
    )
}

private fun criarCilindro(
    construtor: ConstrutorMalha,
    rx: Float,
    ry: Float,
    rz: Float
) {
    val segmentos = 48
    val centroTopo = floatArrayOf(0f, ry, 0f)
    val centroBase = floatArrayOf(0f, -ry, 0f)

    for (i in 0 until segmentos) {
        val angulo1 = i.toDouble() / segmentos * 2.0 * PI
        val angulo2 = (i + 1).toDouble() / segmentos * 2.0 * PI

        val x1 = cos(angulo1).toFloat()
        val z1 = sin(angulo1).toFloat()
        val x2 = cos(angulo2).toFloat()
        val z2 = sin(angulo2).toFloat()

        val base1 = floatArrayOf(rx * x1, -ry, rz * z1)
        val topo1 = floatArrayOf(rx * x1, ry, rz * z1)
        val base2 = floatArrayOf(rx * x2, -ry, rz * z2)
        val topo2 = floatArrayOf(rx * x2, ry, rz * z2)

        val intensidade = 0.68f + (i % 8) * 0.045f

        construtor.quadrilatero(
            base1,
            base2,
            topo2,
            topo1,
            corObjeto(intensidade)
        )

        construtor.triangulo(
            centroTopo,
            topo1,
            topo2,
            corObjeto(1.08f)
        )

        construtor.triangulo(
            centroBase,
            base2,
            base1,
            corObjeto(0.52f)
        )
    }
}

private fun criarEsfera(
    construtor: ConstrutorMalha,
    rx: Float,
    ry: Float,
    rz: Float
) {
    val faixas = 24
    val segmentos = 36

    fun ponto(latitude: Double, longitude: Double): FloatArray {
        val cosLat = cos(latitude).toFloat()

        return floatArrayOf(
            rx * cosLat * cos(longitude).toFloat(),
            ry * sin(latitude).toFloat(),
            rz * cosLat * sin(longitude).toFloat()
        )
    }

    for (i in 0 until faixas) {
        val latitude1 = -PI / 2.0 + (i.toDouble() / faixas) * PI
        val latitude2 = -PI / 2.0 + ((i + 1).toDouble() / faixas) * PI

        for (j in 0 until segmentos) {
            val longitude1 = (j.toDouble() / segmentos) * 2.0 * PI
            val longitude2 = ((j + 1).toDouble() / segmentos) * 2.0 * PI

            val p1 = ponto(latitude1, longitude1)
            val p2 = ponto(latitude2, longitude1)
            val p3 = ponto(latitude2, longitude2)
            val p4 = ponto(latitude1, longitude2)

            val intensidade = 0.72f + (i.toFloat() / faixas) * 0.3f

            construtor.quadrilatero(
                p1,
                p2,
                p3,
                p4,
                corObjeto(intensidade)
            )
        }
    }
}

/* ---------------------------------------------------------
   RENDERIZADOR OPENGL ES
   --------------------------------------------------------- */

private class Renderizador3D(
    objeto: Objeto3D
) : GLSurfaceView.Renderer {

    @Volatile
    var rotacaoX = 24f

    @Volatile
    var rotacaoY = -28f

    @Volatile
    var zoom = 1f

    private val malha = criarMalha(objeto)

    private lateinit var bufferVertices: FloatBuffer
    private lateinit var bufferCores: FloatBuffer

    private var programa = 0
    private var localPosicao = 0
    private var localCor = 0
    private var localMatriz = 0

    private val matrizModelo = FloatArray(16)
    private val matrizVista = FloatArray(16)
    private val matrizProjecao = FloatArray(16)
    private val matrizTemporaria = FloatArray(16)
    private val matrizFinal = FloatArray(16)

    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    ) {
        GLES20.glClearColor(
            0.035f,
            0.055f,
            0.085f,
            1f
        )

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)

        bufferVertices = criarBuffer(malha.vertices)
        bufferCores = criarBuffer(malha.cores)

        programa = criarPrograma(
            CODIGO_VERTEX,
            CODIGO_FRAGMENT
        )

        localPosicao = GLES20.glGetAttribLocation(
            programa,
            "aPosition"
        )

        localCor = GLES20.glGetAttribLocation(
            programa,
            "aColor"
        )

        localMatriz = GLES20.glGetUniformLocation(
            programa,
            "uMVPMatrix"
        )
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    ) {
        val alturaSegura = height.coerceAtLeast(1)

        GLES20.glViewport(
            0,
            0,
            width,
            alturaSegura
        )

        val proporcao = width.toFloat() / alturaSegura.toFloat()

        Matrix.perspectiveM(
            matrizProjecao,
            0,
            45f,
            proporcao,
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

        val escala = zoom.coerceIn(0.55f, 3f)

        Matrix.scaleM(
            matrizModelo,
            0,
            escala,
            escala,
            escala
        )

        Matrix.setLookAtM(
            matrizVista,
            0,
            0f, 0f, 4.2f,
            0f, 0f, 0f,
            0f, 1f, 0f
        )

        Matrix.multiplyMM(
            matrizTemporaria,
            0,
            matrizVista,
            0,
            matrizModelo,
            0
        )

        Matrix.multiplyMM(
            matrizFinal,
            0,
            matrizProjecao,
            0,
            matrizTemporaria,
            0
        )

        GLES20.glUseProgram(programa)

        bufferVertices.position(0)
        bufferCores.position(0)

        GLES20.glEnableVertexAttribArray(localPosicao)
        GLES20.glEnableVertexAttribArray(localCor)

        GLES20.glVertexAttribPointer(
            localPosicao,
            3,
            GLES20.GL_FLOAT,
            false,
            0,
            bufferVertices
        )

        GLES20.glVertexAttribPointer(
            localCor,
            4,
            GLES20.GL_FLOAT,
            false,
            0,
            bufferCores
        )

        GLES20.glUniformMatrix4fv(
            localMatriz,
            1,
            false,
            matrizFinal,
            0
        )

        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLES,
            0,
            malha.vertices.size / 3
        )

        GLES20.glDisableVertexAttribArray(localPosicao)
        GLES20.glDisableVertexAttribArray(localCor)
    }

    private fun criarBuffer(dados: FloatArray): FloatBuffer {
        val buffer = ByteBuffer
            .allocateDirect(dados.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()

        buffer.put(dados)
        buffer.position(0)

        return buffer
    }

    private fun criarPrograma(
        codigoVertex: String,
        codigoFragment: String
    ): Int {
        val vertex = compilarShader(
            GLES20.GL_VERTEX_SHADER,
            codigoVertex
        )

        val fragment = compilarShader(
            GLES20.GL_FRAGMENT_SHADER,
            codigoFragment
        )

        val programaNovo = GLES20.glCreateProgram()

        GLES20.glAttachShader(programaNovo, vertex)
        GLES20.glAttachShader(programaNovo, fragment)
        GLES20.glLinkProgram(programaNovo)

        val status = IntArray(1)

        GLES20.glGetProgramiv(
            programaNovo,
            GLES20.GL_LINK_STATUS,
            status,
            0
        )

        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)

        if (status[0] == 0) {
            val mensagem = GLES20.glGetProgramInfoLog(programaNovo)
            GLES20.glDeleteProgram(programaNovo)
            throw IllegalStateException(
                "Falha ao vincular programa OpenGL: $mensagem"
            )
        }

        return programaNovo
    }

    private fun compilarShader(
        tipo: Int,
        codigo: String
    ): Int {
        val shader = GLES20.glCreateShader(tipo)

        GLES20.glShaderSource(shader, codigo)
        GLES20.glCompileShader(shader)

        val status = IntArray(1)

        GLES20.glGetShaderiv(
            shader,
            GLES20.GL_COMPILE_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val mensagem = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw IllegalStateException(
                "Falha ao compilar shader OpenGL: $mensagem"
            )
        }

        return shader
    }

    companion object {
        private const val CODIGO_VERTEX = """
            attribute vec4 aPosition;
            attribute vec4 aColor;
            uniform mat4 uMVPMatrix;
            varying vec4 vColor;

            void main() {
                gl_Position = uMVPMatrix * aPosition;
                vColor = aColor;
            }
        """

        private const val CODIGO_FRAGMENT = """
            precision mediump float;
            varying vec4 vColor;

            void main() {
                gl_FragColor = vColor;
            }
        """
    }
}

/* ---------------------------------------------------------
   TELA 3D COM CONTROLE DE TOQUE
   --------------------------------------------------------- */

private class VisualizadorGL(
    context: Context,
    objeto: Objeto3D
) : GLSurfaceView(context) {

    private val renderizador = Renderizador3D(objeto)

    private var ultimoX = 0f
    private var ultimoY = 0f
    private var ultimaDistancia = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderizador)
        renderMode = RENDERMODE_CONTINUOUSLY
        preserveEGLContextOnPause = true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                ultimoX = event.x
                ultimoY = event.y
                ultimaDistancia = 0f
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                ultimaDistancia = calcularDistancia(event)
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val distanciaAtual = calcularDistancia(event)

                    if (ultimaDistancia > 1f && distanciaAtual > 1f) {
                        val fator = distanciaAtual / ultimaDistancia

                        renderizador.zoom = (
                            renderizador.zoom * fator
                        ).coerceIn(0.55f, 3f)
                    }

                    ultimaDistancia = distanciaAtual
                } else {
                    val diferencaX = event.x - ultimoX
                    val diferencaY = event.y - ultimoY

                    renderizador.rotacaoY += diferencaX * 0.6f

                    renderizador.rotacaoX = (
                        renderizador.rotacaoX + diferencaY * 0.6f
                    ).coerceIn(-85f, 85f)

                    ultimoX = event.x
                    ultimoY = event.y
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {
                ultimaDistancia = 0f

                val indice = if (event.actionIndex == 0) 1 else 0

                if (indice < event.pointerCount) {
                    ultimoX = event.getX(indice)
                    ultimoY = event.getY(indice)
                }
            }

            MotionEvent.ACTION_UP -> {
                ultimaDistancia = 0f
                performClick()
            }

            MotionEvent.ACTION_CANCEL -> {
                ultimaDistancia = 0f
            }
        }

        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun calcularDistancia(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val diferencaX = event.getX(0) - event.getX(1)
        val diferencaY = event.getY(0) - event.getY(1)

        return sqrt(
            diferencaX * diferencaX +
                diferencaY * diferencaY
        )
    }
}