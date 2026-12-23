package ru.adev.cinema.handbook.home.domain.models

import kotlinx.datetime.LocalDate
import ru.adev.cinema.handbook.common.models.Employment
import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.enums.AdEmploymentType
import ru.adev.cinema.handbook.common.models.enums.AdPaymentPeriod

/** A result tab whose query has an independent applied and draft value. */
internal enum class HomeTab(
    val index: Int,
    val historyCategory: String,
) {
    VACANCY(index = 0, historyCategory = "VACANCY"),
    SERVICE(index = 1, historyCategory = "SERVICE"),
    PROFILES(index = 2, historyCategory = "PROFILES");

    companion object {
        fun fromIndex(index: Int): HomeTab = entries.firstOrNull { it.index == index } ?: VACANCY
    }
}

/**
 * Search and filter criteria sent to the home endpoints.
 *
 * IDs and enum values are kept in domain form until the data boundary. Lists are OR-ed by
 * the backend and different fields are AND-ed. Profile-only fields are ignored for ads and
 * vice versa by the corresponding datasource.
 */
internal data class HomeSearchQuery(
    val q: String = "",
    val professionIds: List<String> = emptyList(),
    val cityIds: List<String> = emptyList(),
    val experiences: List<Experience> = emptyList(),
    val employmentTypes: List<AdEmploymentType> = emptyList(),
    val employmentStatuses: List<Employment> = emptyList(),
    val dateFrom: String? = null,
    val dateTo: String? = null,
    val priceMin: Int? = null,
    val priceMax: Int? = null,
    val paymentPeriod: AdPaymentPeriod? = null,
) {
    fun normalized(): HomeSearchQuery = copy(
        q = q.normalizeSearchText().take(MAX_QUERY_LENGTH),
        professionIds = professionIds.normalizeIds(),
        cityIds = cityIds.normalizeIds(),
        experiences = experiences.filter { it != Experience.Empty }.distinct(),
        employmentTypes = employmentTypes.filter { it != AdEmploymentType.EMPTY }.distinct(),
        employmentStatuses = employmentStatuses.filter { it != Employment.Empty }.distinct(),
        dateFrom = dateFrom?.trim()?.takeIf(String::isNotEmpty),
        dateTo = dateTo?.trim()?.takeIf(String::isNotEmpty),
        paymentPeriod = paymentPeriod?.takeIf { it != AdPaymentPeriod.EMPTY },
    )

    fun isEmpty(): Boolean = normalized() == HomeSearchQuery()

    /** Text-only searches do not count as active filter criteria for the toolbar badge. */
    fun hasFilters(): Boolean = normalized().copy(q = "") != HomeSearchQuery()

    /** Keep invalid draft values available for field validation instead of silently changing them. */
    fun validationErrors(): Set<String> = buildSet {
        if (q.normalizeSearchText().length > MAX_QUERY_LENGTH) add("q_too_long")
        if (professionIds.size > MAX_LIST_LENGTH) add("too_many_professions")
        if (cityIds.size > MAX_LIST_LENGTH) add("too_many_cities")
        professionIds
            .asSequence()
            .map(String::trim)
            .filter(String::isNotEmpty)
            .filterNot(::isObjectId)
            .forEach { add("profession_id") }
        cityIds
            .asSequence()
            .map(String::trim)
            .filter(String::isNotEmpty)
            .filterNot(::isCityId)
            .forEach { add("city_id") }
        if (experiences.size > MAX_LIST_LENGTH) add("too_many_experiences")
        if (employmentTypes.size > MAX_LIST_LENGTH) add("too_many_employment_types")
        if (employmentStatuses.size > MAX_LIST_LENGTH) add("too_many_employment_statuses")
        if (priceMin != null && priceMin < 0) add("negative_price_min")
        if (priceMax != null && priceMax < 0) add("negative_price_max")
        if (priceMin != null && priceMax != null && priceMin > priceMax) add("price_range")
        if ((priceMin != null || priceMax != null) &&
            (paymentPeriod == null || paymentPeriod == AdPaymentPeriod.EMPTY)
        ) {
            add("payment_period_required")
        }

        val from = dateFrom?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val to = dateTo?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (dateFrom != null && from == null) add("date_from")
        if (dateTo != null && to == null) add("date_to")
        if (from != null && to != null && from > to) add("date_range")
    }

    companion object {
        const val MAX_QUERY_LENGTH = 200
        const val MAX_LIST_LENGTH = 20

        private fun isObjectId(value: String): Boolean =
            value.length == OBJECT_ID_LENGTH && value.all { it.isAsciiHexDigit() }

        private fun isCityId(value: String): Boolean =
            value.length in 1..CITY_ID_MAX_LENGTH && value.all {
                it.isAsciiAlphaNumeric() || it == '_' || it == '-'
            }

        private fun Char.isAsciiAlphaNumeric(): Boolean =
            this in '0'..'9' || this in 'a'..'z' || this in 'A'..'Z'

        private fun Char.isAsciiHexDigit(): Boolean =
            this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'

        private const val OBJECT_ID_LENGTH = 24
        private const val CITY_ID_MAX_LENGTH = 64
    }
}

internal fun String.normalizeSearchText(): String = buildString(length) {
    var pendingSpace = false
    for (char in this@normalizeSearchText) {
        if (char.isSearchWhitespace()) {
            if (isNotEmpty()) pendingSpace = true
        } else {
            if (pendingSpace) append(' ')
            append(char)
            pendingSpace = false
        }
    }
}

/** Clears filter fields while retaining the current search text in the draft. */
internal fun HomeSearchQuery.resetFiltersKeepingQuery(): HomeSearchQuery = copy(
    professionIds = emptyList(),
    cityIds = emptyList(),
    experiences = emptyList(),
    employmentTypes = emptyList(),
    employmentStatuses = emptyList(),
    dateFrom = null,
    dateTo = null,
    priceMin = null,
    priceMax = null,
    paymentPeriod = null,
)

private fun Char.isSearchWhitespace(): Boolean = isWhitespace() || when (this) {
    '\u00A0', '\u1680', '\u202F', '\u205F', '\u3000' -> true
    else -> this in '\u2000'..'\u200A'
}

private fun List<String>.normalizeIds(): List<String> = asSequence()
    .map(String::trim)
    .filter(String::isNotEmpty)
    .distinct()
    .toList()
