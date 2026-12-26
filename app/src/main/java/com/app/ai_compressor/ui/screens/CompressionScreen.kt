package com.app.ai_compressor.ui.screens

import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.LocalSnackbarHostState
import com.app.ai_compressor.analysis.AnalysisEngine
import com.app.ai_compressor.media.MediaItem
import com.app.ai_compressor.media.MediaType
import com.app.ai_compressor.pipeline.PipelineOrchestrator
import com.app.ai_compressor.pipeline.ScriptFile
import com.app.ai_compressor.service.CompressionForegroundService
import com.app.ai_compressor.ui.components.CurtainCompareSlider
import com.app.ai_compressor.ui.components.LtrText
import com.app.ai_compressor.ui.components.formatPercent
import com.app.ai_compressor.ui.components.formatSize
import com.app.ai_compressor.ui.components.savingsOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompressionScreen(onOpenLibrary: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarHostState.current
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    val filters = listOf<MediaType?>(null, MediaType.VIDEO, MediaType.IMAGE, MediaType.AUDIO)
    val activeFilter = filters[filterIndex]

    val selected = AppStateHolder.selectedItems()
    val targets = selected.filter { activeFilter == null || it.type == activeFilter }
    val total = targets.sumOf { it.sizeBytes }
    val estimate = targets.sumOf { AppStateHolder.estimateOf(it) }
    val savings = savingsOf(total, estimate)
    val isCompressing = AppStateHolder.isCompressing

    fun runCompression() {
        if (isCompressing || targets.isEmpty()) return
        val items = targets.toList()
        scope.launch {
            val serviceIntent = Intent(context, CompressionForegroundService::class.java)
            AppStateHolder.isCompressing = true
            AppStateHolder.currentProgress = 0
            AppStateHolder.currentStage = "بدء الضغط…"
            AppStateHolder.lastResultSummary = ""
            startService(context, "بدء الضغط…", 0)
            val orchestrator = PipelineOrchestrator(context)
            var done = 0
            var failed = 0
            var before = 0L
            var after = 0L
            try {
                items.forEachIndexed { index, item ->
                    AppStateHolder.currentStage = "معالجة ${item.name}"
                    startService(context, "مشهد ${index + 1}: ${item.name}", index * 100 / items.size)
                    val local = withContext(Dispatchers.IO) { stageInput(context, item) }
                    if (local != null) {
                        val key = AppStateHolder.keyOf(item)
                        val ok = runCatching {
                            orchestrator.run(
                                key,
                                AnalysisEngine.typeName(item.type),
                                local.absolutePath,
                                AnalysisEngine.signalsFor(context, item)
                            ) { stage -> AppStateHolder.currentStage = stage }
                        }.getOrDefault(false)
                        if (ok) {
                            done++
                            before += item.sizeBytes
                            after += ScriptFile.forItem(context.cacheDir, key).latest("executor")?.optLong("outputSizeBytes", 0L) ?: 0L
                        } else failed++
                    } else failed++
                    AppStateHolder.currentProgress = (index + 1) * 100 / items.size
                    startService(context, AppStateHolder.currentStage, AppStateHolder.currentProgress)
                }
                AppStateHolder.currentStage = "اكتمل الضغط"
                AppStateHolder.lastResultSummary =
                    "تم ضغط $done من ${items.size} عنصر" + if (failed > 0) " · فشل $failed" else "" +
                        if (after > 0) " · الحجم بعد الضغط ${formatSize(after)}" else ""
            } finally {
                AppStateHolder.isCompressing = false
                AppStateHolder.currentProgress = 100
                context.stopService(Intent(context, CompressionForegroundService::class.java))
            }
            snackbar.showSnackbar(AppStateHolder.lastResultSummary)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("الضغط", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            if (selected.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("لم تحدد أي عناصر بعد", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "انتقل إلى المكتبة واختر ملفات الفيديو أو الصور أو الموسيقى لضغطها.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onOpenLibrary) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("العودة للمكتبة")
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("ملخص الضغط", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        SummaryRow("العناصر المحددة", "${targets.size}")
                        SummaryRow("الحجم الحالي", formatSize(total))
                        SummaryRow("الحجم المتوقع", formatSize(estimate), highlight = true)
                        SummaryRow("التوفير المتوقع", formatSize(savings), highlight = true)
                        SummaryRow("نسبة التوفير", formatPercent(savings, total), highlight = true)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            CurtainCompareSlider()
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEachIndexed { index, type ->
                    val (label, icon) = chipInfo(type)
                    FilterChip(
                        selected = filterIndex == index,
                        onClick = { filterIndex = index },
                        label = { Text(label) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = ::runCompression,
                enabled = targets.isNotEmpty() && !isCompressing,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Filled.Compress, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("اضغط ${targets.size} عنصر", style = MaterialTheme.typography.labelLarge)
            }

            if (isCompressing || AppStateHolder.currentProgress > 0) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { AppStateHolder.currentProgress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCompressing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(AppStateHolder.currentStage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.weight(1f))
                    LtrText("${AppStateHolder.currentProgress}%", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (AppStateHolder.lastResultSummary.isNotEmpty() && !isCompressing) {
                Spacer(Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(AppStateHolder.lastResultSummary, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun chipInfo(type: MediaType?): Pair<String, ImageVector> = when (type) {
    null -> "الكل" to Icons.Filled.AutoAwesome
    MediaType.VIDEO -> "فيديو" to Icons.Filled.VideoLibrary
    MediaType.IMAGE -> "صور" to Icons.Filled.PhotoLibrary
    MediaType.AUDIO -> "موسيقى" to Icons.Filled.LibraryMusic
}

@Composable
private fun SummaryRow(label: String, value: String, highlight: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        LtrText(
            value,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun startService(context: Context, stage: String, progress: Int) {
    val intent = Intent(context, CompressionForegroundService::class.java)
        .putExtra(CompressionForegroundService.EXTRA_STAGE, stage)
        .putExtra(CompressionForegroundService.EXTRA_PROGRESS, progress)
    runCatching { ContextCompat.startForegroundService(context, intent) }
}

/** Copies a MediaStore item into the app cache (or reuses an accessible path) for FFmpeg. */
private fun stageInput(context: Context, item: MediaItem): File? = runCatching {
    val direct = File(item.path)
    if (item.path.isNotEmpty() && direct.exists() && direct.canRead()) return direct
    val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(item.mimeType) ?: when (item.type) {
        MediaType.VIDEO -> "mp4"
        MediaType.IMAGE -> "jpg"
        MediaType.AUDIO -> "m4a"
    }
    val dir = File(context.cacheDir, "input").apply { mkdirs() }
    val out = File(dir, "${item.type.name}_${item.id}.$ext")
    if (out.exists() && out.length() == item.sizeBytes && item.sizeBytes > 0) return out
    out.delete()
    val stream = context.contentResolver.openInputStream(item.uri) ?: return null
    stream.use { input -> out.outputStream().use { input.copyTo(it) } }
    out
}.getOrNull()
