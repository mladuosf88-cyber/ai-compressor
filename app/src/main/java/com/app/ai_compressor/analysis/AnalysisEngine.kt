package com.app.ai_compressor.analysis

import android.content.Context
import android.media.MediaMetadataRetriever
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.media.MediaItem
import com.app.ai_compressor.media.MediaType
import com.app.ai_compressor.pipeline.AgentManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.coroutines.coroutineContext

/**
 * Local analysis over real MediaStore metadata (duration, bitrate, fps, resolution).
 * No model files are downloaded or added; estimates are refreshed from the device data.
 */
object AnalysisEngine {

    fun typeName(type: MediaType) = when (type) {
        MediaType.VIDEO -> "video"
        MediaType.IMAGE -> "image"
        MediaType.AUDIO -> "audio"
    }

    fun signalsFor(context: Context, item: MediaItem): AgentManager.Signals {
        val base = AgentManager.Signals(
            type = typeName(item.type),
            width = item.width,
            height = item.height,
            durationSec = item.durationMs / 1000f
        )
        val meta = runCatching {
            val r = MediaMetadataRetriever()
            try {
                r.setDataSource(context, item.uri)
                val fps = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)?.toFloatOrNull() ?: 0f
                val bitrate = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull() ?: 0L
                val w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: item.width
                val h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: item.height
                val duration = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: item.durationMs
                base.copy(width = w, height = h, fps = fps, bitrateKbps = (bitrate / 1000).toInt(), durationSec = duration / 1000f)
            } finally {
                runCatching { r.release() }
            }
        }.getOrNull()
        return meta ?: base
    }

    /** Refreshes target estimates for every item; returns the number of analysed items. */
    suspend fun analyzeAll(context: Context): Int = withContext(Dispatchers.IO) {
        var count = 0
        for (type in MediaType.values()) {
            for (item in AppStateHolder.itemsByType(type).toList()) {
                coroutineContext.ensureActive()
                AppStateHolder.refinedEstimates[AppStateHolder.keyOf(item)] = targetFor(context, item)
                count++
            }
        }
        count
    }

    private fun targetFor(context: Context, item: MediaItem): Long {
        val ratio = when (item.type) {
            MediaType.VIDEO -> {
                val s = signalsFor(context, item)
                val crf = AgentManager.estimateCrf(s)
                0.07 * 2.0.pow((28 - crf) / 5.0)
            }
            MediaType.IMAGE -> {
                val pixels = item.width.toLong() * item.height
                when {
                    pixels >= 12_000_000L -> 0.10
                    pixels >= 4_000_000L -> 0.14
                    else -> 0.22
                }
            }
            MediaType.AUDIO -> {
                val kbps = signalsFor(context, item).bitrateKbps
                when {
                    kbps > 256 -> 0.18
                    kbps > 128 -> 0.22
                    else -> 0.28
                }
            }
        }
        return (item.sizeBytes * ratio).toLong().coerceIn(1L, item.sizeBytes)
    }
}
