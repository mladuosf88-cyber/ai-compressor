package com.app.ai_compressor.agents
import ai.onnxruntime.*
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
class LpipsAgent(private val context:Context):Agent{override val name="lpips";private var session:OrtSession?=null;private val env=ModelLoader.environment();override suspend fun load(){session=ModelLoader.createSession(context,"lpips_squeezenet.onnx")}
 suspend fun distance(a:FloatArray,b:FloatArray,h:Int,w:Int):Float{val s=session?:return .5f;fun t(x:FloatArray)=OnnxTensor.createTensor(env,FloatBuffer.wrap(TensorUtils.normalizeCHW(x,floatArrayOf(.5f,.5f,.5f),floatArrayOf(.5f,.5f,.5f))),longArrayOf(1,3,h.toLong(),w.toLong()));val ta=t(a);val tb=t(b);val names=s.inputNames.toList();val map=mutableMapOf(names.first() to ta);if(names.size>1)map[names[1]]=tb;val o=runCatching{s.run(map)}.getOrNull();val d=o?.let{TensorUtils.toFloatArray(it[0]).firstOrNull()?:0f}?:0f;o?.close();ta.close();tb.close();return d.coerceIn(0f,1f)}
 override fun close(){session?.close();session=null}}
