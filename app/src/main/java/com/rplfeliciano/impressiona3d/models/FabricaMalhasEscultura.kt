
package com.rplfeliciano.impressiona3d.models

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Fábrica de malhas destinadas à modelagem e escultura digital.
 */
object FabricaMalhasEscultura {

    /**
     * Cria uma esfera UV triangulada.
     *
     * segments controla a resolução horizontal.
     * rings controla a resolução vertical.
     */
    fun criarEsfera(
        radius: Float = 1f,
        segments: Int = 32,
        rings: Int = 24
    ): SculptMesh {
        require(radius > 0f) {
            "O raio precisa ser maior que zero."
        }

        val safeSegments = segments.coerceAtLeast(8)
        val safeRings = rings.coerceAtLeast(6)

        val vertices = ArrayList<Float>()
        val indices = ArrayList<Int>()

        // Polo superior.
        vertices.add(0f)
        vertices.add(radius)
        vertices.add(0f)

        // Anéis intermediários.
        for (ring in 1 until safeRings) {
            val latitude = PI * ring / safeRings
            val y = cos(latitude).toFloat() * radius
            val ringRadius = sin(latitude).toFloat() * radius

            for (segment in 0 until safeSegments) {
                val longitude =
                    2.0 * PI * segment / safeSegments

                val x = cos(longitude).toFloat() * ringRadius
                val z = sin(longitude).toFloat() * ringRadius

                vertices.add(x)
                vertices.add(y)
                vertices.add(z)
            }
        }

        // Polo inferior.
        val bottomIndex = vertices.size / 3

        vertices.add(0f)
        vertices.add(-radius)
        vertices.add(0f)

        // Triângulos do polo superior.
        for (segment in 0 until safeSegments) {
            val current = 1 + segment
            val next = 1 + (segment + 1) % safeSegments

            indices.add(0)
            indices.add(current)
            indices.add(next)
        }

        // Triângulos entre os anéis.
        for (ring in 0 until safeRings - 2) {
            val upperStart = 1 + ring * safeSegments
            val lowerStart = upperStart + safeSegments

            for (segment in 0 until safeSegments) {
                val next = (segment + 1) % safeSegments

                val a = upperStart + segment
                val b = upperStart + next
                val c = lowerStart + segment
                val d = lowerStart + next

                indices.add(a)
                indices.add(c)
                indices.add(b)

                indices.add(b)
                indices.add(c)
                indices.add(d)
            }
        }

        // Triângulos do polo inferior.
        val lastRingStart =
            1 + (safeRings - 2) * safeSegments

        for (segment in 0 until safeSegments) {
            val current = lastRingStart + segment
            val next =
                lastRingStart + (segment + 1) % safeSegments

            indices.add(current)
            indices.add(bottomIndex)
            indices.add(next)
        }

        return SculptMesh(
            vertices = vertices.toFloatArray(),
            indices = indices.toIntArray()
        )
    }

    /**
     * Cria uma esfera com resolução ajustável.
     */
    fun criarEsferaDetalhada(
        nivel: Int = 2,
        radius: Float = 1f
    ): SculptMesh {
        val nivelSeguro = nivel.coerceIn(1, 4)

        val segments = 16 * nivelSeguro
        val rings = 12 * nivelSeguro

        return criarEsfera(
            radius = radius,
            segments = segments,
            rings = rings
        )
    }

    /**
     * Cria um cubo subdividido em seis faces.
     *
     * A subdivisão permite deformar a superfície
     * com ferramentas de escultura.
     */
    fun criarCuboSubdividido(
        tamanho: Float = 2f,
        subdivisoes: Int = 8
    ): SculptMesh {
        require(tamanho > 0f) {
            "O tamanho precisa ser maior que zero."
        }

        val divisions = subdivisoes.coerceIn(1, 64)
        val half = tamanho / 2f

        val vertices = ArrayList<Float>()
        val indices = ArrayList<Int>()

        fun addFace(
            normal: Vec3,
            u: Vec3,
            v: Vec3
        ) {
            val start = vertices.size / 3

            for (y in 0..divisions) {
                for (x in 0..divisions) {
                    val fx = x.toFloat() / divisions
                    val fy = y.toFloat() / divisions

                    val px = (fx - 0.5f) * tamanho
                    val py = (fy - 0.5f) * tamanho

                    val position =
                        normal * half +
                        u * px +
                        v * py

                    vertices.add(position.x)
                    vertices.add(position.y)
                    vertices.add(position.z)
                }
            }

            for (y in 0 until divisions) {
                for (x in 0 until divisions) {
                    val a = start + y * (divisions + 1) + x
                    val b = a + 1
                    val c = a + divisions + 1
                    val d = c + 1

                    indices.add(a)
                    indices.add(b)
                    indices.add(c)

                    indices.add(b)
                    indices.add(d)
                    indices.add(c)
                }
            }
        }

        // Frente e trás.
        addFace(
            Vec3(0f, 0f, 1f),
            Vec3(1f, 0f, 0f),
            Vec3(0f, 1f, 0f)
        )

        addFace(
            Vec3(0f, 0f, -1f),
            Vec3(-1f, 0f, 0f),
            Vec3(0f, 1f, 0f)
        )

        // Direita e esquerda.
        addFace(
            Vec3(1f, 0f, 0f),
            Vec3(0f, 0f, -1f),
            Vec3(0f, 1f, 0f)
        )

        addFace(
            Vec3(-1f, 0f, 0f),
            Vec3(0f, 0f, 1f),
            Vec3(0f, 1f, 0f)
        )

        // Superior e inferior.
        addFace(
            Vec3(0f, 1f, 0f),
            Vec3(1f, 0f, 0f),
            Vec3(0f, 0f, -1f)
        )

        addFace(
            Vec3(0f, -1f, 0f),
            Vec3(1f, 0f, 0f),
            Vec3(0f, 0f, 1f)
        )

        return SculptMesh(
            vertices = vertices.toFloatArray(),
            indices = indices.toIntArray()
        )
    }
}
