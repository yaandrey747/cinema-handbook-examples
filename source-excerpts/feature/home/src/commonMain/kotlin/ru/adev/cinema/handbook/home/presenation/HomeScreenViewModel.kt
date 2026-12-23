package ru.adev.cinema.handbook.home.presenation

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import app.cash.paging.cachedIn
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.home_chip_profiles
import cinemahandbook.core.resources.generated.resources.home_chip_services
import cinemahandbook.core.resources.generated.resources.home_chip_vacancies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.components.chips.AppChipData
import ru.adev.cinema.handbook.domain.models.Profile
import ru.adev.cinema.handbook.domain.models.PublicProfile
import ru.adev.cinema.handbook.domain.models.isComplete
import ru.adev.cinema.handbook.domain.models.ads.AdData
import ru.adev.cinema.handbook.domain.repository.UserStateRepository
import ru.adev.cinema.handbook.home.domain.models.HomeSearchQuery
import ru.adev.cinema.handbook.home.domain.models.HomeTab
import ru.adev.cinema.handbook.home.domain.usecase.GetHomeAdsUseCase
import ru.adev.cinema.handbook.home.domain.usecase.GetHomeProfilesUseCase
import ru.adev.cinema.handbook.home.navigation.HomeScreenRouter
import ru.adev.cinema.handbook.models.getOrNull
import ru.adev.cinema.handbook.navigation.arguments.HomeFilterLabels
import ru.adev.cinema.handbook.presentation.BaseViewModel
import ru.adev.cinema.handbook.settings.storage.AuthSessionIdentity
import ru.adev.cinema.handbook.settings.storage.AuthSessionStorage
import ru.adev.cinema.handbook.settings.storage.FillingProfileStepSecondStorage
import ru.adev.cinema.handbook.settings.storage.ProfileTypeStorage

internal data class HomeSearchState(
    val tab: HomeTab = HomeTab.VACANCY,
    val query: String = "",
)

internal data class HomeScreenState(
    val selectedTab: Int = 0,
    val chips: List<AppChipData> = listOf(
        AppChipData(
            id = 0,
            titleRes = Res.string.home_chip_vacancies,
            selected = true
        ),
        AppChipData(
            id = 1,
            titleRes = Res.string.home_chip_services,
            selected = false
        ),
        AppChipData(
            id = 2,
            titleRes = Res.string.home_chip_profiles,
            selected = false
        ),
    ),
    val adsListVacancy: Flow<PagingData<AdData>>,
    val adsListService: Flow<PagingData<AdData>>,
    val profiles: Flow<PagingData<PublicProfile>> = emptyFlow(),
    val appliedVacancyQuery: HomeSearchQuery = HomeSearchQuery(),
    val appliedServiceQuery: HomeSearchQuery = HomeSearchQuery(),
    val appliedProfilesQuery: HomeSearchQuery = HomeSearchQuery(),
    val filterLabels: HomeFilterLabels = HomeFilterLabels(),
    val filterValidationErrors: Set<String> = emptySet(),
    val search: HomeSearchState = HomeSearchState(),
    val profileFillingPrompt: AuthSessionIdentity? = null,
)

internal sealed interface HomeScreenAction {
    data object OpenSearch : HomeScreenAction
    data class OpenFilters(
        val tab: HomeTab,
        val queries: Map<HomeTab, HomeSearchQuery>,
    ) : HomeScreenAction
}

internal sealed interface HomeScreenEvent {
    data object OnRefresh : HomeScreenEvent
    data object ToSearchClick : HomeScreenEvent
    data class ApplyNavigationQuery(
        val tab: HomeTab,
        val query: HomeSearchQuery,
        val ownerId: String?,
        val generation: Long,
        val labels: HomeFilterLabels? = null,
    ) : HomeScreenEvent
    data class ToFillingProfileStepSecondClick(val identity: AuthSessionIdentity) : HomeScreenEvent
    data class SkipFillingProfileStepSecondClick(val identity: AuthSessionIdentity) : HomeScreenEvent
    data class DismissProfileFillingPrompt(val identity: AuthSessionIdentity) : HomeScreenEvent
    data class OnFilterChipClicked(val data: AppChipData) : HomeScreenEvent
    data object OnFilterClicked : HomeScreenEvent
    data class OnAdClicked(val data: AdData) : HomeScreenEvent
    data class OnRespondClick(val data: AdData) : HomeScreenEvent
    data class OnWriteClick(val profile: PublicProfile) : HomeScreenEvent
    data class OnMoreProfileClick(val profile: PublicProfile) : HomeScreenEvent
}

internal class HomeScreenViewModel(
    override val router: HomeScreenRouter,
    private val fillingProfileStepSecondStorage: FillingProfileStepSecondStorage,
    private val getAdsUseCase: GetHomeAdsUseCase,
    private val getProfilesUseCase: GetHomeProfilesUseCase,
    private val profileTypeStorage: ProfileTypeStorage,
    private val authSessionStorage: AuthSessionStorage,
    private val userStateRepository: UserStateRepository,
) : BaseViewModel<HomeScreenState, HomeScreenAction, HomeScreenEvent>(
    defaultState = HomeScreenState(
        adsListService = emptyFlow(),
        adsListVacancy = emptyFlow(),
        profiles = emptyFlow()
    )
) {

    private val vacancyQuery = MutableStateFlow(HomeSearchQuery())
    private val serviceQuery = MutableStateFlow(HomeSearchQuery())
    private val profilesQuery = MutableStateFlow(HomeSearchQuery())
    private val sessionRefresh = MutableStateFlow(0L)
    private var observedIdentity: AuthSessionIdentity? = authSessionStorage.current()

    init {
        observeProfileFillingPrompt()
        observeSession()
        observeData()
    }

    override fun obtainEvent(event: HomeScreenEvent) {
        when (event) {
            is HomeScreenEvent.SkipFillingProfileStepSecondClick -> {
                if (!dismissProfileFillingPrompt(event.identity)) return
                launchViewModelScope { fillingProfileStepSecondStorage.skipFilling(event.identity.userId) }
            }

            is HomeScreenEvent.ToFillingProfileStepSecondClick -> {
                if (!dismissProfileFillingPrompt(event.identity)) return
                launchViewModelScope(Dispatchers.Main) {
                    val type = profileTypeStorage.getType()
                    if (isSameSession(event.identity, authSessionStorage.current())) {
                        router.openFillingProfileStepTwo(type)
                    }
                }
            }

            is HomeScreenEvent.DismissProfileFillingPrompt -> dismissProfileFillingPrompt(event.identity)

            HomeScreenEvent.ToSearchClick -> {
                sendAction { HomeScreenAction.OpenSearch }
            }

            is HomeScreenEvent.ApplyNavigationQuery -> {
                val identity = authSessionStorage.current()
                if (identity == null || event.ownerId == null ||
                    event.ownerId != identity.userId || event.generation != identity.generation
                ) return

                val validationErrors = event.query.validationErrors()
                if (validationErrors.isNotEmpty()) {
                    updateState { copy(filterValidationErrors = validationErrors) }
                    return
                }

                val tab = event.tab
                val chips = viewState.chips.map { it.copy(selected = it.id == tab.index) }
                updateState {
                    copy(
                        selectedTab = tab.index,
                        chips = chips,
                        search = search.copy(tab = tab, query = event.query.q),
                        filterLabels = event.labels?.let { incoming ->
                            HomeFilterLabels(
                                professions = filterLabels.professions + incoming.professions,
                                cities = filterLabels.cities + incoming.cities,
                            )
                        } ?: filterLabels,
                    )
                }
                applyQuery(tab, event.query)
            }

            HomeScreenEvent.OnRefresh -> {}

            is HomeScreenEvent.OnFilterChipClicked -> {
                val newChips = viewState.chips.map { it.copy(selected = event.data.id == it.id) }
                updateState {
                    copy(
                        chips = newChips,
                        selectedTab = newChips.first { it.selected }.id,
                        search = search.copy(tab = HomeTab.fromIndex(newChips.first { it.selected }.id)),
                    )
                }
            }

            is HomeScreenEvent.OnRespondClick -> {
                val authorId = event.data.author?.userId?.takeIf { it.isNotBlank() } ?: return
                if (authSessionStorage.current()?.userId == authorId) return
                // Response action omitted from this UI-only portfolio excerpt.

            }

            HomeScreenEvent.OnFilterClicked -> {
                val tab = HomeTab.fromIndex(viewState.selectedTab)
                sendAction {
                    HomeScreenAction.OpenFilters(
                        tab = tab,
                        queries = mapOf(
                            HomeTab.VACANCY to viewState.appliedVacancyQuery,
                            HomeTab.SERVICE to viewState.appliedServiceQuery,
                            HomeTab.PROFILES to viewState.appliedProfilesQuery,
                        ),
                    )
                }
            }

            is HomeScreenEvent.OnAdClicked -> {
                router.openAdDetail(event.data.serverId ?: return)
            }

            is HomeScreenEvent.OnMoreProfileClick -> {
                router.openProfileDetail(event.profile)
            }

            is HomeScreenEvent.OnWriteClick -> {
                // Response action omitted from this UI-only portfolio excerpt.

            }
        }
    }

    private fun observeData() {
        updateState {
            copy(
                adsListService = serviceQuery
                    .combine(sessionRefresh) { query, _ -> query }
                    .flatMapLatest { getAdsUseCase.get(AdType.SERVICE, it) }
                    .cachedIn(viewModelScope),
                adsListVacancy = vacancyQuery
                    .combine(sessionRefresh) { query, _ -> query }
                    .flatMapLatest { getAdsUseCase.get(AdType.VACANCY, it) }
                    .cachedIn(viewModelScope),
                profiles = profilesQuery
                    .combine(sessionRefresh) { query, _ -> query }
                    .flatMapLatest { getProfilesUseCase.get(it) }
                    .cachedIn(viewModelScope),
            )
        }
    }

    private fun observeProfileFillingPrompt() {
        launchViewModelScope {
            authSessionStorage.sessionFlow
                .distinctUntilChanged { previous, current ->
                    (previous == null && current == null) || isSameSession(previous, current)
                }
                .collectLatest { identity ->
                    updateState { copy(profileFillingPrompt = null) }
                    if (identity == null || fillingProfileStepSecondStorage.isSkipped(identity.userId)) return@collectLatest
                    delay(1000)
                    val profile = userStateRepository.loadProfile().getOrNull()
                    if (profile == null || profile is Profile.Empty || profile.isComplete()) return@collectLatest
                    if (!fillingProfileStepSecondStorage.isSkipped(identity.userId) &&
                        isSameSession(identity, authSessionStorage.current())
                    ) {
                        updateState { copy(profileFillingPrompt = identity) }
                    }
                }
        }
    }

    private fun dismissProfileFillingPrompt(identity: AuthSessionIdentity): Boolean {
        if (!isSameSession(identity, viewState.profileFillingPrompt) ||
            !isSameSession(identity, authSessionStorage.current())
        ) return false
        updateState { copy(profileFillingPrompt = null) }
        return true
    }

    private fun observeSession() {
        launchViewModelScope {
            authSessionStorage.sessionFlow.collect { identity ->
                if (isSameSession(identity, observedIdentity)) return@collect
                observedIdentity = identity
                sessionRefresh.value += 1L
                vacancyQuery.value = HomeSearchQuery()
                serviceQuery.value = HomeSearchQuery()
                profilesQuery.value = HomeSearchQuery()
                updateState {
                    copy(
                        appliedVacancyQuery = HomeSearchQuery(),
                        appliedServiceQuery = HomeSearchQuery(),
                        appliedProfilesQuery = HomeSearchQuery(),
                        filterLabels = HomeFilterLabels(),
                        filterValidationErrors = emptySet(),
                        search = search.copy(query = ""),
                    )
                }
            }
        }
    }

    private fun applyQuery(tab: HomeTab, query: HomeSearchQuery) {
        val validationErrors = query.validationErrors()
        if (validationErrors.isNotEmpty()) {
            updateState { copy(filterValidationErrors = validationErrors) }
            return
        }
        val normalized = query.normalized()
        updateState {
            when (tab) {
                HomeTab.VACANCY -> copy(
                    appliedVacancyQuery = normalized,
                    filterValidationErrors = emptySet(),
                )
                HomeTab.SERVICE -> copy(
                    appliedServiceQuery = normalized,
                    filterValidationErrors = emptySet(),
                )
                HomeTab.PROFILES -> copy(
                    appliedProfilesQuery = normalized,
                    filterValidationErrors = emptySet(),
                )
            }
        }
        when (tab) {
            HomeTab.VACANCY -> vacancyQuery.value = normalized
            HomeTab.SERVICE -> serviceQuery.value = normalized
            HomeTab.PROFILES -> profilesQuery.value = normalized
        }
    }

    private fun isSameSession(first: AuthSessionIdentity?, second: AuthSessionIdentity?): Boolean =
        first != null && second != null &&
            first.userId == second.userId &&
            first.sessionId == second.sessionId &&
            first.generation == second.generation
}
