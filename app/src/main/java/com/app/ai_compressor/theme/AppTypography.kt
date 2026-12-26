package com.app.ai_compressor.theme
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.app.ai_compressor.R
val ArabicFont = FontFamily(Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold))
data class AppTypographyData(val screenTitle: TextStyle,val sectionTitle: TextStyle,val body: TextStyle,val bodySecondary: TextStyle,val label: TextStyle,val numeric: TextStyle,val numericSmall: TextStyle,val button: TextStyle)
val AppTypography = AppTypographyData(
 TextStyle(fontFamily=ArabicFont,fontWeight=FontWeight.Bold,fontSize=22.sp,lineHeight=30.sp,textDirection=TextDirection.Rtl,fontFeatureSettings="tnum"),
 TextStyle(fontFamily=ArabicFont,fontWeight=FontWeight.SemiBold,fontSize=18.sp,lineHeight=26.sp,textDirection=TextDirection.Rtl),
 TextStyle(fontFamily=ArabicFont,fontSize=15.sp,lineHeight=22.sp,textDirection=TextDirection.Rtl),
 TextStyle(fontFamily=ArabicFont,fontSize=13.sp,lineHeight=20.sp,textDirection=TextDirection.Rtl),
 TextStyle(fontFamily=ArabicFont,fontWeight=FontWeight.Medium,fontSize=12.sp,lineHeight=18.sp,textDirection=TextDirection.Rtl),
 TextStyle(fontFamily=ArabicFont,fontWeight=FontWeight.SemiBold,fontSize=20.sp,lineHeight=28.sp,textDirection=TextDirection.Ltr,fontFeatureSettings="tnum"),
 TextStyle(fontFamily=ArabicFont,fontWeight=FontWeight.SemiBold,fontSize=14.sp,lineHeight=20.sp,textDirection=TextDirection.Ltr,fontFeatureSettings="tnum"),
 TextStyle(fontFamily=ArabicFont,fontWeight=FontWeight.SemiBold,fontSize=16.sp,lineHeight=22.sp,textDirection=TextDirection.Rtl))
