package com.app.ai_compressor.agents
import ai.onnxruntime.*
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
class PPOcrAgent(private val context:Context):Agent{override val name="ppocr";private var session:OrtSession?=null;private val env=ModelLoader.environment();override suspend fun load(){session=ModelLoader.createSession(context,"ch_PP-OCRv4_det.onnx")};data class Detections(val boxes:List<FloatArray>,val coverage:Float)
 suspend fun detect(rgb:FloatArray,h:Int,w:Int):Detections{val s=session?:return Detections(emptyList(),0f);val t=OnnxTensor.createTensor(env,FloatBuffer.wrap(TensorUtils.normalizeCHW(rgb,floatArrayOf(.485f,.456f,.406f),floatArrayOf(.229f,.224f,.225f))),longArrayOf(1,3,h.toLong(),w.toLong()));val o=s.run(mapOf(s.inputNames.first() to t));val p=TensorUtils.toFloatArray(o[0]);val count=p.count{it>.3f};o.close();t.close();return Detections(if(count>20)listOf(floatArrayOf(0f,0f,w.toFloat(),h.toFloat()))else emptyList(),if(p.isEmpty())0f else count.toFloat()/p.size)}
 override fun close(){session?.close();session=null}}
