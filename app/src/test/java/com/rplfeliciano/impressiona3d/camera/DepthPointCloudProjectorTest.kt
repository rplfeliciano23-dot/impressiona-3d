package com.rplfeliciano.impressiona3d.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DepthPointCloudProjectorTest {
    @Test
    fun projetaProfundidadeParaCoordenadasMetricas() {
        val points = DepthPointCloudProjector.project(
            width = 2,
            height = 2,
            depthMillimeters = intArrayOf(1000, 1000, 1000, 1000),
            confidence = ByteArray(4) { 255.toByte() },
            fx = 1f,
            fy = 1f,
            cx = 0f,
            cy = 0f,
            confidenceThreshold = 100,
            sampleStep = 1
        )
        assertEquals(12, points.size)
        assertEquals(0f, points[0], 0.0001f)
        assertEquals(0f, points[1], 0.0001f)
        assertEquals(-1f, points[2], 0.0001f)
        assertEquals(1f, points[3], 0.0001f)
        assertEquals(-1f, points[5], 0.0001f)
    }

    @Test
    fun descartaPixelsSemProfundidadeOuBaixaConfianca() {
        val points = DepthPointCloudProjector.project(
            width = 3,
            height = 1,
            depthMillimeters = intArrayOf(1000, 0, 1500),
            confidence = byteArrayOf(200.toByte(), 255.toByte(), 20),
            fx = 1f,
            fy = 1f,
            cx = 1f,
            cy = 0f,
            confidenceThreshold = 100,
            sampleStep = 1
        )
        assertEquals(3, points.size)
        assertTrue(points[2] < 0f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejeitaDimensoesIncompativeis() {
        DepthPointCloudProjector.project(2, 2, intArrayOf(1), byteArrayOf(1), 1f, 1f, 0f, 0f)
    }
}
