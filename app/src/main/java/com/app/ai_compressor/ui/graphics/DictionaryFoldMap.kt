package com.app.ai_compressor.ui.graphics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
@Composable fun DictionaryFoldMap(blocks:List<Int> = listOf(12,8,24,16,6,10,18,30),modifier:Modifier=Modifier,color:Color=Color(0xFF818CF8)){Canvas(modifier.fillMaxWidth().height(48.dp)){val total=blocks.sum().coerceAtLeast(1);var x=0f;blocks.forEachIndexed{i,b->val w=size.width*b.toFloat()/total;drawRoundRect(color.copy(alpha=.4f+(i%3)*.2f),Offset(x,4f),Size(w-2,size.height-8),CornerRadius(6f));x+=w}}}
