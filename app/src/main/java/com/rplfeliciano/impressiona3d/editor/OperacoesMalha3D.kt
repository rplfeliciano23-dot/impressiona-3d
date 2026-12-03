package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.Face3D
import com.rplfeliciano.impressiona3d.models.Malha3D
import com.rplfeliciano.impressiona3d.models.Vertice3D
import kotlin.math.abs

/** Operações geométricas determinísticas sobre malhas triangulares. */
object OperacoesMalha3D {

    enum class Eixo { X, Y, Z }

    fun moverVertice(malha: Malha3D, indice: Int, x: Float, y: Float, z: Float): Malha3D {
        require(indice in malha.vertices.indices) { "Vértice não encontrado." }
        require(x.isFinite() && y.isFinite() && z.isFinite()) { "As coordenadas precisam ser números válidos." }
        val novosVertices = malha.vertices.toMutableList()
        novosVertices[indice] = Vertice3D(x, y, z)
        return malha.copy(vertices = novosVertices)
    }

    fun deslocarVertice(malha: Malha3D, indice: Int, deslocamentoX: Float, deslocamentoY: Float, deslocamentoZ: Float): Malha3D {
        require(indice in malha.vertices.indices) { "Vértice não encontrado." }
        val atual = malha.vertices[indice]
        return moverVertice(malha, indice, atual.x + deslocamentoX, atual.y + deslocamentoY, atual.z + deslocamentoZ)
    }

    /** Desloca os dois extremos da aresta mantendo a conectividade da malha. */
    fun deslocarAresta(
        malha: Malha3D,
        aresta: Pair<Int, Int>,
        deslocamentoX: Float,
        deslocamentoY: Float,
        deslocamentoZ: Float
    ): Malha3D {
        val (a, b) = aresta
        require(a in malha.vertices.indices && b in malha.vertices.indices && a != b) {
            "A aresta selecionada não é válida."
        }
        require(listOf(deslocamentoX, deslocamentoY, deslocamentoZ).all { it.isFinite() }) {
            "O deslocamento precisa conter valores válidos."
        }
        val vertices = malha.vertices.toMutableList()
        listOf(a, b).forEach { indice ->
            val atual = vertices[indice]
            vertices[indice] = Vertice3D(
                atual.x + deslocamentoX,
                atual.y + deslocamentoY,
                atual.z + deslocamentoZ
            )
        }
        return malha.copy(vertices = vertices)
    }

    fun deslocarMalha(malha: Malha3D, x: Float, y: Float, z: Float): Malha3D {
        require(x.isFinite() && y.isFinite() && z.isFinite()) { "O deslocamento precisa ser válido." }
        return malha.copy(vertices = malha.vertices.map { Vertice3D(it.x + x, it.y + y, it.z + z) })
    }

    fun escalarMalha(malha: Malha3D, escalaX: Float, escalaY: Float, escalaZ: Float): Malha3D {
        require(escalaX > 0f && escalaY > 0f && escalaZ > 0f &&
            escalaX.isFinite() && escalaY.isFinite() && escalaZ.isFinite()) {
            "Os fatores de escala precisam ser positivos e válidos."
        }
        return malha.copy(vertices = malha.vertices.map {
            Vertice3D(it.x * escalaX, it.y * escalaY, it.z * escalaZ)
        })
    }

    /**
     * Espelha a geometria em relação ao plano que passa pela origem.
     * A ordem dos vértices das faces é invertida para manter a orientação
     * das normais após a reflexão.
     */
    fun espelharMalha(malha: Malha3D, eixo: Eixo): Malha3D {
        val vertices = malha.vertices.map { v ->
            when (eixo) {
                Eixo.X -> Vertice3D(-v.x, v.y, v.z)
                Eixo.Y -> Vertice3D(v.x, -v.y, v.z)
                Eixo.Z -> Vertice3D(v.x, v.y, -v.z)
            }
        }
        return malha.copy(
            vertices = vertices,
            faces = malha.faces.map { Face3D(it.a, it.c, it.b) }
        )
    }

    /** Junta duas malhas sem realizar união booleana ou soldagem de vértices. */
    fun combinarMalhas(primeira: Malha3D, segunda: Malha3D, nome: String = "Malha combinada"): Malha3D {
        val deslocamento = primeira.vertices.size
        return Malha3D(
            nome = nome,
            vertices = primeira.vertices + segunda.vertices,
            faces = primeira.faces + segunda.faces.map {
                Face3D(it.a + deslocamento, it.b + deslocamento, it.c + deslocamento)
            }
        )
    }

    /** Remove faces inválidas, duplicadas (mesmo triângulo em qualquer ordem) ou degeneradas. */
    fun removerFacesDegeneradas(malha: Malha3D, tolerancia: Float = 1e-6f): Malha3D {
        require(tolerancia >= 0f && tolerancia.isFinite()) { "Tolerância inválida." }
        val facesVistas = HashSet<List<Int>>()
        val facesValidas = malha.faces.filter { face ->
            val indices = listOf(face.a, face.b, face.c)
            if (indices.any { it !in malha.vertices.indices } || indices.toSet().size != 3) {
                return@filter false
            }
            val chave = indices.sorted()
            if (!facesVistas.add(chave)) return@filter false

            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]
            if (listOf(a.x, a.y, a.z, b.x, b.y, b.z, c.x, c.y, c.z).any { !it.isFinite() }) {
                return@filter false
            }
            val ux = b.x - a.x
            val uy = b.y - a.y
            val uz = b.z - a.z
            val vx = c.x - a.x
            val vy = c.y - a.y
            val vz = c.z - a.z
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            val areaDupla = nx * nx + ny * ny + nz * nz
            areaDupla.isFinite() && areaDupla > tolerancia * tolerancia
        }
        return malha.copy(faces = facesValidas)
    }


    /**
     * Extruda uma face triangular mantendo a face original como base e criando
     * três paredes laterais. O vetor é expresso nas mesmas unidades da malha.
     */
    fun extrudarFace(malha: Malha3D, indiceFace: Int, dx: Float, dy: Float, dz: Float): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        require(dx.isFinite() && dy.isFinite() && dz.isFinite()) { "O deslocamento precisa ser válido." }
        require(dx * dx + dy * dy + dz * dz > 1e-12f) { "Informe um deslocamento diferente de zero." }
        require(malha.faces.all { f ->
            listOf(f.a, f.b, f.c).all { it in malha.vertices.indices } &&
                setOf(f.a, f.b, f.c).size == 3
        }) { "A malha possui faces com índices inválidos ou vértices repetidos." }
        val face = malha.faces[indiceFace]
        val base = malha.vertices
        val origem = base[face.a]
        val bInicial = base[face.b]
        val cInicial = base[face.c]
        val uxInicial = bInicial.x - origem.x
        val uyInicial = bInicial.y - origem.y
        val uzInicial = bInicial.z - origem.z
        val vxInicial = cInicial.x - origem.x
        val vyInicial = cInicial.y - origem.y
        val vzInicial = cInicial.z - origem.z
        val nxInicial = uyInicial * vzInicial - uzInicial * vyInicial
        val nyInicial = uzInicial * vxInicial - uxInicial * vzInicial
        val nzInicial = uxInicial * vyInicial - uyInicial * vxInicial
        require((nxInicial * nxInicial + nyInicial * nyInicial + nzInicial * nzInicial).let { it.isFinite() && it > 1e-12f }) {
            "Não é possível extrudar uma face degenerada."
        }
        val novos = base.toMutableList()
        val novosIndices = listOf(face.a, face.b, face.c).map { indice ->
            val v = base[indice]
            novos.add(Vertice3D(v.x + dx, v.y + dy, v.z + dz))
            novos.lastIndex
        }
        val (a, b, c) = novosIndices
        val paredes = listOf(
            Face3D(face.a, face.b, b), Face3D(face.a, b, a),
            Face3D(face.b, face.c, c), Face3D(face.b, c, b),
            Face3D(face.c, face.a, a), Face3D(face.c, a, c)
        )
        val arestasDaFace = listOf(
            minOf(face.a, face.b) to maxOf(face.a, face.b),
            minOf(face.b, face.c) to maxOf(face.b, face.c),
            minOf(face.c, face.a) to maxOf(face.c, face.a)
        )
        val incidencias = malha.faces.flatMap { f ->
            listOf(
                minOf(f.a, f.b) to maxOf(f.a, f.b),
                minOf(f.b, f.c) to maxOf(f.b, f.c),
                minOf(f.c, f.a) to maxOf(f.c, f.a)
            )
        }.groupingBy { it }.eachCount()
        require(arestasDaFace.all { (incidencias[it] ?: 0) <= 2 }) {
            "Não é possível extrudar uma face ligada a uma aresta não-manifold."
        }
        // Uma face totalmente isolada pode servir de base de um prisma.
        // Se compartilhar qualquer aresta, a face original precisa sair para não criar sobreposição.
        val faceBaseDeveSerMantida = arestasDaFace.all { (incidencias[it] ?: 0) == 1 }
        val facesBase = if (faceBaseDeveSerMantida) malha.faces else
            malha.faces.filterIndexed { indice, _ -> indice != indiceFace }
        return malha.copy(
            nome = malha.nome,
            vertices = novos,
            faces = facesBase + Face3D(a, b, c) + paredes
        )
    }

    /**
     * Divide uma aresta em seu ponto médio e subdivide todos os triângulos
     * incidentes, preservando a orientação de cada face.
     */

    fun dividirArestas(malha: Malha3D, arestasSelecionadas: Set<Pair<Int, Int>>): Malha3D {
        require(arestasSelecionadas.isNotEmpty()) { "Selecione ao menos uma aresta." }
        val existentes = malha.faces.flatMap { f ->
            listOf(f.a to f.b, f.b to f.c, f.c to f.a).map { minOf(it.first,it.second) to maxOf(it.first,it.second) }
        }.toSet()
        val selecionadas = arestasSelecionadas.map { minOf(it.first,it.second) to maxOf(it.first,it.second) }.toSet()
        require(selecionadas.all { it in existentes }) { "Uma ou mais arestas não pertencem à malha." }
        val vertices = malha.vertices.toMutableList()
        val meios = mutableMapOf<Pair<Int,Int>,Int>()
        selecionadas.forEach { (a,b) ->
            require(a in malha.vertices.indices && b in malha.vertices.indices && a != b) { "Aresta inválida." }
            val va=malha.vertices[a]; val vb=malha.vertices[b]
            require(listOf(va.x,va.y,va.z,vb.x,vb.y,vb.z).all { it.isFinite() }) { "Aresta com coordenadas inválidas." }
            meios[a to b]=vertices.size
            vertices += Vertice3D((va.x+vb.x)/2f,(va.y+vb.y)/2f,(va.z+vb.z)/2f)
        }
        fun mid(a:Int,b:Int)=meios[minOf(a,b) to maxOf(a,b)]
        val faces=mutableListOf<Face3D>()
        malha.faces.forEach { f ->
            val ab=mid(f.a,f.b); val bc=mid(f.b,f.c); val ca=mid(f.c,f.a)
            when(listOf(ab,bc,ca).count { it!=null }) {
                0 -> faces += f
                1 -> when {
                    ab!=null -> { faces += Face3D(f.a,ab,f.c); faces += Face3D(ab,f.b,f.c) }
                    bc!=null -> { faces += Face3D(f.b,bc,f.a); faces += Face3D(bc,f.c,f.a) }
                    else -> { faces += Face3D(f.c,ca!!,f.b); faces += Face3D(ca,f.a,f.b) }
                }
                2 -> when {
                    ab!=null && bc!=null -> { faces += Face3D(f.b,bc,ab); faces += Face3D(f.a,ab,f.c); faces += Face3D(ab,bc,f.c) }
                    bc!=null && ca!=null -> { faces += Face3D(f.c,ca,bc); faces += Face3D(f.b,bc,f.a); faces += Face3D(bc,ca,f.a) }
                    else -> { faces += Face3D(f.a,ab!!,ca!!); faces += Face3D(f.b,f.c,ab); faces += Face3D(f.c,ca,ab) }
                }
                else -> {
                    faces += Face3D(f.a,ab!!,ca!!)
                    faces += Face3D(ab,f.b,bc!!)
                    faces += Face3D(ca,bc,f.c)
                    faces += Face3D(ab,bc,ca)
                }
            }
        }
        return malha.copy(vertices=vertices,faces=faces)
    }

    fun dividirAresta(malha: Malha3D, aresta: Pair<Int, Int>): Malha3D {
        val (a, b) = aresta
        require(a in malha.vertices.indices && b in malha.vertices.indices && a != b) {
            "A aresta selecionada não é válida."
        }
        require(malha.faces.any { f ->
            val ids = listOf(f.a, f.b, f.c)
            ids.indices.any { i ->
                val u = ids[i]
                val v = ids[(i + 1) % 3]
                (u == a && v == b) || (u == b && v == a)
            }
        }) { "Os vértices informados não formam uma aresta da malha." }
        val va = malha.vertices[a]
        val vb = malha.vertices[b]
        val meio = malha.vertices.size
        val novoVertice = Vertice3D(
            (va.x + vb.x) * 0.5f,
            (va.y + vb.y) * 0.5f,
            (va.z + vb.z) * 0.5f
        )
        val novasFaces = mutableListOf<Face3D>()
        malha.faces.forEach { face ->
            val ids = listOf(face.a, face.b, face.c)
            val arestaLocal = ids.indices.firstOrNull { i ->
                val u = ids[i]
                val v = ids[(i + 1) % 3]
                (u == a && v == b) || (u == b && v == a)
            }
            if (arestaLocal == null) {
                novasFaces += face
            } else {
                val u = ids[arestaLocal]
                val v = ids[(arestaLocal + 1) % 3]
                val w = ids[(arestaLocal + 2) % 3]
                novasFaces += Face3D(u, meio, w)
                novasFaces += Face3D(meio, v, w)
            }
        }
        return malha.copy(vertices = malha.vertices + novoVertice, faces = novasFaces)
    }

    /** Cria uma face triangular usando três vértices existentes e distintos. */
    fun criarFacePorVertices(malha: Malha3D, a: Int, b: Int, c: Int): Malha3D {
        require(listOf(a, b, c).all { it in malha.vertices.indices } && setOf(a, b, c).size == 3) {
            "Selecione três vértices diferentes e válidos."
        }
        val va = malha.vertices[a]
        val vb = malha.vertices[b]
        val vc = malha.vertices[c]
        val ux = vb.x - va.x; val uy = vb.y - va.y; val uz = vb.z - va.z
        val vx = vc.x - va.x; val vy = vc.y - va.y; val vz = vc.z - va.z
        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx
        require((nx * nx + ny * ny + nz * nz) > 1e-12f) {
            "Os três vértices estão alinhados e não formam uma face."
        }
        val chave = setOf(a, b, c)
        require(malha.faces.none { setOf(it.a, it.b, it.c) == chave }) {
            "Essa face já existe."
        }
        return malha.copy(faces = malha.faces + Face3D(a, b, c))
    }

    /**
     * Cria um inset triangular, preservando o contorno original e gerando
     * uma faixa de transição entre a borda e a face interna.
     * fator representa a fração do caminho de cada vértice até o centroide.
     */
    fun insetFace(malha: Malha3D, indiceFace: Int, fator: Float): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        require(fator > 0f && fator < 0.95f && fator.isFinite()) {
            "O inset precisa estar entre 0 e 0,95."
        }
        val face = malha.faces[indiceFace]
        require(listOf(face.a, face.b, face.c).all { it in malha.vertices.indices } &&
            setOf(face.a, face.b, face.c).size == 3) {
            "A face possui índices inválidos."
        }
        val a = malha.vertices[face.a]
        val b = malha.vertices[face.b]
        val c = malha.vertices[face.c]
        val centroX = (a.x + b.x + c.x) / 3f
        val centroY = (a.y + b.y + c.y) / 3f
        val centroZ = (a.z + b.z + c.z) / 3f
        fun interior(v: Vertice3D) = Vertice3D(
            v.x + (centroX - v.x) * fator,
            v.y + (centroY - v.y) * fator,
            v.z + (centroZ - v.z) * fator
        )
        val vertices = malha.vertices.toMutableList()
        val ia = vertices.size; vertices += interior(a)
        val ib = vertices.size; vertices += interior(b)
        val ic = vertices.size; vertices += interior(c)
        val faces = malha.faces.toMutableList()
        faces.removeAt(indiceFace)
        faces.addAll(indiceFace, listOf(
            Face3D(face.a, face.b, ib), Face3D(face.a, ib, ia),
            Face3D(face.b, face.c, ic), Face3D(face.b, ic, ib),
            Face3D(face.c, face.a, ia), Face3D(face.c, ia, ic),
            Face3D(ia, ib, ic)
        ))
        return malha.copy(vertices = vertices, faces = faces)
    }

    /** Extruda a face ao longo de sua normal geométrica unitária. */
    fun extrudarFacePelaNormal(malha: Malha3D, indiceFace: Int, distancia: Float): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        require(distancia.isFinite() && kotlin.math.abs(distancia) > 1e-6f) {
            "A distância de extrusão precisa ser válida e diferente de zero."
        }
        val face = malha.faces[indiceFace]
        val a = malha.vertices[face.a]
        val b = malha.vertices[face.b]
        val c = malha.vertices[face.c]
        val ux = b.x - a.x; val uy = b.y - a.y; val uz = b.z - a.z
        val vx = c.x - a.x; val vy = c.y - a.y; val vz = c.z - a.z
        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx
        val comprimento = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz)
        require(comprimento.isFinite() && comprimento > 1e-8f) { "A face não possui uma normal válida." }
        return extrudarFace(
            malha, indiceFace,
            nx / comprimento * distancia,
            ny / comprimento * distancia,
            nz / comprimento * distancia
        )
    }

    /** Remove somente a face selecionada. A abertura resultante é intencional. */
    fun removerFace(malha: Malha3D, indiceFace: Int): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        return malha.copy(faces = malha.faces.filterIndexed { indice, _ -> indice != indiceFace })
    }

    /**
     * Solda vértices que estejam dentro da tolerância e remapeia as faces.
     * Faces degeneradas ou duplicadas resultantes são descartadas.
     */

    /**
     * Solda um vértice de origem no vértice de destino, preservando a posição
     * do destino e compactando os índices da malha.
     */
    fun fundirVerticeNoDestino(malha: Malha3D, origem: Int, destino: Int): Malha3D {
        require(origem in malha.vertices.indices && destino in malha.vertices.indices && origem != destino) {
            "Selecione dois vértices diferentes e válidos."
        }
        val alvo = malha.vertices[destino]
        require(listOf(alvo.x, alvo.y, alvo.z).all { it.isFinite() }) {
            "O vértice de destino possui coordenadas inválidas."
        }
        val facesRemapeadas = malha.faces.map { face ->
            val ids = listOf(face.a, face.b, face.c).map { if (it == origem) destino else it }
            Face3D(ids[0], ids[1], ids[2])
        }
        val vertices = malha.vertices.toMutableList().also { it.removeAt(origem) }
        fun ajustar(indice: Int): Int {
            val unido = if (indice == origem) destino else indice
            return if (unido > origem) unido - 1 else unido
        }
        val compactadas = facesRemapeadas.map { f ->
            Face3D(ajustar(f.a), ajustar(f.b), ajustar(f.c))
        }
        return removerFacesDegeneradas(malha.copy(vertices = vertices, faces = compactadas))
    }

    fun fundirVerticesProximos(malha: Malha3D, tolerancia: Float = 0.001f): Malha3D {
        require(tolerancia > 0f && tolerancia.isFinite()) { "A tolerância precisa ser positiva e válida." }
        val tolerancia2 = tolerancia * tolerancia
        require(tolerancia2 > 0f && tolerancia2.isFinite()) { "A tolerância está fora da faixa numérica suportada." }

        data class Celula(val x: Long, val y: Long, val z: Long)
        fun coordenadaCelula(valor: Float): Long =
            kotlin.math.floor(valor.toDouble() / tolerancia.toDouble())
                .coerceIn(-4.0e18, 4.0e18)
                .toLong()

        val remapeamento = IntArray(malha.vertices.size)
        val unicos = mutableListOf<Vertice3D>()
        val grade = HashMap<Celula, MutableList<Int>>()

        malha.vertices.forEachIndexed { indice, vertice ->
            require(vertice.x.isFinite() && vertice.y.isFinite() && vertice.z.isFinite()) {
                "A malha contém coordenadas inválidas."
            }
            val celula = Celula(
                coordenadaCelula(vertice.x),
                coordenadaCelula(vertice.y),
                coordenadaCelula(vertice.z)
            )
            var existente = -1
            var menorIndice = Int.MAX_VALUE

            for (dx in -1L..1L) for (dy in -1L..1L) for (dz in -1L..1L) {
                val vizinha = Celula(celula.x + dx, celula.y + dy, celula.z + dz)
                grade[vizinha]?.forEach { candidato ->
                    if (candidato >= menorIndice) return@forEach
                    val outro = unicos[candidato]
                    val distanciaX = vertice.x - outro.x
                    val distanciaY = vertice.y - outro.y
                    val distanciaZ = vertice.z - outro.z
                    val distancia2 = distanciaX * distanciaX +
                        distanciaY * distanciaY + distanciaZ * distanciaZ
                    if (distancia2 <= tolerancia2) {
                        existente = candidato
                        menorIndice = candidato
                    }
                }
            }

            if (existente >= 0) {
                remapeamento[indice] = existente
            } else {
                val novoIndice = unicos.size
                remapeamento[indice] = novoIndice
                unicos.add(vertice)
                grade.getOrPut(celula) { mutableListOf() }.add(novoIndice)
            }
        }

        val facesRemapeadas = malha.faces.mapNotNull { face ->
            if (face.a !in remapeamento.indices || face.b !in remapeamento.indices || face.c !in remapeamento.indices) {
                null
            } else {
                Face3D(remapeamento[face.a], remapeamento[face.b], remapeamento[face.c])
            }
        }
        return removerFacesDegeneradas(malha.copy(vertices = unicos, faces = facesRemapeadas))
    }


    /**
     * Colapsa uma aresta em seu ponto médio. Faces degeneradas e duplicadas
     * resultantes são removidas e os índices são compactados.
     */
    fun colapsarAresta(malha: Malha3D, aresta: Pair<Int, Int>): Malha3D {
        val (manter, remover) = aresta
        require(manter in malha.vertices.indices && remover in malha.vertices.indices && manter != remover) {
            "A aresta selecionada não é válida."
        }
        val chave = minOf(manter, remover) to maxOf(manter, remover)
        val incidencias = malha.faces.count { face ->
            listOf(face.a to face.b, face.b to face.c, face.c to face.a).any { (a, b) ->
                (minOf(a, b) to maxOf(a, b)) == chave
            }
        }
        require(incidencias in 1..2) {
            "A aresta precisa pertencer à malha e não pode ser não-manifold."
        }
        val a = malha.vertices[manter]
        val b = malha.vertices[remover]
        require(listOf(a.x, a.y, a.z, b.x, b.y, b.z).all { it.isFinite() }) {
            "A aresta contém coordenadas inválidas."
        }
        val vertices = malha.vertices.toMutableList()
        vertices[manter] = Vertice3D(
            (a.x + b.x) * 0.5f,
            (a.y + b.y) * 0.5f,
            (a.z + b.z) * 0.5f
        )
        val facesRemapeadas = malha.faces.mapNotNull { face ->
            val ids = listOf(face.a, face.b, face.c).map { if (it == remover) manter else it }
            if (ids.toSet().size != 3) null else Face3D(ids[0], ids[1], ids[2])
        }
        vertices.removeAt(remover)
        val facesCompactadas = facesRemapeadas.map { face ->
            fun ajustar(indice: Int) = if (indice > remover) indice - 1 else indice
            Face3D(ajustar(face.a), ajustar(face.b), ajustar(face.c))
        }
        return removerFacesDegeneradas(malha.copy(vertices = vertices, faces = facesCompactadas))
    }


    /**
     * Colapsa uma face triangular em seu centroide, soldando seus três
     * vértices e removendo faces vizinhas que se tornarem degeneradas.
     */
    fun colapsarFace(malha: Malha3D, indiceFace: Int): Malha3D {
        require(indiceFace in malha.faces.indices) { "Face não encontrada." }
        val face = malha.faces[indiceFace]
        val ids = listOf(face.a, face.b, face.c)
        require(ids.all { it in malha.vertices.indices } && ids.toSet().size == 3) {
            "A face possui vértices inválidos ou repetidos."
        }
        val pontos = ids.map { malha.vertices[it] }
        require(pontos.all { listOf(it.x, it.y, it.z).all(Float::isFinite) }) {
            "A face contém coordenadas inválidas."
        }
        val indiceMantido = ids.minOrNull()!!
        val removidos = ids.filter { it != indiceMantido }.toSet()
        val centroide = Vertice3D(
            pontos.sumOf { it.x.toDouble() }.toFloat() / 3f,
            pontos.sumOf { it.y.toDouble() }.toFloat() / 3f,
            pontos.sumOf { it.z.toDouble() }.toFloat() / 3f
        )
        val novosVertices = malha.vertices.mapIndexedNotNull { indice, vertice ->
            when {
                indice == indiceMantido -> centroide
                indice in removidos -> null
                else -> vertice
            }
        }
        fun remapear(indice: Int): Int {
            val unido = if (indice in removidos) indiceMantido else indice
            return unido - removidos.count { it < unido }
        }
        val novasFaces = malha.faces.map { f ->
            Face3D(remapear(f.a), remapear(f.b), remapear(f.c))
        }
        return removerFacesDegeneradas(malha.copy(vertices = novosVertices, faces = novasFaces))
    }

    fun validarMalha(malha: Malha3D): List<String> {
        val erros = mutableListOf<String>()
        if (malha.vertices.isEmpty()) erros.add("A malha não possui vértices.")
        if (malha.faces.isEmpty()) erros.add("A malha não possui faces.")
        malha.vertices.forEachIndexed { indice, vertice ->
            if (!vertice.x.isFinite() || !vertice.y.isFinite() || !vertice.z.isFinite()) {
                erros.add("O vértice $indice possui coordenadas inválidas.")
            }
        }
        malha.faces.forEachIndexed { indice, face ->
            val indices = listOf(face.a, face.b, face.c)
            if (indices.any { it !in malha.vertices.indices }) {
                erros.add("A face $indice referencia um vértice inexistente.")
                return@forEachIndexed
            }
            if (indices.toSet().size != 3) {
                erros.add("A face $indice possui vértices repetidos.")
                return@forEachIndexed
            }
            val a = malha.vertices[face.a]
            val b = malha.vertices[face.b]
            val c = malha.vertices[face.c]
            val ux = b.x - a.x
            val uy = b.y - a.y
            val uz = b.z - a.z
            val vx = c.x - a.x
            val vy = c.y - a.y
            val vz = c.z - a.z
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            val areaDuplicada = abs(nx) + abs(ny) + abs(nz)
            if (!areaDuplicada.isFinite() || areaDuplicada < 0.000001f) {
                erros.add("A face $indice possui área nula ou coordenadas inválidas.")
            }
        }
        return erros.distinct()
    }
}
