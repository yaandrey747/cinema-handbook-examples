package ru.adev.cinema.handbook.presentation.selected_bottom_sheet.city

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.enter_city
import cinemahandbook.core.resources.generated.resources.home_search_error
import cinemahandbook.core.resources.generated.resources.home_search_retry
import cinemahandbook.core.resources.generated.resources.not_found_in_search
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheet
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheetState
import ru.adev.cinema.handbook.components.text_field.AppTagsTextField
import ru.adev.cinema.handbook.components.buttons.AppTextButton
import ru.adev.cinema.handbook.components.loader.LoaderView
import ru.adev.cinema.handbook.domain.usecase.CityComponent
import ru.adev.cinema.handbook.extensions.clearFocusFromTap
import ru.adev.cinema.handbook.common.models.City
import ru.adev.cinema.handbook.common.models.TextFieldTag
import ru.adev.cinema.handbook.presentation.ScopedContext
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.SelectionItemView
import ru.adev.cinema.handbook.theme.AppTheme

class CitySelectionBottomSheetState() : AppBottomSheetState() {
    private val _citiesState = MutableStateFlow<List<City>?>(null)
    internal val citiesState = _citiesState.asStateFlow()

    override val isFullExpanded: Boolean = true

    fun setCities(cities: List<City>) {
        _citiesState.value = cities
    }

    fun clearCities() {
        _citiesState.value = null
    }
}

@Composable
fun rememberCitySelectionSheetState(): CitySelectionBottomSheetState {
    return remember { CitySelectionBottomSheetState() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySelectionBottomSheet(
    sheetState: CitySelectionBottomSheetState,
    onDismiss: (result: List<City>?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    ScopedContext<CityComponent> {
        val viewModel = koinViewModel<CitySelectionViewModel>()
        val onEvent = viewModel::obtainEvent

        LaunchedEffect(sheetState) {
            sheetState.citiesState.collect { cities ->
                onEvent(CitySelectionEvent.SetCities(cities ?: return@collect))
            }
        }

        LaunchedEffect(Unit) {
            viewModel.viewActions().collectLatest { action ->
                when (action) {
                    is CitySelectionAction.OnDismissWithResult -> onDismiss(action.result)
                }
            }
        }

        val state by viewModel.viewStates().collectAsStateWithLifecycle()

        AppBottomSheet(
            appSheetState = sheetState,
            onDismissRequest = {
                onEvent(CitySelectionEvent.OnDismiss)
                sheetState.clearCities()
            },
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clearFocusFromTap(focusManager)
            ) {
                AppTagsTextField(
                    value = state.query,
                    onValueChanged = { onEvent(CitySelectionEvent.SearchCity(it)) },
                    tags = {
                        state.selectedCityList.map { value ->
                            TextFieldTag(
                                id = value.id,
                                name = value.name,
                                data = value
                            )
                        }
                    },
                    placeholder = stringResource(Res.string.enter_city),
                    onDeleteTag = { tag ->
                        focusManager.clearFocus()
                        onEvent(CitySelectionEvent.DeleteCity(tag.data as City))
                    }
                )

                VSpacer(12.dp)

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = AppTheme.colors.neutral.dark10
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize().clearFocusFromTap(),
                    contentPadding = PaddingValues(
                        top = 16.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when {
                        state.isLoading -> item { LoaderView(Modifier.fillMaxWidth().padding(24.dp)) }
                        state.hasError -> item {
                            Text(stringResource(Res.string.home_search_error), color = AppTheme.colors.neutral.dark60)
                            AppTextButton(
                                text = stringResource(Res.string.home_search_retry),
                                onClick = { onEvent(CitySelectionEvent.Retry) },
                            )
                        }
                        state.cityList.isEmpty() -> item {
                            Text(stringResource(Res.string.not_found_in_search), color = AppTheme.colors.neutral.dark60)
                        }
                    }
                    items(if (state.isLoading || state.hasError) emptyList() else state.cityList, key = { it.id }) { data ->
                        SelectionItemView(
                            item = data,
                            onClickItem = { item ->
                                focusManager.clearFocus()
                                onEvent(CitySelectionEvent.SelectCity(item as City))
                            },
                        )
                    }
                }
            }
        }
    }
}
