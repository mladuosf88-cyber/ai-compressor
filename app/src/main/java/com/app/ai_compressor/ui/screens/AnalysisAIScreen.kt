package com.app.ai_compressor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Analytics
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.LocalSnackbarHostState
import com.app.ai_compressor.analysis.AnalysisEngine
import com.app.ai_compressor.media.MediaType
import com.app.ai_compressor.ui.components.LtrText
import com.app.ai_compressor.ui.components.formatPercent
import com.app.ai_compressor.ui.components.formatSize
import com.app.ai_compressor.ui.components.savingsOf
import com.app.ai_compressor.ui.graphics.CtuGridOverlay
import com.app.ai_compressor.ui.graphics.DictionaryFoldMap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisAIScreen(onOpenCompression: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarHostState.current
    var isAnalyzing by remember { mutableStateOf(AppStateHolder.isAnalyzing) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("تحليل AI", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(72.dp)) { CtuGridOverlay(cols = 10, rows = 3) }
            Spacer(Modifier.height(12.dp))
            Text(
                "تحليل ذكي محلي على الجهاز يعتمد على بيانات الملفات وحجمها دون رفعها.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            StatCard("فيديو", Icons.Filled.VideoLibrary, MediaType.VIDEO)
            Spacer(Modifier.height(12.dp))
            StatCard("صور", Icons.Filled.PhotoLibrary, MediaType.IMAGE)
            Spacer(Modifier.height(12.dp))
            StatCard("موسيقى", Icons.Filled.LibraryMusic, MediaType.AUDIO)
            Spacer(Modifier.height(12.dp))
            StatCard("الإجمالي", Icons.Filled.Analytics, null)

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (isAnalyzing || AppStateHolder.totalCount() == 0) return@Button
                        isAnalyzing = true
                        AppStateHolder.isAnalyzing = true
                        scope.launch {
                            val count = runCatching { AnalysisEngine.analyzeAll(context) }.getOrElse { 0 }
                            AppStateHolder.isAnalyzing = false
                            isAnalyzing = false
                            AppStateHolder.lastResultSummary =
                                if (count > 0) "حُدّثت التقديرات لـ $count عنصر" else "لا توجد عناصر للتحليل"
                            snackbar.showSnackbar(AppStateHolder.lastResultSummary)
                        }
                    },
                    enabled = !isAnalyzing,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("تحليل الكل")
                }
                FilledTonalButton(
                    onClick = {
                        AppStateHolder.selectAllTypes()
                        onOpenCompression()
                    },
                    enabled = AppStateHolder.totalCount() > 0 && !AppStateHolder.isCompressing,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Compress, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ضغط الكل")
                }
            }

            Spacer(Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("توزيع قاموس الأنماط", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    DictionaryFoldMap(color = MaterialTheme.colorScheme.tertiary)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "يعمل الفحص والضغط محليًا بالكامل على جهازك، ولا تُرسل ملفاتك إلى أي خادم.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatCard(title: String, icon: ImageVector, type: MediaType?) {
    val count = if (type == null) AppStateHolder.totalCount() else AppStateHolder.countByType(type)
    val current = if (type == null) MediaType.values().sumOf { AppStateHolder.totalSizeByType(it) } else AppStateHolder.totalSizeByType(type)
    val expected = if (type == null) MediaType.values().sumOf { AppStateHolder.totalEstimateByType(it) } else AppStateHolder.totalEstimateByType(type)
    val savings = savingsOf(current, expected)
    val isTotal = type == null
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isTotal) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isTotal) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("$count", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(4.dp))
                Text("عنصر", style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(12.dp))
            Row {
                StatValue("الحالي", formatSize(current), Modifier.weight(1f))
                StatValue("المتوقع", formatSize(expected), Modifier.weight(1f))
                StatValue("التوفير", formatSize(savings), Modifier.weight(1f), highlight = true)
            }
            Spacer(Modifier.height(8.dp))
            LtrText(
                formatPercent(savings, current),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun StatValue(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LtrText(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
