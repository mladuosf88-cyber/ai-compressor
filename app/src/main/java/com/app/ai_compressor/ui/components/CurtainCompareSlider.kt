package com.app.ai_compressor.ui.components
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.theme.*
@Composable fun CurtainCompareSlider(modifier:Modifier=Modifier){val c=appColors();var pos by remember{mutableStateOf(.5f)};Box(modifier.fillMaxWidth().height(180.dp).background(c.surfaceElevated).pointerInput(Unit){detectHorizontalDragGestures{_,d->pos=(pos+d/size.width).coerceIn(.05f,.95f)}}){BasicText("الأصل",Modifier.align(Alignment.TopStart),style=appTypography().label.copy(color=c.textSecondary));BasicText("المضغوط",Modifier.align(Alignment.TopEnd),style=appTypography().label.copy(color=c.emerald));Canvas(Modifier.fillMaxSize()){val x=size.width*pos;drawLine(c.emerald,Offset(x,0f),Offset(x,size.height),3f,StrokeCap.Round);drawCircle(c.emerald,16f,Offset(x,size.height/2))}}}
