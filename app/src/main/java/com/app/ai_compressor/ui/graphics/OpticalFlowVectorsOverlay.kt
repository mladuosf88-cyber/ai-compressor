package com.app.ai_compressor.ui.graphics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
@Composable fun OpticalFlowVectorsOverlay(modifier:Modifier=Modifier,vectorCount:Int=24,color:Color=Color(0xAA22D3EE)){Canvas(modifier.fillMaxSize()){val cx=size.width/2;val cy=size.height/2;val max=size.minDimension*.15f;for(i in 0 until vectorCount){val a=(i*2*Math.PI/vectorCount).toFloat();val r=size.minDimension*.2f+(i%3)*20;val x=cx+kotlin.math.cos(a)*r;val y=cy+kotlin.math.sin(a)*r;val len=max*(.5f+(i%5)*.1f);drawLine(color,Offset(x,y),Offset(x+kotlin.math.cos(a)*len,y+kotlin.math.sin(a)*len),2f,StrokeCap.Round);drawCircle(color,2.5f,Offset(x,y))}}}
