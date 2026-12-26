package com.app.ai_compressor.agents
import ai.onnxruntime.*
import java.nio.FloatBuffer
interface Agent{val name:String;suspend fun load();fun close()}
object TensorUtils{
 fun toFloatArray(value:OnnxValue):FloatArray{val v=value.value;return when(v){is FloatArray->v;is Array<*>->flatten(v);else->if(value is OnnxTensor){val b=value.floatBuffer;FloatArray(b.remaining()).also{b.get(it)}}else FloatArray(0)}}
 private fun flatten(a:Array<*>):FloatArray{val o=ArrayList<Float>();fun r(x:Any?){when(x){is FloatArray->x.forEach{o.add(it)};is Array<*>->x.forEach(::r);is Number->o.add(x.toFloat())}};r(a);return o.toFloatArray()}
 fun makeTensor(env:OrtEnvironment,data:FloatArray,shape:LongArray)=OnnxTensor.createTensor(env,FloatBuffer.wrap(data),shape)
 fun normalizeCHW(rgb:FloatArray,mean:FloatArray,std:FloatArray):FloatArray{val n=rgb.size/3;return FloatArray(rgb.size){i->val c=i/n;((rgb[i]/255f)-mean[c])/std[c]}}
}
