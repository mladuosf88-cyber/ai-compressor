package com.app.ai_compressor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.app.ai_compressor.theme.*
import com.app.ai_compressor.ui.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AppRoot()
                }
            }
        }
    }
}

private enum class AppTab { Home, Analysis, Compression }

@Composable
private fun AppRoot() {
    var tab by remember { mutableStateOf(AppTab.Home) }
    val colors = appColors()
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            when (tab) {
                AppTab.Home -> HomeScreen()
                AppTab.Analysis -> AnalysisAIScreen()
                AppTab.Compression -> CompressionScreen()
            }
        }
        Row(
            Modifier.fillMaxWidth().background(colors.surface).height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomTabItem("المكتبة", tab == AppTab.Home) { tab = AppTab.Home }
            BottomTabItem("تحليل AI", tab == AppTab.Analysis) { tab = AppTab.Analysis }
            BottomTabItem("الضغط", tab == AppTab.Compression) { tab = AppTab.Compression }
        }
    }
}

@Composable
private fun BottomTabItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = appColors()
    val typography = appTypography()
    Box(
        Modifier.clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            label,
            style = typography.label.copy(
                color = if (selected) colors.emerald else colors.textSecondary,
                textAlign = TextAlign.Center
            )
        )
    }
}
