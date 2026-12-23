package ru.adev.cinema.handbook.ads.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.ads_sending_to_moderation_description
import cinemahandbook.core.resources.generated.resources.ads_sending_to_moderation_title
import cinemahandbook.core.resources.generated.resources.great
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.TickCircle
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheet
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheetState
import ru.adev.cinema.handbook.components.buttons.primary.AppButtonPrimaryLarge
import ru.adev.cinema.handbook.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdSendToModerationBottomSheet(
    sheetState: AppBottomSheetState,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        appSheetState = sheetState,
        onDismissRequest = onDismiss,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = AppIcons.TickCircle,
                contentDescription = null,
                tint = AppTheme.colors.functional.success,
                modifier = Modifier.size(40.dp)
            )

            VSpacer(12.dp)

            Text(
                text = stringResource(Res.string.ads_sending_to_moderation_title),
                color = AppTheme.colors.neutral.dark100,
                style = AppTheme.typography.bodyLMedium18,
                textAlign = TextAlign.Center
            )

            VSpacer(12.dp)

            Text(
                text = stringResource(Res.string.ads_sending_to_moderation_description),
                color = AppTheme.colors.neutral.dark60,
                style = AppTheme.typography.bodySRegular14,
                textAlign = TextAlign.Center
            )

            VSpacer(24.dp)

            AppButtonPrimaryLarge(
                text = stringResource(Res.string.great),
                onClick = {
                    onDismiss()
                    sheetState.hide()
                },
                modifier = Modifier.fillMaxWidth()
            )

            VSpacer(32.dp)
        }
    }
}