@file:OptIn(ExperimentalMaterial3Api::class)

package ru.adev.cinema.handbook.ads.presentation.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.ads_title_employee_search
import cinemahandbook.core.resources.generated.resources.ads_title_offer_of_services
import cinemahandbook.core.resources.generated.resources.profile_select_ad_type
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheet
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheetState
import ru.adev.cinema.handbook.components.buttons.AppButtonDefault
import ru.adev.cinema.handbook.components.buttons.primary.AppButtonPrimaryLarge
import ru.adev.cinema.handbook.components.preview.PreviewColumn
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
fun AdSelectedTypeBottomSheet(
    sheetState: AppBottomSheetState,
    onSelectType: (type: AdType) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        appSheetState = sheetState,
        onDismissRequest = onDismiss,
        baseTitle = stringResource(Res.string.profile_select_ad_type)
    ) {
        Content {
            onSelectType(it)
            sheetState.hide()
        }
    }
}

@Composable
private fun ColumnScope.Content(
    onClick: (AdType) -> Unit
) {
    AppButtonPrimaryLarge(
        text = stringResource(Res.string.ads_title_employee_search),
        onClick = {
            onClick(AdType.VACANCY)
        },
        colors = AppButtonDefault.primaryButtonColors(
            containerColor = AppTheme.colors.accent.accent10,
            contentColor = AppTheme.colors.accent.accent80
        ),
        modifier = Modifier.fillMaxWidth()
    )

    AppButtonPrimaryLarge(
        text = stringResource(Res.string.ads_title_offer_of_services),
        onClick = {
            onClick(AdType.SERVICE)
        },
        modifier = Modifier.fillMaxWidth(),
        colors = AppButtonDefault.primaryButtonColors(
            containerColor = AppTheme.colors.accent.accent10,
            contentColor = AppTheme.colors.accent.accent80
        )
    )
}

@Preview
@Composable
private fun Preview() {
    PreviewColumn {
        Content {}
    }
}