package ru.adev.cinema.handbook.home.presenation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toIntSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.paging.LoadState
import app.cash.paging.compose.LazyPagingItems
import app.cash.paging.compose.collectAsLazyPagingItems
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.home_empty_ads
import cinemahandbook.core.resources.generated.resources.home_empty_search
import cinemahandbook.core.resources.generated.resources.home_load_error
import cinemahandbook.core.resources.generated.resources.home_retry
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.components.buttons.AppTextButton
import ru.adev.cinema.handbook.components.loader.Loader
import ru.adev.cinema.handbook.components.loader.LoaderView
import ru.adev.cinema.handbook.components.backdrop.CapturedBlurBackdrop
import ru.adev.cinema.handbook.domain.models.PublicProfile
import ru.adev.cinema.handbook.home.presenation.components.HeaderHomeBar
import ru.adev.cinema.handbook.home.presenation.components.HomeHeaderContentHeight
import ru.adev.cinema.handbook.home.presenation.components.ProfileCardView
import ru.adev.cinema.handbook.presentation.components.AdCardCommonView
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
internal fun HomeScreenContent(
    state: HomeScreenState,
    onEvent: (HomeScreenEvent) -> Unit
) {
    val vacancyLazyListState = rememberLazyListState()
    val serviceLazyListState = rememberLazyListState()
    val profilesLazyListState = rememberLazyListState()
    val lastVacancyQuery = remember { mutableStateOf(state.appliedVacancyQuery) }
    val lastServiceQuery = remember { mutableStateOf(state.appliedServiceQuery) }
    val lastProfilesQuery = remember { mutableStateOf(state.appliedProfilesQuery) }

    val listPagingVacancy = state.adsListVacancy.collectAsLazyPagingItems()
    val listPagingServices = state.adsListService.collectAsLazyPagingItems()
    val listPagingProfiles = state.profiles.collectAsLazyPagingItems()

    val topInset = with(LocalDensity.current) {
        WindowInsets.safeDrawing.getTop(this).toDp()
    }
    val headerHeight = topInset + HomeHeaderContentHeight
    val contentLayer = rememberGraphicsLayer()

    LaunchedEffect(state.appliedVacancyQuery) {
        if (lastVacancyQuery.value != state.appliedVacancyQuery) {
            lastVacancyQuery.value = state.appliedVacancyQuery
            vacancyLazyListState.scrollToItem(0)
        }
    }
    LaunchedEffect(state.appliedServiceQuery) {
        if (lastServiceQuery.value != state.appliedServiceQuery) {
            lastServiceQuery.value = state.appliedServiceQuery
            serviceLazyListState.scrollToItem(0)
        }
    }
    LaunchedEffect(state.appliedProfilesQuery) {
        if (lastProfilesQuery.value != state.appliedProfilesQuery) {
            lastProfilesQuery.value = state.appliedProfilesQuery
            profilesLazyListState.scrollToItem(0)
        }
    }

    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val content = this
                    contentLayer.record(size.toIntSize()) {
                        content.drawContent()
                    }
                    drawLayer(contentLayer)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            AnimatedContent(
                targetState = state.selectedTab,
                modifier = Modifier.fillMaxSize(),
            ) { index ->
                when (index) {
                    0 -> {
                        PagingContent(
                            lazyListState = vacancyLazyListState,
                            pagingItems = listPagingVacancy,
                            modifier = Modifier.fillMaxSize(),
                            topContentPadding = headerHeight,
                            emptyTitle = if (state.appliedVacancyQuery.q.isBlank()) {
                                stringResource(Res.string.home_empty_ads)
                            } else {
                                stringResource(Res.string.home_empty_search)
                            },
                            itemKey = { it.serverId ?: it.localId },
                            itemContent = { adData ->
                                AdCardCommonView(
                                    data = adData,
                                    onMoreReadClick = {
                                        onEvent(HomeScreenEvent.OnAdClicked(it))
                                    },
                                    onRespondClick = {
                                        onEvent(HomeScreenEvent.OnRespondClick(it))
                                    },
                                )
                            }
                        )
                    }

                    1 -> {
                        PagingContent(
                            lazyListState = serviceLazyListState,
                            pagingItems = listPagingServices,
                            modifier = Modifier.fillMaxSize(),
                            topContentPadding = headerHeight,
                            emptyTitle = if (state.appliedServiceQuery.q.isBlank()) {
                                stringResource(Res.string.home_empty_ads)
                            } else {
                                stringResource(Res.string.home_empty_search)
                            },
                            itemKey = { it.serverId ?: it.localId },
                            itemContent = { adData ->
                                AdCardCommonView(
                                    data = adData,
                                    onMoreReadClick = {
                                        onEvent(HomeScreenEvent.OnAdClicked(it))
                                    },
                                    onRespondClick = {
                                        onEvent(HomeScreenEvent.OnRespondClick(it))
                                    },
                                )
                            }
                        )
                    }

                    2 -> {
                        PagingContent(
                            lazyListState = profilesLazyListState,
                            pagingItems = listPagingProfiles,
                            modifier = Modifier.fillMaxSize(),
                            topContentPadding = headerHeight,
                            emptyTitle = if (state.appliedProfilesQuery.q.isBlank()) {
                                stringResource(Res.string.home_empty_ads)
                            } else {
                                stringResource(Res.string.home_empty_search)
                            },
                            itemKey = { it.userId },
                        ) { profile ->
                            ProfileCardView(
                                data = profile,
                                onWriteClick = {
                                    onEvent(HomeScreenEvent.OnWriteClick(it))
                                },
                                onMoreClick = {
                                    onEvent(HomeScreenEvent.OnMoreProfileClick(it))
                                },
                            )
                        }
                    }
                }
            }
        }

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .align(Alignment.TopCenter),
        ) {
            CapturedBlurBackdrop(
                contentLayer = contentLayer,
                modifier = Modifier.fillMaxSize(),
                tint = AppTheme.colors.neutral.light70,
            )
            HeaderHomeBar(
                state = state,
                onEvent = onEvent,
                searchQuery = when (state.selectedTab) {
                    0 -> state.appliedVacancyQuery.q
                    1 -> state.appliedServiceQuery.q
                    else -> state.appliedProfilesQuery.q
                },
                hasAppliedFilters = when (state.selectedTab) {
                    0 -> state.appliedVacancyQuery.hasFilters()
                    1 -> state.appliedServiceQuery.hasFilters()
                    else -> state.appliedProfilesQuery.hasFilters()
                },
                modifier = Modifier.padding(top = topInset),
            )
        }
    }
}

internal enum class PagingContentState {
    Loading, Content, EmptyContent, Error
}

@Composable
internal fun <T : Any> PagingContent(
    lazyListState: LazyListState,
    pagingItems: LazyPagingItems<T>,
    modifier: Modifier = Modifier,
    topContentPadding: Dp = 0.dp,
    emptyTitle: String,
    onRetry: () -> Unit = { pagingItems.retry() },
    itemKey: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit
) {
    val refreshState = pagingItems.loadState.refresh
    val appendState = pagingItems.loadState.append

    val pagingState = when (refreshState) {
        is LoadState.Loading if pagingItems.itemCount == 0 -> {
            PagingContentState.Loading
        }

        is LoadState.NotLoading if pagingItems.itemCount == 0 -> {
            PagingContentState.EmptyContent
        }

        is LoadState.NotLoading if pagingItems.itemCount != 0 -> {
            PagingContentState.Content
        }

        is LoadState.Error -> {
            PagingContentState.Error
        }

        else -> {
            PagingContentState.Loading
        }
    }

    AnimatedContent(
        modifier = modifier,
        targetState = pagingState
    ) { state ->
        when (state) {
            PagingContentState.Loading -> {
                LoaderView(modifier = Modifier.padding(top = topContentPadding))
            }

            PagingContentState.Content -> {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = topContentPadding,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        count = pagingItems.itemCount,
                        key = if (itemKey != null) { index: Int ->
                            pagingItems[index]?.let(itemKey) ?: index
                        } else null
                    ) { index ->
                        pagingItems[index]?.let { item ->
                            itemContent(item)
                        }
                    }

                    if (appendState is LoadState.Loading) {
                        item {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader(size = 40.dp)
                            }
                        }
                    }

                    if (appendState is LoadState.Error) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = stringResource(Res.string.home_load_error),
                                    style = AppTheme.typography.bodySRegular14,
                                    color = AppTheme.colors.neutral.dark60,
                                )
                                AppTextButton(
                                    text = stringResource(Res.string.home_retry),
                                    onClick = onRetry,
                                )
                            }
                        }
                    }
                }
            }

            PagingContentState.EmptyContent -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyTitle,
                        style = AppTheme.typography.bodyLMedium18
                    )
                }
            }

            PagingContentState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(Res.string.home_load_error),
                            style = AppTheme.typography.bodyLMedium18
                        )
                        AppTextButton(
                            text = stringResource(Res.string.home_retry),
                            onClick = onRetry,
                        )
                    }
                }
            }
        }
    }
}
