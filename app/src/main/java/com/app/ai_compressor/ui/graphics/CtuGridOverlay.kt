package com.app.ai_compressor.ui.graphics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
@Composable fun CtuGridOverlay(modifier:Modifier=Modifier,foregroundMask:List<Boolean>?=null,cols:Int=8,rows:Int=6){Canvas(modifier.fillMaxSize()){val cw=size.width/cols;val ch=size.height/rows;for(r in 0 until rows)for(c in 0 until cols){val fg=foregroundMask?.getOrNull(r*cols+c)?:false;drawRect(if(fg)Color(0xCC22D3EE)else Color(0x3322D3EE),Offset(c*cw,r*ch),Size(cw-1,ch-1),style=Stroke(if(fg)1.5f:.5f))}}}
