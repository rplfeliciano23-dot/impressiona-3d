
package com.rplfeliciano.impressiona3d.rendering

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import com.rplfeliciano.impressiona3d.editor.ControladorEscultura
import com.rplfeliciano.impressiona3d.editor.InteracaoEscultura3D
import com.rplfeliciano.impressiona3d.models.HitResult
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.models.Vec3
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Visualizador independente para a escultura digital.
 *
 * Um dedo esculpe ou gira a câmera.
 * Dois dedos controlam o zoom.
 */
class VisualizadorEscultura3D(
    context: Context,
    private val controlador: ControladorEscultura,
    private val aoAtualizarHistorico: (() -> Unit)? = null
) : GLSurfaceView(context) {

    private val manipuladorPrincipal = Handler(Looper.getMainLooper())

    private val renderizador = RenderizadorEscultura3D(controlador) {
        manipuladorPrincipal.post {
            aoAtualizarHistorico?.invoke()
        }
    }

    private var modoEscultura = true

    private var toqueX = 0f
    private var toqueY = 0f
    private var distanciaAnterior = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderizador)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun definirModoEscultura(ativo: Boolean) {
        modoEscultura = ativo

        if (!ativo) {
            finalizarEscultura()
        }
    }

    fun atualizarMalha(malha: SculptMesh) {
        queueEvent {
            renderizador.atualizarMalha(malha)
        }
    }

    fun desfazer() {
        queueEvent {
            if (controlador.desfazer()) {
                renderizador.atualizarMalha(
                    controlador.obterCopiaMalha()
                )
                notificarHistoricoAtualizado()
            }
        }
    }

    fun refazer() {
        queueEvent {
            if (controlador.refazer()) {
                renderizador.atualizarMalha(
                    controlador.obterCopiaMalha()
                )
                notificarHistoricoAtualizado()
            }
        }
    }

    fun finalizarEscultura(aoFinalizar: (() -> Unit)? = null) {
        queueEvent {
            renderizador.finalizarToque()
            if (aoFinalizar != null) {
                manipuladorPrincipal.post { aoFinalizar() }
            }
        }
    }

    private fun notificarHistoricoAtualizado() {
        manipuladorPrincipal.post {
            aoAtualizarHistorico?.invoke()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {
                toqueX = event.x
                toqueY = event.y
                distanciaAnterior = 0f

                if (modoEscultura) {
                    enviarToque(event.x, event.y, true)
                }

                return true
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2) {
                    if (modoEscultura) {
                        finalizarEscultura()
                    }

                    distanciaAnterior = distancia(event)
                }

                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val novaDistancia = distancia(event)

                    if (
                        distanciaAnterior > 0f &&
                        novaDistancia > 0f
                    ) {
                        renderizador.ajustarZoom(
                            distanciaAnterior / novaDistancia
                        )
                    }

                    distanciaAnterior = novaDistancia
                    return true
                }

                if (modoEscultura) {
                    enviarToque(event.x, event.y, false)
                } else {
                    renderizador.girar(
                        event.x - toqueX,
                        event.y - toqueY
                    )
                }

                toqueX = event.x
                toqueY = event.y

                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                distanciaAnterior = 0f

                val indiceLiberado = event.actionIndex
                val indiceRestante =
                    if (indiceLiberado == 0) 1 else 0

                if (indiceRestante < event.pointerCount) {
                    toqueX = event.getX(indiceRestante)
                    toqueY = event.getY(indiceRestante)
                }

                return true
            }

            MotionEvent.ACTION_UP -> {
                if (modoEscultura) {
                    finalizarEscultura()
                }

                distanciaAnterior = 0f
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                if (modoEscultura) {
                    finalizarEscultura()
                }

                distanciaAnterior = 0f
                return true
            }
        }

        return true
    }

    private fun enviarToque(
        x: Float,
        y: Float,
        iniciar: Boolean
    ) {
        queueEvent {
            if (iniciar) {
                renderizador.iniciarToque(x, y)
            } else {
                renderizador.moverToque(x, y)
            }
        }
    }

    private fun distancia(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return sqrt(dx * dx + dy * dy)
    }
}

private class RenderizadorEscultura3D(
    private val controlador: ControladorEscultura,
    private val aoAtualizarHistorico: () -> Unit
) : GLSurfaceView.Renderer {

    private val desenhador = DesenhadorEsculturaOpenGL()

    private val interacao =
        InteracaoEscultura3D(controlador) {
            desenhador.atualizar(controlador.obterCopiaMalha())
            aoAtualizarHistorico()
        }

    private val indicador =
        IndicadorPincelOpenGL()

    private var programa = 0

    private var largura = 1
    private var altura = 1

    private var zoom = 4.5f

    @Volatile
    private var rotacaoX = -15f

    @Volatile
    private var rotacaoY = 20f

    private val matrizProjecao = FloatArray(16)
    private val matrizCamera = FloatArray(16)
    private val matrizRotacao = FloatArray(16)
    private val matrizVisualizacao = FloatArray(16)
    private val matrizMVP = FloatArray(16)

    private val corMalha = floatArrayOf(
        0.12f,
        0.72f,
        0.92f,
        1f
    )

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
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        programa = criarPrograma(
            VERTEX_SHADER,
            FRAGMENT_SHADER
        )

        desenhador.atualizar(
            controlador.obterCopiaMalha()
        )

        indicador.inicializar()
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    ) {
        largura = width.coerceAtLeast(1)
        altura = height.coerceAtLeast(1)

        GLES20.glViewport(
            0,
            0,
            largura,
            altura
        )

        Matrix.perspectiveM(
            matrizProjecao,
            0,
            45f,
            largura.toFloat() / altura.toFloat(),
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

        atualizarMatrizCamera()

        Matrix.multiplyMM(
            matrizMVP,
            0,
            matrizProjecao,
            0,
            matrizVisualizacao,
            0
        )

        desenhador.desenhar(
            programa = programa,
            matrizMVP = matrizMVP,
            cor = corMalha
        )

        val impacto = interacao.ultimoImpacto

        if (impacto != null) {
            val raio = controlador.configuracaoPincel.raio

            indicador.desenhar(
                impacto = impacto,
                raio = raio,
                matrizMVP = matrizMVP
            )
        }
    }

    private fun atualizarMatrizCamera() {
        Matrix.setLookAtM(
            matrizCamera,
            0,
            0f, 0f, zoom,
            0f, 0f, 0f,
            0f, 1f, 0f
        )

        Matrix.setIdentityM(matrizRotacao, 0)

        Matrix.rotateM(
            matrizRotacao,
            0,
            rotacaoX,
            1f, 0f, 0f
        )

        Matrix.rotateM(
            matrizRotacao,
            0,
            rotacaoY,
            0f, 1f, 0f
        )

        Matrix.multiplyMM(
            matrizVisualizacao,
            0,
            matrizCamera,
            0,
            matrizRotacao,
            0
        )
    }

    fun atualizarMalha(malha: SculptMesh) {
        desenhador.atualizar(malha)
    }

    fun iniciarToque(x: Float, y: Float) {
        atualizarMatrizCamera()

        val alterou = interacao.iniciarToque(
            x = x,
            y = y,
            largura = largura,
            altura = altura,
            matrizProjecao = matrizProjecao.copyOf(),
            matrizVisualizacao = matrizVisualizacao.copyOf()
        )

        if (alterou) {
            desenhador.atualizar(
                controlador.obterCopiaMalha()
            )
        }
    }

    fun moverToque(x: Float, y: Float) {
        atualizarMatrizCamera()

        val alterou = interacao.moverToque(
            x = x,
            y = y,
            largura = largura,
            altura = altura,
            matrizProjecao = matrizProjecao.copyOf(),
            matrizVisualizacao = matrizVisualizacao.copyOf()
        )

        if (alterou) {
            desenhador.atualizar(
                controlador.obterCopiaMalha()
            )
        }
    }

    fun finalizarToque() {
        if (interacao.finalizarToque()) {
            aoAtualizarHistorico()
        }
    }

    fun girar(dx: Float, dy: Float) {
        rotacaoY += dx * 0.6f

        rotacaoX = (rotacaoX + dy * 0.6f)
            .coerceIn(-89f, 89f)
    }

    fun ajustarZoom(fator: Float) {
        zoom = (zoom * fator).coerceIn(1.8f, 12f)
    }

    private fun criarPrograma(
        vertex: String,
        fragment: String
    ): Int {
        val vs = compilarShader(
            GLES20.GL_VERTEX_SHADER,
            vertex
        )

        val fs = compilarShader(
            GLES20.GL_FRAGMENT_SHADER,
            fragment
        )

        val p = GLES20.glCreateProgram()

        GLES20.glAttachShader(p, vs)
        GLES20.glAttachShader(p, fs)
        GLES20.glLinkProgram(p)

        val status = IntArray(1)

        GLES20.glGetProgramiv(
            p,
            GLES20.GL_LINK_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(p)
            GLES20.glDeleteProgram(p)

            throw RuntimeException(
                "Falha ao vincular shaders: $log"
            )
        }

        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        return p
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
            attribute vec3 aColor;

            uniform mat4 uMVP;

            varying float vLight;
            varying vec3 vColor;

            void main() {
                gl_Position = uMVP * vec4(aPosition, 1.0);
                vColor = aColor;

                vec3 lightDirection =
                    normalize(vec3(0.4, 0.8, 0.7));

                vLight = 0.30 + 0.70 *
                    abs(dot(
                        normalize(aNormal),
                        lightDirection
                    ));
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;

            uniform vec4 uColor;

            varying float vLight;
            varying vec3 vColor;

            void main() {
                gl_FragColor = vec4(
                    uColor.rgb * vColor * vLight,
                    uColor.a
                );
            }
        """
    }
}

/**
 * Desenha o contorno circular do pincel na superfície.
 */
private class IndicadorPincelOpenGL {

    private var programa = 0

    private val vertices = FloatArray(
        (SEGMENTOS + 1) * 3
    )

    private val matrizModelo = FloatArray(16)
    private val matrizFinal = FloatArray(16)

    private val eixoX = Vec3()
    private val eixoY = Vec3()

    fun inicializar() {
        programa = criarPrograma(
            VERTEX_SHADER,
            FRAGMENT_SHADER
        )
    }

    fun desenhar(
        impacto: HitResult,
        raio: Float,
        matrizMVP: FloatArray
    ) {
        if (programa == 0) return

        val normal = impacto.normal.normalized()

        if (normal.lengthSquared() < 0.000001f) {
            return
        }

        val referencia = if (
            kotlin.math.abs(normal.y) < 0.9f
        ) {
            Vec3(0f, 1f, 0f)
        } else {
            Vec3(1f, 0f, 0f)
        }

        eixoX.set(normal.cross(referencia).normalized())
        eixoY.set(normal.cross(eixoX).normalized())

        val centro = impacto.point + normal * 0.003f
        val raioSeguro = raio.coerceIn(0.01f, 10f)

        for (i in 0..SEGMENTOS) {
            val angulo =
                (i.toFloat() / SEGMENTOS) *
                    (Math.PI * 2.0).toFloat()

            val deslocamentoX =
                cos(angulo) * raioSeguro

            val deslocamentoY =
                sin(angulo) * raioSeguro

            val ponto =
                centro +
                    eixoX * deslocamentoX +
                    eixoY * deslocamentoY

            vertices[i * 3] = ponto.x
            vertices[i * 3 + 1] = ponto.y
            vertices[i * 3 + 2] = ponto.z
        }

        Matrix.setIdentityM(matrizModelo, 0)

        Matrix.multiplyMM(
            matrizFinal,
            0,
            matrizMVP,
            0,
            matrizModelo,
            0
        )

        val buffer = java.nio.ByteBuffer
            .allocateDirect(vertices.size * 4)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer()

        buffer.put(vertices)
        buffer.position(0)

        GLES20.glUseProgram(programa)

        val posicao = GLES20.glGetAttribLocation(
            programa,
            "aPosition"
        )

        val mvp = GLES20.glGetUniformLocation(
            programa,
            "uMVP"
        )

        val cor = GLES20.glGetUniformLocation(
            programa,
            "uColor"
        )

        GLES20.glUniformMatrix4fv(
            mvp,
            1,
            false,
            matrizFinal,
            0
        )

        GLES20.glUniform4f(
            cor,
            1f,
            0.88f,
            0.12f,
            1f
        )

        GLES20.glEnableVertexAttribArray(posicao)

        GLES20.glVertexAttribPointer(
            posicao,
            3,
            GLES20.GL_FLOAT,
            false,
            0,
            buffer
        )

        GLES20.glLineWidth(3f)

        GLES20.glDrawArrays(
            GLES20.GL_LINE_STRIP,
            0,
            SEGMENTOS + 1
        )

        GLES20.glDisableVertexAttribArray(posicao)
    }

    private fun criarPrograma(
        vertex: String,
        fragment: String
    ): Int {
        val vs = compilar(
            GLES20.GL_VERTEX_SHADER,
            vertex
        )

        val fs = compilar(
            GLES20.GL_FRAGMENT_SHADER,
            fragment
        )

        val p = GLES20.glCreateProgram()

        GLES20.glAttachShader(p, vs)
        GLES20.glAttachShader(p, fs)
        GLES20.glLinkProgram(p)

        val status = IntArray(1)

        GLES20.glGetProgramiv(
            p,
            GLES20.GL_LINK_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(p)
            GLES20.glDeleteProgram(p)

            throw RuntimeException(
                "Falha ao vincular indicador: $log"
            )
        }

        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        return p
    }

    private fun compilar(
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
            val log = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)

            throw RuntimeException(
                "Falha ao compilar indicador: $log"
            )
        }

        return shader
    }

    companion object {
        private const val SEGMENTOS = 64

        private const val VERTEX_SHADER = """
            attribute vec3 aPosition;
            uniform mat4 uMVP;

            void main() {
                gl_Position = uMVP * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;

            void main() {
                gl_FragColor = uColor;
            }
        """
    }
}
