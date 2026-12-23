package ru.adev.cinema.handbook.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val accent: AccentColor,
    val neutral: NeutralColor,
    val functional: FunctionalColor,
    val transparent: TransparentColor,
)

data class AccentColor(
    val accent100: Color,
    val accent60: Color,
    val accent80: Color,
    val accent40: Color,
    val accent20: Color,
    val accent10: Color,
)

data class NeutralColor(
    val dark100: Color,
    val dark80: Color,
    val dark60: Color,
    val dark40: Color,
    val dark30: Color,
    val dark15: Color,
    val dark10: Color,
    val dark5: Color,
    val light100: Color,
    val light70: Color,
)

data class FunctionalColor(
    val accent2: Color,
    val coloredBG: Color,
    val error: Color,
    val errorLight: Color,
    val warning: Color,
    val warningLight: Color,
    val successLight: Color,
    val success: Color,
)

data class TransparentColor(
    val dark50: Color,
    val transparent: Color = Color.Transparent
)

fun getAppColor(
    accent: AccentColor = AccentColor(
        accent100 = Color(0xFF125036),
        accent80 = Color(0xFF59816B),
        accent60 = Color(0xFF71917C),
        accent40 = Color(0xFFA0B19E),
        accent20 = Color(0xFFD0D2C1),
        accent10 = Color(0xFFE3E5E0),
    ),
    neutral: NeutralColor = NeutralColor(
        dark100 = Color(0xFF16120E),
        dark80 = Color(0xFF453F39),
        dark60 = Color(0xFF736C64),
        dark40 = Color(0xFFA2988E),
        dark30 = Color(0xFFB9AFA4),
        dark15 = Color(0xFFEBDECE),
        dark10 = Color(0xFFE8E5E0),
        dark5 = Color(0xFFF8EBDE),
        light100 = Color(0xFFFFFFFF),
        light70 = Color(0xFFFFFCF7),
    ),
    functional: FunctionalColor = FunctionalColor(
        accent2 = Color(0xFFFFD3A7),
        coloredBG = Color(0xFFFFF3E5),
        error = Color(0xFFD93F49),
        errorLight = Color(0xFFF9DDDB),
        warning = Color(0xFFF28D00),
        warningLight = Color(0xFFFBDEB6),
        successLight = Color(0xFFD9EBCF),
        success = Color(0xFF5DB14C)
    ),
    transparent: TransparentColor = TransparentColor(
        dark50 = Color(0xFF16120E)
    ),
) = AppColors(accent, neutral, functional, transparent)

val LocalAppColor =
    staticCompositionLocalOf<AppColors> { getAppColor() }