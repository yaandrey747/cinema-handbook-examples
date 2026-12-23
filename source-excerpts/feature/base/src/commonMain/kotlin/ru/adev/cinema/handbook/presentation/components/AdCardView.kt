package ru.adev.cinema.handbook.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.ad_dates_both
import cinemahandbook.core.resources.generated.resources.ad_dates_from
import cinemahandbook.core.resources.generated.resources.ad_dates_until
import cinemahandbook.core.resources.generated.resources.author
import cinemahandbook.core.resources.generated.resources.read_more
import cinemahandbook.core.resources.generated.resources.respond
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.AppIcons
import ru.adev.cinema.handbook.ArrowRight
import ru.adev.cinema.handbook.HSpacer
import ru.adev.cinema.handbook.VSpacer
import ru.adev.cinema.handbook.common.extensions.formatWithCurrency
import ru.adev.cinema.handbook.common.models.AdsAuthor
import ru.adev.cinema.handbook.common.models.City
import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.Profession
import ru.adev.cinema.handbook.common.models.enums.AdEmploymentType
import ru.adev.cinema.handbook.common.models.enums.AdPaymentPeriod
import ru.adev.cinema.handbook.common.models.enums.AdStatus
import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.common.models.enums.CurrencyType
import ru.adev.cinema.handbook.components.CityCardBottomView
import ru.adev.cinema.handbook.components.ExperienceItemView
import ru.adev.cinema.handbook.components.LabelState
import ru.adev.cinema.handbook.components.avatar.AppAvatar
import ru.adev.cinema.handbook.components.buttons.primary.AppButtonPrimarySmall
import ru.adev.cinema.handbook.components.buttons.secondary.AppButtonSecondarySmall
import ru.adev.cinema.handbook.components.preview.PreviewColumn
import ru.adev.cinema.handbook.domain.models.ads.AdData
import ru.adev.cinema.handbook.domain.models.ads.AdDateRange
import ru.adev.cinema.handbook.domain.models.ads.AdImageData
import ru.adev.cinema.handbook.domain.models.ads.AdPrice
import ru.adev.cinema.handbook.extensions.fillWidthOfParent
import ru.adev.cinema.handbook.extensions.rippleClickable
import ru.adev.cinema.handbook.extensions.startIconColor
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
fun AdCardProfileView(
    data: AdData,
    onCardClick: (data: AdData) -> Unit,
    modifier: Modifier = Modifier,
) {
    ProfileCardContent(data = data, onCardClick = onCardClick, modifier = modifier)
}

@Composable
fun AdCardCommonView(
    data: AdData,
    onRespondClick: (data: AdData) -> Unit,
    onMoreReadClick: (data: AdData) -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonCardContent(
        data = data,
        onRespondClick = onRespondClick,
        onMoreReadClick = onMoreReadClick,
        modifier = modifier
    )
}

@Composable
internal fun CommonCardContent(
    data: AdData,
    onRespondClick: (data: AdData) -> Unit,
    onMoreReadClick: (data: AdData) -> Unit,
    modifier: Modifier = Modifier,
) {
    Content(
        data = data,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                color = AppTheme.colors.neutral.light70,
                shape = AppTheme.shapes.large
            )
            .clip(shape = AppTheme.shapes.large)
            .padding(12.dp)
    ) {
        data.author?.let {
            AuthorView(data = it, modifier = Modifier.padding(top = 6.dp))
        }

        Row(
            modifier = Modifier.padding(top = 6.dp)
        ) {
            AppButtonPrimarySmall(
                text = stringResource(Res.string.respond),
                modifier = Modifier.weight(1f),
                onClick = { onRespondClick(data) }
            )

            HSpacer(8.dp)

            AppButtonSecondarySmall(
                text = stringResource(Res.string.read_more),
                modifier = Modifier.weight(1f),
                onClick = { onMoreReadClick(data) }
            )
        }
    }
}

@Composable
internal fun ProfileCardContent(
    data: AdData,
    onCardClick: (data: AdData) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                color = AppTheme.colors.neutral.light70,
                shape = AppTheme.shapes.large
            )
            .clip(shape = AppTheme.shapes.large)
            .rippleClickable {
                onCardClick(data)
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Content(
            data = data,
            modifier = Modifier.weight(1f)
        )

        HSpacer(12)

        Icon(
            imageVector = AppIcons.ArrowRight,
            contentDescription = null,
            modifier = Modifier
        )
    }
}

@Composable
internal fun Content(
    data: AdData,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LabelState(
                text = stringResource(data.type.resName),
                backgroundColor = AppTheme.colors.neutral.dark10
            )

            HSpacer(8.dp)

            AdStatusLabel(data.status)
        }

        if (data.adImages.isNotEmpty()) {
            CarouselImages(
                list = data.adImages,
                onImageClick = {},
            )
        }

        Text(
            text = data.title,
            style = AppTheme.typography.bodyMMedium16,
            color = AppTheme.colors.neutral.dark100
        )

        data.price?.let { price ->
            AdPriceView(
                min = price.min,
                max = price.max,
                currencyType = price.currency,
                adPaymentPeriod = data.paymentPeriod
            )
        }

        if (data.profession.name.isNotBlank()) {
            ExperienceItemView(profession = data.profession, experience = data.experience)
        }

        EmploymentView(employment = data.employmentType, dateRange = data.dateRange)

        CityCardBottomView(isRemote = data.isRemote, cities = data.cities)

        content()
    }
}

@Composable
internal fun ServiceCardContent(
    data: AdData,
    onCardClick: (data: AdData) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                color = AppTheme.colors.neutral.light70,
                shape = AppTheme.shapes.large
            )
            .clip(shape = AppTheme.shapes.large)
            .rippleClickable {
                onCardClick(data)
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LabelState(
                    text = stringResource(data.type.resName),
                    backgroundColor = AppTheme.colors.neutral.dark10
                )

                HSpacer(8.dp)

                LabelState(
                    text = stringResource(data.status.resName),
                    backgroundColor = when (data.status) {
                        AdStatus.PUBLISHED -> AppTheme.colors.functional.successLight
                        AdStatus.MODERATION -> AppTheme.colors.functional.warningLight
                        AdStatus.REJECTED -> AppTheme.colors.functional.errorLight
                        AdStatus.ARCHIVE -> AppTheme.colors.neutral.dark15
                        AdStatus.DRAFT -> AppTheme.colors.neutral.dark15
                        else -> AppTheme.colors.neutral.dark10
                    },
                    textColor = if (data.status == AdStatus.ARCHIVE || data.status == AdStatus.DRAFT) {
                        AppTheme.colors.neutral.dark60
                    } else {
                        AppTheme.colors.neutral.dark80
                    },
                    startIcon = data.status.startIcon,
                    startIconColor = data.status.startIconColor()
                )
            }

            if (data.adImages.isNotEmpty()) {
                CarouselImages(
                    list = data.adImages,
                    onImageClick = {},
                )
            }

            Text(
                text = data.title,
                style = AppTheme.typography.bodyMMedium16,
                color = AppTheme.colors.neutral.dark100
            )

            data.price?.let { price ->
                AdPriceView(
                    min = price.min,
                    max = price.max,
                    currencyType = price.currency,
                    adPaymentPeriod = data.paymentPeriod
                )
            }

            if (data.profession.name.isNotBlank()) {
                ExperienceItemView(profession = data.profession, experience = data.experience)
            }

            EmploymentView(employment = data.employmentType, dateRange = data.dateRange)

            CityCardBottomView(isRemote = data.isRemote, cities = data.cities)
        }

        HSpacer(12)

        Icon(
            imageVector = AppIcons.ArrowRight,
            contentDescription = null,
            modifier = Modifier
        )
    }
}

@Composable
internal fun CarouselImages(
    list: List<AdImageData>,
    onImageClick: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .height(104.dp)
            .fillWidthOfParent(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        itemsIndexed(list) { index, file ->
            AsyncImage(
                model = file.imageFile.url,
                contentDescription = null,
                modifier = Modifier
                    .size(104.dp)
                    .clip(AppTheme.shapes.small)
                    .rippleClickable {
                        onImageClick(index)
                    },
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun AdPriceView(
    min: Int?,
    max: Int?,
    style: TextStyle = AppTheme.typography.bodySMedium14.copy(AppTheme.colors.neutral.dark60),
    currencyType: CurrencyType,
    adPaymentPeriod: AdPaymentPeriod,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = when {
            min != null && max != null -> {
                buildString {
                    append(min.formatWithCurrency(currencyType))
                    append(" - ")
                    append(max.formatWithCurrency(currencyType))
                    append(" ")
                    append(stringResource(adPaymentPeriod.resName).lowercase())
                }
            }

            min != null -> {
                buildString {
                    append(min.formatWithCurrency(currencyType))
                    append(" ")
                    append(stringResource(adPaymentPeriod.resName).lowercase())
                }
            }

            max != null -> {
                buildString {
                    append(max.formatWithCurrency(currencyType))
                    append(" ")
                    append(stringResource(adPaymentPeriod.resName).lowercase())
                }
            }

            else -> return
        },
        style = style,
    )
}

internal fun employmentLabel(type: String?, dates: String?): String =
    listOfNotNull(type, dates).filter(String::isNotBlank).joinToString(", ")

@Composable
fun adDatesLabel(dateRange: AdDateRange?): String? {
    val from = dateRange?.from?.takeIf(String::isNotBlank)
    val to = dateRange?.to?.takeIf(String::isNotBlank)
    return when {
        from != null && to != null -> stringResource(Res.string.ad_dates_both, from, to)
        from != null -> stringResource(Res.string.ad_dates_from, from)
        to != null -> stringResource(Res.string.ad_dates_until, to)
        else -> null
    }
}

@Composable
internal fun EmploymentView(
    employment: AdEmploymentType?,
    dateRange: AdDateRange?,
    modifier: Modifier = Modifier
) {
    val dates = adDatesLabel(dateRange)
    val type = employment?.takeUnless { it == AdEmploymentType.EMPTY }?.let { stringResource(it.resName) }
    val label = employmentLabel(type, dates)
    if (label.isEmpty()) return
    Text(
        modifier = modifier,
        text = label,
        style = AppTheme.typography.bodySRegular14,
        color = AppTheme.colors.neutral.dark100
    )
}

@Composable
internal fun AuthorView(
    data: AdsAuthor,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = AppTheme.shapes.large)
            .background(color = AppTheme.colors.neutral.light70, shape = AppTheme.shapes.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppAvatar(url = data.avatar, size = 50.dp)

        HSpacer(8.dp)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.author),
                style = AppTheme.typography.bodySRegular14,
                color = AppTheme.colors.neutral.dark60
            )

            VSpacer(2.dp)

            Text(
                text = data.name,
                style = AppTheme.typography.bodyMRegular16,
                color = AppTheme.colors.neutral.dark100,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
@Preview
private fun Preview() {
    PreviewColumn {
        AdCardProfileView(
            data = AdData(
                serverId = "pharetra",
                type = AdType.VACANCY,
                title = "Фото и видеосъемка, коммерческие проекты",
                description = "quis",
                profession = Profession(
                    id = "ancillae",
                    name = "Фотограф",
                    selected = false
                ),
                experience = Experience.FROM_4_TO_6,
                employmentType = AdEmploymentType.EMPTY,
                cities = listOf(
                    City(id = "a", name = "Dewayne Vasquez", selected = false)
                ),
                isRemote = false,
                price = AdPrice(
                    min = 10000,
                    max = 50000,
                    currency = CurrencyType.RUB,
                ),
                dateRange = AdDateRange(
                    from = "01.09.2025",
                    to = "01.12.2025"
                ),
                status = AdStatus.REJECTED,
                paymentPeriod = AdPaymentPeriod.HOUR,
                adImages = listOf(),
                author = AdsAuthor(
                    userId = "",
                    avatar = "",
                    name = "Иван Иванович"
                )
            ),
            {},
        )
        AdCardCommonView(
            data = AdData(
                serverId = "pharetra",
                type = AdType.SERVICE,
                title = "Фото и видеосъемка, коммерческие проекты",
                description = "quis",
                profession = Profession(
                    id = "ancillae",
                    name = "Фотограф",
                    selected = false
                ),
                experience = Experience.FROM_4_TO_6,
                employmentType = AdEmploymentType.EMPTY,
                cities = listOf(
                    City(id = "a", name = "Dewayne Vasquez", selected = false)
                ),
                isRemote = false,
                price = AdPrice(
                    min = 10000,
                    max = 50000,
                    currency = CurrencyType.RUB,
                ),
                dateRange = AdDateRange(
                    from = "01.09.2025",
                    to = "01.12.2025"
                ),
                status = AdStatus.REJECTED,
                paymentPeriod = AdPaymentPeriod.HOUR,
                adImages = listOf(),
                author = AdsAuthor(
                    userId = "",
                    avatar = "",
                    name = "Иван Иванович"
                )
            ),
            onRespondClick = {},
            onMoreReadClick = {},
        )
    }
}