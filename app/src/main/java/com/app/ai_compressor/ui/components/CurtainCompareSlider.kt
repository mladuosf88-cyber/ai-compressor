package com.app.ai_compressor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * Before/after preview curtain. The media surface stays LTR (original on the
 * left, compressed on the right) even inside the RTL app layout.
 */
@Composable
fun CurtainCompareSlider(modifier: Modifier = Modifier) {
    var position by remember { mutableFloatStateOf(0.5f) }
    val line = MaterialTheme.colorScheme.primary
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, drag ->
                        change.consume()
                        position = (position + drag / size.width).coerceIn(0.05f, 0.95f)
                    }
                }
        ) {
            Text(
                "الأصل",
                Modifier.align(Alignment.TopStart).padding(12.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "المضغوط",
                Modifier.align(Alignment.TopEnd).padding(12.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Canvas(Modifier.fillMaxSize()) {
                val x = size.width * position
                drawLine(line, Offset(x, 0f), Offset(x, size.height), 3f, StrokeCap.Round)
                drawCircle(line, 16f, Offset(x, size.height / 2))
            }
        }
    }
}
