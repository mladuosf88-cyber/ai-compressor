package com.app.ai_compressor.models
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
object ModelLoader {
 private val env: OrtEnvironment by lazy { OrtEnvironment.getEnvironment() }
 suspend fun loadBytes(context: Context,name:String):ByteArray=withContext(Dispatchers.IO){context.assets.open("models/$name").use{it.readBytes()}}
 suspend fun createSession(context:Context,name:String):OrtSession=withContext(Dispatchers.IO){val bytes=loadBytes(context,name);try{env.createSession(bytes,OrtSession.SessionOptions().apply{setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);setIntraOpNumThreads(2)})}catch(_:Exception){env.createSession(bytes,OrtSession.SessionOptions())}}
 fun environment()=env
}
