package com.app.ai_compressor.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.theme.*
import com.app.ai_compressor.ui.components.*
@Composable fun CompressionScreen(){val c=appColors();val t=appTypography();val total=AppStateHolder.totalSizeSelected();val est=AppStateHolder.totalEstimateSelected();Column(Modifier.fillMaxSize().background(c.background).padding(16.dp)){BasicText("الضغط",style=t.screenTitle.copy(color=c.textPrimary));Spacer(Modifier.height(12.dp));BasicText("العناصر المحددة: ${AppStateHolder.selectedItems().size}",style=t.body.copy(color=c.textSecondary));BasicText("الحجم الحالي: ${size(total)}",style=t.body.copy(color=c.textSecondary));BasicText("الحجم المتوقع: ${size(est)}",style=t.body.copy(color=c.emerald));Spacer(Modifier.height(18.dp));CurtainCompareSlider();Spacer(Modifier.height(18.dp));BasicText(AppStateHolder.currentStage,style=t.bodySecondary.copy(color=c.cyan));if(AppStateHolder.isCompressing)BasicText("التقدم: ${AppStateHolder.currentProgress}%",style=t.numeric.copy(color=c.emerald));Spacer(Modifier.height(14.dp));BreathingCompressButton("اضغط الكل",onClick={AppStateHolder.isCompressing=true;AppStateHolder.currentStage="جاري الضغط…"},enabled=AppStateHolder.selectedItems().isNotEmpty());if(AppStateHolder.lastResultSummary.isNotEmpty())BasicText(AppStateHolder.lastResultSummary,style=t.bodySecondary.copy(color=c.textSecondary),modifier=Modifier.padding(top=12.dp))}}
private fun size(b:Long)=when{b>=1_000_000_000->"%.1f GB".format(b/1_000_000_000f);b>=1_000_000->"%.1f MB".format(b/1_000_000f);else->"%.1f KB".format(b/1_000f)}
