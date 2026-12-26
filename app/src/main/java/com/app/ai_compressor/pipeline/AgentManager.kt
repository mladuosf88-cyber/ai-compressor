package com.app.ai_compressor.pipeline

object AgentManager {
    data class Signals(val type:String,val width:Int=0,val height:Int=0,val fps:Float=0f,val durationSec:Float=0f,val bitrateKbps:Int=0,val textCoverage:Float=0f,val motionLevel:Float=0f,val backgroundMotion:Float=0f,val shakeLevel:Float=0f,val silenceRatio:Float=0f,val entropy:Float=0f)
    fun decide(s:Signals):List<String> { val a=mutableListOf<String>(); when(s.type){"video"->{a.addAll(listOf("pixelmind","u2net","ssim"));if(s.textCoverage>.05f)a.add("ppocr");if(s.motionLevel>.1f)a.add("raft");if(s.shakeLevel>.3f)a.add("vidstab");if(s.silenceRatio<.95f)a.add("silero");a.add("ffmpeg")};"image"->{a.addAll(listOf("pixelmind","u2net","ssim"));if(s.textCoverage>.05f)a.add("ppocr");a.add("image_encode")};"audio"->a.addAll(listOf("silero","opus_encode"))};return a }
    fun estimateCrf(s:Signals)=((22-(if(s.entropy>.7f)2 else 0)-(if(s.motionLevel>.5f)2 else 0)-(if(s.textCoverage>.2f)2 else 0)+(if(s.entropy<.3f)2 else 0)).coerceIn(18,28))
    fun backgroundFps(s:Signals)=when{ s.backgroundMotion<.02f->3;s.backgroundMotion<.1f->8;s.backgroundMotion<.3f->15;else->30 }
}
