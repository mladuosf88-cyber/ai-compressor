package com.app.ai_compressor.ui.screens
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.AppStateHolder
import com.app.ai_compressor.theme.*
import com.app.ai_compressor.ui.graphics.*
@Composable fun AnalysisAIScreen(){val c=appColors();val t=appTypography();Column(Modifier.fillMaxSize().background(c.background).padding(16.dp)){BasicText("تحليل AI",style=t.screenTitle.copy(color=c.textPrimary));Spacer(Modifier.height(12.dp));BasicText(if(AppStateHolder.isAnalyzing)"جاري التحليل…" else "تحليل ذكي محلي على الجهاز",style=t.body.copy(color=c.textSecondary));Spacer(Modifier.height(18.dp));Box(Modifier.fillMaxWidth().height(150.dp).background(c.surface)){CtuGridOverlay();OpticalFlowVectorsOverlay();ScanlineViewport(active=AppStateHolder.isAnalyzing)};Spacer(Modifier.height(12.dp));BasicText("كثافة الحركة",style=t.sectionTitle.copy(color=c.textPrimary));MotionDensitySparkline((0..20).map{(it%7)/7f},modifier=Modifier.padding(vertical=8.dp));BasicText("PixelMind · U2-Net · RAFT · SSIM",style=t.bodySecondary.copy(color=c.cyan));Spacer(Modifier.height(16.dp));DictionaryFoldMap();BasicText("التحليل والضغط يتمان محليًا دون رفع الملفات",style=t.bodySecondary.copy(color=c.textSecondary),modifier=Modifier.padding(top=16.dp))}}
