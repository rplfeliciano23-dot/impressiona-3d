
package com.rplfeliciano.impressiona3d.models

import kotlin.math.sqrt

/**
 * Vetor tridimensional utilizado pelo motor de escultura.
 */
data class Vec3(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f
) {
    fun set(nx: Float, ny: Float, nz: Float): Vec3 {
        x = nx
        y = ny
        z = nz
        return this
    }

    fun set(v: Vec3): Vec3 = set(v.x, v.y, v.z)

    operator fun plus(v: Vec3) = Vec3(x + v.x, y + v.y, z + v.z)
    operator fun minus(v: Vec3) = Vec3(x - v.x, y - v.y, z - v.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)

    operator fun div(s: Float) =
        if (s != 0f) Vec3(x / s, y / s, z / s) else Vec3()

    fun add(v: Vec3): Vec3 {
        x += v.x
        y += v.y
        z += v.z
        return this
    }

    fun sub(v: Vec3): Vec3 {
        x -= v.x
        y -= v.y
        z -= v.z
        return this
    }

    fun scale(s: Float): Vec3 {
        x *= s
        y *= s
        z *= s
        return this
    }

    fun dot(v: Vec3): Float = x * v.x + y * v.y + z * v.z

    fun cross(v: Vec3) = Vec3(
        y * v.z - z * v.y,
        z * v.x - x * v.z,
        x * v.y - y * v.x
    )

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun lengthSquared(): Float = x * x + y * y + z * z

    fun distance(v: Vec3): Float = (this - v).length()

    fun distanceSquared(v: Vec3): Float =
        (this - v).lengthSquared()

    fun normalize(): Vec3 {
        val len = length()

        if (len > 0.000001f) {
            x /= len
            y /= len
            z /= len
        }

        return this
    }

    fun normalized(): Vec3 {
        val len = length()

        return if (len > 0.000001f) {
            Vec3(x / len, y / len, z / len)
        } else {
            Vec3()
        }
    }

    fun copy() = Vec3(x, y, z)
}

/**
 * Raio utilizado para identificar onde o usuário
 * tocou na superfície do modelo 3D.
 */
data class Ray(
    val origin: Vec3,
    val direction: Vec3
) {
    fun intersectTriangle(
        v0: Vec3,
        v1: Vec3,
        v2: Vec3
    ): Float? {
        val edge1 = v1 - v0
        val edge2 = v2 - v0
        val h = direction.cross(edge2)
        val a = edge1.dot(h)

        if (a > -0.000001f && a < 0.000001f) {
            return null
        }

        val f = 1f / a
        val s = origin - v0
        val u = f * s.dot(h)

        if (u < 0f || u > 1f) return null

        val q = s.cross(edge1)
        val v = f * direction.dot(q)

        if (v < 0f || u + v > 1f) return null

        val t = f * edge2.dot(q)

        return if (t > 0.00001f) t else null
    }

    fun intersectSphere(
        center: Vec3,
        radius: Float
    ): Float? {
        val oc = origin - center
        val a = direction.dot(direction)
        val b = 2f * oc.dot(direction)
        val c = oc.dot(oc) - radius * radius
        val discriminant = b * b - 4f * a * c

        if (discriminant < 0f || a <= 0f) return null

        val t = (-b - sqrt(discriminant)) / (2f * a)

        return if (t > 0f) {
            t
        } else {
            val tFar = (-b + sqrt(discriminant)) / (2f * a)
            if (tFar > 0f) tFar else null
        }
    }

    fun pointAt(t: Float): Vec3 =
        origin + direction * t
}

/**
 * Resultado da identificação de um ponto na malha.
 */
data class HitResult(
    val distance: Float,
    val point: Vec3,
    val normal: Vec3,
    val triangleIndex: Int
)

/**
 * Malha editável para modelagem e escultura digital.
 *
 * vertices: posições XYZ consecutivas.
 * indices: três índices para cada triângulo.
 * colors: cores RGB opcionais por vértice.
 * masks: proteção de edição por vértice.
 */
class SculptMesh(
    var vertices: FloatArray,
    var indices: IntArray,
    var colors: FloatArray? = null,
    var masks: FloatArray? = null
) {
    val vertexCount: Int
        get() = vertices.size / 3

    val triangleCount: Int
        get() = indices.size / 3

    var normals: FloatArray = FloatArray(vertices.size)

    var neighbors: Array<IntArray> = emptyArray()

    var vertexTriangles: Array<IntArray> = emptyArray()

    val center = Vec3()

    var radius: Float = 1f
        private set

    init {
        require(vertices.size % 3 == 0) {
            "A quantidade de coordenadas deve ser múltipla de três."
        }

        require(indices.size % 3 == 0) {
            "A quantidade de índices deve ser múltipla de três."
        }

        require(vertices.isNotEmpty()) {
            "A malha precisa possuir vértices."
        }

        require(indices.isNotEmpty()) {
            "A malha precisa possuir triângulos."
        }

        require(vertices.all { it.isFinite() }) {
            "A malha possui coordenadas inválidas."
        }

        require(indices.all { it in 0 until vertexCount }) {
            "A malha possui índices de vértices inválidos."
        }

        if (colors == null || colors!!.size != vertices.size) {
            colors = FloatArray(vertices.size) { 1f }
        }

        if (masks == null || masks!!.size != vertexCount) {
            masks = FloatArray(vertexCount)
        }

        rebuildTopology()
        computeNormals()
        computeBounding()
    }

    /**
     * Reconstrói as relações entre vértices e triângulos.
     */
    fun rebuildTopology() {
        val count = vertexCount
        val triCount = triangleCount

        val neighborSets = Array(count) {
            HashSet<Int>()
        }

        val vertTriLists = Array(count) {
            ArrayList<Int>()
        }

        for (t in 0 until triCount) {
            val i0 = indices[t * 3]
            val i1 = indices[t * 3 + 1]
            val i2 = indices[t * 3 + 2]

            require(
                i0 in 0 until count &&
                i1 in 0 until count &&
                i2 in 0 until count
            ) {
                "A face $t possui índices inválidos."
            }

            vertTriLists[i0].add(t)
            vertTriLists[i1].add(t)
            vertTriLists[i2].add(t)

            neighborSets[i0].add(i1)
            neighborSets[i0].add(i2)

            neighborSets[i1].add(i0)
            neighborSets[i1].add(i2)

            neighborSets[i2].add(i0)
            neighborSets[i2].add(i1)
        }

        neighbors = Array(count) { i ->
            neighborSets[i].toIntArray()
        }

        vertexTriangles = Array(count) { i ->
            vertTriLists[i].toIntArray()
        }
    }

    /**
     * Calcula o centro e o raio de delimitação da malha.
     */
    fun computeBounding() {
        if (vertexCount == 0) return

        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var minZ = Float.MAX_VALUE

        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE

        for (i in 0 until vertexCount) {
            val x = vertices[i * 3]
            val y = vertices[i * 3 + 1]
            val z = vertices[i * 3 + 2]

            minX = minOf(minX, x)
            minY = minOf(minY, y)
            minZ = minOf(minZ, z)

            maxX = maxOf(maxX, x)
            maxY = maxOf(maxY, y)
            maxZ = maxOf(maxZ, z)
        }

        center.set(
            (minX + maxX) * 0.5f,
            (minY + maxY) * 0.5f,
            (minZ + maxZ) * 0.5f
        )

        var maxDistanceSquared = 0f

        for (i in 0 until vertexCount) {
            val dx = vertices[i * 3] - center.x
            val dy = vertices[i * 3 + 1] - center.y
            val dz = vertices[i * 3 + 2] - center.z

            val distanceSquared =
                dx * dx + dy * dy + dz * dz

            maxDistanceSquared = maxOf(
                maxDistanceSquared,
                distanceSquared
            )
        }

        // Correção: aplica o limite mínimo ao raio calculado inteiro.
        radius = (sqrt(maxDistanceSquared) * 1.05f)
            .coerceAtLeast(0.0001f)
    }

    /**
     * Calcula as normais utilizadas na iluminação
     * e na deformação da superfície.
     */
    fun computeNormals() {
        if (normals.size != vertices.size) {
            normals = FloatArray(vertices.size)
        } else {
            normals.fill(0f)
        }

        for (t in 0 until triangleCount) {
            val i0 = indices[t * 3]
            val i1 = indices[t * 3 + 1]
            val i2 = indices[t * 3 + 2]

            val v0x = vertices[i0 * 3]
            val v0y = vertices[i0 * 3 + 1]
            val v0z = vertices[i0 * 3 + 2]

            val v1x = vertices[i1 * 3]
            val v1y = vertices[i1 * 3 + 1]
            val v1z = vertices[i1 * 3 + 2]

            val v2x = vertices[i2 * 3]
            val v2y = vertices[i2 * 3 + 1]
            val v2z = vertices[i2 * 3 + 2]

            val e1x = v1x - v0x
            val e1y = v1y - v0y
            val e1z = v1z - v0z

            val e2x = v2x - v0x
            val e2y = v2y - v0y
            val e2z = v2z - v0z

            val nx = e1y * e2z - e1z * e2y
            val ny = e1z * e2x - e1x * e2z
            val nz = e1x * e2y - e1y * e2x

            normals[i0 * 3] += nx
            normals[i0 * 3 + 1] += ny
            normals[i0 * 3 + 2] += nz

            normals[i1 * 3] += nx
            normals[i1 * 3 + 1] += ny
            normals[i1 * 3 + 2] += nz

            normals[i2 * 3] += nx
            normals[i2 * 3 + 1] += ny
            normals[i2 * 3 + 2] += nz
        }

        for (i in 0 until vertexCount) {
            val offset = i * 3

            val nx = normals[offset]
            val ny = normals[offset + 1]
            val nz = normals[offset + 2]

            val length = sqrt(
                nx * nx + ny * ny + nz * nz
            )

            if (length > 0.000001f) {
                normals[offset] = nx / length
                normals[offset + 1] = ny / length
                normals[offset + 2] = nz / length
            } else {
                normals[offset] = 0f
                normals[offset + 1] = 1f
                normals[offset + 2] = 0f
            }
        }
    }

    /**
     * Identifica o triângulo atingido por um raio.
     */
    fun pick(ray: Ray): HitResult? {
        if (ray.intersectSphere(center, radius) == null) {
            return null
        }

        var closestDistance = Float.MAX_VALUE
        var hitTriangle = -1

        val v0 = Vec3()
        val v1 = Vec3()
        val v2 = Vec3()

        for (t in 0 until triangleCount) {
            val i0 = indices[t * 3]
            val i1 = indices[t * 3 + 1]
            val i2 = indices[t * 3 + 2]

            v0.set(
                vertices[i0 * 3],
                vertices[i0 * 3 + 1],
                vertices[i0 * 3 + 2]
            )

            v1.set(
                vertices[i1 * 3],
                vertices[i1 * 3 + 1],
                vertices[i1 * 3 + 2]
            )

            v2.set(
                vertices[i2 * 3],
                vertices[i2 * 3 + 1],
                vertices[i2 * 3 + 2]
            )

            val distance = ray.intersectTriangle(v0, v1, v2)

            if (distance != null && distance < closestDistance) {
                closestDistance = distance
                hitTriangle = t
            }
        }

        if (hitTriangle < 0) return null

        val hitPoint = ray.pointAt(closestDistance)

        val i0 = indices[hitTriangle * 3]
        val i1 = indices[hitTriangle * 3 + 1]
        val i2 = indices[hitTriangle * 3 + 2]

        val normal = Vec3(
            (normals[i0 * 3] + normals[i1 * 3] + normals[i2 * 3]) / 3f,
            (normals[i0 * 3 + 1] + normals[i1 * 3 + 1] + normals[i2 * 3 + 1]) / 3f,
            (normals[i0 * 3 + 2] + normals[i1 * 3 + 2] + normals[i2 * 3 + 2]) / 3f
        ).normalized()

        return HitResult(
            distance = closestDistance,
            point = hitPoint,
            normal = normal,
            triangleIndex = hitTriangle
        )
    }

    /**
     * Cria uma cópia independente da malha.
     */
    fun copy(): SculptMesh {
        return SculptMesh(
            vertices = vertices.clone(),
            indices = indices.clone(),
            colors = colors?.clone(),
            masks = masks?.clone()
        )
    }
}
