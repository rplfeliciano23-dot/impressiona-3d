
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.HitResult
import com.rplfeliciano.impressiona3d.models.SculptMesh
import com.rplfeliciano.impressiona3d.models.Vec3
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/**
 * Ferramentas de escultura digital.
 */
enum class TipoPincelEscultura {
    INFLAR,
    EMPURRAR,
    SUAVIZAR,
    PUXAR,
    ARGILA,
    ACHATAR,
    PINCAR,
    SULCO,
    MASCARAR,
    REVELAR
}

/**
 * Configurações dos pincéis.
 */
data class ConfiguracaoPincel(
    val tipo: TipoPincelEscultura =
        TipoPincelEscultura.INFLAR,
    val raio: Float = 0.35f,
    val intensidade: Float = 0.25f,
    val suavidade: Float = 0.5f,
    val simetriaX: Boolean = false
)

/**
 * Motor responsável por deformar a malha.
 */
object FerramentasEscultura {

    /**
     * Aplica um pincel sobre o ponto atingido.
     */
    private fun aplicarUnico(
        malha: SculptMesh,
        impacto: HitResult,
        configuracao: ConfiguracaoPincel,
        direcaoPuxar: Vec3? = null
    ): Boolean {
        if (malha.vertexCount == 0) return false

        val raio = configuracao.raio.coerceIn(
            0.01f,
            10f
        )

        val intensidade = configuracao.intensidade.coerceIn(
            0f,
            1f
        )

        if (intensidade <= 0f) return false

        val raioQuadrado = raio * raio
        val ponto = impacto.point

        var alterou = false

        when (configuracao.tipo) {
            TipoPincelEscultura.INFLAR -> {
                alterou = aplicarInflar(
                    malha,
                    ponto,
                    impacto.normal,
                    raio,
                    raioQuadrado,
                    intensidade,
                    configuracao.suavidade
                )
            }

            TipoPincelEscultura.EMPURRAR -> {
                alterou = aplicarEmpurrar(
                    malha,
                    ponto,
                    impacto.normal,
                    raio,
                    raioQuadrado,
                    intensidade,
                    configuracao.suavidade
                )
            }

            TipoPincelEscultura.SUAVIZAR -> {
                alterou = aplicarSuavizar(
                    malha,
                    ponto,
                    raio,
                    raioQuadrado,
                    intensidade
                )
            }

            TipoPincelEscultura.PUXAR -> {
                alterou = aplicarPuxar(
                    malha,
                    ponto,
                    raio,
                    raioQuadrado,
                    intensidade,
                    direcaoPuxar
                )
            }

            TipoPincelEscultura.ARGILA -> {
                alterou = aplicarArgila(
                    malha, ponto, impacto.normal, raio,
                    raioQuadrado, intensidade, configuracao.suavidade
                )
            }

            TipoPincelEscultura.ACHATAR -> {
                alterou = aplicarAchatar(
                    malha, ponto, impacto.normal, raio,
                    raioQuadrado, intensidade, configuracao.suavidade
                )
            }

            TipoPincelEscultura.PINCAR -> {
                alterou = aplicarPinchar(
                    malha, ponto, raio, raioQuadrado,
                    intensidade, configuracao.suavidade, false
                )
            }

            TipoPincelEscultura.MASCARAR -> {
                alterou = aplicarMascara(malha, ponto, raioQuadrado, intensidade, configuracao.suavidade, true)
            }

            TipoPincelEscultura.REVELAR -> {
                alterou = aplicarMascara(malha, ponto, raioQuadrado, intensidade, configuracao.suavidade, false)
            }

            TipoPincelEscultura.SULCO -> {
                alterou = aplicarPinchar(
                    malha, ponto, raio, raioQuadrado,
                    intensidade, configuracao.suavidade, true
                )
            }
        }

        if (alterou) {
            malha.computeNormals()
            malha.computeBounding()
        }

        return alterou
    }

    private fun peso(
        distanciaQuadrada: Float,
        raioQuadrado: Float,
        suavidade: Float
    ): Float {
        if (distanciaQuadrada >= raioQuadrado) {
            return 0f
        }

        val distancia = kotlin.math.sqrt(
            distanciaQuadrada
        )

        val raio = kotlin.math.sqrt(raioQuadrado)

        val normalizada = distancia / raio

        val dureza = suavidade.coerceIn(0f, 1f)

        val queda = 1f - normalizada

        val gauss = exp(
            -normalizada * normalizada * 4f
        )

        return (
            queda * (1f - dureza) +
            gauss * dureza
        ).coerceIn(0f, 1f)
    }

    private fun aplicarInflar(
        malha: SculptMesh,
        centro: Vec3,
        normal: Vec3,
        raio: Float,
        raioQuadrado: Float,
        intensidade: Float,
        suavidade: Float
    ): Boolean {
        var alterou = false

        val direcao = normal.normalized()

        for (i in 0 until malha.vertexCount) {
            val offset = i * 3

            val mascara = malha.masks?.get(i) ?: 0f
            val protecao = 1f - mascara.coerceIn(0f, 1f)

            if (protecao <= 0f) continue

            val x = malha.vertices[offset]
            val y = malha.vertices[offset + 1]
            val z = malha.vertices[offset + 2]

            val dx = x - centro.x
            val dy = y - centro.y
            val dz = z - centro.z

            val distanciaQuadrada =
                dx * dx + dy * dy + dz * dz

            val influencia = peso(
                distanciaQuadrada,
                raioQuadrado,
                suavidade
            )

            if (influencia <= 0f) continue

            val deslocamento =
                intensidade * raio * influencia * protecao

            malha.vertices[offset] +=
                direcao.x * deslocamento

            malha.vertices[offset + 1] +=
                direcao.y * deslocamento

            malha.vertices[offset + 2] +=
                direcao.z * deslocamento

            alterou = true
        }

        return alterou
    }

    private fun aplicarEmpurrar(
        malha: SculptMesh,
        centro: Vec3,
        normal: Vec3,
        raio: Float,
        raioQuadrado: Float,
        intensidade: Float,
        suavidade: Float
    ): Boolean {
        var alterou = false

        val direcao = normal.normalized()

        for (i in 0 until malha.vertexCount) {
            val offset = i * 3

            val protecao = 1f -
                (malha.masks?.get(i) ?: 0f).coerceIn(0f, 1f)

            if (protecao <= 0f) continue

            val dx = malha.vertices[offset] - centro.x
            val dy = malha.vertices[offset + 1] - centro.y
            val dz = malha.vertices[offset + 2] - centro.z

            val influencia = peso(
                dx * dx + dy * dy + dz * dz,
                raioQuadrado,
                suavidade
            )

            if (influencia <= 0f) continue

            val deslocamento =
                intensidade * raio * influencia * protecao

            malha.vertices[offset] -=
                direcao.x * deslocamento

            malha.vertices[offset + 1] -=
                direcao.y * deslocamento

            malha.vertices[offset + 2] -=
                direcao.z * deslocamento

            alterou = true
        }

        return alterou
    }

    private fun aplicarSuavizar(
        malha: SculptMesh,
        centro: Vec3,
        raio: Float,
        raioQuadrado: Float,
        intensidade: Float
    ): Boolean {
        val verticesOriginais = malha.vertices.clone()
        val novosValores = malha.vertices.clone()

        var alterou = false

        for (i in 0 until malha.vertexCount) {
            val offset = i * 3

            val dx = verticesOriginais[offset] - centro.x
            val dy = verticesOriginais[offset + 1] - centro.y
            val dz = verticesOriginais[offset + 2] - centro.z

            val distanciaQuadrada =
                dx * dx + dy * dy + dz * dz

            val influencia = peso(
                distanciaQuadrada,
                raioQuadrado,
                0.5f
            )

            if (influencia <= 0f) continue

            val protecao = 1f -
                (malha.masks?.get(i) ?: 0f).coerceIn(0f, 1f)

            if (protecao <= 0f) continue

            val vizinhos = malha.neighbors[i]

            if (vizinhos.isEmpty()) continue

            var mediaX = 0f
            var mediaY = 0f
            var mediaZ = 0f

            for (vizinho in vizinhos) {
                val vOffset = vizinho * 3

                mediaX += verticesOriginais[vOffset]
                mediaY += verticesOriginais[vOffset + 1]
                mediaZ += verticesOriginais[vOffset + 2]
            }

            val quantidade = vizinhos.size.toFloat()

            mediaX /= quantidade
            mediaY /= quantidade
            mediaZ /= quantidade

            val forca = (
                intensidade * influencia * protecao
            ).coerceIn(0f, 1f)

            novosValores[offset] =
                verticesOriginais[offset] +
                (mediaX - verticesOriginais[offset]) * forca

            novosValores[offset + 1] =
                verticesOriginais[offset + 1] +
                (mediaY - verticesOriginais[offset + 1]) * forca

            novosValores[offset + 2] =
                verticesOriginais[offset + 2] +
                (mediaZ - verticesOriginais[offset + 2]) * forca

            alterou = true
        }

        if (alterou) {
            novosValores.copyInto(malha.vertices)
        }

        return alterou
    }

    private fun aplicarPuxar(
        malha: SculptMesh,
        centro: Vec3,
        raio: Float,
        raioQuadrado: Float,
        intensidade: Float,
        direcaoPuxar: Vec3?
    ): Boolean {
        if (direcaoPuxar == null) return false

        val direcao = direcaoPuxar.normalized()

        if (direcao.lengthSquared() < 0.000001f) {
            return false
        }

        var alterou = false

        for (i in 0 until malha.vertexCount) {
            val offset = i * 3

            val protecao = 1f -
                (malha.masks?.get(i) ?: 0f).coerceIn(0f, 1f)

            if (protecao <= 0f) continue

            val dx = malha.vertices[offset] - centro.x
            val dy = malha.vertices[offset + 1] - centro.y
            val dz = malha.vertices[offset + 2] - centro.z

            val influencia = peso(
                dx * dx + dy * dy + dz * dz,
                raioQuadrado,
                0.5f
            )

            if (influencia <= 0f) continue

            val deslocamento =
                intensidade * raio * influencia * protecao

            malha.vertices[offset] +=
                direcao.x * deslocamento

            malha.vertices[offset + 1] +=
                direcao.y * deslocamento

            malha.vertices[offset + 2] +=
                direcao.z * deslocamento

            alterou = true
        }

        return alterou
    }

    private fun aplicarArgila(
        malha: SculptMesh,
        centro: Vec3,
        normal: Vec3,
        raio: Float,
        raioQuadrado: Float,
        intensidade: Float,
        suavidade: Float
    ): Boolean {
        var alterou = false

        val direcao = normal.normalized()

        for (i in 0 until malha.vertexCount) {
            val offset = i * 3

            val protecao = 1f -
                (malha.masks?.get(i) ?: 0f).coerceIn(0f, 1f)

            if (protecao <= 0f) continue

            val dx = malha.vertices[offset] - centro.x
            val dy = malha.vertices[offset + 1] - centro.y
            val dz = malha.vertices[offset + 2] - centro.z

            val influencia = peso(
                dx * dx + dy * dy + dz * dz,
                raioQuadrado,
                suavidade
            )

            if (influencia <= 0f) continue

            val deslocamento =
                intensidade * raio * influencia * protecao

            malha.vertices[offset] +=
                direcao.x * deslocamento

            malha.vertices[offset + 1] +=
                direcao.y * deslocamento

            malha.vertices[offset + 2] +=
                direcao.z * deslocamento

            alterou = true
        }

        return alterou
    }

    private fun aplicarAchatar(
        malha: SculptMesh, centro: Vec3, normal: Vec3,
        raio: Float, raioQuadrado: Float, intensidade: Float, suavidade: Float
    ): Boolean {
        var alterou = false
        val n = normal.normalized()
        for (i in 0 until malha.vertexCount) {
            val o = i * 3
            val protecao = 1f - (malha.masks?.get(i) ?: 0f).coerceIn(0f, 1f)
            if (protecao <= 0f) continue
            val dx = malha.vertices[o] - centro.x
            val dy = malha.vertices[o + 1] - centro.y
            val dz = malha.vertices[o + 2] - centro.z
            val influencia = peso(dx*dx + dy*dy + dz*dz, raioQuadrado, suavidade)
            if (influencia <= 0f) continue
            val distanciaPlano = dx*n.x + dy*n.y + dz*n.z
            val forca = (intensidade * influencia * protecao).coerceIn(0f, 1f)
            malha.vertices[o] -= n.x * distanciaPlano * forca
            malha.vertices[o + 1] -= n.y * distanciaPlano * forca
            malha.vertices[o + 2] -= n.z * distanciaPlano * forca
            alterou = true
        }
        return alterou
    }

    private fun aplicarPinchar(
        malha: SculptMesh, centro: Vec3, raio: Float, raioQuadrado: Float,
        intensidade: Float, suavidade: Float, criarSulco: Boolean
    ): Boolean {
        var alterou = false
        for (i in 0 until malha.vertexCount) {
            val o = i * 3
            val protecao = 1f - (malha.masks?.get(i) ?: 0f).coerceIn(0f, 1f)
            if (protecao <= 0f) continue
            val dx = malha.vertices[o] - centro.x
            val dy = malha.vertices[o + 1] - centro.y
            val dz = malha.vertices[o + 2] - centro.z
            val d2 = dx*dx + dy*dy + dz*dz
            val influencia = peso(d2, raioQuadrado, suavidade)
            if (influencia <= 0f || d2 < 0.000001f) continue
            val distancia = kotlin.math.sqrt(d2)
            val fator = intensidade * raio * influencia * protecao *
                (if (criarSulco) 0.55f else 0.8f) / distancia
            malha.vertices[o] -= dx * fator
            malha.vertices[o + 1] -= dy * fator
            malha.vertices[o + 2] -= dz * fator
            if (criarSulco) {
                val profundidade = intensidade * raio * influencia * protecao * 0.22f
                malha.vertices[o] -= malha.normals[o] * profundidade
                malha.vertices[o + 1] -= malha.normals[o + 1] * profundidade
                malha.vertices[o + 2] -= malha.normals[o + 2] * profundidade
            }
            alterou = true
        }
        return alterou
    }


    fun aplicar(
        malha: SculptMesh,
        impacto: HitResult,
        configuracao: ConfiguracaoPincel,
        direcaoPuxar: Vec3? = null
    ): Boolean {
        var alterou = aplicarUnico(malha, impacto, configuracao.copy(simetriaX = false), direcaoPuxar)
        if (configuracao.simetriaX && kotlin.math.abs(impacto.point.x) > 0.0005f) {
            val espelhado = impacto.copy(
                point = Vec3(-impacto.point.x, impacto.point.y, impacto.point.z),
                normal = Vec3(-impacto.normal.x, impacto.normal.y, impacto.normal.z)
            )
            alterou = aplicarUnico(malha, espelhado, configuracao.copy(simetriaX = false), direcaoPuxar?.let { Vec3(-it.x, it.y, it.z) }) || alterou
        }
        if (alterou) {
            malha.computeNormals()
            malha.computeBounding()
        }
        return alterou
    }

    private fun aplicarMascara(
        malha: SculptMesh, centro: Vec3, raioQuadrado: Float,
        intensidade: Float, suavidade: Float, proteger: Boolean
    ): Boolean {
        val mascara = malha.masks ?: FloatArray(malha.vertexCount).also { malha.masks = it }
        var alterou = false
        for (i in 0 until malha.vertexCount) {
            val o = i * 3
            val dx = malha.vertices[o] - centro.x
            val dy = malha.vertices[o + 1] - centro.y
            val dz = malha.vertices[o + 2] - centro.z
            val influencia = peso(dx*dx + dy*dy + dz*dz, raioQuadrado, suavidade)
            if (influencia <= 0f) continue
            val alvo = if (proteger) 1f else 0f
            val atual = mascara[i]
            val novo = atual + (alvo - atual) * (intensidade * influencia).coerceIn(0f, 1f)
            if (kotlin.math.abs(novo - atual) > 0.00001f) {
                mascara[i] = novo
                val cores = malha.colors
                if (cores != null) {
                    cores[o] = 1f
                    cores[o + 1] = 1f - novo * 0.72f
                    cores[o + 2] = 1f - novo * 0.72f
                }
                alterou = true
            }
        }
        return alterou
    }

}
