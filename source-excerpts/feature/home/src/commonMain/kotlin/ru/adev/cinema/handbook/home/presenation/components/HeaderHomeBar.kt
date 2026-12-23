package ru.adev.cinema.handbook.home.presenation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.ads_period_payment
import cinemahandbook.core.resources.generated.resources.home_search_placeholder
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import cinemahandbook.core.resources.generated.resources.ic_search
import cinemahandbook.core.resources.generated.resources.home_filters_title
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.Setting4
import ru.adev.cinema.handbook.components.chips.AppChip
import ru.adev.cinema.handbook.components.chips.AppChipData
import ru.adev.cinema.handbook.components.preview.PreviewColumn
import ru.adev.cinema.handbook.extensions.rippleClickable
import ru.adev.cinema.handbook.home.presenation.HomeScreenEvent
import ru.adev.cinema.handbook.home.presenation.HomeScreenState
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
internal fun HeaderHomeBar(
    state: HomeScreenState,
    onEvent: (HomeScreenEvent) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    hasAppliedFilters: Boolean = false,
) {
    Content(
        chips = state.chips,
        onChipClick = { onEvent(HomeScreenEvent.OnFilterChipClicked(it)) },
        onFilterClick = { onEvent(HomeScreenEvent.OnFilterClicked) },
        onSearchClick = { onEvent(HomeScreenEvent.ToSearchClick) },
        searchQuery = searchQuery,
        hasAppliedFilters = hasAppliedFilters,
        modifier = modifier
    )
}


@Composable
private fun Content(
    chips: List<AppChipData>,
    onChipClick: (AppChipData) -> Unit,
    onFilterClick: () -> Unit,
    onSearchClick: () -> Unit,
    searchQuery: String,
    hasAppliedFilters: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(50.dp)
                .background(AppTheme.colors.neutral.light100, AppTheme.shapes.extraMedium)
                .border(1.dp, AppTheme.colors.neutral.dark5, AppTheme.shapes.extraMedium)
                .clip(AppTheme.shapes.extraMedium)
                .rippleClickable(onSearchClick)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = AppTheme.colors.neutral.dark80,
            )
            androidx.compose.material3.Text(
                text = searchQuery.ifBlank { stringResource(Res.string.home_search_placeholder) },
                color = if (searchQuery.isBlank()) AppTheme.colors.neutral.dark30
                    else AppTheme.colors.neutral.dark100,
                style = AppTheme.typography.bodySRegular14,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item(key = "filters") {
                Box {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(AppTheme.colors.neutral.dark100, AppTheme.shapes.circle)
                            .clip(AppTheme.shapes.circle)
                            .rippleClickable(onFilterClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Setting4,
                            contentDescription = stringResource(Res.string.home_filters_title),
                            modifier = Modifier.size(20.dp),
                            tint = AppTheme.colors.neutral.light100,
                        )
                    }
                    if (hasAppliedFilters) {
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).size(10.dp)
                                .background(AppTheme.colors.functional.error, AppTheme.shapes.circle),
                        )
                    }
                }
            }
            items(chips, key = { it.id }) { item ->
                AppChip(data = item, onClick = onChipClick)
            }
        }
    }
}

internal val HomeHeaderContentHeight = 154.dp

@Composable
@Preview
private fun Preview() {
    PreviewColumn(0.dp) {
        Content(
            chips = List(3) {
                AppChipData(
                    id = it,
                    titleRes = Res.string.ads_period_payment,
                    selected = it == 0
                )
            },
            onChipClick = {},
            onFilterClick = {},
            onSearchClick = {},
            searchQuery = "",
            hasAppliedFilters = false,
        )
    }
}
