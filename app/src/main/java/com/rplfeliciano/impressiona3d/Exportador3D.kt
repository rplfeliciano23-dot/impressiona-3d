package com.rplfeliciano.impressiona3d

import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import java.util.Locale
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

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
    if (malha != null) {
        require(malha.validar()) {
            "A peça ${peca.nome} possui uma malha inválida. Corrija o diagnóstico antes de exportar."
        }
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

    val transformados = resultado.map {
        Triangulo3D(
            transformarPonto(it.a, peca),
            transformarPonto(it.b, peca),
            transformarPonto(it.c, peca)
        )
    }
    transformados.forEachIndexed { indice, triangulo ->
        val pontos = listOf(triangulo.a, triangulo.b, triangulo.c)
        require(pontos.all { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }) {
            "A peça ${peca.nome} gerou coordenadas não finitas no triângulo $indice."
        }
        val ux = triangulo.b.x - triangulo.a.x
        val uy = triangulo.b.y - triangulo.a.y
        val uz = triangulo.b.z - triangulo.a.z
        val vx = triangulo.c.x - triangulo.a.x
        val vy = triangulo.c.y - triangulo.a.y
        val vz = triangulo.c.z - triangulo.a.z
        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx
        require((nx * nx + ny * ny + nz * nz).isFinite() &&
            (nx * nx + ny * ny + nz * nz) > 1e-12f) {
            "A peça ${peca.nome} contém o triângulo degenerado $indice."
        }
    }
    return transformados
}

fun exportarObj(projeto: Projeto3D): String {
    fun Float.objFormato(): String = String.format(Locale.US, "%.6f", this)
    return buildString {
        appendLine("# Impressiona 3D")
        appendLine("# Projeto: ${projeto.nome.replace(Regex("[\\r\\n]"), " ")}")
        var indiceGlobal = 1
        val pecasVisiveis = projeto.pecas.filter { it.visivel }
        require(pecasVisiveis.isNotEmpty()) { "Não há peças visíveis para exportar." }
        pecasVisiveis.forEach { peca ->
            appendLine("o ${peca.nome.replace(Regex("[^A-Za-z0-9_-]"), "_")}")
            val vertices = mutableListOf<Vetor3>()
            val indices = linkedMapOf<Triple<Int, Int, Int>, Int>()
            val faces = mutableListOf<Triple<Int, Int, Int>>()
            fun indice(ponto: Vetor3): Int {
                val chave = Triple(ponto.x.toBits(), ponto.y.toBits(), ponto.z.toBits())
                return indices.getOrPut(chave) {
                    vertices += ponto
                    vertices.lastIndex + indiceGlobal
                }
            }
            triangulosDaPeca(peca).forEach { t ->
                faces += Triple(indice(t.a), indice(t.b), indice(t.c))
            }
            vertices.forEach { v ->
                appendLine("v ${v.x.objFormato()} ${v.y.objFormato()} ${v.z.objFormato()}")
            }
            faces.forEach { (a, b, c) -> appendLine("f $a $b $c") }
            indiceGlobal += vertices.size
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

        val pecasVisiveis = projeto.pecas.filter { it.visivel }
        require(pecasVisiveis.isNotEmpty()) { "Não há peças visíveis para exportar." }
        pecasVisiveis.forEach { peca ->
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

/**
 * Exporta uma montagem como pacote 3MF básico (Core), com unidades em milímetros.
 * As peças são combinadas em um único objeto de malha, preservando coordenadas
 * e triângulos. Materiais e hierarquia de montagem não são serializados nesta versão.
 */
fun exportar3mf(projeto: Projeto3D): ByteArray {
    require(projeto.pecas.isNotEmpty()) { "O projeto não possui peças para exportar." }
    val pecasVisiveis = projeto.pecas.filter { it.visivel }
    require(pecasVisiveis.isNotEmpty()) { "Não há peças visíveis para exportar." }
    val triangulosPorPeca = pecasVisiveis.map(::triangulosDaPeca)
    val quantidadeTriangulos = triangulosPorPeca.sumOf { it.size }
    require(quantidadeTriangulos > 0) { "O projeto não possui triângulos para exportar." }
    require(quantidadeTriangulos <= 250_000) { "O projeto excede o limite de 250 mil triângulos para exportação 3MF." }
    val verticesUnicos = mutableListOf<Vetor3>()
    val triangulosIndexados = mutableListOf<Triple<Int, Int, Int>>()
    // A deduplicação é local a cada peça: sólidos diferentes não podem virar
    // uma única topologia apenas porque encostam nas mesmas coordenadas.
    pecasVisiveis.zip(triangulosPorPeca).forEach { (peca, triangulosDaPeca) ->
        val indicesDaPeca = linkedMapOf<Triple<Int, Int, Int>, Int>()
        fun indice(ponto: Vetor3): Int {
            val chave = Triple(
                if (ponto.x == 0f) 0f.toBits() else ponto.x.toBits(),
                if (ponto.y == 0f) 0f.toBits() else ponto.y.toBits(),
                if (ponto.z == 0f) 0f.toBits() else ponto.z.toBits()
            )
            return indicesDaPeca.getOrPut(chave) {
                verticesUnicos += ponto
                verticesUnicos.lastIndex
            }
        }
        triangulosDaPeca.forEach { triangulo ->
            triangulosIndexados += Triple(indice(triangulo.a), indice(triangulo.b), indice(triangulo.c))
        }
    }
    fun xml(texto: String): String = texto
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
    fun Float.formato3mf(): String = String.format(Locale.US, "%.6f", this)
    val modelo = buildString {
        appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
        appendLine("<model unit=\"millimeter\" xml:lang=\"pt-BR\" xmlns=\"http://schemas.microsoft.com/3dmanufacturing/core/2015/02\">")
        appendLine("  <metadata name=\"Title\">${xml(projeto.nome)}</metadata>")
        appendLine("  <resources>")
        appendLine("    <object id=\"1\" type=\"model\" name=\"${xml(projeto.nome)}\">")
        appendLine("      <mesh>")
        appendLine("        <vertices>")
        verticesUnicos.forEach { v ->
            appendLine("          <vertex x=\"${v.x.formato3mf()}\" y=\"${v.y.formato3mf()}\" z=\"${v.z.formato3mf()}\"/>")
        }
        appendLine("        </vertices>")
        appendLine("        <triangles>")
        triangulosIndexados.forEach { (a, b, c) ->
            appendLine("          <triangle v1=\"$a\" v2=\"$b\" v3=\"$c\"/>")
        }
        appendLine("        </triangles>")
        appendLine("      </mesh>")
        appendLine("    </object>")
        appendLine("  </resources>")
        appendLine("  <build><item objectid=\"1\"/></build>")
        appendLine("</model>")
    }
    val tipos = """<?xml version="1.0" encoding="UTF-8"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="model" ContentType="application/vnd.ms-package.3dmanufacturing-3dmodel+xml"/>
</Types>"""
    val relacionamentos = """<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Target="/3D/3dmodel.model" Id="rel0" Type="http://schemas.microsoft.com/3dmanufacturing/2013/01/3dmodel"/>
</Relationships>"""
    val output = ByteArrayOutputStream()
    ZipOutputStream(output).use { zip ->
        fun adicionar(caminho: String, conteudo: String) {
            zip.putNextEntry(ZipEntry(caminho))
            zip.write(conteudo.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        adicionar("[Content_Types].xml", tipos)
        adicionar("_rels/.rels", relacionamentos)
        adicionar("3D/3dmodel.model", modelo)
    }
    return output.toByteArray()
}
