package com.app.ai_compressor.agents
import ai.onnxruntime.*
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
class RaftSmallAgent(private val context:Context):Agent{override val name="raft";private var session:OrtSession?=null;private val env=ModelLoader.environment();private val w=320;private val h=240;override suspend fun load(){session=ModelLoader.createSession(context,"raft_small.onnx")};data class FlowResult(val avgMotion:Float,val highMotionRatio:Float)
 suspend fun estimate(a:FloatArray,b:FloatArray):FlowResult{val s=session?:return FlowResult(0f,0f);val ta=OnnxTensor.createTensor(env,FloatBuffer.wrap(TensorUtils.normalizeCHW(a,floatArrayOf(.5f,.5f,.5f),floatArrayOf(.5f,.5f,.5f))),longArrayOf(1,3,h.toLong(),w.toLong()));val tb=OnnxTensor.createTensor(env,FloatBuffer.wrap(TensorUtils.normalizeCHW(b,floatArrayOf(.5f,.5f,.5f),floatArrayOf(.5f,.5f,.5f))),longArrayOf(1,3,h.toLong(),w.toLong()));val o=runCatching{s.run(mapOf(s.inputNames.first() to ta,s.inputNames.drop(1).firstOrNull()?:s.inputNames.first() to tb))}.getOrNull();val f=o?.let{TensorUtils.toFloatArray(it[0])}?:FloatArray(0);o?.close();ta.close();tb.close();if(f.size<2)return FlowResult(0f,0f);val n=f.size/2;var sum=0f;var hi=0;for(i in 0 until n){val m=kotlin.math.sqrt(f[i]*f[i]+f[n+i]*f[n+i]);sum+=m;if(m>2)hi++};return FlowResult(sum/n,hi.toFloat()/n)}
 override fun close(){session?.close();session=null}}
