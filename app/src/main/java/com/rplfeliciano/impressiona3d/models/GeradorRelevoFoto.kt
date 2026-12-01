package com.rplfeliciano.impressiona3d.models

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.min

/**
 * Converte uma fotografia em um relevo imprimível (2.5D).
 *
 * Isto não reconstrói o objeto fotografado por todos os lados. Produz uma
 * placa em relevo baseada no brilho da imagem, útil para placas decorativas,
 * logotipos e retratos em relevo.
 */
object GeradorRelevoFoto {

    fun gerar(
        imagem: Bitmap,
        resolucao: Int = 64,
        larguraBaseMm: Float = 80f,
        espessuraBaseMm: Float = 2f,
        alturaRelevoMm: Float = 3f,
        inverterRelevo: Boolean = true
    ): DadosMalha3D {
        require(resolucao in 16..128) { "A resolução deve ficar entre 16 e 128." }
        require(larguraBaseMm > 0f && espessuraBaseMm > 0f && alturaRelevoMm > 0f) {
            "As dimensões do relevo devem ser maiores que zero."
        }

        val lado = resolucao
        // Enquadra sem deformar a fotografia, completando as bordas com branco.
        val bitmap = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val escala = min(lado.toFloat() / imagem.width, lado.toFloat() / imagem.height)
        val larguraDesenho = imagem.width * escala
        val alturaDesenho = imagem.height * escala
        val esquerda = (lado - larguraDesenho) / 2f
        val topo = (lado - alturaDesenho) / 2f
        canvas.drawBitmap(
            imagem,
            null,
            RectF(esquerda, topo, esquerda + larguraDesenho, topo + alturaDesenho),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )
        val totalVertices = lado * lado
        val profundidadeTotal = espessuraBaseMm + alturaRelevoMm
        val vertices = ArrayList<Float>(totalVertices * 6)
        val indices = ArrayList<Int>((lado - 1) * (lado - 1) * 12 + lado * 24)

        fun brilho(x: Int, y: Int): Float {
            val cor = bitmap.getPixel(x, y)
            val r = (cor shr 16) and 0xFF
            val g = (cor shr 8) and 0xFF
            val b = cor and 0xFF
            val luminancia = (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f
            val alpha = ((cor ushr 24) and 0xFF) / 255f
            val intensidade = luminancia * alpha + (1f - alpha)
            return if (inverterRelevo) 1f - intensidade else intensidade
        }

        for (y in 0 until lado) {
            for (x in 0 until lado) {
                val nx = -1f + 2f * x / (lado - 1)
                val ny = 1f - 2f * y / (lado - 1)
                val altura = espessuraBaseMm + brilho(x, y) * alturaRelevoMm
                val nz = -1f + 2f * altura / profundidadeTotal
                vertices.add(nx)
                vertices.add(ny)
                vertices.add(nz)
            }
        }

        // Fundo plano da placa, com a mesma malha XY.
        for (y in 0 until lado) {
            for (x in 0 until lado) {
                val nx = -1f + 2f * x / (lado - 1)
                val ny = 1f - 2f * y / (lado - 1)
                vertices.add(nx)
                vertices.add(ny)
                vertices.add(-1f)
            }
        }

        fun topo(x: Int, y: Int) = y * lado + x
        fun fundo(x: Int, y: Int) = totalVertices + y * lado + x
        fun tri(a: Int, b: Int, c: Int) {
            indices.add(a)
            indices.add(b)
            indices.add(c)
        }

        for (y in 0 until lado - 1) {
            for (x in 0 until lado - 1) {
                val a = topo(x, y)
                val b = topo(x + 1, y)
                val c = topo(x, y + 1)
                val d = topo(x + 1, y + 1)
                // Face superior voltada para +Z.
                tri(a, c, b)
                tri(b, c, d)

                val fa = fundo(x, y)
                val fb = fundo(x + 1, y)
                val fc = fundo(x, y + 1)
                val fd = fundo(x + 1, y + 1)
                tri(fa, fb, fc)
                tri(fb, fd, fc)
            }
        }

        // Parede superior (y = +1).
        for (x in 0 until lado - 1) {
            val a = topo(x, 0); val b = topo(x + 1, 0)
            val fa = fundo(x, 0); val fb = fundo(x + 1, 0)
            tri(a, b, fa); tri(b, fb, fa)
        }
        // Parede direita (x = +1).
        for (y in 0 until lado - 1) {
            val a = topo(lado - 1, y); val b = topo(lado - 1, y + 1)
            val fa = fundo(lado - 1, y); val fb = fundo(lado - 1, y + 1)
            tri(a, b, fa); tri(b, fb, fa)
        }
        // Parede inferior (y = -1).
        for (x in 0 until lado - 1) {
            val a = topo(x, lado - 1); val b = topo(x + 1, lado - 1)
            val fa = fundo(x, lado - 1); val fb = fundo(x + 1, lado - 1)
            tri(a, fa, b); tri(b, fa, fb)
        }
        // Parede esquerda (x = -1).
        for (y in 0 until lado - 1) {
            val a = topo(0, y); val b = topo(0, y + 1)
            val fa = fundo(0, y); val fb = fundo(0, y + 1)
            tri(a, fa, b); tri(b, fa, fb)
        }

        bitmap.recycle()
        return DadosMalha3D(vertices, indices).also {
            require(it.validar()) { "Não foi possível gerar uma malha de relevo válida." }
        }
    }
}
