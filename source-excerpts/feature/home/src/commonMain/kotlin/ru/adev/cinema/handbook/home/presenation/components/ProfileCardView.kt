package ru.adev.cinema.handbook.home.presenation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.read_more
import cinemahandbook.core.resources.generated.resources.write
import coil3.compose.SubcomposeAsyncImage
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.HSpacer
import ru.adev.cinema.handbook.Image
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.common.models.City
import ru.adev.cinema.handbook.common.models.Employment
import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.Profession
import ru.adev.cinema.handbook.common.models.Service
import ru.adev.cinema.handbook.common.models.WorkExperience
import ru.adev.cinema.handbook.components.CityCardBottomView
import ru.adev.cinema.handbook.components.ExperienceItemView
import ru.adev.cinema.handbook.components.LabelServiceItem
import ru.adev.cinema.handbook.components.LabelState
import ru.adev.cinema.handbook.components.buttons.primary.AppButtonPrimarySmall
import ru.adev.cinema.handbook.components.buttons.secondary.AppButtonSecondarySmall
import ru.adev.cinema.handbook.components.preview.PreviewColumn
import ru.adev.cinema.handbook.domain.models.uploadfiles.UploadFile
import ru.adev.cinema.handbook.domain.models.PublicProfile
import ru.adev.cinema.handbook.models.PortfolioImage
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
internal fun ProfileCardView(
    data: PublicProfile,
    onWriteClick: (profile: PublicProfile) -> Unit,
    onMoreClick: (profile: PublicProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (data) {
        is PublicProfile.PublicCompanyProfile -> {
            CompanyContent(
                data = data,
                onWriteClick = { onWriteClick(data) },
                onMoreClick = { onMoreClick(data) },
                modifier = modifier
            )
        }

        is PublicProfile.PublicPersonalProfile -> {
            PersonalContent(
                data = data,
                onWriteClick = { onWriteClick(data) },
                onMoreClick = { onMoreClick(data) },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun PersonalContent(
    data: PublicProfile.PublicPersonalProfile,
    onWriteClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Content(
        images = data.portfolio,
        name = profileCardName(data.firstName, data.lastName, data.surname),
        cities = data.cities,
        onWriteClick = onWriteClick,
        onMoreClick = onMoreClick,
        modifier = modifier,
    ) {
        VSpacer(8.dp)

        LabelState(
            text = stringResource(data.employmentStatus.resName),
            backgroundColor = when (data.employmentStatus) {
                Employment.Empty -> AppTheme.colors.functional.coloredBG
                Employment.NOT_LOOKING -> AppTheme.colors.functional.errorLight
                Employment.PART_TIME -> AppTheme.colors.functional.warningLight
                Employment.FULL_TIME -> AppTheme.colors.functional.successLight
            },
            textColor = AppTheme.colors.neutral.dark80
        )

        VSpacer(8.dp)

        if (data.workExperience.isNotEmpty()) {
            data.workExperience.forEach {
                ExperienceItemView(
                    profession = it.profession,
                    experience = it.experience,
                )

                VSpacer(6.dp)
            }
        }

        VSpacer(2.dp)
    }
}

internal fun profileCardName(firstName: String?, lastName: String?, surname: String?): String =
    listOfNotNull(firstName, lastName, surname).filter { it.isNotBlank() }.joinToString(" ")

@Composable
private fun CompanyContent(
    data: PublicProfile.PublicCompanyProfile,
    onWriteClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Content(
        images = data.portfolio,
        name = data.name,
        cities = data.cities,
        onWriteClick = onWriteClick,
        onMoreClick = onMoreClick,
        modifier = modifier,
    ) {
        VSpacer(8.dp)

        FlowRow(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            data.services.forEach { service ->
                LabelServiceItem(title = service.name)
            }
        }

        VSpacer(8.dp)
    }
}

@Composable
private fun Content(
    images: List<PortfolioImage>,
    name: String,
    cities: List<City>,
    onWriteClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    middleContent: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(color = AppTheme.colors.neutral.light70, shape = AppTheme.shapes.large)
            .padding(16.dp),
    ) {
        if (images.isNotEmpty()) {
            CarouselImages(
                files = images
            )
        }

        VSpacer(8.dp)

        Text(
            text = name,
            style = AppTheme.typography.bodyMMedium16,
            color = AppTheme.colors.neutral.dark100,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        middleContent()

        CityCardBottomView(
            isRemote = false,
            cities = cities
        )

        VSpacer(8.dp)

        Row(
            modifier = Modifier.padding(top = 6.dp)
        ) {
            AppButtonPrimarySmall(
                text = stringResource(Res.string.write),
                modifier = Modifier.weight(1f),
                onClick = onWriteClick
            )

            HSpacer(8.dp)

            AppButtonSecondarySmall(
                text = stringResource(Res.string.read_more),
                modifier = Modifier.weight(1f),
                onClick = onMoreClick
            )
        }
    }
}

@Composable
private fun CarouselImages(
    files: List<PortfolioImage>,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState { files.size }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.4f)
            .clip(AppTheme.shapes.extraMedium)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize(),
            pageSpacing = 16.dp,
        ) { index ->
            val item = files[index]

            SubcomposeAsyncImage(
                model = item.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(AppTheme.shapes.extraMedium),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Image,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            tint = AppTheme.colors.accent.accent60
                        )
                    }
                },
                success = {
                    Image(
                        painter = it.painter,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(AppTheme.shapes.extraMedium),
                        contentScale = ContentScale.Crop,
                    )
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(AppTheme.shapes.extraMedium),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Image,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            tint = AppTheme.colors.accent.accent60
                        )
                    }
                }
            )
        }

        Text(
            text = buildString {
                append(pagerState.currentPage + 1)
                append(" / ")
                append(files.size)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .background(
                    color = AppTheme.colors.neutral.dark60.copy(alpha = 0.50f),
                    shape = AppTheme.shapes.extraLarge
                )
                .padding(horizontal = 12.dp, vertical = 4.dp),
            style = AppTheme.typography.footnoteMedium10,
            color = AppTheme.colors.neutral.light100
        )
    }
}

@Composable
@Preview
private fun Preview() {
    PreviewColumn {
        ProfileCardView(
            data = PublicProfile.PublicCompanyProfile(
                userId = "utinam",
                photo = null,
                name = "ООО Хринел",
                address = "Краснодарский край, город Сочи",
                inn = "123456789001",
                services = listOf(
                    Service(
                        id = "1",
                        name = "Арт дизайн",
                        selected = true
                    ),
                    Service(
                        id = "1",
                        name = "Коммуникационные стратегии",
                        selected = true
                    ),
                    Service(
                        id = "1",
                        name = "Креативный маркетинг",
                        selected = true
                    ),
                ),
                cities = listOf(
                    City(
                        id = "",
                        name = "Moscow",
                        selected = true
                    )
                ),
                description = "3 года в кино: играл в сериалах, озвучивал героев мультфильмов, помогал режиссёрам на площадке.",
                links = listOf(),
                portfolio = listOf(),
                docs = listOf()
            ),
            onWriteClick = {},
            onMoreClick = {},
        )
        ProfileCardView(
            data = PublicProfile.PublicPersonalProfile(
                userId = "dolore",
                photo = null,
                firstName = "Андрей",
                lastName = "Ямщиков",
                cities = listOf(
                    City(
                        id = "",
                        name = "Moscow",
                        selected = true
                    )
                ),
                employmentStatus = Employment.FULL_TIME,
                workExperience = listOf(
                    WorkExperience(
                        index = 1,
                        profession = Profession(
                            id = "",
                            name = "Актер",
                            selected = true
                        ),
                        experience = Experience.FROM_7_TO_10
                    )
                ),
                surname = "Юрьевич",
                birthDate = "1993-10-29",
                about = "Иная дополнительная информация",
                links = listOf(),
                portfolio = listOf(),
                docs = listOf()
            ),
            onWriteClick = {},
            onMoreClick = {},
        )
    }
}
