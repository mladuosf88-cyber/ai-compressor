package com.app.ai_compressor

import androidx.compose.runtime.*
import com.app.ai_compressor.media.*
object AppStateHolder{
 val videos=mutableStateListOf<MediaItem>();val images=mutableStateListOf<MediaItem>();val audio=mutableStateListOf<MediaItem>()
 val selectedVideos=mutableStateListOf<Long>();val selectedImages=mutableStateListOf<Long>();val selectedAudio=mutableStateListOf<Long>()
 var isScanning by mutableStateOf(false);var isAnalyzing by mutableStateOf(false);var isCompressing by mutableStateOf(false);var currentStage by mutableStateOf("جاهز");var currentProgress by mutableStateOf(0);var lastResultSummary by mutableStateOf("")
 fun selectedItems()=videos.filter{selectedVideos.contains(it.id)}+images.filter{selectedImages.contains(it.id)}+audio.filter{selectedAudio.contains(it.id)}
 fun totalSizeSelected()=selectedItems().sumOf{it.sizeBytes};fun totalEstimateSelected()=selectedItems().sumOf{it.estimatedTargetBytes}
 fun selectAll(type:MediaType){when(type){MediaType.VIDEO->{selectedVideos.clear();selectedVideos.addAll(videos.map{it.id})};MediaType.IMAGE->{selectedImages.clear();selectedImages.addAll(images.map{it.id})};MediaType.AUDIO->{selectedAudio.clear();selectedAudio.addAll(audio.map{it.id})}}}
 fun unselectAll(){selectedVideos.clear();selectedImages.clear();selectedAudio.clear()}
 fun countByType(type:MediaType)=when(type){MediaType.VIDEO->videos.size;MediaType.IMAGE->images.size;MediaType.AUDIO->audio.size}
 fun totalSizeByType(type:MediaType)=when(type){MediaType.VIDEO->videos.sumOf{it.sizeBytes};MediaType.IMAGE->images.sumOf{it.sizeBytes};MediaType.AUDIO->audio.sumOf{it.sizeBytes}}
}
