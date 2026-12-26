package com.app.ai_compressor.ui.screens
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.media.*
import com.app.ai_compressor.theme.*
import kotlinx.coroutines.launch

@Composable fun HomeScreen(){val ctx=LocalContext.current;val c=appColors();val t=appTypography();val repo=remember{MediaRepository(ctx)};val scope=rememberCoroutineScope();var tab by remember{mutableStateOf(MediaType.VIDEO)};var selection by remember{mutableStateOf(false)};val permissions=remember{if(Build.VERSION.SDK_INT>=33)arrayOf(Manifest.permission.READ_MEDIA_VIDEO,Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_AUDIO)else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)};fun scan(){scope.launch{AppStateHolder.isScanning=true;AppStateHolder.videos.clear();AppStateHolder.videos.addAll(repo.scanVideos());AppStateHolder.images.clear();AppStateHolder.images.addAll(repo.scanImages());AppStateHolder.audio.clear();AppStateHolder.audio.addAll(repo.scanAudio());AppStateHolder.isScanning=false}};val launcher=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){if(it.values.any{v->v})scan()};LaunchedEffect(Unit){if(permissions.all{ContextCompat.checkSelfPermission(ctx,it)==PackageManager.PERMISSION_GRANTED})scan()else launcher.launch(permissions)};val list=when(tab){MediaType.VIDEO->AppStateHolder.videos;MediaType.IMAGE->AppStateHolder.images;MediaType.AUDIO->AppStateHolder.audio};Column(Modifier.fillMaxSize().background(c.background).padding(12.dp)){BasicText("المكتبة",style=t.screenTitle.copy(color=c.textPrimary));Spacer(Modifier.height(10.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf(MediaType.VIDEO to "فيديو",MediaType.IMAGE to "صور",MediaType.AUDIO to "موسيقى").forEach{(type,label)->BasicText(label,Modifier.clip(RoundedCornerShape(8.dp)).background(if(tab==type)c.emerald.copy(alpha=.2f)else c.surface).clickable{tab=type}.padding(10.dp),style=t.label.copy(color=if(tab==type)c.emerald else c.textSecondary))}};Row(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalArrangement=Arrangement.SpaceBetween){BasicText(if(selection)"وضع التحديد" else "${list.size} عناصر",style=t.bodySecondary.copy(color=c.textSecondary));BasicText(if(selection)"إلغاء" else "تحديد",Modifier.clickable{selection=!selection}.padding(6.dp),style=t.label.copy(color=c.emerald))};if(AppStateHolder.isScanning)Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){BasicText("جاري المسح…",style=t.body.copy(color=c.textSecondary))}else if(list.isEmpty())Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){BasicText("لا توجد عناصر — امنح الإذن أو أضف ملفات",textAlign=TextAlign.Center,style=t.body.copy(color=c.textSecondary))}else LazyVerticalGrid(GridCells.Fixed(2),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.weight(1f)){items(list,key={it.id}){item->val set=when(tab){MediaType.VIDEO->AppStateHolder.selectedVideos;MediaType.IMAGE->AppStateHolder.selectedImages;MediaType.AUDIO->AppStateHolder.selectedAudio};val selected=set.contains(item.id);Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if(selected)c.emerald.copy(alpha=.18f)else c.surface).clickable{if(selection){if(selected)set.remove(item.id)else set.add(item.id)}}.padding(10.dp)){BasicText(item.name,style=t.label.copy(color=c.textPrimary),maxLines=2);BasicText(formatSize(item.sizeBytes),style=t.bodySecondary.copy(color=c.textSecondary));BasicText("预计节省 ${formatSize((item.sizeBytes-item.estimatedTargetBytes).coerceAtLeast(0))}",style=t.bodySecondary.copy(color=c.emerald))}}};if(selection&&AppStateHolder.selectedItems().isNotEmpty()){val total=AppStateHolder.totalSizeSelected();val est=AppStateHolder.totalEstimateSelected();BasicText("الحالي ${formatSize(total)} — المتوقع ${formatSize(est)} — توفير ${formatSize(total-est)}",Modifier.fillMaxWidth().padding(8.dp),style=t.bodySecondary.copy(color=c.emerald))}}}
private fun formatSize(bytes:Long):String=when{bytes>=1_000_000_000->"%.1f GB".format(bytes/1_000_000_000f);bytes>=1_000_000->"%.1f MB".format(bytes/1_000_000f);bytes>=1_000->"%.1f KB".format(bytes/1_000f);else->"$bytes B"}
