package com.app.ai_compressor.ui.graphics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
@Composable fun MotionDensitySparkline(values:List<Float>,color:Color=Color(0xFF22D3EE),modifier:Modifier=Modifier){Canvas(modifier.fillMaxWidth().height(20.dp)){if(values.isEmpty())return@Canvas;val max=values.maxOrNull()?:1f;val min=values.minOrNull()?:0f;val range=(max-min).coerceAtLeast(.01f);val step=size.width/(values.size-1).coerceAtLeast(1);val path=Path();values.forEachIndexed{i,v->val x=i*step;val y=size.height-(v-min)/range*size.height;if(i==0)path.moveTo(x,y)else path.lineTo(x,y)};drawPath(path,color,style=Stroke(1.5f))}}
