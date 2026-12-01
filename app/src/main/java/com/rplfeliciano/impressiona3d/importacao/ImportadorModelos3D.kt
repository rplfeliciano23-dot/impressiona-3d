package com.rplfeliciano.impressiona3d.importacao

import com.rplfeliciano.impressiona3d.models.DadosMalha3D
import com.rplfeliciano.impressiona3d.models.Peca3D
import com.rplfeliciano.impressiona3d.models.Projeto3D
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.max
import kotlin.math.min

private const val LIMITE_ARQUIVO_BYTES = 50 * 1024 * 1024
private const val LIMITE_TRIANGULOS = 50_000
private const val LIMITE_VERTICES = 150_000

private data class VerticeImportado(val x: Float, val y: Float, val z: Float)
private data class ChaveVertice(val x: Int, val y: Int, val z: Int)
private data class MalhaImportada(
    val vertices: List<VerticeImportado>,
    val indices: List<Int>
)

fun importarModelo3D(entrada: InputStream, nomeArquivo: String): Projeto3D {
    val bytes = entrada.use { stream ->
        val buffer = ByteArray(8 * 1024)
        val output = java.io.ByteArrayOutputStream()
        var total = 0
        while (true) {
            val lidos = stream.read(buffer)
            if (lidos < 0) break
            total += lidos
            require(total <= LIMITE_ARQUIVO_BYTES) {
                "O arquivo ultrapassa o limite de 50 MB."
            }
            output.write(buffer, 0, lidos)
        }
        output.toByteArray()
    }
    require(bytes.isNotEmpty()) { "O arquivo está vazio." }

    val extensao = nomeArquivo.substringAfterLast('.', "").lowercase(Locale.ROOT)
    val malha = when (extensao) {
        "stl" -> importarStl(bytes)
        "obj" -> importarObj(bytes.toString(Charsets.UTF_8))
        "3mf" -> importar3mf(bytes)
        else -> throw IllegalArgumentException("Formato não suportado. Selecione STL, OBJ ou 3MF.")
    }
    return converterEmProjeto(malha, nomeArquivo.substringBeforeLast('.', nomeArquivo))
}

private fun importarStl(bytes: ByteArray): MalhaImportada {
    if (bytes.size >= 84) {
        val buffer = java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        val quantidade = buffer.getInt(80).toLong() and 0xFFFFFFFFL
        val tamanhoEsperado = 84L + quantidade * 50L
        if (quantidade in 1..LIMITE_TRIANGULOS.toLong() && tamanhoEsperado == bytes.size.toLong()) {
            buffer.position(84)
            val vertices = ArrayList<VerticeImportado>((quantidade * 3).toInt())
            val indices = ArrayList<Int>((quantidade * 3).toInt())
            repeat(quantidade.toInt()) {
                buffer.position(buffer.position() + 12) // normal
                repeat(3) {
                    val x = buffer.float
                    val y = buffer.float
                    val z = buffer.float
                    require(x.isFinite() && y.isFinite() && z.isFinite()) {
                        "O STL contém coordenadas inválidas."
                    }
                    vertices.add(VerticeImportado(x, y, z))
                    indices.add(indices.size)
                }
                buffer.position(buffer.position() + 2) // atributo
            }
            return MalhaImportada(vertices, indices).also(::validarMalha)
        }
    }

    val texto = bytes.toString(Charsets.UTF_8)
    val vertices = mutableListOf<VerticeImportado>()
    Regex(
        """(?im)^\s*vertex\s+([-+0-9.eE]+)\s+([-+0-9.eE]+)\s+([-+0-9.eE]+)"""
    ).findAll(texto).forEach { match ->
        require(vertices.size < LIMITE_VERTICES) { "O STL excede o limite de 150 mil vértices." }
        vertices.add(
            VerticeImportado(
                match.groupValues[1].toFloat(),
                match.groupValues[2].toFloat(),
                match.groupValues[3].toFloat()
            )
        )
    }
    require(vertices.size >= 3 && vertices.size % 3 == 0) {
        "Não foi possível reconhecer triângulos no STL."
    }
    require(vertices.size / 3 <= LIMITE_TRIANGULOS) { "O STL excede o limite de triângulos." }
    return MalhaImportada(vertices, vertices.indices.toList()).also(::validarMalha)
}

private fun importarObj(texto: String): MalhaImportada {
    val vertices = mutableListOf<VerticeImportado>()
    val indices = mutableListOf<Int>()
    texto.lineSequence().forEach { linhaOriginal ->
        val linha = linhaOriginal.substringBefore('#').trim()
        if (linha.isBlank()) return@forEach
        val partes = linha.split(Regex("\\s+"))
        when (partes.firstOrNull()) {
            "v" -> {
                require(partes.size >= 4) { "O OBJ contém um vértice incompleto." }
                val x = partes[1].toFloat()
                val y = partes[2].toFloat()
                val z = partes[3].toFloat()
                require(x.isFinite() && y.isFinite() && z.isFinite()) {
                    "O OBJ contém coordenadas inválidas."
                }
                require(vertices.size < LIMITE_VERTICES) { "O OBJ excede o limite de 150 mil vértices." }
                vertices.add(VerticeImportado(x, y, z))
            }
            "f" -> {
                require(partes.size >= 4) { "O OBJ contém uma face sem triângulo." }
                val face = partes.drop(1).map { token ->
                    val bruto = token.substringBefore('/').toIntOrNull()
                        ?: throw IllegalArgumentException("Face OBJ com índice inválido.")
                    val indice = if (bruto > 0) bruto - 1 else vertices.size + bruto
                    require(indice in vertices.indices) { "A face OBJ referencia um vértice inexistente." }
                    indice
                }
                for (i in 1 until face.lastIndex) {
                    indices.add(face[0])
                    indices.add(face[i])
                    indices.add(face[i + 1])
                }
                require(indices.size / 3 <= LIMITE_TRIANGULOS) {
                    "O OBJ excede o limite de triângulos."
                }
            }
        }
    }
    require(vertices.isNotEmpty() && indices.isNotEmpty()) {
        "O OBJ não contém vértices e faces trianguláveis."
    }
    return MalhaImportada(vertices, indices).also(::validarMalha)
}

private fun importar3mf(bytes: ByteArray): MalhaImportada {
    val modelBytes = ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
        var encontrado: ByteArray? = null
        while (true) {
            val entry = zip.nextEntry ?: break
            if (entry.name.equals("3D/3dmodel.model", ignoreCase = true) ||
                entry.name.endsWith(".model", ignoreCase = true)
            ) {
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val lidos = zip.read(buffer)
                    if (lidos < 0) break
                    total += lidos
                    require(total <= LIMITE_ARQUIVO_BYTES) { "O modelo 3MF interno é muito grande." }
                    output.write(buffer, 0, lidos)
                }
                encontrado = output.toByteArray()
                break
            }
            zip.closeEntry()
        }
        encontrado
    } ?: throw IllegalArgumentException("O pacote 3MF não contém um arquivo de modelo .model.")

    val textoXml = modelBytes.toString(Charsets.UTF_8)
    require(!textoXml.contains("<!DOCTYPE", ignoreCase = true) &&
        !textoXml.contains("<!ENTITY", ignoreCase = true)
    ) {
        "O 3MF contém declarações XML externas ou entidades não permitidas."
    }
    val factory = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
        // Alguns parsers Android não implementam todos os recursos SAX.
        // O bloqueio explícito acima também impede DTD/entidades nesses casos.
        runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
        runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
        runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        setExpandEntityReferences(false)
    }
    val document = factory.newDocumentBuilder().parse(ByteArrayInputStream(modelBytes))
    val raiz = document.documentElement
    val unidade = raiz.getAttribute("unit").ifBlank { "millimeter" }
    val fator = when (unidade.lowercase(Locale.ROOT)) {
        "micron" -> 0.001f
        "millimeter" -> 1f
        "centimeter" -> 10f
        "inch" -> 25.4f
        "foot" -> 304.8f
        "meter" -> 1000f
        else -> throw IllegalArgumentException("Unidade 3MF não reconhecida: $unidade")
    }

    val componentes = raiz.getElementsByTagNameNS("*", "component")
    require(componentes.length == 0) {
        "Este arquivo 3MF contém componentes de montagem, ainda não suportados. Exporte um único objeto."
    }
    val itensBuild = raiz.getElementsByTagNameNS("*", "item")
    require(itensBuild.length <= 1) {
        "Este arquivo 3MF contém vários itens de montagem, ainda não suportados."
    }
    if (itensBuild.length == 1) {
        val transformacao = (itensBuild.item(0) as Element).getAttribute("transform")
            .trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val identidade = listOf("1", "0", "0", "0", "1", "0", "0", "0", "1", "0", "0", "0")
        require(transformacao.isEmpty() || transformacao == identidade) {
            "A transformação do objeto 3MF ainda não é suportada. Exporte o modelo sem transformação."
        }
    }

    val vertices = mutableListOf<VerticeImportado>()
    val indices = mutableListOf<Int>()
    var quantidadeObjetosComMalha = 0
    val objetos = raiz.getElementsByTagNameNS("*", "object")
    for (i in 0 until objetos.length) {
        val objeto = objetos.item(i) as? Element ?: continue
        val malhas = objeto.getElementsByTagNameNS("*", "mesh")
        if (malhas.length == 0) continue
        quantidadeObjetosComMalha++
        require(quantidadeObjetosComMalha == 1) {
            "Este importador 3MF inicial aceita um único objeto com malha direta. Exporte cada peça separadamente."
        }
        val mesh = malhas.item(0) as Element
        val listaVertices = mesh.getElementsByTagNameNS("*", "vertex")
        val base = vertices.size
        for (v in 0 until listaVertices.length) {
            val elemento = listaVertices.item(v) as Element
            val x = elemento.getAttribute("x").toFloat() * fator
            val y = elemento.getAttribute("y").toFloat() * fator
            val z = elemento.getAttribute("z").toFloat() * fator
            require(x.isFinite() && y.isFinite() && z.isFinite()) { "O 3MF contém coordenadas inválidas." }
            require(vertices.size < LIMITE_VERTICES) { "O 3MF excede o limite de 150 mil vértices." }
            vertices.add(VerticeImportado(x, y, z))
        }
        val listaTriangulos = mesh.getElementsByTagNameNS("*", "triangle")
        for (t in 0 until listaTriangulos.length) {
            val elemento = listaTriangulos.item(t) as Element
            val a = elemento.getAttribute("v1").toInt()
            val b = elemento.getAttribute("v2").toInt()
            val c = elemento.getAttribute("v3").toInt()
            require(a in 0 until listaVertices.length && b in 0 until listaVertices.length && c in 0 until listaVertices.length) {
                "O 3MF contém uma face que aponta para vértices inexistentes."
            }
            indices.add(base + a)
            indices.add(base + b)
            indices.add(base + c)
            require(indices.size / 3 <= LIMITE_TRIANGULOS) { "O 3MF excede o limite de triângulos." }
        }
    }
    require(quantidadeObjetosComMalha == 1) {
        "Este importador 3MF inicial aceita um único objeto com malha direta. Exporte cada peça separadamente."
    }
    require(vertices.isNotEmpty() && indices.isNotEmpty()) {
        "O 3MF não contém malha triangular direta. Componentes e montagens avançadas ainda não são importados."
    }
    return MalhaImportada(vertices, indices).also(::validarMalha)
}

private fun validarMalha(malha: MalhaImportada) {
    require(malha.vertices.size >= 3 && malha.indices.isNotEmpty() && malha.indices.size % 3 == 0) {
        "A malha não contém triângulos válidos."
    }
    require(malha.vertices.size <= LIMITE_VERTICES) { "A malha possui mais de 150 mil vértices." }
    require(malha.indices.all { it in malha.vertices.indices }) {
        "A malha referencia vértices inexistentes."
    }
    require(malha.indices.size / 3 <= LIMITE_TRIANGULOS) { "A malha excede o limite de triângulos." }
}

private fun converterEmProjeto(malha: MalhaImportada, nomeOriginal: String): Projeto3D {
    // STL costuma repetir os três vértices em cada face. Compactar coordenadas
    // idênticas reduz o tamanho persistido do projeto sem alterar a geometria.
    val mapaVertices = HashMap<ChaveVertice, Int>()
    val verticesCompactos = mutableListOf<VerticeImportado>()
    val remapeamento = IntArray(malha.vertices.size)
    malha.vertices.forEachIndexed { indice, vertice ->
        val chave = ChaveVertice(vertice.x.toBits(), vertice.y.toBits(), vertice.z.toBits())
        val destino = mapaVertices.getOrPut(chave) {
            verticesCompactos.add(vertice)
            verticesCompactos.lastIndex
        }
        remapeamento[indice] = destino
    }
    val indicesCompactos = malha.indices.map { remapeamento[it] }

    val minX = verticesCompactos.minOf { it.x }
    val minY = verticesCompactos.minOf { it.y }
    val minZ = verticesCompactos.minOf { it.z }
    val maxX = verticesCompactos.maxOf { it.x }
    val maxY = verticesCompactos.maxOf { it.y }
    val maxZ = verticesCompactos.maxOf { it.z }
    val largura = max(0.1f, maxX - minX)
    val altura = max(0.1f, maxY - minY)
    val profundidade = max(0.1f, maxZ - minZ)
    val verticesNormalizados = verticesCompactos.flatMap { v ->
        listOf(
            ((v.x - minX) / largura) * 2f - 1f,
            ((v.y - minY) / altura) * 2f - 1f,
            ((v.z - minZ) / profundidade) * 2f - 1f
        )
    }
    val geometria = DadosMalha3D(verticesNormalizados, indicesCompactos)
    require(geometria.validar()) {
        geometria.diagnosticar().joinToString(" ")
    }
    val nome = nomeOriginal.trim().ifBlank { "Modelo importado" }.take(80)
    val peca = Peca3D(
        nome = nome,
        tipo = "Malha importada",
        largura = largura,
        profundidade = profundidade,
        altura = altura,
        malhaPersonalizada = geometria
    )
    return Projeto3D(nome = nome, pecas = listOf(peca), naBiblioteca = true)
}
