package ru.adev.cinema.handbook.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.coil.addPlatformFileSupport
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.TagClose
import ru.adev.cinema.handbook.components.imageViewer.ImageViewer
import ru.adev.cinema.handbook.components.imageViewer.ImageViewerState
import ru.adev.cinema.handbook.components.imageViewer.rememberImageViewerState
import ru.adev.cinema.handbook.models.PortfolioImage
import ru.adev.cinema.handbook.theme.AppTheme

class DialogImageViewerState(
    internal val minimumScale: Float,
    internal val maximumScale: Float,
) {
    internal val visibleState = mutableStateOf(false)
    internal val dialogDataState = mutableStateOf<Pair<Int, List<DialogImageViewerImage>>>(0 to emptyList())

    fun show(currentImageIndex: Int, images: List<PortfolioImage>) {
        dialogDataState.value = currentImageIndex to images.map(DialogImageViewerImage::Remote)
        visibleState.value = true
    }

    fun showLocalImage(id: String, localPath: String) {
        dialogDataState.value = 0 to listOf(
            DialogImageViewerImage.Local(
                id = id,
                localPath = localPath,
            )
        )
        visibleState.value = true
    }

    fun hide() {
        dialogDataState.value = 0 to emptyList()
        visibleState.value = false
    }
}

internal sealed interface DialogImageViewerImage {
    data class Remote(val image: PortfolioImage) : DialogImageViewerImage
    data class Local(val id: String, val localPath: String) : DialogImageViewerImage
}

@Composable
fun rememberDialogImageViewerState(
    minimumScale: Float = 1f,
    maximumScale: Float = 10f,
): DialogImageViewerState {
    return remember { DialogImageViewerState(minimumScale, maximumScale) }
}

@Composable
fun ImageViewerDialog(
    state: DialogImageViewerState,
    modifier: Modifier = Modifier
) {
    if (state.visibleState.value) {
        val localImageLoader = rememberPrivateLocalImageLoader()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = AppTheme.colors.neutral.dark100)
        )

        Dialog(
            onDismissRequest = state::hide,
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            val (currentIndex, images) = state.dialogDataState.value

            val pagerState = rememberPagerState(initialPage = currentIndex) { images.size }

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                HorizontalPager(
                    modifier = modifier
                        .fillMaxSize(),
                    state = pagerState,
                    pageSize = PageSize.Fill,
                    beyondViewportPageCount = images.size,
                    verticalAlignment = Alignment.CenterVertically
                ) { page ->
                    val image = images[page]
                    val bitmap = (image as? DialogImageViewerImage.Remote)?.image?.let {
                        it.imageOriginal ?: it.imageCompressed
                    }

                    val imageViewerState: ImageViewerState = rememberImageViewerState(
                        minimumScale = state.minimumScale,
                        maximumScale = state.maximumScale
                    ) {
                        state.hide()
                    }

                    ImageViewer(
                        modifier = Modifier
                            .fillMaxSize(),
                        state = imageViewerState
                    ) {
                        when {
                            bitmap != null -> {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            image is DialogImageViewerImage.Remote && image.image.url.isNotEmpty() -> {
                                val imageState = rememberAsyncImagePainter(image.image.url)
                                imageState.restart()

                                Image(
                                    painter = imageState,
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                )

//                                AsyncImage(
//                                    model = image.url,
//                                    contentDescription = null,
//                                    contentScale = ContentScale.FillBounds,
//                                    modifier = Modifier.fillMaxSize(),
//                                    filterQuality = FilterQuality.High
//                                )

//                            SubcomposeAsyncImage(
//                                model = image.url,
//                                contentDescription = null,
//                                contentScale = ContentScale.FillWidth,
//                                modifier = Modifier.fillMaxSize(),
//                                loading = {
//                                    LoaderView()
//                                },
//                                error = {
//                                    Column(
//                                        verticalArrangement = Arrangement.Center,
//                                        horizontalAlignment = Alignment.CenterHorizontally
//                                    ) {
//                                        Icon(
//                                            imageVector = AppIcons.InfoCircle,
//                                            contentDescription = null,
//                                            tint = AppTheme.colors.functional.error,
//                                            modifier = Modifier.size(60.dp)
//                                        )
//
//                                        VSpacer(16.dp)
//
//                                        // FIXME
//                                        Text(
//                                            text = "Не удалось загрузить изображение",
//                                            modifier = Modifier.fillMaxWidth()
//                                                .padding(horizontal = 30.dp),
//                                            style = AppTheme.typography.h2
//                                        )
//                                    }
//                                },
//                                success = {
//                                    Image(
//                                        painter = it.painter,
//                                        contentDescription = null,
//                                        modifier = Modifier.fillMaxSize(),
//                                        contentScale = ContentScale.FillWidth
//                                    )
//                                }
//                            )
                            }

                            image is DialogImageViewerImage.Local && image.localPath.isNotBlank() -> {
                                val context = LocalPlatformContext.current
                                val request = remember(image.id, image.localPath, context) {
                                    ImageRequest.Builder(context)
                                        .data(PlatformFile(image.localPath))
                                        .memoryCachePolicy(CachePolicy.DISABLED)
                                        .diskCachePolicy(CachePolicy.DISABLED)
                                        .build()
                                }

                                AsyncImage(
                                    model = request,
                                    imageLoader = localImageLoader,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = {
                        state.hide()
                    },
                    modifier = Modifier
                        .statusBarsPadding()
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.TagClose,
                        contentDescription = null,
                        tint = AppTheme.colors.neutral.light70,
                        modifier = Modifier
                            .size(40.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberPrivateLocalImageLoader(): coil3.ImageLoader {
    val context = LocalPlatformContext.current
    val imageLoader = remember(context) {
        coil3.ImageLoader.Builder(context)
            .components { addPlatformFileSupport() }
            .memoryCachePolicy(CachePolicy.DISABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .build()
    }
    DisposableEffect(imageLoader) {
        onDispose { imageLoader.shutdown() }
    }
    return imageLoader
}
