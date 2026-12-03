package com.rplfeliciano.impressiona3d.camera

/**
 * Converte uma imagem de profundidade em pontos no referencial da câmera.
 * Coordenadas seguem o sistema do ARCore: X para a direita, Y para cima e Z para trás.
 */
object DepthPointCloudProjector {
    fun project(
        width: Int,
        height: Int,
        depthMillimeters: IntArray,
        confidence: ByteArray,
        fx: Float,
        fy: Float,
        cx: Float,
        cy: Float,
        confidenceThreshold: Int = 160,
        sampleStep: Int = 3,
        maxPoints: Int = 20_000
    ): FloatArray {
        require(width > 0 && height > 0)
        require(depthMillimeters.size >= width * height)
        require(confidence.size >= width * height)
        require(fx > 0f && fy > 0f)
        require(sampleStep > 0 && maxPoints > 0)

        val output = FloatArray(minOf(maxPoints, ((width + sampleStep - 1) / sampleStep) * ((height + sampleStep - 1) / sampleStep)) * 3)
        var count = 0
        var y = 0
        while (y < height && count < maxPoints) {
            var x = 0
            while (x < width && count < maxPoints) {
                val index = y * width + x
                val depth = depthMillimeters[index]
                val confidenceValue = confidence[index].toInt() and 0xFF
                if (depth > 0 && confidenceValue >= confidenceThreshold) {
                    val zMeters = depth / 1000f
                    output[count * 3] = (x - cx) * zMeters / fx
                    output[count * 3 + 1] = -(y - cy) * zMeters / fy
                    output[count * 3 + 2] = -zMeters
                    count++
                }
                x += sampleStep
            }
            y += sampleStep
        }
        return output.copyOf(count * 3)
    }
}
