package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Raio em coordenadas do mundo, produzido a partir do toque e das matrizes da câmera. */
data class RaioSelecao3D(
    val origemX: Float,
    val origemY: Float,
    val origemZ: Float,
    val direcaoX: Float,
    val direcaoY: Float,
    val direcaoZ: Float
) {
    fun valido(): Boolean {
        val comprimento = direcaoX * direcaoX + direcaoY * direcaoY + direcaoZ * direcaoZ
        return listOf(origemX, origemY, origemZ, direcaoX, direcaoY, direcaoZ).all { it.isFinite() } &&
            comprimento > 1e-12f
    }
}

enum class ModoSelecaoMalha { VERTICE, ARESTA, FACE }

data class ResultadoSelecaoMalha(
    val modo: ModoSelecaoMalha,
    val indiceVertice: Int? = null,
    val aresta: Pair<Int, Int>? = null,
    val indiceFace: Int? = null,
    val distancia: Float,
    val profundidade: Float = distancia
)

/**
 * Picking geométrico por raio. A função é independente da UI e pode ser usada
 * pelo renderizador após ConversorToque3D criar o raio do toque.
 */
object SeletorMalha3D {

    fun selecionar(
        malha: Malha3D,
        raio: RaioSelecao3D,
        modo: ModoSelecaoMalha,
        tolerancia: Float = 0.08f,
        distanciaMaxima: Float = Float.POSITIVE_INFINITY
    ): ResultadoSelecaoMalha? {
        require(raio.valido()) { "O raio de seleção é inválido." }
        require(tolerancia > 0f && tolerancia.isFinite()) { "A tolerância precisa ser positiva." }
        require(distanciaMaxima > 0f && !distanciaMaxima.isNaN()) { "A distância máxima precisa ser positiva." }

        return when (modo) {
            ModoSelecaoMalha.FACE -> selecionarFace(malha, raio, distanciaMaxima)
            ModoSelecaoMalha.VERTICE -> selecionarVertice(malha, raio, tolerancia, distanciaMaxima)
            ModoSelecaoMalha.ARESTA -> selecionarAresta(malha, raio, tolerancia, distanciaMaxima)
        }
    }

    private fun selecionarFace(malha: Malha3D, raio: RaioSelecao3D, maximo: Float): ResultadoSelecaoMalha? {
        var melhor: ResultadoSelecaoMalha? = null
        malha.faces.forEachIndexed { indice, face ->
            if (face.a !in malha.vertices.indices || face.b !in malha.vertices.indices || face.c !in malha.vertices.indices) return@forEachIndexed
            val t = intersecaoTriangulo(raio, malha.vertices[face.a], malha.vertices[face.b], malha.vertices[face.c])
            if (t != null && t <= maximo && (melhor == null || t < melhor!!.distancia)) {
                melhor = ResultadoSelecaoMalha(ModoSelecaoMalha.FACE, indiceFace = indice, distancia = t)
            }
        }
        return melhor
    }

    private fun selecionarVertice(malha: Malha3D, raio: RaioSelecao3D, tolerancia: Float, maximo: Float): ResultadoSelecaoMalha? {
        var melhor: ResultadoSelecaoMalha? = null
        malha.vertices.forEachIndexed { indice, v ->
            val t = parametroMaisProximo(raio, v.x, v.y, v.z)
            if (t < 0f || t > maximo) return@forEachIndexed
            val distancia = distanciaPontoRaio(raio, v.x, v.y, v.z, t)
            if (distancia <= tolerancia && (
                    melhor == null ||
                        t < melhor!!.profundidade - 1e-6f ||
                        (abs(t - melhor!!.profundidade) <= 1e-6f && distancia < melhor!!.distancia)
                )
            ) {
                melhor = ResultadoSelecaoMalha(ModoSelecaoMalha.VERTICE, indiceVertice = indice, distancia = distancia, profundidade = t)
            }
        }
        return melhor
    }

    private fun selecionarAresta(malha: Malha3D, raio: RaioSelecao3D, tolerancia: Float, maximo: Float): ResultadoSelecaoMalha? {
        var melhor: ResultadoSelecaoMalha? = null
        val arestas = FerramentasTopologicas3D.arestasDaMalha(malha)
        arestas.forEach { aresta ->
            if (aresta.inicio !in malha.vertices.indices || aresta.fim !in malha.vertices.indices) return@forEach
            val a = malha.vertices[aresta.inicio]
            val b = malha.vertices[aresta.fim]
            val (distancia, t) = distanciaRaioSegmento(raio, a, b)
            if (t >= 0f && t <= maximo && distancia <= tolerancia &&
                (melhor == null ||
                    t < melhor!!.profundidade - 1e-6f ||
                    (abs(t - melhor!!.profundidade) <= 1e-6f && distancia < melhor!!.distancia))
            ) {
                val chave = min(aresta.inicio, aresta.fim) to max(aresta.inicio, aresta.fim)
                melhor = ResultadoSelecaoMalha(ModoSelecaoMalha.ARESTA, aresta = chave, distancia = distancia, profundidade = t)
            }
        }
        return melhor
    }

    private fun intersecaoTriangulo(r: RaioSelecao3D, a: Vertice3D, b: Vertice3D, c: Vertice3D): Float? {
        val e1x = b.x - a.x; val e1y = b.y - a.y; val e1z = b.z - a.z
        val e2x = c.x - a.x; val e2y = c.y - a.y; val e2z = c.z - a.z
        val px = r.direcaoY * e2z - r.direcaoZ * e2y
        val py = r.direcaoZ * e2x - r.direcaoX * e2z
        val pz = r.direcaoX * e2y - r.direcaoY * e2x
        val determinante = e1x * px + e1y * py + e1z * pz
        if (abs(determinante) < 1e-7f) return null
        val inverso = 1f / determinante
        val tx = r.origemX - a.x; val ty = r.origemY - a.y; val tz = r.origemZ - a.z
        val u = (tx * px + ty * py + tz * pz) * inverso
        if (u < 0f || u > 1f) return null
        val qx = ty * e1z - tz * e1y
        val qy = tz * e1x - tx * e1z
        val qz = tx * e1y - ty * e1x
        val v = (r.direcaoX * qx + r.direcaoY * qy + r.direcaoZ * qz) * inverso
        if (v < 0f || u + v > 1f) return null
        val t = (e2x * qx + e2y * qy + e2z * qz) * inverso
        return t.takeIf { it >= 0f && it.isFinite() }
    }

    private fun parametroMaisProximo(r: RaioSelecao3D, x: Float, y: Float, z: Float): Float {
        val dx = x - r.origemX; val dy = y - r.origemY; val dz = z - r.origemZ
        val comprimento = r.direcaoX * r.direcaoX + r.direcaoY * r.direcaoY + r.direcaoZ * r.direcaoZ
        return (dx * r.direcaoX + dy * r.direcaoY + dz * r.direcaoZ) / comprimento
    }

    private fun distanciaPontoRaio(r: RaioSelecao3D, x: Float, y: Float, z: Float, t: Float): Float {
        val dx = x - (r.origemX + r.direcaoX * t)
        val dy = y - (r.origemY + r.direcaoY * t)
        val dz = z - (r.origemZ + r.direcaoZ * t)
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    private fun distanciaRaioSegmento(r: RaioSelecao3D, a: Vertice3D, b: Vertice3D): Pair<Float, Float> {
        val ux = r.direcaoX; val uy = r.direcaoY; val uz = r.direcaoZ
        val vx = b.x - a.x; val vy = b.y - a.y; val vz = b.z - a.z
        val wx = r.origemX - a.x; val wy = r.origemY - a.y; val wz = r.origemZ - a.z
        val aa = ux * ux + uy * uy + uz * uz
        val bb = ux * vx + uy * vy + uz * vz
        val cc = vx * vx + vy * vy + vz * vz
        val dd = ux * wx + uy * wy + uz * wz
        val ee = vx * wx + vy * wy + vz * wz
        val denom = aa * cc - bb * bb
        var s = if (abs(denom) < 1e-8f) 0f else (bb * ee - cc * dd) / denom
        var t = if (cc < 1e-8f) 0f else (aa * ee - bb * dd) / denom
        t = t.coerceIn(0f, 1f)
        s = max(0f, (bb * t - dd) / aa)
        val px = r.origemX + ux * s
        val py = r.origemY + uy * s
        val pz = r.origemZ + uz * s
        val qx = a.x + vx * t
        val qy = a.y + vy * t
        val qz = a.z + vz * t
        val dx = px - qx; val dy = py - qy; val dz = pz - qz
        return sqrt(dx * dx + dy * dy + dz * dz) to s
    }
}
