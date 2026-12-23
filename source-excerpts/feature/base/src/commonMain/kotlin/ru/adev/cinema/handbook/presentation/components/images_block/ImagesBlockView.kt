package ru.adev.cinema.handbook.presentation.components.images_block

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.add
import cinemahandbook.core.resources.generated.resources.error
import cinemahandbook.core.resources.generated.resources.profile_dialog_close
import cinemahandbook.core.resources.generated.resources.profile_edit_error
import cinemahandbook.core.resources.generated.resources.portfolio
import cinemahandbook.core.resources.generated.resources.portfolio_company_size
import cinemahandbook.core.resources.generated.resources.portfolio_personal_size
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.Gallery
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.common.models.ProfileType
import ru.adev.cinema.handbook.common.models.enums.UploadingStatus
import ru.adev.cinema.handbook.components.AppImageView
import ru.adev.cinema.handbook.components.buttons.AppBlackButton
import ru.adev.cinema.handbook.components.preview.PreviewColumn
import ru.adev.cinema.handbook.models.PortfolioImage
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
fun PortfolioImagesBlockView(
    profileType: ProfileType,
    images: List<PortfolioImage>,
    viewModel: PortfolioImagesViewModel,
    onOpenImage: (index: Int, images: List<PortfolioImage>) -> Unit,
    sendResult: (images: List<PortfolioImage>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.viewStates().collectAsStateWithLifecycle()

    val reportImages by rememberUpdatedState(sendResult)
    val fileLimit = if (profileType == ProfileType.PERSON) 10 else 20

    LaunchedEffect(viewModel, images) {
        viewModel.obtainEvent(ImagesBlockEvent.InitImages(images))
        viewModel.viewStates().collect { reportImages(it.images) }
    }

    if (state.hasDeleteError) {
        val dismiss = { viewModel.obtainEvent(ImagesBlockEvent.DismissDeleteError) }
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(Res.string.error)) },
            text = { Text(stringResource(Res.string.profile_edit_error)) },
            confirmButton = {
                TextButton(onClick = dismiss) {
                    Text(stringResource(Res.string.profile_dialog_close))
                }
            },
        )
    }

    Content(
        fileCount = fileLimit,
        title = stringResource(Res.string.portfolio),
        subtitle = stringResource(
            when (profileType) {
                ProfileType.PERSON -> Res.string.portfolio_personal_size
                else -> Res.string.portfolio_company_size
            }
        ),
        images = state.images,
        onGetPortfolioImages = {
            viewModel.obtainEvent(ImagesBlockEvent.SetImages(it, fileLimit))
        },
        onDeleteClick = {
            viewModel.obtainEvent(ImagesBlockEvent.DeletePortfolioImage(it))
        },
        onRetryUploading = {
            viewModel.obtainEvent(ImagesBlockEvent.RetryUploadingImage(it))
        },
        onCancelUploading = {
            viewModel.obtainEvent(ImagesBlockEvent.CancelUploadingImage(it))
        },
        onOpenImage = { _, image ->
            val uploaded = state.images.filter { it.uploadingStatus == UploadingStatus.Success }
            val index = uploaded.indexOfFirst { it.index == image.index }
            if (index >= 0) onOpenImage(index, uploaded)
        },
        modifier = modifier
    )
}

@Composable
fun ImagesBlockView(
    title: String,
    subtitle: String,
    images: List<PortfolioImage>,
    onGetPortfolioImages: (List<PlatformFile>) -> Unit,
    onDeleteClick: (PortfolioImage) -> Unit,
    onRetryUploading: (PortfolioImage) -> Unit,
    onCancelUploading: (PortfolioImage) -> Unit,
    onOpenImage: (index: Int, image: PortfolioImage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Content(
        fileCount = 20,
        title = title,
        subtitle = subtitle,
        images = images,
        onGetPortfolioImages = onGetPortfolioImages,
        onDeleteClick = onDeleteClick,
        onRetryUploading = onRetryUploading,
        onCancelUploading = onCancelUploading,
        onOpenImage = onOpenImage,
        modifier = modifier
    )
}

@Composable
private fun Content(
    fileCount: Int,
    title: String,
    subtitle: String,
    images: List<PortfolioImage>,
    onGetPortfolioImages: (List<PlatformFile>) -> Unit,
    onDeleteClick: (PortfolioImage) -> Unit,
    onRetryUploading: (PortfolioImage) -> Unit,
    onCancelUploading: (PortfolioImage) -> Unit,
    onOpenImage: (index: Int, image: PortfolioImage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPreloading = remember { mutableStateOf(false) }
    val imagesFilePicker = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.Multiple(fileCount)
    ) {
        it?.let {
            onGetPortfolioImages(it)

            if (images.isEmpty()) {
                isPreloading.value = true
            }
        }
    }

    LaunchedEffect(images) {
        if (images.isNotEmpty()) {
            isPreloading.value = false
        }
    }

    Column(
        modifier = modifier
            .wrapContentHeight()
            .background(
                color = AppTheme.colors.neutral.light100,
                shape = AppTheme.shapes.extraMedium
            )
            .border(
                width = 1.dp,
                color = AppTheme.colors.neutral.dark5,
                shape = AppTheme.shapes.extraMedium
            )
            .padding(horizontal = 14.dp, vertical = 16.dp)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).wrapContentHeight()) {
                BasicText(
                    text = title,
                    style = AppTheme.typography.bodyMRegular16,
                )

                VSpacer(2.dp)

                val colors = AppTheme.colors

                BasicText(
                    text = subtitle,
                    color = { colors.neutral.dark60 },
                    style = AppTheme.typography.footnoteRegular10
                )
            }

            AppBlackButton(
                text = stringResource(Res.string.add),
                onClick = { imagesFilePicker.launch() },
                startIcon = {
                    Icon(
                        imageVector = AppIcons.Gallery,
                        contentDescription = null,
                        tint = AppTheme.colors.neutral.light100
                    )
                }
            )
        }

        AnimatedVisibility(
            isPreloading.value,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Подготовка изображений",
                    style = AppTheme.typography.bodySRegular14,
                )
            }
        }

        if (images.isNotEmpty()) {
            VSpacer(16.dp)

            FlowRow(
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                images.forEachIndexed { index, image ->
                    AppImageView(
                        portfolioImage = image,
                        onDeleteClick = onDeleteClick,
                        onRetryUploading = onRetryUploading,
                        onCancelUploading = onCancelUploading,
                        onOpenImage = { onOpenImage(index, it) },
                        modifier = Modifier.size(94.dp)
                    )
                }
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    PreviewColumn {
        Content(
            fileCount = 10,
            title = "Фото",
            subtitle = "До 10 шт",
            images = emptyList(),
            onGetPortfolioImages = {},
            onDeleteClick = {},
            onRetryUploading = {},
            onCancelUploading = {},
            onOpenImage = { _, _ ->},
        )
    }
}