package com.app.ai_compressor.ui.graphics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
@Composable fun FilmSprocketFrame(modifier:Modifier=Modifier,color:Color=Color(0xFF222834),holeCount:Int=5){Canvas(modifier.fillMaxSize()){val w=size.width*.05f;val h=size.width*.035f;val step=size.width/(holeCount+1);for(i in 1..holeCount){val x=i*step-w/2;drawRoundRect(color,Offset(x,size.height*.04f),Size(w,h),CornerRadius(w/4));drawRoundRect(color,Offset(x,size.height*.96f-h),Size(w,h),CornerRadius(w/4))}}}
