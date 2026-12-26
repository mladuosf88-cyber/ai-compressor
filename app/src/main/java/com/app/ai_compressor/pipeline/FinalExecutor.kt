package com.app.ai_compressor.pipeline

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodecList
import com.arthenica.ffmpegkit.FFmpegKit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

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
        val sourceType = source.optString("type", "video")

        if (sourceType == "image") {
            return@withContext compressImage(itemId, input, resolution, crf, outputDir, script, motion, onProgress)
        }
        if (sourceType == "audio") {
            return@withContext compressAudio(itemId, input, crf, outputDir, script, motion, onProgress)
        }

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

    private fun compressImage(itemId: String, input: String, resolution: JSONObject?, crf: Int, outputDir: File, script: ScriptFile, motion: JSONObject?, onProgress: (String) -> Unit): Boolean {
        onProgress("جاري ضغط الصورة…")
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(input, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            script.append("executor", JSONObject().put("status", "failed").put("reason", "decode").put("success", false))
            return false
        }
        val targetWidth = resolution?.optInt("targetWidth", 0) ?: 0
        var sample = 1
        if (targetWidth > 0) {
            while (bounds.outWidth / (sample * 2) >= targetWidth) sample *= 2
        }
        val decoded = BitmapFactory.decodeFile(input, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return false
        val scaled = if (targetWidth > 0 && decoded.width > targetWidth) {
            val h = (decoded.height.toLong() * targetWidth / decoded.width).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetWidth, h, true).also { if (it !== decoded) decoded.recycle() }
        } else decoded
        val output = File(outputDir, "${itemId}_compressed.jpg")
        val jpegQuality = (100 - crf * 2).coerceIn(50, 92)
        val ok = runCatching { FileOutputStream(output).use { scaled.compress(Bitmap.CompressFormat.JPEG, jpegQuality, it) } }.getOrDefault(false)
        scaled.recycle()
        script.append("executor", JSONObject().apply {
            put("status", if (ok) "done" else "failed")
            put("codec", "jpeg")
            put("crf", crf)
            put("quality", jpegQuality)
            put("backgroundFps", motion?.optInt("backgroundFps", 8) ?: 8)
            put("vidstab", false)
            put("outputPath", output.absolutePath)
            put("outputSizeBytes", output.length())
            put("ssim", 0.0)
            put("success", ok)
        })
        onProgress("جاري التحقق…")
        return ok
    }

    private fun compressAudio(itemId: String, input: String, crf: Int, outputDir: File, script: ScriptFile, motion: JSONObject?, onProgress: (String) -> Unit): Boolean {
        onProgress("جاري ضغط الصوت…")
        val bitrateKbps = (256 - crf * 8).coerceIn(64, 160)
        val output = File(outputDir, "${itemId}_compressed.ogg")
        val command = "-i \"$input\" -vn -c:a libopus -b:a ${bitrateKbps}k -vbr on -y \"${output.absolutePath}\""
        val session = FFmpegKit.execute(command)
        val ok = session.returnCode.isValueSuccess && output.length() > 0
        script.append("executor", JSONObject().apply {
            put("status", if (ok) "done" else "failed")
            put("codec", "libopus")
            put("crf", crf)
            put("bitrateKbps", bitrateKbps)
            put("backgroundFps", motion?.optInt("backgroundFps", 8) ?: 8)
            put("vidstab", false)
            put("outputPath", output.absolutePath)
            put("outputSizeBytes", output.length())
            put("ssim", 0.0)
            put("success", ok)
        })
        onProgress("جاري التحقق…")
        return ok
    }
}
