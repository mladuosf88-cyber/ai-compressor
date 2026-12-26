package com.app.ai_compressor.agents
import ai.onnxruntime.*
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
class U2NetAgent(private val context:Context):Agent{override val name="u2net";private var session:OrtSession?=null;private val env=ModelLoader.environment();private val size=320
 override suspend fun load(){session=ModelLoader.createSession(context,"u2netp.onnx")}
 suspend fun segment(rgb:FloatArray):FloatArray{val s=session?:return FloatArray(size*size);val t=OnnxTensor.createTensor(env,FloatBuffer.wrap(TensorUtils.normalizeCHW(rgb,floatArrayOf(.485f,.456f,.406f),floatArrayOf(.229f,.224f,.225f))),longArrayOf(1,3,size.toLong(),size.toLong()));val o=s.run(mapOf(s.inputNames.first() to t));val a=TensorUtils.toFloatArray(o[0]);val min=a.minOrNull()?:0f;val max=a.maxOrNull()?:1f;o.close();t.close();return if(max>min)FloatArray(a.size){i->(a[i]-min)/(max-min)}else a}
 override fun close(){session?.close();session=null}}
