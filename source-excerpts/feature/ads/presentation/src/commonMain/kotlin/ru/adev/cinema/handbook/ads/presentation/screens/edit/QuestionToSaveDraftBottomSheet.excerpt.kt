package ru.adev.cinema.handbook.ads.presentation.screens.edit

// Standalone excerpt: imports and unrelated edit screen omitted.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionToSaveDraftBottomSheet(
    sheetState: AppBottomSheetState,
    canSave: Boolean,
    onDiscardClick: () -> Unit,
    onSavedClick: () -> Unit,
) {
    AppBottomSheet(
        appSheetState = sheetState,
        baseTitle = stringResource(Res.string.ads_draft_save_question),
        onDismissRequest = {},
    ) {
        if (!canSave) Text(stringResource(Res.string.ads_finish_photo_uploads))

        AppTextButton(
            text = stringResource(Res.string.ads_discard_draft),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                sheetState.hide()
                onDiscardClick()
            }
        )

        VSpacer(8.dp)

        AppButtonPrimaryLarge(
            text = stringResource(Res.string.ads_save_as_draft),
            enabled = canSave,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onSavedClick()
                sheetState.hide()
            }
        )

        VSpacer(50.dp)
    }
}
