package ru.adev.cinema.handbook.presentation.selected_bottom_sheet.profession

import androidx.compose.ui.text.input.TextFieldValue
import ru.adev.cinema.handbook.domain.usecase.GetProfessionsUseCase
import ru.adev.cinema.handbook.common.models.Profession
import ru.adev.cinema.handbook.presentation.BaseViewModel
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.profession.ProfessionSelectionAction.OnDismissWithResult

internal data class ProfessionSelectionState(
    val isLoading: Boolean = false,
    val query: TextFieldValue = TextFieldValue(""),
    val professionList: List<Profession> = emptyList(),
    val searchList: List<Profession> = emptyList(),
    val isEmptySearch: Boolean = false,
    val selectedProfession: Profession? = null,
)

internal sealed interface ProfessionSelectionAction {
    data class OnDismissWithResult(val result: Profession?) : ProfessionSelectionAction
}

internal sealed interface ProfessionSelectionEvent {
    data object OnDismiss : ProfessionSelectionEvent
    data class SelectProfession(val profession: Profession) : ProfessionSelectionEvent
    data class SearchProfession(val query: TextFieldValue) : ProfessionSelectionEvent
}

internal class ProfessionSelectionViewModel(
    private val getProfessionsUseCase: GetProfessionsUseCase,
) : BaseViewModel<ProfessionSelectionState, ProfessionSelectionAction, ProfessionSelectionEvent>(
    defaultState = ProfessionSelectionState()
) {
    init {
        getProfessions()
    }

    override fun obtainEvent(event: ProfessionSelectionEvent) {
        when (event) {
            ProfessionSelectionEvent.OnDismiss -> {
                sendAction { OnDismissWithResult(result = viewState.selectedProfession) }
            }

            is ProfessionSelectionEvent.SelectProfession -> handleSelectedProfession(
                profession = event.profession
            )

            is ProfessionSelectionEvent.SearchProfession -> {
                val searchList = viewState.professionList.filter {
                    it.name.lowercase().contains(event.query.text.lowercase())
                }

                updateState {
                    copy(
                        query = event.query,
                        searchList = searchList,
                        isEmptySearch = if (event.query.text.isEmpty()) {
                            false
                        } else {
                            searchList.isEmpty()
                        }
                    )
                }
            }
        }
    }

    private fun handleSelectedProfession(profession: Profession) {
        updateState { copy(selectedProfession = profession) }
        sendAction { OnDismissWithResult(result = profession) }
    }

    private fun getProfessions() {
        runMethod(
            method = { getProfessionsUseCase.execute() },
            onSuccess = { response ->
                updateState { copy(professionList = response) }
            },
            onLoading = { updateState { copy(isLoading = it) } }
        )
    }
}
