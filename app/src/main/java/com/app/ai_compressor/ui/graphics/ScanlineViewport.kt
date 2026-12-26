package com.app.ai_compressor.ui.graphics
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
@Composable fun ScanlineViewport(modifier:Modifier=Modifier,active:Boolean=true,color:Color=Color(0xCC22D3EE)){if(!active)return;val tr=rememberInfiniteTransition(label="scanline");val p by tr.animateFloat(0f,1f,infiniteRepeatable(tween(1800, easing=LinearEasing),RepeatMode.Reverse),label="progress");Canvas(modifier.fillMaxSize()){val y=size.height*p;drawLine(color,Offset(0f,y),Offset(size.width,y),3f,StrokeCap.Round);drawLine(color.copy(alpha=.15f),Offset(0f,y-20),Offset(size.width,y-20),12f,StrokeCap.Round)}}
