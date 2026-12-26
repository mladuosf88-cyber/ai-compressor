package com.app.ai_compressor.ui.graphics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun CtuGridOverlay(
    modifier: Modifier = Modifier,
    foregroundMask: List<Boolean>? = null,
    cols: Int = 8,
    rows: Int = 6
) {
    Canvas(modifier.fillMaxSize()) {
        val cellWidth = size.width / cols
        val cellHeight = size.height / rows
        for (row in 0 until rows) {
            for (column in 0 until cols) {
                val foreground = foregroundMask?.getOrNull(row * cols + column) ?: false
                drawRect(
                    color = if (foreground) Color(0xCC22D3EE) else Color(0x3322D3EE),
                    topLeft = Offset(column * cellWidth, row * cellHeight),
                    size = Size(cellWidth - 1f, cellHeight - 1f),
                    style = Stroke(if (foreground) 1.5f else 0.5f)
                )
            }
        }
    }
}
