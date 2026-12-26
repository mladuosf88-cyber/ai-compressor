package com.app.ai_compressor.pipeline

import android.content.Context
import android.os.Build
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.min

class PipelineOrchestrator(private val context: Context) {
    private fun screenSizePx(): Pair<Int,Int> = try { if(Build.VERSION.SDK_INT>=30){val b=(context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).currentWindowMetrics.bounds;b.width() to b.height()}else{val d=context.resources.displayMetrics;d.widthPixels to d.heightPixels} } catch(_:Exception){val d=context.resources.displayMetrics;d.widthPixels to d.heightPixels}
    private fun decideResolution(s:AgentManager.Signals):Pair<Int,Int>{val(sw,sh)=screenSizePx();val mw=(sw*1.5f).toInt();val mh=(sh*1.5f).toInt();if(s.width<=0||s.height<=0)return mw to mh;var w=s.width;var h=s.height;if(w>mw||h>mh){val scale=min(mw.toFloat()/w,mh.toFloat()/h);w=(w*scale).toInt();h=(h*scale).toInt()};if(s.textCoverage>.25f&&min(w,h)<1080){val scale=1080f/min(w,h);w=(w*scale).toInt();h=(h*scale).toInt()};return (w/2*2).coerceAtLeast(16) to (h/2*2).coerceAtLeast(16)}
    suspend fun run(itemId:String,type:String,sourcePath:String,signals:AgentManager.Signals,onProgress:(String)->Unit={}):Boolean=withContext(Dispatchers.IO){val script=ScriptFile.forItem(context.cacheDir,itemId);script.append("source",JSONObject().apply{put("path",sourcePath);put("type",type);put("width",signals.width);put("height",signals.height);put("fps",signals.fps);put("durationSec",signals.durationSec)});val agents=AgentManager.decide(signals);script.append("decision",JSONObject().apply{put("agents",agents.joinToString(","));put("crf",AgentManager.estimateCrf(signals));put("backgroundFps",AgentManager.backgroundFps(signals))});val(w,h)=if(type=="video"||type=="image")decideResolution(signals)else signals.width to signals.height;script.append("resolution",JSONObject().apply{put("targetWidth",w);put("targetHeight",h);put("reason","screen 1.5x cap + text-preservation");put("textCoverage",signals.textCoverage.toDouble());put("shakeLevel",signals.shakeLevel.toDouble())});onProgress("جاري التحليل…");script.append("visualQA",JSONObject().put("status","configured").put("sourceQualityEstimate",.7f).put("crf",AgentManager.estimateCrf(signals)));script.append("motion",JSONObject().put("status","configured").put("backgroundFps",AgentManager.backgroundFps(signals)).put("foregroundFps",30));script.append("audio",JSONObject().put("status","configured").put("codec","libopus").put("bitrate","128k").put("sampleRate",20000));if(signals.shakeLevel>.3f)script.append("vidstab",JSONObject().put("needed",true).put("shakeLevel",signals.shakeLevel.toDouble()));FinalExecutor(context).execute(itemId,script,onProgress)}
}
