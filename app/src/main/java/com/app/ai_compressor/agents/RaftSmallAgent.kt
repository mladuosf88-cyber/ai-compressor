package com.app.ai_compressor.agents

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtSession
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
import kotlin.math.sqrt

class RaftSmallAgent(private val context: Context) : Agent {
    override val name = "raft"
    private var session: OrtSession? = null
    private val env = ModelLoader.environment()
    private val width = 320
    private val height = 240

    override suspend fun load() {
        session = ModelLoader.createSession(context, "raft_small.onnx")
    }

    data class FlowResult(val avgMotion: Float, val highMotionRatio: Float)

    suspend fun estimate(a: FloatArray, b: FloatArray): FlowResult {
        val current = session ?: return FlowResult(0f, 0f)
        val shape = longArrayOf(1, 3, height.toLong(), width.toLong())
        val first = OnnxTensor.createTensor(env, FloatBuffer.wrap(TensorUtils.normalizeCHW(a, floatArrayOf(.5f, .5f, .5f), floatArrayOf(.5f, .5f, .5f))), shape)
        val second = OnnxTensor.createTensor(env, FloatBuffer.wrap(TensorUtils.normalizeCHW(b, floatArrayOf(.5f, .5f, .5f), floatArrayOf(.5f, .5f, .5f))), shape)
        val secondName = current.inputNames.drop(1).firstOrNull() ?: current.inputNames.first()
        val output = runCatching { current.run(mapOf(current.inputNames.first() to first, secondName to second)) }.getOrNull()
        val flow = output?.let { TensorUtils.toFloatArray(it[0]) } ?: FloatArray(0)
        output?.close()
        first.close()
        second.close()
        if (flow.size < 2) return FlowResult(0f, 0f)
        val count = flow.size / 2
        var total = 0f
        var high = 0
        for (index in 0 until count) {
            val magnitude = sqrt(flow[index] * flow[index] + flow[count + index] * flow[count + index])
            total += magnitude
            if (magnitude > 2f) high++
        }
        return FlowResult(total / count, high.toFloat() / count)
    }

    override fun close() {
        session?.close()
        session = null
    }
}
