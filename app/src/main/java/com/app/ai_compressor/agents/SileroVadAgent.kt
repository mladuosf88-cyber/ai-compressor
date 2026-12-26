package com.app.ai_compressor.agents
import ai.onnxruntime.*
import android.content.Context
import com.app.ai_compressor.models.ModelLoader
import java.nio.FloatBuffer
import java.nio.LongBuffer
class SileroVadAgent(private val context:Context):Agent{
 override val name="silero";private var session:OrtSession?=null;private val env=ModelLoader.environment();private val sampleRate=16000L
 override suspend fun load(){session=ModelLoader.createSession(context,"silero_vad.onnx")}
 data class Result(val speechRatio:Float,val segments:List<Pair<Float,Float>>)
 suspend fun detect(audio:FloatArray):Result{val s=session?:return Result(0f,emptyList());val chunk=512;val chunks=audio.size/chunk;if(chunks==0)return Result(0f,emptyList());var speech=0;val segs=mutableListOf<Pair<Float,Float>>();var start=-1f;for(i in 0 until chunks){val input=OnnxTensor.createTensor(env,FloatBuffer.wrap(audio.copyOfRange(i*chunk,(i+1)*chunk)),longArrayOf(1,chunk.toLong()));val sr=OnnxTensor.createTensor(env,LongBuffer.wrap(longArrayOf(sampleRate)),longArrayOf(1));val map=mutableMapOf<String,OnnxTensor>();s.inputNames.forEach{n->map[n]=when(n){"sr","sample_rate"->sr;else->input}};val out=runCatching{s.run(map)}.getOrNull();val p=out?.let{TensorUtils.toFloatArray(it.get(0)).firstOrNull()?:0f}?:0f;if(p>.5f){speech++;if(start<0)start=i*chunk/sampleRate.toFloat()}else if(start>=0){segs.add(start to i*chunk/sampleRate.toFloat());start=-1f};out?.close();input.close();sr.close()};if(start>=0)segs.add(start to audio.size/sampleRate.toFloat());return Result(speech.toFloat()/chunks,segs)}
 override fun close(){session?.close();session=null}
}
