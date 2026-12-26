package com.app.ai_compressor.agents

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtSession
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer

class LpipsAgent(private val context: Context) : Agent {
    override val name = "lpips"
    private var session: OrtSession? = null
    private val env = ModelLoader.environment()

    override suspend fun load() {
        session = ModelLoader.createSession(context, "lpips_squeezenet.onnx")
    }

    suspend fun distance(a: FloatArray, b: FloatArray, h: Int, w: Int): Float {
        val current = session ?: return 0.5f
        fun tensor(input: FloatArray): OnnxTensor = OnnxTensor.createTensor(
            env,
            FloatBuffer.wrap(TensorUtils.normalizeCHW(input, floatArrayOf(.5f, .5f, .5f), floatArrayOf(.5f, .5f, .5f))),
            longArrayOf(1, 3, h.toLong(), w.toLong())
        )
        val first = tensor(a)
        val second = tensor(b)
        val names = current.inputNames.toList()
        val inputs = mutableMapOf<String, OnnxTensor>(names.first() to first)
        if (names.size > 1) inputs[names[1]] = second
        val output = runCatching { current.run(inputs) }.getOrNull()
        val distance = output?.let { TensorUtils.toFloatArray(it[0]).firstOrNull() ?: 0f } ?: 0f
        output?.close()
        first.close()
        second.close()
        return distance.coerceIn(0f, 1f)
    }

    override fun close() {
        session?.close()
        session = null
    }
}
