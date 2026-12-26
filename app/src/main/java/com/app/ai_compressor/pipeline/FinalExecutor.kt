package com.app.ai_compressor.pipeline

import android.content.Context
import android.media.MediaCodecList
import com.arthenica.ffmpegkit.FFmpegKit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

class FinalExecutor(private val context: Context) {
    suspend fun execute(itemId: String, script: ScriptFile, onProgress: (String) -> Unit): Boolean = withContext(Dispatchers.IO) {
        val source = script.latest("source") ?: return@withContext false
        val input = source.optString("path")
        if (input.isEmpty() || !File(input).exists()) return@withContext false

        val quality = script.latest("visualQA")
        val motion = script.latest("motion")
        val resolution = script.latest("resolution")
        val stabilization = script.latest("vidstab")
        val codec = if (supportsHevc()) "libx265" else "libx264"
        val crf = quality?.optInt("crf", 22) ?: 22
        val outputDir = File(context.cacheDir, "work").also { it.mkdirs() }
        val output = File(outputDir, "${itemId}_compressed.mp4")

        var filter = ""
        val needsStabilization = stabilization?.optBoolean("needed", false) ?: false
        if (needsStabilization) {
            val transformFile = File(outputDir, "${itemId}_vidstab.trf")
            onProgress("جاري إزالة الارتجاج (1/2)…")
            FFmpegKit.execute("-i \"$input\" -vf vidstabdetect=shakiness=10:accuracy=15:result=\"$transformFile\" -f null -")
            filter = "vidstabtransform=input=\"$transformFile\":smoothing=10:optzoom=1:zoom=5"
        }

        val targetWidth = resolution?.optInt("targetWidth", 0) ?: 0
        val targetHeight = resolution?.optInt("targetHeight", 0) ?: 0
        if (targetWidth > 0 && targetHeight > 0) {
            val scale = "scale=${targetWidth}:${targetHeight}:force_original_aspect_ratio=decrease"
            filter = if (filter.isEmpty()) scale else "$filter,$scale"
        }

        val command = mutableListOf("-i", input, "-c:v", codec, "-preset", "medium", "-crf", crf.toString())
        if (filter.isNotEmpty()) command.addAll(listOf("-vf", filter))
        command.addAll(listOf("-c:a", "libopus", "-b:a", "128k", "-ar", "48000", "-vbr", "on", "-y", output.absolutePath))

        onProgress("جاري الضغط…")
        val session = FFmpegKit.execute(command.joinToString(" ") { if (it.contains(' ')) "\"$it\"" else it })
        if (!session.returnCode.isValueSuccess) {
            script.append("executor", JSONObject().put("status", "failed").put("reason", session.returnCode.value).put("success", false))
            return@withContext false
        }

        onProgress("جاري التحقق…")
        val statsFile = File(outputDir, "${itemId}_ssim.log")
        FFmpegKit.execute("-i \"${output.absolutePath}\" -i \"$input\" -lavfi \"ssim=stats_file=${statsFile.absolutePath}\" -f null -")
        val ssim = Regex("All:([0-9.]+)").find(if (statsFile.exists()) statsFile.readText() else "")?.groupValues?.get(1)?.toFloatOrNull() ?: 0f

        script.append("executor", JSONObject().apply {
            put("status", "done")
            put("codec", codec)
            put("crf", crf)
            put("backgroundFps", motion?.optInt("backgroundFps", 8) ?: 8)
            put("vidstab", needsStabilization)
            put("outputPath", output.absolutePath)
            put("outputSizeBytes", output.length())
            put("ssim", ssim.toDouble())
            put("success", true)
        })
        true
    }

    private fun supportsHevc(): Boolean = runCatching {
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.any { info ->
            !info.isEncoder && info.supportedTypes.any { type -> type.equals("video/hevc", ignoreCase = true) }
        }
    }.getOrDefault(false)
}
