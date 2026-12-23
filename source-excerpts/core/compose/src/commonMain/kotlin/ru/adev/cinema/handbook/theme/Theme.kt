package ru.adev.cinema.handbook.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntSize
import ru.adev.cinema.handbook.components.bottom_navigation.AppBottomNavigationItemType
import ru.adev.cinema.handbook.components.bottom_navigation.LocalBottomNavigationItemSelected
import ru.adev.cinema.handbook.components.bottom_navigation.LocalBottomNavigationVisibility

val LocalScreenSize = compositionLocalOf { mutableStateOf(IntSize.Zero) }
val LocalThemeIsDark = compositionLocalOf { mutableStateOf(true) }
val LocalRootPredictiveEnabled = compositionLocalOf { mutableStateOf(true) }

@Composable
expect fun SystemAppearance(isDark: Boolean)

@Composable
fun CinemaHandbookAppTheme(
    content: @Composable () -> Unit
) {
    val mutableScreenSize = remember { mutableStateOf(IntSize.Zero) }
    val bottomVisibilityState = remember { mutableStateOf(true) }
    val rootPredictiveEnabled = remember { mutableStateOf(true) }
    val selectedItem = remember { mutableStateOf(AppBottomNavigationItemType.HOME) }

    AppTheme.initDefaultFont()

    CompositionLocalProvider(
        LocalAppColor provides getAppColor(),
        LocalScreenSize provides mutableScreenSize,
        LocalBottomNavigationVisibility provides bottomVisibilityState,
        LocalBottomNavigationItemSelected provides selectedItem,
        LocalRootPredictiveEnabled provides rootPredictiveEnabled,
    ) {
        content()
//        Layout(
//            content = {
//            },
//            modifier = Modifier.fillMaxSize(),
//            measurePolicy = { measurables, constraints ->
//                val width = constraints.maxWidth
//                val height = constraints.maxHeight
//
//                mutableScreenSize.value = IntSize(width, height)
//
//                val placeables = measurables.map { measurable ->
//                    measurable.measure(constraints)
//                }
//
//                layout(width, height) {
//                    var yPosition = 0
//                    placeables.forEach { placeable ->
//                        placeable.placeRelative(x = 0, y = yPosition)
//                        yPosition += placeable.height
//                    }
//                }
//            }
//        )
    }
}


