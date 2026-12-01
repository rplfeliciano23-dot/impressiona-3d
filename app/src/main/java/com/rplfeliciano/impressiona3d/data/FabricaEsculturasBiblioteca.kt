package com.rplfeliciano.impressiona3d.data

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Gera esculturas decorativas offline como conjuntos de superfícies elipsoidais
 * fechadas. Cada componente mantém uma malha suave e independente dentro de
 * um único objeto editável, sem depender de primitivas do renderizador.
 */
object FabricaEsculturasBiblioteca {

    /**
     * Corujinha estilizada com corpo, cabeça, barriga, asas, olhos e bico.
     * As peças são malhas trianguladas, não cubos/cilindros do catálogo.
     */
    fun criarCorujinha(
        segmentos: Int = 32,
        aneis: Int = 20
    ): DadosMalha3D {
        require(segmentos >= 12) { "Use pelo menos 12 segmentos." }
        require(aneis >= 8) { "Use pelo menos 8 anéis." }

        val partes = listOf(
            // Corpo e cabeça
            Elipsoide(0f, -0.12f, 0f, 0.43f, 0.57f, 0.34f),
            Elipsoide(0f, 0.48f, 0f, 0.39f, 0.39f, 0.33f),
            // Barriga frontal
            Elipsoide(0f, -0.18f, 0.285f, 0.29f, 0.39f, 0.105f),
            // Asas laterais
            Elipsoide(-0.39f, -0.12f, 0.015f, 0.16f, 0.39f, 0.22f),
            Elipsoide(0.39f, -0.12f, 0.015f, 0.16f, 0.39f, 0.22f),
            // Discos faciais e pupilas
            Elipsoide(-0.155f, 0.49f, 0.285f, 0.145f, 0.17f, 0.075f),
            Elipsoide(0.155f, 0.49f, 0.285f, 0.145f, 0.17f, 0.075f),
            Elipsoide(-0.155f, 0.49f, 0.35f, 0.065f, 0.085f, 0.045f),
            Elipsoide(0.155f, 0.49f, 0.35f, 0.065f, 0.085f, 0.045f),
            // Bico e pequenos tufos superiores
            Elipsoide(0f, 0.31f, 0.37f, 0.09f, 0.12f, 0.09f),
            Elipsoide(-0.22f, 0.79f, 0f, 0.105f, 0.16f, 0.12f),
            Elipsoide(0.22f, 0.79f, 0f, 0.105f, 0.16f, 0.12f),
            // Pés
            Elipsoide(-0.19f, -0.68f, 0.07f, 0.16f, 0.075f, 0.17f),
            Elipsoide(0.19f, -0.68f, 0.07f, 0.16f, 0.075f, 0.17f)
        )

        val vertices = ArrayList<Float>()
        val indices = ArrayList<Int>()

        partes.forEach { parte ->
            val malha = criarElipsoide(parte, segmentos, aneis)
            val deslocamento = vertices.size / 3
            vertices.addAll(malha.vertices)
            malha.indices.forEach { indices.add(it + deslocamento) }
        }

        return DadosMalha3D(vertices = vertices, indices = indices)
    }

    private data class Elipsoide(
        val x: Float, val y: Float, val z: Float,
        val rx: Float, val ry: Float, val rz: Float
    )

    private fun criarElipsoide(
        forma: Elipsoide,
        segmentos: Int,
        aneis: Int
    ): DadosMalha3D {
        val vertices = ArrayList<Float>((aneis - 1) * segmentos * 3 + 6)
        val indices = ArrayList<Int>((aneis - 1) * segmentos * 6)

        // Anéis entre os polos evitam duplicação de vértices nos extremos.
        for (anel in 1 until aneis) {
            val latitude = PI * anel / aneis
            val y = cos(latitude)
            val raio = sin(latitude)
            for (segmento in 0 until segmentos) {
                val longitude = 2.0 * PI * segmento / segmentos
                vertices.add(forma.x + (cos(longitude) * raio * forma.rx.toDouble()).toFloat())
                vertices.add(forma.y + (y * forma.ry.toDouble()).toFloat())
                vertices.add(forma.z + (sin(longitude) * raio * forma.rz.toDouble()).toFloat())
            }
        }

        // Polo superior.
        val topo = vertices.size / 3
        vertices.add(forma.x); vertices.add(forma.y + forma.ry); vertices.add(forma.z)

        // Polo inferior.
        val base = vertices.size / 3
        vertices.add(forma.x); vertices.add(forma.y - forma.ry); vertices.add(forma.z)

        // Faces laterais com normais apontando para fora.
        for (anel in 0 until aneis - 2) {
            val inicio = anel * segmentos
            val proximoAnel = inicio + segmentos
            for (segmento in 0 until segmentos) {
                val seguinte = (segmento + 1) % segmentos
                val a = inicio + segmento
                val b = inicio + seguinte
                val c = proximoAnel + segmento
                val d = proximoAnel + seguinte
                indices.add(a); indices.add(b); indices.add(c)
                indices.add(b); indices.add(d); indices.add(c)
            }
        }

        val primeiroAnel = 0
        val ultimoAnel = (aneis - 2) * segmentos
        for (segmento in 0 until segmentos) {
            val seguinte = (segmento + 1) % segmentos
            // Polo superior e inferior.
            indices.add(topo); indices.add(primeiroAnel + seguinte); indices.add(primeiroAnel + segmento)
            indices.add(base); indices.add(ultimoAnel + segmento); indices.add(ultimoAnel + seguinte)
        }

        return DadosMalha3D(vertices = vertices, indices = indices)
    }
}
