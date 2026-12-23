package ru.adev.cinema.handbook.presentation.selected_bottom_sheet.city

import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import ru.adev.cinema.handbook.domain.usecase.GetCityUseCase
import ru.adev.cinema.handbook.common.models.City
import ru.adev.cinema.handbook.presentation.BaseViewModel
import ru.adev.cinema.handbook.models.ResultResponse
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.city.CitySelectionAction.OnDismissWithResult

internal data class CitySelectionState(
    val query: TextFieldValue = TextFieldValue(""),
    val cityList: List<City> = emptyList(),
    val selectedCityList: Set<City> = emptySet(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
)

internal sealed interface CitySelectionAction {
    data class OnDismissWithResult(val result: List<City>) : CitySelectionAction
}

internal sealed interface CitySelectionEvent {
    data object OnDismiss : CitySelectionEvent
    data object Retry : CitySelectionEvent
    data class SetCities(val cities: List<City>) : CitySelectionEvent
    data class DeleteCity(val city: City) : CitySelectionEvent
    data class SelectCity(val city: City) : CitySelectionEvent
    data class SearchCity(val query: TextFieldValue) : CitySelectionEvent
}

internal class CitySelectionViewModel(
    private val useCase: GetCityUseCase,
) : BaseViewModel<CitySelectionState, CitySelectionAction, CitySelectionEvent>(
    defaultState = CitySelectionState()
) {
    private data class Request(val query: String, val revision: Long = 0)
    private val searchRequest = MutableStateFlow(Request(""))

    init {
        launchViewModelScope {
            searchRequest
                .debounce(400)
                .collectLatest { request ->
                    getCity(request)
                }
        }
    }

    override fun obtainEvent(event: CitySelectionEvent) {
        when (event) {
            is CitySelectionEvent.SetCities -> {
                updateState { copy(selectedCityList = event.cities.toSet()) }
            }

            CitySelectionEvent.OnDismiss -> {
                val selected = viewState.selectedCityList.toList()
                sendAction { OnDismissWithResult(result = selected) }
                updateState { copy(selectedCityList = emptySet()) }
            }

            CitySelectionEvent.Retry -> {
                updateState { copy(isLoading = true, hasError = false) }
                searchRequest.value = searchRequest.value.copy(revision = searchRequest.value.revision + 1)
            }

            is CitySelectionEvent.SelectCity -> handleSelectedCity(
                city = event.city,
                isAdd = true
            )

            is CitySelectionEvent.DeleteCity -> handleSelectedCity(
                city = event.city,
                isAdd = false
            )

            is CitySelectionEvent.SearchCity -> {
                val changed = event.query.text != searchRequest.value.query
                updateState {
                    copy(query = event.query, isLoading = if (changed) true else isLoading,
                        hasError = if (changed) false else hasError)
                }
                searchRequest.value = searchRequest.value.copy(query = event.query.text)
            }
        }
    }

    private fun handleSelectedCity(city: City, isAdd: Boolean) {
        updateState {
            copy(
                selectedCityList = if (isAdd) {
                    selectedCityList + city
                } else {
                    selectedCityList - city
                }
            )
        }
    }

    private suspend fun getCity(request: Request) {
        try {
            val response = useCase.execute(request.query)
            if (request != searchRequest.value) return
            when (response) {
                is ResultResponse.Success -> updateState {
                    copy(cityList = response.data, isLoading = false, hasError = false)
                }
                else -> updateState { copy(cityList = emptyList(), isLoading = false, hasError = true) }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            if (request == searchRequest.value) {
                updateState { copy(cityList = emptyList(), isLoading = false, hasError = true) }
            }
        }
    }
}
