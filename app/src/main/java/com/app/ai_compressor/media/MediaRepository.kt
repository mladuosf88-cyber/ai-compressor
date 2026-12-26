package com.app.ai_compressor.media

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class MediaType { VIDEO, IMAGE, AUDIO }
data class MediaItem(val id:Long,val uri:android.net.Uri,val path:String,val name:String,val sizeBytes:Long,val durationMs:Long,val width:Int,val height:Int,val mimeType:String,val type:MediaType,val estimatedTargetBytes:Long=estimateTarget(sizeBytes,type)){companion object{fun estimateTarget(size:Long,type:MediaType)=(size*when(type){MediaType.VIDEO->.12f;MediaType.IMAGE->.20f;MediaType.AUDIO->.25f}).toLong()}}
class MediaRepository(private val context:Context){
 suspend fun scanVideos()=withContext(Dispatchers.IO){context.contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,arrayOf(MediaStore.Video.Media._ID,MediaStore.Video.Media.DISPLAY_NAME,MediaStore.Video.Media.DATA,MediaStore.Video.Media.SIZE,MediaStore.Video.Media.DURATION,MediaStore.Video.Media.WIDTH,MediaStore.Video.Media.HEIGHT,MediaStore.Video.Media.MIME_TYPE),null,null,"${MediaStore.Video.Media.DATE_MODIFIED} DESC")?.use{c->buildList{while(c.moveToNext()){val id=c.getLong(0);add(MediaItem(id,ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id),c.getString(2)?:("video_"+id),c.getString(1)?:("video_"+id),c.getLong(3),c.getLong(4),c.getInt(5),c.getInt(6),c.getString(7)?:("video/mp4"),MediaType.VIDEO))}}}?:emptyList()}
 suspend fun scanImages()=withContext(Dispatchers.IO){context.contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,arrayOf(MediaStore.Images.Media._ID,MediaStore.Images.Media.DISPLAY_NAME,MediaStore.Images.Media.DATA,MediaStore.Images.Media.SIZE,MediaStore.Images.Media.WIDTH,MediaStore.Images.Media.HEIGHT,MediaStore.Images.Media.MIME_TYPE),null,null,"${MediaStore.Images.Media.DATE_MODIFIED} DESC")?.use{c->buildList{while(c.moveToNext()){val id=c.getLong(0);add(MediaItem(id,ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,id),c.getString(2)?:("image_"+id),c.getString(1)?:("image_"+id),c.getLong(3),0,c.getInt(4),c.getInt(5),c.getString(6)?:("image/jpeg"),MediaType.IMAGE))}}}?:emptyList()}
 suspend fun scanAudio()=withContext(Dispatchers.IO){context.contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,arrayOf(MediaStore.Audio.Media._ID,MediaStore.Audio.Media.DISPLAY_NAME,MediaStore.Audio.Media.DATA,MediaStore.Audio.Media.SIZE,MediaStore.Audio.Media.DURATION,MediaStore.Audio.Media.MIME_TYPE),null,null,"${MediaStore.Audio.Media.DATE_MODIFIED} DESC")?.use{c->buildList{while(c.moveToNext()){val id=c.getLong(0);add(MediaItem(id,ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id),c.getString(2)?:("audio_"+id),c.getString(1)?:("audio_"+id),c.getLong(3),c.getLong(4),0,0,c.getString(5)?:("audio/mpeg"),MediaType.AUDIO))}}}?:emptyList()}
}
