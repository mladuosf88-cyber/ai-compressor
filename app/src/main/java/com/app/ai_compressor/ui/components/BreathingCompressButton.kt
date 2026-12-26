package com.app.ai_compressor.ui.components
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.theme.*
@Composable fun BreathingCompressButton(text:String,onClick:()->Unit,enabled:Boolean=true,modifier:Modifier=Modifier){val c=appColors();val tr=rememberInfiniteTransition(label="breath");val scale by tr.animateFloat(.98f,1.02f,infiniteRepeatable(tween(1400),RepeatMode.Reverse),label="scale");Box(modifier.fillMaxWidth().height(64.dp).scale(if(enabled)scale else 1f).clip(RoundedCornerShape(32.dp)).background(if(enabled)c.emerald else c.surfaceElevated).border(1.dp,if(enabled)c.emerald else c.border,RoundedCornerShape(32.dp)).clickable(enabled=enabled,onClick=onClick),contentAlignment=Alignment.Center){BasicText(text,style=appTypography().button.copy(color=if(enabled)Color.Black else c.textSecondary))}}
