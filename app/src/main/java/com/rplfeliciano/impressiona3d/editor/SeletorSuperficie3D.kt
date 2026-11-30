
package com.rplfeliciano.impressiona3d.editor

import com.rplfeliciano.impressiona3d.models.HitResult
import com.rplfeliciano.impressiona3d.models.Ray
import com.rplfeliciano.impressiona3d.models.SculptMesh

/**
 * Responsável por identificar pontos de contato
 * entre raios 3D e superfícies de malhas.
 */
object SeletorSuperficie3D {

    /**
     * Identifica o ponto mais próximo atingido pelo raio.
     */
    fun selecionar(
        malha: SculptMesh,
        raio: Ray
    ): HitResult? {
        return malha.pick(raio)
    }

    /**
     * Verifica se o raio atingiu a malha.
     */
    fun atingiu(
        malha: SculptMesh,
        raio: Ray
    ): Boolean {
        return selecionar(malha, raio) != null
    }

    /**
     * Retorna somente a posição atingida.
     */
    fun obterPosicao(
        malha: SculptMesh,
        raio: Ray
    ) = selecionar(malha, raio)?.point

    /**
     * Retorna somente a normal da superfície.
     */
    fun obterNormal(
        malha: SculptMesh,
        raio: Ray
    ) = selecionar(malha, raio)?.normal
}
