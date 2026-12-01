package com.rplfeliciano.impressiona3d.data

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Gera malhas suaves e fechadas para modelos orgânicos da biblioteca.
 *
 * As coordenadas ficam no intervalo aproximado de -1 a 1 porque o
 * visualizador aplica a escala física da Peca3D sobre a malha.
 */
object FabricaMalhasOrganicas {

    /**
     * Vaso decorativo de perfil curvo, gargalo suave e borda alargada.
     * A malha é fechada, triangulada e adequada para edição/exportação.
     */
    fun criarVasoOndulado(
        segmentos: Int = 64,
        aneis: Int = 40,
        intensidadeOndulacao: Float = 0.035f
    ): DadosMalha3D {
        require(segmentos >= 12) { "Use pelo menos 12 segmentos." }
        require(aneis >= 8) { "Use pelo menos 8 anéis." }
        require(intensidadeOndulacao in 0f..0.12f) {
            "A ondulação deve ficar entre 0 e 0,12."
        }

        val vertices = ArrayList<Float>((aneis + 1) * segmentos * 3 + 6)
        val indices = ArrayList<Int>(aneis * segmentos * 6 + segmentos * 6)

        for (anel in 0..aneis) {
            val t = anel.toFloat() / aneis
            val y = -1f + 2f * t

            // Bojo central, ombro estreito e boca levemente aberta.
            val bojo = sin(PI * t).toFloat()
            val gargalo = kotlin.math.exp(-((t - 0.76f) / 0.105f).let { it * it })
            val base = 0.31f + 0.17f * bojo - 0.105f * gargalo
            val borda = if (t > 0.91f) ((t - 0.91f) / 0.09f) * 0.055f else 0f
            val raio = (base + borda).coerceAtLeast(0.16f)

            for (segmento in 0 until segmentos) {
                val angulo = 2.0 * PI * segmento / segmentos
                val ondulacao = intensidadeOndulacao *
                    sin(angulo * 5.0 + t * PI * 1.5).toFloat()
                val raioLocal = (raio + ondulacao).coerceAtLeast(0.12f)
                val torcao = 0.10 * sin(t * PI * 2.0)
                val a = angulo + torcao
                vertices.add((cos(a) * raioLocal).toFloat())
                vertices.add(y)
                vertices.add((sin(a) * raioLocal).toFloat())
            }
        }

        // Superfície lateral com orientação externa consistente.
        for (anel in 0 until aneis) {
            val inferior = anel * segmentos
            val superior = (anel + 1) * segmentos
            for (segmento in 0 until segmentos) {
                val proximo = (segmento + 1) % segmentos
                val a = inferior + segmento
                val b = inferior + proximo
                val c = superior + segmento
                val d = superior + proximo

                indices.add(a); indices.add(c); indices.add(b)
                indices.add(b); indices.add(c); indices.add(d)
            }
        }

        // Tampas centrais fecham a base e a boca. A boca permanece sólida
        // nesta versão inicial; a espessura/abertura será uma operação própria.
        val centroInferior = vertices.size / 3
        vertices.add(0f); vertices.add(-1f); vertices.add(0f)
        val centroSuperior = vertices.size / 3
        vertices.add(0f); vertices.add(1f); vertices.add(0f)

        val ultimoAnel = aneis * segmentos
        for (segmento in 0 until segmentos) {
            val proximo = (segmento + 1) % segmentos
            indices.add(centroInferior)
            indices.add(proximo)
            indices.add(segmento)

            indices.add(centroSuperior)
            indices.add(ultimoAnel + segmento)
            indices.add(ultimoAnel + proximo)
        }

        return DadosMalha3D(vertices = vertices, indices = indices)
    }
}
