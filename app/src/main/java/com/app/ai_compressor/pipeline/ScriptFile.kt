package com.app.ai_compressor.pipeline

import org.json.JSONObject
import java.io.File
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

class ScriptFile(private val file: File) {
    init { file.parentFile?.mkdirs() }
    fun append(section: String, data: JSONObject) { val line=JSONObject().apply{put("section",section);put("ts",System.currentTimeMillis());put("data",data)}.toString()+"\n"; FileChannel.open(file.toPath(),StandardOpenOption.CREATE,StandardOpenOption.APPEND).use{ch->ch.lock().use{ch.write(ByteBuffer.wrap(line.toByteArray()))}} }
    fun readAll(): List<Pair<String,JSONObject>> = if(!file.exists()) emptyList() else file.readLines().mapNotNull{runCatching{val o=JSONObject(it);o.getString("section") to o.getJSONObject("data")}.getOrNull()}
    fun latest(section:String)=readAll().lastOrNull{it.first==section}?.second
    fun all(section:String)=readAll().filter{it.first==section}.map{it.second}
    companion object { fun forItem(cacheDir:File,itemId:String)=ScriptFile(File(cacheDir,"scripts/$itemId.jsonl")) }
}
