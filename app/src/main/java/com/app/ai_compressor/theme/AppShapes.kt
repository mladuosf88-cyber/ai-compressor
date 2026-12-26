package com.app.ai_compressor.theme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
data class AppShapes(val card: RoundedCornerShape=RoundedCornerShape(14.dp),val button: RoundedCornerShape=RoundedCornerShape(24.dp),val chip: RoundedCornerShape=RoundedCornerShape(8.dp),val sheet: RoundedCornerShape=RoundedCornerShape(topStart=20.dp,topEnd=20.dp))
val DefaultAppShapes = AppShapes()
