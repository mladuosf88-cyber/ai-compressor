package com.app.ai_compressor.agents
import ai.onnxruntime.*
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
class PixelMindAgent(private val context:Context):Agent{override val name="pixelmind";private var session:OrtSession?=null;private val env=ModelLoader.environment();private val size=224;override suspend fun load(){session=ModelLoader.createSession(context,"mobile_iqa.onnx")}
 suspend fun score(rgb:FloatArray):Float{val s=session?:return .5f;val t=OnnxTensor.createTensor(env,FloatBuffer.wrap(TensorUtils.normalizeCHW(rgb,floatArrayOf(.485f,.456f,.406f),floatArrayOf(.229f,.224f,.225f))),longArrayOf(1,3,size.toLong(),size.toLong()));val o=s.run(mapOf(s.inputNames.first() to t));val a=TensorUtils.toFloatArray(o[0]);o.close();t.close();return if(a.size==10)a.mapIndexed{idx,v->v*(idx+1)}.sum()/10f else a.firstOrNull()?.coerceIn(0f,1f)?:.5f}
 override fun close(){session?.close();session=null}}
