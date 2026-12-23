package ru.adev.cinema.handbook.home.presenation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import ru.adev.cinema.handbook.components.bottom_navigation.LocalBottomNavigationVisibility
import ru.adev.cinema.handbook.components.bottom_sheet.rememberBottomSheetState
import ru.adev.cinema.handbook.home.navigation.HomeScreenRouter
import ru.adev.cinema.handbook.home.domain.models.HomeTab
import ru.adev.cinema.handbook.home.domain.models.HomeSearchQuery
import ru.adev.cinema.handbook.home.navigation.toQuery
import ru.adev.cinema.handbook.home.presenation.components.FillingProfileStepTwoQuestionBottomSheet
import ru.adev.cinema.handbook.navigation.arguments.HomeFeedResult
import ru.adev.cinema.handbook.presentation.cinemaViewModel

@Composable
internal fun HomeScreen(
    router: HomeScreenRouter,
    result: HomeFeedResult? = null,
    onResultConsumed: () -> Unit = {},
) {
    val viewModel = cinemaViewModel<HomeScreenViewModel>(router = router)

    val isVisibleBottomSheet = LocalBottomNavigationVisibility.current

    LifecycleResumeEffect(Unit) {
        isVisibleBottomSheet.value = true

        onPauseOrDispose {  }
    }

    val state by viewModel.viewStates().collectAsStateWithLifecycle()
    val latestState by rememberUpdatedState(state)

    LaunchedEffect(result) {
        result ?: return@LaunchedEffect
        val tab = HomeTab.fromIndex(result.tab)
        val query = when (result) {
            is HomeFeedResult.Search -> latestState.appliedQuery(tab).copy(q = result.query)
            is HomeFeedResult.Filters -> result.query.toQuery()
        }
        viewModel.obtainEvent(HomeScreenEvent.ApplyNavigationQuery(
            tab, query, result.owner.userId, result.owner.generation,
            labels = (result as? HomeFeedResult.Filters)?.labels,
        ))
        onResultConsumed()
    }

    LaunchedEffect(Unit) {
        viewModel.viewActions().collectLatest { action ->
            when (action) {
                HomeScreenAction.OpenSearch -> {
                    val tab = HomeTab.fromIndex(latestState.selectedTab)
                    router.openSearch(tab, latestState.appliedQuery(tab).q)
                }
                is HomeScreenAction.OpenFilters -> {
                    router.openFilters(action.tab, HomeTab.entries.associateWith(latestState::appliedQuery), latestState.filterLabels)
                }
            }
        }
    }

    HomeScreenContent(
        state = state,
        onEvent = viewModel::obtainEvent
    )

    state.profileFillingPrompt?.let { identity ->
        key(identity.userId, identity.sessionId, identity.generation) {
            val sheetState = rememberBottomSheetState()
            LaunchedEffect(sheetState) { sheetState.expand() }
            FillingProfileStepTwoQuestionBottomSheet(
                appSheetState = sheetState,
                onFillingProfileClick = {
                    viewModel.obtainEvent(HomeScreenEvent.ToFillingProfileStepSecondClick(identity))
                },
                onSkipCLick = {
                    viewModel.obtainEvent(HomeScreenEvent.SkipFillingProfileStepSecondClick(identity))
                },
                onDismiss = {
                    viewModel.obtainEvent(HomeScreenEvent.DismissProfileFillingPrompt(identity))
                },
            )
        }
    }
}

private fun HomeScreenState.appliedQuery(tab: HomeTab): HomeSearchQuery = when (tab) {
    HomeTab.VACANCY -> appliedVacancyQuery
    HomeTab.SERVICE -> appliedServiceQuery
    HomeTab.PROFILES -> appliedProfilesQuery
}
