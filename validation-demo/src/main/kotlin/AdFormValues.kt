package ru.adev.cinema.handbook.ads.presentation.components

import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.enums.AdEmploymentType
import ru.adev.cinema.handbook.common.models.enums.AdPaymentPeriod
import ru.adev.cinema.handbook.common.models.enums.CurrencyType
import ru.adev.cinema.handbook.common.models.enums.UploadingStatus
import ru.adev.cinema.handbook.domain.models.ads.AdDateRange
import ru.adev.cinema.handbook.domain.models.ads.AdImageData
import ru.adev.cinema.handbook.domain.models.ads.AdPrice
import ru.adev.cinema.handbook.models.PortfolioImage
import kotlin.time.Instant

internal fun canSubmitAd(
    title: String,
    professionId: String,
    experience: Experience,
    employmentType: AdEmploymentType,
    paymentPeriod: AdPaymentPeriod,
    hasLocation: Boolean,
    agreedToRules: Boolean,
    priceFrom: String,
    priceTo: String,
    dateFrom: Long,
    dateTo: Long,
): Boolean {
    return title.trim().length >= 3 && professionId.isNotBlank() &&
        experience != Experience.Empty && employmentType != AdEmploymentType.EMPTY &&
        paymentPeriod != AdPaymentPeriod.EMPTY && hasLocation &&
        agreedToRules && validAdPrice(priceFrom, priceTo) &&
        (dateFrom == 0L || dateTo == 0L || dateFrom <= dateTo)
}

internal fun validAdPrice(from: String, to: String): Boolean {
    val min = from.toIntOrNull()
    val max = to.toIntOrNull()
    return (from.isBlank() || min != null && min >= 0) &&
        (to.isBlank() || max != null && max >= 0) &&
        (min == null || max == null || min <= max)
}

internal fun adPrice(from: String, to: String): AdPrice? {
    val min = from.toIntOrNull()
    val max = to.toIntOrNull()
    return if (min == null && max == null) null else AdPrice(min, max, CurrencyType.RUB)
}

// Material date picker values identify calendar dates at UTC midnight.
internal fun adDateFromPicker(value: Long): String =
    Instant.fromEpochMilliseconds(value).toString().substringBefore('T')

internal fun adDateToPicker(value: String?): Long {
    val date = value?.substringBefore('T')?.takeIf { it.isNotBlank() } ?: return 0L
    return try {
        Instant.parse("${date}T00:00:00Z").toEpochMilliseconds()
    } catch (_: IllegalArgumentException) {
        0L
    }
}

internal fun adDateRange(from: Long, to: Long): AdDateRange? {
    if (from == 0L && to == 0L) return null
    return AdDateRange(
        from = from.takeUnless { it == 0L }?.let(::adDateFromPicker),
        to = to.takeUnless { it == 0L }?.let(::adDateFromPicker),
    )
}

internal fun List<PortfolioImage>.canSaveAdPhotos(): Boolean =
    all { it.uploadingStatus == UploadingStatus.Success && it.id.isNotBlank() }

internal fun List<AdImageData>.orderedAdPhotos(photos: List<PortfolioImage>): List<AdImageData> {
    val savedByIndex = associateBy { it.index }
    return photos.mapNotNull { savedByIndex[it.index] }
}
