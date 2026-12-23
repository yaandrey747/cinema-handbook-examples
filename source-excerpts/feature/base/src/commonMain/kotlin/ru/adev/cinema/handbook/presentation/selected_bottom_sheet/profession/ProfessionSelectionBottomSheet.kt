package ru.adev.cinema.handbook.presentation.selected_bottom_sheet.profession

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.enter_profession
import cinemahandbook.core.resources.generated.resources.not_found_in_search
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheet
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheetState
import ru.adev.cinema.handbook.components.text_field.AppDefaultTextField
import ru.adev.cinema.handbook.domain.usecase.ProfessionsComponent
import ru.adev.cinema.handbook.extensions.clearFocusFromTap
import ru.adev.cinema.handbook.common.models.Profession
import ru.adev.cinema.handbook.presentation.ScopedContext
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.SelectionItemView
import ru.adev.cinema.handbook.theme.AppTheme

class ProfessionBottomSheetState() : AppBottomSheetState() {
    private var index: Int = 0
    override val isFullExpanded: Boolean = true

    fun getProfessionIndex() = index

    fun setProfessionIndex(index: Int) {
        this.index = index
    }
}

@Composable
fun rememberProfessionSheetState(): ProfessionBottomSheetState {
    return remember { ProfessionBottomSheetState() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionSelectionBottomSheet(
    sheetState: AppBottomSheetState,
    onDismiss: (result: Profession?) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScopedContext<ProfessionsComponent> {
        val viewModel = koinViewModel<ProfessionSelectionViewModel>()
        val onEvent = viewModel::obtainEvent

        LaunchedEffect(Unit) {
            viewModel.viewActions().collectLatest { action ->
                when (action) {
                    is ProfessionSelectionAction.OnDismissWithResult -> {
                        onDismiss(action.result)
                        sheetState.hide()
                    }
                }
            }
        }

        val state by viewModel.viewStates().collectAsStateWithLifecycle()

        AppBottomSheet(
            appSheetState = sheetState,
            onDismissRequest = {
                onDismiss(state.selectedProfession)
                sheetState.hide()
            },
            modifier = modifier
        ) {
            val focusManager = LocalFocusManager.current

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clearFocusFromTap(focusManager)
            ) {
                AppDefaultTextField(
                    value = state.query,
                    onValueChanged = { onEvent(ProfessionSelectionEvent.SearchProfession(it)) },
                    label = null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        showKeyboardOnFocus = true,
                    ),
                    placeholder = stringResource(Res.string.enter_profession),
                )

                VSpacer(12.dp)

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = AppTheme.colors.neutral.dark10
                )

                LazyColumn(
                    modifier = Modifier.weight(1f).focusable(),
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when {
                        state.searchList.isNotEmpty() -> {
                            items(state.searchList) { data ->
                                SelectionItemView(
                                    item = data,
                                    onClickItem = { item ->
                                        focusManager.clearFocus()
                                        onEvent(ProfessionSelectionEvent.SelectProfession(item as Profession))
                                    },
                                )
                            }
                        }

                        state.query.text.isNotBlank() && state.searchList.isEmpty() -> {
                            item {
                                Text(
                                    text = stringResource(Res.string.not_found_in_search),
                                    color = AppTheme.colors.neutral.dark60,
                                    style = AppTheme.typography.bodyMRegular16
                                )
                            }
                        }

                        else -> {
                            items(state.professionList) { data ->
                                SelectionItemView(
                                    item = data,
                                    onClickItem = { item ->
                                        focusManager.clearFocus()
                                        onEvent(ProfessionSelectionEvent.SelectProfession(item as Profession))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
