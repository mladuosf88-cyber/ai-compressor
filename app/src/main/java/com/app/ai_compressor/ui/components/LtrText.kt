package com.app.ai_compressor.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection

/** Formats bytes as 1024-based sizes with a fixed "." decimal separator, e.g. "6.0 MB". */
fun formatSize(bytes: Long): String {
    val b = bytes.toDouble()
    val kb = b / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(java.util.Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
        kb >= 1.0 -> String.format(java.util.Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}

fun formatPercent(part: Long, whole: Long): String =
    if (whole <= 0L) "0%" else String.format(java.util.Locale.US, "%.0f%%", part * 100.0 / whole)

fun savingsOf(current: Long, expected: Long): Long = (current - expected).coerceAtLeast(0L)

/**
 * Numeric text forced to LTR so "6.0 MB" never reorders to "MB 6,0" inside RTL layout.
 */
@Composable
fun LtrText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    maxLines: Int = 1,
    textAlign: TextAlign? = null
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        textAlign = textAlign,
        style = style.copy(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum")
    )
}
