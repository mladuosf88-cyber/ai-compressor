package com.app.ai_compressor.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.LocalSnackbarHostState
import com.app.ai_compressor.media.MediaItem
import com.app.ai_compressor.media.MediaRepository
import com.app.ai_compressor.media.MediaType
import com.app.ai_compressor.ui.components.LtrText
import com.app.ai_compressor.ui.components.formatSize
import com.app.ai_compressor.ui.components.savingsOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(onOpenCompression: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { MediaRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarHostState.current
    var tab by rememberSaveable { mutableStateOf(MediaType.VIDEO) }
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val permissions = remember {
        if (Build.VERSION.SDK_INT >= 33) arrayOf(
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO
        ) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    fun hasPermissions() = permissions.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun scan() {
        AppStateHolder.isScanning = true
        try {
            AppStateHolder.videos.clear()
            AppStateHolder.videos.addAll(repo.scanVideos())
            AppStateHolder.images.clear()
            AppStateHolder.images.addAll(repo.scanImages())
            AppStateHolder.audio.clear()
            AppStateHolder.audio.addAll(repo.scanAudio())
        } finally {
            AppStateHolder.isScanning = false
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}
    val mediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) {
            scope.launch { scan() }
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        } else {
            scope.launch { snackbar.showSnackbar("لم يُمنح إذن الوصول، لا يمكن عرض الملفات") }
        }
    }

    LaunchedEffect(Unit) {
        if (hasPermissions()) {
            scan()
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        } else {
            showPermissionDialog = true
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            icon = { Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("الوصول إلى ملفاتك") },
            text = { Text("لفحص وضغط الفيديو والصور والموسيقى محليًا على هاتفك. لا يُرفع أي شيء إلى أي خادم.") },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionDialog = false
                    mediaLauncher.launch(permissions)
                }) { Text("سماح") }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) { Text("لاحقًا") }
            }
        )
    }

    val list = AppStateHolder.itemsByType(tab)
    val selectedTotal = AppStateHolder.totalSizeSelected()
    val selectedEstimate = AppStateHolder.totalEstimateSelected()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (selectionMode) "تحديد · ${AppStateHolder.selectedItems().size}"
                        else "المكتبة",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = { scope.launch { scan() } }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "إعادة الفحص")
                    }
                    if (selectionMode) {
                        IconButton(onClick = { AppStateHolder.selectAll(tab) }) {
                            Icon(Icons.Filled.SelectAll, contentDescription = "تحديد الكل")
                        }
                        IconButton(onClick = { AppStateHolder.unselectAll() }) {
                            Icon(Icons.Filled.Deselect, contentDescription = "إلغاء الكل")
                        }
                    }
                    IconButton(onClick = { selectionMode = !selectionMode }) {
                        Icon(
                            if (selectionMode) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.List,
                            contentDescription = if (selectionMode) "إنهاء التحديد" else "وضع التحديد"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (AppStateHolder.selectedItems().isNotEmpty()) {
                BottomAppBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Text("توفير متوقع · ${AppStateHolder.selectedItems().size} عنصر", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LtrText(
                            formatSize(savingsOf(selectedTotal, selectedEstimate)),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = onOpenCompression, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Icon(Icons.Filled.Compress, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("اضغط المحدّد")
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = tab.ordinal, containerColor = MaterialTheme.colorScheme.background) {
                MediaType.values().forEach { type ->
                    val (label, icon) = tabInfo(type)
                    Tab(
                        selected = tab == type,
                        onClick = { tab = type },
                        text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            when {
                AppStateHolder.isScanning -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(16.dp))
                        Text("جاري فحص المكتبة…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                list.isEmpty() -> EmptyLibrary(hasPermission = hasPermissions(), onRequest = { mediaLauncher.launch(permissions) })
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(list, key = { it.id }) { item ->
                        MediaCard(
                            item = item,
                            selectionMode = selectionMode,
                            onToggle = {
                                AppStateHolder.toggleSelection(item)
                                selectionMode = true
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun tabInfo(type: MediaType): Pair<String, ImageVector> = when (type) {
    MediaType.VIDEO -> "فيديو" to Icons.Filled.VideoLibrary
    MediaType.IMAGE -> "صور" to Icons.Filled.PhotoLibrary
    MediaType.AUDIO -> "موسيقى" to Icons.Filled.LibraryMusic
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MediaCard(item: MediaItem, selectionMode: Boolean, onToggle: () -> Unit) {
    val selected = AppStateHolder.isSelected(item)
    val container by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        label = "cardColor"
    )
    val content = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val savings = savingsOf(item.sizeBytes, AppStateHolder.estimateOf(item))
    Card(
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onToggle, onLongClick = onToggle),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (selectionMode || selected) {
                    Checkbox(checked = selected, onCheckedChange = { onToggle() })
                }
            }
            Spacer(Modifier.height(8.dp))
            LtrText(
                formatSize(item.sizeBytes),
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("توفير متوقع", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                LtrText(formatSize(savings), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun EmptyLibrary(hasPermission: Boolean, onRequest: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(
                Icons.Filled.PhotoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "لا توجد عناصر في هذا القسم",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "أضف ملفات إلى الهاتف أو امنح إذن الوصول ثم أعد الفحص.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!hasPermission) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onRequest) { Text("منح الإذن") }
            }
        }
    }
}
