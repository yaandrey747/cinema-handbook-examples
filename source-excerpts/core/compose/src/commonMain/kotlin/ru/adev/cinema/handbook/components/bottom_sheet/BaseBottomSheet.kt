@file:OptIn(ExperimentalMaterial3Api::class)

package ru.adev.cinema.handbook.components.bottom_sheet

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.adev.cinema.handbook.FillParent
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.components.buttons.AppCloseButton
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
fun AppBottomSheet(
    appSheetState: AppBottomSheetState = rememberBottomSheetState(),
    sheetValue: SheetValue? = null,
    onDismissRequest: () -> Unit,
    baseTitle: String? = null,
    skipDraggable: Boolean = false,
    dismissOnBack: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val showState by appSheetState.showState.collectAsStateWithLifecycle()
    if (showState) {
        // The modal owns its animation. A dismissed sheet must also remove its dialog window,
        // even if hide() was requested before the opening animation reached a visible anchor.
        val sheetState = rememberModalBottomSheetState(appSheetState.isFullExpanded) {
            sheetValue != it
        }
        ModalBottomSheet(
            onDismissRequest = {
                onDismissRequest()
                appSheetState.hide()
            },
            modifier = modifier
                .padding(top = 40.dp),
            sheetState = sheetState,
            shape = AppBottomSheetDefault.shape,
            containerColor = AppBottomSheetDefault.backgroundColor,
            contentColor = AppTheme.colors.neutral.dark100,
            dragHandle = { if (skipDraggable) null else BottomSheetDefaults.DragHandle() },
            contentWindowInsets = { WindowInsets(16.dp, 0.dp, 16.dp, 0.dp) },
            properties = ModalBottomSheetProperties(
                shouldDismissOnBackPress = dismissOnBack
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                baseTitle?.let {
                    Text(
                        text = it,
                        color = AppTheme.colors.neutral.dark100,
                        style = AppTheme.typography.bodyMMedium16,
                    )
                }

                FillParent()

                AppCloseButton(
                    onClick = {
                        onDismissRequest()
                        appSheetState.hide()
                    }
                )
            }

            VSpacer(12.dp)

            content()
        }
    }
}

open class AppBottomSheetState {
    private val _showState = MutableStateFlow(false)
    internal val showState: StateFlow<Boolean> = _showState.asStateFlow()

    open val isFullExpanded: Boolean = false

    open fun expand() {
        _showState.value = true
    }

    open fun hide() {
        _showState.value = false
    }
}

@Composable
fun rememberBottomSheetState(): AppBottomSheetState {
    return remember { AppBottomSheetState() }
}

@Composable
fun <T : AppBottomSheetState> rememberBottomSheetState(
    factory: () -> T
): T = remember { factory() }

object AppBottomSheetDefault {

    fun width() = Modifier.fillMaxWidth()

    val closeIconColor: Color
        @Composable
        get() = AppTheme.colors.neutral.dark60

    val closeIconBackgroundColor: Color
        @Composable
        get() = AppTheme.colors.neutral.dark5

    val backgroundColor: Color
        @Composable
        get() = AppTheme.colors.neutral.light70

    val shape: Shape
        @Composable
        get() = AppTheme.shapes.topShapeLarge

}
