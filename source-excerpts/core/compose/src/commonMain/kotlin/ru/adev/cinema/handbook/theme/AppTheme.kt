package ru.adev.cinema.handbook.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.inter_bold
import cinemahandbook.core.resources.generated.resources.inter_extra_bold
import cinemahandbook.core.resources.generated.resources.inter_light
import cinemahandbook.core.resources.generated.resources.inter_medium
import cinemahandbook.core.resources.generated.resources.inter_regular
import cinemahandbook.core.resources.generated.resources.inter_semi_bold
import org.jetbrains.compose.resources.Font
import kotlin.properties.Delegates

object AppTheme {
    @Stable
    private var defaultFontFamily: FontFamily by Delegates.notNull()

    fun getDefaultFamily(): FontFamily = defaultFontFamily

    @Composable
    fun initDefaultFont() {
        val inter = FontFamily(
            Font(Res.font.inter_light, weight = FontWeight.Light, style = FontStyle.Normal),
            Font(Res.font.inter_regular, weight = FontWeight.Normal, style = FontStyle.Normal),
            Font(Res.font.inter_medium, weight = FontWeight.Medium, style = FontStyle.Normal),
            Font(Res.font.inter_semi_bold, weight = FontWeight.SemiBold, style = FontStyle.Normal),
            Font(Res.font.inter_bold, weight = FontWeight.Bold, style = FontStyle.Normal),
            Font(Res.font.inter_extra_bold, weight = FontWeight.ExtraBold, style = FontStyle.Normal)
        )

        defaultFontFamily = inter
    }

    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColor.current

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current

    val shapes: AppShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalAppShapes.current
}

val LocalAppShapes = staticCompositionLocalOf { AppShapes() }

@Immutable
data class AppShapes(
    val small: Shape = RoundedCornerShape(4.dp),
    val extraSmall: Shape = RoundedCornerShape(6.dp),
    val medium: Shape = RoundedCornerShape(8.dp),
    val extraMedium: Shape = RoundedCornerShape(12.dp),
    val large: Shape = RoundedCornerShape(16.dp),
    val extraLarge: Shape = RoundedCornerShape(30.dp),
    val circle: Shape = CircleShape,
    val topShapeLarge: Shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
)