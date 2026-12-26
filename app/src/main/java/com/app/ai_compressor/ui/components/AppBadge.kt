package com.app.ai_compressor.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.theme.appTypography
@Composable fun AppBadge(text:String,background:Color,foreground:Color,modifier:Modifier=Modifier){BasicText(text,modifier.clip(RoundedCornerShape(6.dp)).background(background).padding(horizontal=8.dp,vertical=3.dp),style=appTypography().label.copy(color=foreground))}
