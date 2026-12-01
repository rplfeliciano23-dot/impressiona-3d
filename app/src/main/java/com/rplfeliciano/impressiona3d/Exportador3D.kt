package com.rplfeliciano.impressiona3d

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import java.util.Locale

/* Exportação de montagens 3D para OBJ e STL ASCII. */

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
                    ponto(malha.indices[i]),
                    ponto(malha.indices[i + 1]),
                    ponto(malha.indices[i + 2])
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

fun exportarObj(projeto: Projeto3D): String {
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

fun exportarStlAscii(projeto: Projeto3D): String {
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
