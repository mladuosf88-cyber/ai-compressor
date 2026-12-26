package com.app.ai_compressor.theme
import androidx.compose.ui.graphics.Color
val Emerald = Color(0xFF00D46A); val Cyan = Color(0xFF22D3EE); val Violet = Color(0xFF818CF8); val Amber = Color(0xFFF59E0B); val Coral = Color(0xFFFB7185)
val EmeraldLight = Color(0xFF007A4D); val CyanLight = Color(0xFF0284C7); val VioletLight = Color(0xFF4F46E5); val AmberLight = Color(0xFFB45309); val CoralLight = Color(0xFFBE123C)
data class AppColors(val background: Color,val surface: Color,val surfaceElevated: Color,val border: Color,val textPrimary: Color,val textSecondary: Color,val emerald: Color,val cyan: Color,val violet: Color,val amber: Color,val coral: Color,val isDark: Boolean)
val DarkAppColors = AppColors(Color(0xFF060709),Color(0xFF0E1116),Color(0xFF151922),Color(0xFF222834),Color(0xFFF5F7FA),Color(0xFF94A3B8),Emerald,Cyan,Violet,Amber,Coral,true)
val LightAppColors = AppColors(Color.White,Color(0xFFF5F7FA),Color(0xFFECEFF4),Color(0xFFDCE2EA),Color(0xFF0B0F14),Color(0xFF4B5565),EmeraldLight,CyanLight,VioletLight,AmberLight,CoralLight,false)
