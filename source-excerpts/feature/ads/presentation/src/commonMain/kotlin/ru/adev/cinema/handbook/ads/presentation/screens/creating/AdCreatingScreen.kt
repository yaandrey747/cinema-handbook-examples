package ru.adev.cinema.handbook.ads.presentation.screens.creating

import ru.adev.cinema.handbook.navigation.ImageViewerDialog
import ru.adev.cinema.handbook.navigation.rememberDialogImageViewerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.NavigationEventState
import androidx.navigationevent.compose.rememberNavigationEventState
import com.composegears.tiamat.navigation.NavController
import org.koin.core.parameter.parametersOf
import ru.adev.cinema.handbook.ads.navigation.AdCreatingScreenRouter
import ru.adev.cinema.handbook.ads.presentation.components.AdEmploymentSelectionBottomSheet
import ru.adev.cinema.handbook.ads.presentation.components.AdSendToModerationBottomSheet
import ru.adev.cinema.handbook.ads.presentation.components.PeriodPaymentSelectionBottomSheet
import ru.adev.cinema.handbook.ads.presentation.screens.edit.QuestionToSaveDraftBottomSheet
import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.components.bottom_sheet.rememberBottomSheetState
import ru.adev.cinema.handbook.components.loader.LoadingBeforeContent
import ru.adev.cinema.handbook.navigation.AppBackHandler
import ru.adev.cinema.handbook.navigation.RouteInfo
import ru.adev.cinema.handbook.presentation.cinemaViewModel
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.city.CitySelectionBottomSheet
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.city.rememberCitySelectionSheetState
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.experience.ExperienceSelectionBottomSheet
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.experience.rememberExperienceSheetState
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.profession.ProfessionSelectionBottomSheet
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.profession.rememberProfessionSheetState

@Composable
internal fun AdCreatingScreen(
    router: AdCreatingScreenRouter,
    navigationEventState: NavigationEventState<RouteInfo>,
    adType: AdType,
) {
    val viewModel = cinemaViewModel<AdCreatingScreenViewModel>(router = router) {
        parametersOf(adType)
    }

    val state by viewModel.viewStates().collectAsStateWithLifecycle()
    val imageViewer = rememberDialogImageViewerState()
    val citySelectionBottomSheetState = rememberCitySelectionSheetState()
    val professionBottomSheetState = rememberProfessionSheetState()
    val experienceBottomSheetState = rememberExperienceSheetState()
    val employmentBottomSheetState = rememberBottomSheetState()
    val adPaymentPeriodBottomSheetState = rememberBottomSheetState()
    val adSendToModerationBottomSheetState = rememberBottomSheetState()
    val questionToSaveDraftState = rememberBottomSheetState()

    fun leaveForm() {
        if (state.isLoading || state.isPreparingPhotos) return
        if (state.hasDraftContent && !state.isSubmitted) questionToSaveDraftState.expand()
        else router.goBack()
    }

    AppBackHandler(state = navigationEventState, onBack = ::leaveForm)

    LaunchedEffect(state.isSubmitted) {
        if (state.isSubmitted) adSendToModerationBottomSheetState.expand()
    }

    LaunchedEffect(Unit) {
        viewModel.viewActions().collect { action ->
            when (action) {
                is AdCreatingAction.OpenImage -> {
                    val photos = state.photos
                    if (action.index in photos.indices) imageViewer.show(action.index, photos)
                }

                AdCreatingAction.ShowSelectCityBottomSheet ->
                    citySelectionBottomSheetState.expand()

                AdCreatingAction.ShowSelectEmploymentBottomSheet ->
                    employmentBottomSheetState.expand()

                AdCreatingAction.ShowSelectExperienceBottomSheet ->
                    experienceBottomSheetState.expand()

                AdCreatingAction.ShowSelectPeriodPaymentBottomSheet ->
                    adPaymentPeriodBottomSheetState.expand()

                AdCreatingAction.ShowSelectProfessionBottomSheet ->
                    professionBottomSheetState.expand()

            }
        }
    }

    LoadingBeforeContent(state.isLoading) {
        AdCreatingScreenContent(
            state = state,
            eventHandler = { event ->
                if (event == AdCreatingEvent.OnBack) {
                    leaveForm()
                } else {
                    viewModel.obtainEvent(event)
                }
            }
        )
    }


    ProfessionSelectionBottomSheet(
        sheetState = professionBottomSheetState,
        onDismiss = { result ->
            viewModel.obtainEvent(
                AdCreatingEvent.SetProfession(
                    result ?: return@ProfessionSelectionBottomSheet
                )
            )
        },
    )

    ExperienceSelectionBottomSheet(
        sheetState = experienceBottomSheetState,
        onDismiss = { result ->
            viewModel.obtainEvent(
                AdCreatingEvent.SetExperience(
                    result ?: return@ExperienceSelectionBottomSheet
                )
            )
        },
    )

    AdEmploymentSelectionBottomSheet(
        sheetState = employmentBottomSheetState,
        onDismiss = { result ->
            viewModel.obtainEvent(
                AdCreatingEvent.SetEmployment(
                    result ?: return@AdEmploymentSelectionBottomSheet
                )
            )
        },
    )

    CitySelectionBottomSheet(
        sheetState = citySelectionBottomSheetState,
        onDismiss = { result ->
            viewModel.obtainEvent(
                AdCreatingEvent.SetCities(
                    result ?: return@CitySelectionBottomSheet
                )
            )
        },
    )

    PeriodPaymentSelectionBottomSheet(
        sheetState = adPaymentPeriodBottomSheetState,
        onDismiss = { result ->
            viewModel.obtainEvent(
                AdCreatingEvent.SetPaymentPeriod(
                    result ?: return@PeriodPaymentSelectionBottomSheet
                )
            )
        }
    )

    AdSendToModerationBottomSheet(
        sheetState = adSendToModerationBottomSheetState,
        onDismiss = {
            router.goBack()
        }
    )

    ImageViewerDialog(state = imageViewer)

    QuestionToSaveDraftBottomSheet(
        sheetState = questionToSaveDraftState,
        canSave = state.canSaveDraft,
        onDiscardClick = router::goBack,
        onSavedClick = {
            viewModel.obtainEvent(AdCreatingEvent.SavedToDraft)
        }
    )
}