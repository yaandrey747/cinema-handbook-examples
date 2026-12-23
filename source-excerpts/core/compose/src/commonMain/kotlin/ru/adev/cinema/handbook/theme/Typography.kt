package ru.adev.cinema.handbook.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val LocalAppTypography = staticCompositionLocalOf { getTypography() }

interface Typography {
    val fontFamily: FontFamily

    val h1: TextStyle
    val h2: TextStyle
    val bodyLRegular18: TextStyle
    val bodyLMedium18: TextStyle
    val bodyMRegular16: TextStyle
    val bodyMMedium16: TextStyle
    val bodySRegular14: TextStyle
    val bodySMedium14: TextStyle
    val footnoteRegular10: TextStyle
    val footnoteMedium10: TextStyle
    val smallTxtRegular10: TextStyle
    val smallTxtMedium10: TextStyle
}

fun getTypography(): Typography {
    return object : Typography {
        override val fontFamily: FontFamily
            get() = AppTheme.getDefaultFamily()
        override val h1: TextStyle
            get() = TextStyle(
                fontSize = 22.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 27.sp,
                letterSpacing = 0.sp
            )
        override val h2: TextStyle
            get() = TextStyle(
                fontSize = 20.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 24.sp,
                letterSpacing = 0.sp
            )
        override val bodyLRegular18: TextStyle
            get() = TextStyle(
                fontSize = 18.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
            )
        override val bodyLMedium18: TextStyle
            get() = TextStyle(
                fontSize = 18.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
            )
        override val bodyMRegular16: TextStyle
            get() = TextStyle(
                fontSize = 16.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
            )
        override val bodyMMedium16: TextStyle
            get() = TextStyle(
                fontSize = 16.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
            )
        override val bodySRegular14: TextStyle
            get() = TextStyle(
                fontSize = 14.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                lineHeight = 18.sp,
            )
        override val bodySMedium14: TextStyle
            get() = TextStyle(
                fontSize = 14.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
            )
        override val footnoteRegular10: TextStyle
            get() = TextStyle(
                fontSize = 12.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
            )
        override val footnoteMedium10: TextStyle
            get() = TextStyle(
                fontSize = 12.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
            )
        override val smallTxtRegular10: TextStyle
            get() = TextStyle(
                fontSize = 10.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
            )
        override val smallTxtMedium10: TextStyle
            get() = TextStyle(
                fontSize = 10.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
            )
    }
}
