package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import java.util.Locale
import kotlin.math.sqrt

/**
 * Métricas geométricas para inspeção avançada da malha.
 *
 * As medidas usam as unidades locais da malha. Não converte automaticamente
 * para milímetros porque a escala física pertence à peça no projeto.
 */
object AnaliseAvancadaMalha {

    fun analisar(malha: Malha3D): List<String> {
        val dados = DadosMalha3D(
            vertices = malha.vertices.flatMap { listOf(it.x, it.y, it.z) },
            indices = malha.faces.flatMap { listOf(it.a, it.b, it.c) }
        )
        val erros = dados.diagnosticar()
        if (erros.isNotEmpty()) return erros

        val area = calcularAreaSuperficial(malha)
        val volumeAssinado = calcularVolumeAssinado(malha)
        val diagnosticoTopologico = dados.diagnosticarTopologia()
        val superficieFechadaOrientada = diagnosticoTopologico.none {
            it.contains("aresta aberta", ignoreCase = true) ||
                it.contains("arestas abertas", ignoreCase = true) ||
                it.contains("compartilhada por mais", ignoreCase = true) ||
                it.contains("orientação inconsistente", ignoreCase = true)
        }
        val componentes = if (malha.faces.isEmpty()) {
            0
        } else {
            FerramentasTopologicas3D.separarComponentesConectados(malha).size
        }

        return buildList {
            add("Área superficial: ${formatar(area)} u².")
            if (superficieFechadaOrientada) {
                add("Volume geométrico: ${formatar(kotlin.math.abs(volumeAssinado))} u³.")
                add(
                    if (volumeAssinado < 0.0) {
                        "Orientação global: invertida (volume assinado negativo)."
                    } else {
                        "Orientação global: externa/positiva."
                    }
                )
            } else {
                add("Volume não calculado: a malha não apresenta uma superfície fechada e orientada de forma consistente.")
            }
            add(
                when (componentes) {
                    0 -> "Componentes conectados: nenhum."
                    1 -> "Componentes conectados: 1."
                    else -> "Componentes conectados: $componentes. A malha contém partes desconectadas."
                }
            )
            addAll(diagnosticoTopologico)
            add("Medidas em unidades locais da malha, não em milímetros. Esta análise não substitui a validação no fatiador.")
        }.distinct()
    }

    fun calcularAreaSuperficial(malha: Malha3D): Double {
        var areaTotal = 0.0
        for (face in malha.faces) {
            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]

            val ux = (b.x - a.x).toDouble()
            val uy = (b.y - a.y).toDouble()
            val uz = (b.z - a.z).toDouble()
            val vx = (c.x - a.x).toDouble()
            val vy = (c.y - a.y).toDouble()
            val vz = (c.z - a.z).toDouble()

            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            areaTotal += sqrt(nx * nx + ny * ny + nz * nz) * 0.5
        }
        return areaTotal
    }

    fun calcularVolumeAssinado(malha: Malha3D): Double {
        var volume = 0.0
        for (face in malha.faces) {
            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]
            volume += (
                a.x.toDouble() * (b.y.toDouble() * c.z - b.z.toDouble() * c.y) +
                    a.y.toDouble() * (b.z.toDouble() * c.x - b.x.toDouble() * c.z) +
                    a.z.toDouble() * (b.x.toDouble() * c.y - b.y.toDouble() * c.x)
                ) / 6.0
        }
        return volume
    }

    private fun formatar(valor: Double): String =
        String.format(Locale.US, "%.3f", valor)
}
