package ru.adev.cinema.handbook.ads.presentation.screens.creating

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toIntSize
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.ads_ad_title
import cinemahandbook.core.resources.generated.resources.ads_photo_limit
import cinemahandbook.core.resources.generated.resources.ads_adding_description
import cinemahandbook.core.resources.generated.resources.ads_submit_for_moderation
import cinemahandbook.core.resources.generated.resources.ads_finish_photo_uploads
import cinemahandbook.core.resources.generated.resources.error
import cinemahandbook.core.resources.generated.resources.ads_payment_from_hint
import cinemahandbook.core.resources.generated.resources.ads_payment_to_hint
import cinemahandbook.core.resources.generated.resources.ads_period_payment
import cinemahandbook.core.resources.generated.resources.ads_project_deadlines
import cinemahandbook.core.resources.generated.resources.ads_select_needed_period
import cinemahandbook.core.resources.generated.resources.city
import cinemahandbook.core.resources.generated.resources.date_hint
import cinemahandbook.core.resources.generated.resources.description
import cinemahandbook.core.resources.generated.resources.empty
import cinemahandbook.core.resources.generated.resources.experience
import cinemahandbook.core.resources.generated.resources.filling_profile_employment
import cinemahandbook.core.resources.generated.resources.payment
import cinemahandbook.core.resources.generated.resources.photo
import cinemahandbook.core.resources.generated.resources.profession
import cinemahandbook.core.resources.generated.resources.remote
import cinemahandbook.core.resources.generated.resources.select_need_value
import cinemahandbook.core.resources.generated.resources.select_profession
import cinemahandbook.core.resources.generated.resources.select_range
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.ArrowDown
import ru.adev.cinema.handbook.Calendar2
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.common.extensions.obligatoryField
import ru.adev.cinema.handbook.ads.presentation.components.AdRulesAgreement
import ru.adev.cinema.handbook.ads.presentation.components.adDateFromPicker
import ru.adev.cinema.handbook.ads.presentation.components.canSaveAdPhotos
import ru.adev.cinema.handbook.components.AppCheckBox
import ru.adev.cinema.handbook.components.AppDatePickerDialog
import ru.adev.cinema.handbook.components.buttons.primary.AppButtonPrimaryLarge
import ru.adev.cinema.handbook.components.preview.PreviewColumn
import ru.adev.cinema.handbook.components.text_field.AppTextField
import ru.adev.cinema.handbook.components.toolbar.CinemaToolbar
import ru.adev.cinema.handbook.components.toolbar.CinemaToolbarContentHeight
import ru.adev.cinema.handbook.extensions.setupTextFieldTapListener
import ru.adev.cinema.handbook.presentation.components.images_block.ImagesBlockView
import ru.adev.cinema.handbook.theme.AppTheme
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdCreatingScreenContent(
    state: AdCreatingState,
    eventHandler: (AdCreatingEvent) -> Unit
) {
    val datePickerFromState = rememberDatePickerState(
        initialSelectedDateMillis = state.projectPeriodFrom.takeUnless { it == 0L },
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val currentDate = Clock.System.now()
                val milliseconds = currentDate.epochSeconds / 86_400L * 86_400_000L
                return utcTimeMillis >= milliseconds
            }
        }
    )
    val showDatePickerFrom = remember { mutableStateOf(false) }

    val datePickerToState = rememberDatePickerState(
        initialSelectedDateMillis = state.projectPeriodTo.takeUnless { it == 0L },
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val currentDate = Clock.System.now()
                val milliseconds = currentDate.epochSeconds / 86_400L * 86_400_000L
                return utcTimeMillis >= milliseconds
            }
        }
    )
    val showDatePickerTo = remember { mutableStateOf(false) }
    LaunchedEffect(state.projectPeriodFrom) {
        datePickerFromState.selectedDateMillis = state.projectPeriodFrom.takeUnless { it == 0L }
    }
    LaunchedEffect(state.projectPeriodTo) {
        datePickerToState.selectedDateMillis = state.projectPeriodTo.takeUnless { it == 0L }
    }
    val topInset = with(LocalDensity.current) {
        WindowInsets.safeDrawing.getTop(this).toDp()
    }
    val toolbarHeight = CinemaToolbarContentHeight + topInset
    val contentLayer = rememberGraphicsLayer()

    Box(
        modifier = Modifier
            .fillMaxSize(),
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
                }
                .verticalScroll(rememberScrollState())
                .padding(top = toolbarHeight, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppTextField(
                value = state.adName,
                onValueChanged = {
                    eventHandler(AdCreatingEvent.AdNameChanged(it))
                },
                label = stringResource(Res.string.ads_ad_title).obligatoryField(),
                placeholder = stringResource(Res.string.ads_ad_title),
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                maxLines = 4,
                maxLength = 60
            )

            AppTextField(
                value = TextFieldValue(
                    text = state.profession.name
                ),
                onValueChanged = {},
                label = stringResource(Res.string.profession).obligatoryField(),
                placeholder = stringResource(Res.string.select_profession),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .setupTextFieldTapListener(state.profession) {
                        eventHandler(AdCreatingEvent.ProfessionSelectClick)
                    },
                readOnly = true,
                trailingIcon = AppIcons.ArrowDown,
                onEndIconClick = {
                    eventHandler(AdCreatingEvent.ProfessionSelectClick)
                }
            )

            AppTextField(
                value = TextFieldValue(
                    text = stringResource(state.experience.resName)
                ),
                onValueChanged = {},
                label = stringResource(Res.string.experience).obligatoryField(),
                placeholder = stringResource(Res.string.select_range),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .setupTextFieldTapListener(state.experience) {
                        eventHandler(AdCreatingEvent.ExperienceSelectClick)
                    },
                readOnly = true,
                trailingIcon = AppIcons.ArrowDown,
                onEndIconClick = {
                    eventHandler(AdCreatingEvent.ExperienceSelectClick)
                }
            )

            AppTextField(
                value = TextFieldValue(
                    text = stringResource(state.employmentType.resName)
                ),
                onValueChanged = {},
                label = stringResource(Res.string.filling_profile_employment).obligatoryField(),
                placeholder = stringResource(Res.string.select_need_value),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .setupTextFieldTapListener(state.employmentType) {
                        eventHandler(AdCreatingEvent.EmploymentSelectClick)
                    },
                readOnly = true,
                trailingIcon = AppIcons.ArrowDown,
                onEndIconClick = {
                    eventHandler(AdCreatingEvent.EmploymentSelectClick)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTextField(
                    value = TextFieldValue(
                        text = state.projectPeriodFrom.let {
                            if (it == 0L) {
                                stringResource(Res.string.empty)
                            } else {
                                adDateFromPicker(it)
                            }
                        }
                    ),
                    onValueChanged = {},
                    label = stringResource(Res.string.ads_project_deadlines),
                    placeholder = stringResource(Res.string.date_hint),
                    modifier = Modifier
                        .weight(1f)
                        .setupTextFieldTapListener(state.projectPeriodFrom) {
                            showDatePickerFrom.value = true
                        },
                    readOnly = true,
                    trailingIcon = AppIcons.Calendar2,
                    onEndIconClick = {
                        showDatePickerFrom.value = true
                    }
                )

                Box(
                    modifier = Modifier
                        .offset(y = 10.dp)
                        .padding(horizontal = 6.dp)
                        .width(12.dp)
                        .height(1.dp)
                        .background(color = AppTheme.colors.neutral.dark60)
                )

                AppTextField(
                    value = TextFieldValue(
                        text = state.projectPeriodTo.let {
                            if (it == 0L) {
                                stringResource(Res.string.empty)
                            } else {
                                adDateFromPicker(it)
                            }
                        }
                    ),
                    onValueChanged = {},
                    placeholder = stringResource(Res.string.date_hint),
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .weight(1f)
                        .setupTextFieldTapListener(state.projectPeriodTo) {
                            showDatePickerTo.value = true
                        },
                    readOnly = true,
                    trailingIcon = AppIcons.Calendar2,
                    onEndIconClick = {
                        showDatePickerTo.value = true
                    }
                )
            }

            Box(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                AppTextField(
                    value = TextFieldValue(
                        text = state.cities.joinToString(", ") { it.name }.orEmpty()
                    ),
                    onValueChanged = {},
                    label = stringResource(Res.string.city).obligatoryField(),
                    placeholder = stringResource(Res.string.select_need_value),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .setupTextFieldTapListener(state.experience) {
                            eventHandler(AdCreatingEvent.CitySelectClick)
                        },
                    readOnly = true,
                    enabled = !state.isRemote,
                    trailingIcon = AppIcons.ArrowDown,
                    onEndIconClick = {
                        eventHandler(AdCreatingEvent.CitySelectClick)
                    }
                )

                AppCheckBox(
                    checked = state.isRemote,
                    onCheckedChange = {
                        eventHandler(AdCreatingEvent.IsRemoteClick)
                    },
                    text = stringResource(Res.string.remote),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                )
            }

            AppTextField(
                value = state.description,
                onValueChanged = {
                    eventHandler(AdCreatingEvent.DescriptionChanged(it))
                },
                label = stringResource(Res.string.description),
                placeholder = stringResource(Res.string.ads_adding_description),
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                maxLines = 20,
                maxLength = 500
            )

            ImagesBlockView(
                title = stringResource(Res.string.photo),
                subtitle = stringResource(Res.string.ads_photo_limit),
                images = state.photos,
                onGetPortfolioImages = {
                    eventHandler(AdCreatingEvent.SetPhotos(it))
                },
                onDeleteClick = { portfolioImage ->
                    eventHandler(AdCreatingEvent.DeleteUploadPhoto(portfolioImage))
                },
                onRetryUploading = { portfolioImage ->
                    eventHandler(AdCreatingEvent.RetryUploadPhoto(portfolioImage))
                },
                onCancelUploading = { portfolioImage ->
                    eventHandler(AdCreatingEvent.CancelUploadPhoto(portfolioImage))
                },
                onOpenImage = { index, _ ->
                    eventHandler(AdCreatingEvent.OpenImage(index))
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTextField(
                    value = state.priceFrom,
                    onValueChanged = {
                        eventHandler(AdCreatingEvent.PaymentPriceFrom(it))
                    },
                    keyboardType = KeyboardType.Number,
                    label = stringResource(Res.string.payment),
                    placeholder = stringResource(Res.string.ads_payment_from_hint),
                    modifier = Modifier
                        .weight(1f),
                )

                Box(
                    modifier = Modifier
                        .offset(y = 10.dp)
                        .padding(horizontal = 6.dp)
                        .width(12.dp)
                        .height(1.dp)
                        .background(color = AppTheme.colors.neutral.dark60)
                )

                AppTextField(
                    value = state.priceTo,
                    onValueChanged = {
                        eventHandler(AdCreatingEvent.PaymentPriceTo(it))
                    },
                    keyboardType = KeyboardType.Number,
                    placeholder = stringResource(Res.string.ads_payment_to_hint),
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .weight(1f),
                )
            }

            AppTextField(
                value = TextFieldValue(
                    text = stringResource(state.period.resName)
                ),
                onValueChanged = {},
                label = stringResource(Res.string.ads_period_payment).obligatoryField(),
                placeholder = stringResource(Res.string.ads_select_needed_period),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .setupTextFieldTapListener(state.period) {
                        eventHandler(AdCreatingEvent.PeriodPaymentSelectClick)
                    },
                readOnly = true,
                trailingIcon = AppIcons.ArrowDown,
                onEndIconClick = {
                    eventHandler(AdCreatingEvent.PeriodPaymentSelectClick)
                }
            )

            AdRulesAgreement(
                checked = state.agreeRules,
                onCheckedChange = { eventHandler(AdCreatingEvent.ImAgreeRulesCheckedClick) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )

            if (state.saveFailed || state.isPreparingPhotos || !state.photos.canSaveAdPhotos()) {
                Text(
                    text = stringResource(
                        if (state.saveFailed) Res.string.error else Res.string.ads_finish_photo_uploads
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = AppTheme.colors.functional.error,
                )
            }

            AppButtonPrimaryLarge(
                text = stringResource(Res.string.ads_submit_for_moderation),
                onClick = {
                    eventHandler(AdCreatingEvent.PaymentAndPost)
                },
                enabled = state.canSend,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )

            VSpacer(40.dp)
        }

        CinemaToolbar(
            title = stringResource(state.type.resName),
            onBack = {
                eventHandler(AdCreatingEvent.OnBack)
            },
            backdropLayer = contentLayer,
        )
    }

    if (showDatePickerFrom.value) {
        AppDatePickerDialog(
            datePickerState = datePickerFromState,
            onDateChanged = { eventHandler(AdCreatingEvent.ProjectPeriodDateFrom(it)) },
            onDismissRequest = { showDatePickerFrom.value = false }
        )
    }

    if (showDatePickerTo.value) {
        AppDatePickerDialog(
            datePickerState = datePickerToState,
            onDateChanged = { eventHandler(AdCreatingEvent.ProjectPeriodDateTo(it)) },
            onDismissRequest = { showDatePickerTo.value = false }
        )
    }
}


@Composable
@Preview(heightDp = 1300)
private fun Preview() {
    PreviewColumn(0.dp) {
        AdCreatingScreenContent(
            state = AdCreatingState(
                isRemote = true
            ),
            eventHandler = {}
        )
    }
}
