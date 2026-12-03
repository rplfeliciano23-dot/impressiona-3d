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
            indices.add(segmento)
            indices.add(proximo)

            indices.add(centroSuperior)
            indices.add(ultimoAnel + proximo)
            indices.add(ultimoAnel + segmento)
        }

        return DadosMalha3D(vertices = vertices, indices = indices)
    }

    /**
     * Vaso realmente oco: parede lateral, borda superior e fundo com
     * espessura. A cavidade fica aberta no topo e a superfície forma
     * uma única casca fechada, pronta para fatiamento.
     */
    fun criarVasoOco(
        segmentos: Int = 64,
        aneis: Int = 40,
        espessuraParede: Float = 0.055f,
        espessuraBase: Float = 0.10f,
        intensidadeOndulacao: Float = 0.025f
    ): DadosMalha3D {
        require(segmentos >= 12) { "Use pelo menos 12 segmentos." }
        require(aneis >= 8) { "Use pelo menos 8 anéis." }
        require(espessuraParede in 0.02f..0.12f) {
            "A parede deve ter espessura entre 0,02 e 0,12."
        }
        require(espessuraBase in 0.05f..0.25f) {
            "A base deve ter espessura entre 0,05 e 0,25."
        }
        require(intensidadeOndulacao in 0f..0.08f) {
            "A ondulação deve ficar entre 0 e 0,08."
        }

        val vertices = ArrayList<Float>((aneis * 2 + 2) * segmentos * 3)
        val indices = ArrayList<Int>((aneis * 2 + 1) * segmentos * 6)

        fun raioExterno(t: Float, angulo: Double): Float {
            val bojo = sin(PI * t).toFloat()
            val gargalo = kotlin.math.exp(-(((t - 0.76f) / 0.105f).let { it * it }))
            val base = 0.31f + 0.17f * bojo - 0.105f * gargalo
            val borda = if (t > 0.91f) ((t - 0.91f) / 0.09f) * 0.055f else 0f
            val ondulacao = intensidadeOndulacao *
                sin(angulo * 5.0 + t * PI * 1.5).toFloat()
            return (base + borda + ondulacao).coerceAtLeast(0.16f)
        }

        fun adicionarAnel(t: Float, interno: Boolean) {
            for (segmento in 0 until segmentos) {
                val angulo = 2.0 * PI * segmento / segmentos
                val raio = raioExterno(t, angulo) -
                    if (interno) espessuraParede else 0f
                val torcao = 0.10 * sin(t * PI * 2.0)
                val a = angulo + torcao
                vertices.add((cos(a) * raio).toFloat())
                vertices.add(-1f + 2f * t)
                vertices.add((sin(a) * raio).toFloat())
            }
        }

        // Parede externa, subindo da base até a borda.
        for (anel in 0..aneis) {
            adicionarAnel(anel.toFloat() / aneis, interno = false)
        }

        // Parede interna, descendo até o topo do fundo espesso.
        val tInternoMinimo = espessuraBase / 2f
        for (anel in aneis downTo 0) {
            val progresso = anel.toFloat() / aneis
            val t = tInternoMinimo + (1f - tInternoMinimo) * progresso
            adicionarAnel(t, interno = true)
        }

        val totalAnéis = vertices.size / 3 / segmentos
        for (anel in 0 until totalAnéis - 1) {
            val atual = anel * segmentos
            val proximoAnel = (anel + 1) * segmentos
            for (segmento in 0 until segmentos) {
                val seguinte = (segmento + 1) % segmentos
                val a = atual + segmento
                val b = atual + seguinte
                val c = proximoAnel + segmento
                val d = proximoAnel + seguinte
                indices.add(a); indices.add(c); indices.add(b)
                indices.add(b); indices.add(c); indices.add(d)
            }
        }

        // Fecha o fundo com um anel anular entre a base externa e a
        // extremidade inferior da parede interna.
        val anelExternoBase = 0
        val anelInternoBase = (totalAnéis - 1) * segmentos
        for (segmento in 0 until segmentos) {
            val seguinte = (segmento + 1) % segmentos
            val externoAtual = anelExternoBase + segmento
            val externoSeguinte = anelExternoBase + seguinte
            val internoAtual = anelInternoBase + segmento
            val internoSeguinte = anelInternoBase + seguinte
            // A orientação precisa ser oposta às bordas abertas das duas paredes.
            indices.add(externoAtual); indices.add(externoSeguinte); indices.add(internoAtual)
            indices.add(externoSeguinte); indices.add(internoSeguinte); indices.add(internoAtual)
        }

        return DadosMalha3D(vertices = vertices, indices = indices)
    }

}
