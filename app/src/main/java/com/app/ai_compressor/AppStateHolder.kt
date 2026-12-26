package com.app.ai_compressor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.app.ai_compressor.media.MediaItem
import com.app.ai_compressor.media.MediaType

object AppStateHolder {
    val videos = mutableStateListOf<MediaItem>()
    val images = mutableStateListOf<MediaItem>()
    val audio = mutableStateListOf<MediaItem>()

    val selectedVideos = mutableStateListOf<Long>()
    val selectedImages = mutableStateListOf<Long>()
    val selectedAudio = mutableStateListOf<Long>()

    /** Per-item target sizes refined by AnalysisEngine from real media metadata. */
    val refinedEstimates = mutableStateMapOf<String, Long>()

    var isScanning by mutableStateOf(false)
    var isAnalyzing by mutableStateOf(false)
    var isCompressing by mutableStateOf(false)
    var currentStage by mutableStateOf("جاهز")
    var currentProgress by mutableStateOf(0)
    var lastResultSummary by mutableStateOf("")

    fun keyOf(item: MediaItem) = "${item.type.name}:${item.id}"

    fun itemsByType(type: MediaType): SnapshotStateList<MediaItem> = when (type) {
        MediaType.VIDEO -> videos
        MediaType.IMAGE -> images
        MediaType.AUDIO -> audio
    }

    fun selectionFor(type: MediaType): SnapshotStateList<Long> = when (type) {
        MediaType.VIDEO -> selectedVideos
        MediaType.IMAGE -> selectedImages
        MediaType.AUDIO -> selectedAudio
    }

    fun isSelected(item: MediaItem) = selectionFor(item.type).contains(item.id)

    /** Adds the item to selection or removes it; returns the new selected state. */
    fun toggleSelection(item: MediaItem): Boolean {
        val set = selectionFor(item.type)
        return if (set.contains(item.id)) {
            set.remove(item.id); false
        } else {
            set.add(item.id); true
        }
    }

    fun estimateOf(item: MediaItem): Long = refinedEstimates[keyOf(item)] ?: item.estimatedTargetBytes

    fun selectedItems(): List<MediaItem> =
        videos.filter { selectedVideos.contains(it.id) } +
            images.filter { selectedImages.contains(it.id) } +
            audio.filter { selectedAudio.contains(it.id) }

    fun totalSizeSelected() = selectedItems().sumOf { it.sizeBytes }
    fun totalEstimateSelected() = selectedItems().sumOf { estimateOf(it) }

    fun selectAll(type: MediaType) {
        val set = selectionFor(type)
        set.clear()
        set.addAll(itemsByType(type).map { it.id })
    }

    fun selectAllTypes() = MediaType.values().forEach { selectAll(it) }

    fun unselectAll() {
        selectedVideos.clear(); selectedImages.clear(); selectedAudio.clear()
    }

    fun countByType(type: MediaType) = itemsByType(type).size
    fun totalCount() = videos.size + images.size + audio.size

    fun totalSizeByType(type: MediaType) = itemsByType(type).sumOf { it.sizeBytes }
    fun totalEstimateByType(type: MediaType) = itemsByType(type).sumOf { estimateOf(it) }
}
