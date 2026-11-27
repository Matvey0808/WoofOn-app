package com.woofon.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.woofon.R

val science_gothic = FontFamily(Font(R.font.science_gothic))

val Typography = Typography(
    titleLarge = TextStyle(
        fontFamily = science_gothic,
        fontWeight = FontWeight.W400,
        fontSize = 20.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.sp
    ),
    titleMedium = TextStyle(
        fontFamily = science_gothic,
        fontWeight = FontWeight.W400,
        fontSize = 15.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = science_gothic,
        fontWeight = FontWeight.W400,
        fontSize = 13.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.sp
    )
)