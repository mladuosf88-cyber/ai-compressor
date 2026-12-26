package com.app.ai_compressor.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.app.ai_compressor.R

class CompressionForegroundService : Service() {
    companion object { const val CHANNEL_ID="compression_channel"; const val NOTIFICATION_ID=1001; const val EXTRA_STAGE="stage"; const val EXTRA_AGENT="agent"; const val EXTRA_SCENE="scene"; const val EXTRA_PROGRESS="progress" }
    override fun onCreate(){super.onCreate();createChannel()}
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
        val stage=intent?.getStringExtra(EXTRA_STAGE)?:("جاري المعالجة");val agent=intent?.getStringExtra(EXTRA_AGENT)?:("");val scene=intent?.getIntExtra(EXTRA_SCENE,0)?:0;val progress=intent?.getIntExtra(EXTRA_PROGRESS,0)?:0
        val text=buildString{append(stage);if(agent.isNotEmpty())append(" · ").append(agent);if(scene>0)append(" · مشهد ").append(scene);append(" · ").append(progress).append("%")}
        val notification=NotificationCompat.Builder(this,CHANNEL_ID).setContentTitle("ضاغط AI").setContentText(text).setSmallIcon(R.drawable.ic_notification).setOngoing(true).setPriority(NotificationCompat.PRIORITY_LOW).build()
        val type=if(Build.VERSION.SDK_INT>=35)ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING else ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        startForeground(NOTIFICATION_ID,notification,type);return START_NOT_STICKY
    }
    private fun createChannel(){if(Build.VERSION.SDK_INT>=26){val channel=NotificationChannel(CHANNEL_ID,"معالجة الضغط",NotificationManager.IMPORTANCE_LOW).apply{description="إشعارات أثناء ضغط الفيديوهات والصور والموسيقى"};getSystemService(NotificationManager::class.java).createNotificationChannel(channel)}}
    override fun onBind(intent:Intent?):IBinder?=null
}
