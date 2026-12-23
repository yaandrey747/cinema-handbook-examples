package ru.adev.cinema.handbook.home.data

import io.ktor.http.URLBuilder
import ru.adev.cinema.handbook.home.domain.models.HomeSearchQuery

/** Query keys shared by home/ads and home/profiles. */
internal object HomeQueryKeys {
    const val QUERY = "q"
    const val PROFESSION_ID = "professionId"
    const val CITY_ID = "cityId"
    const val EXPERIENCE = "experience"
    const val EMPLOYMENT_TYPE = "employmentType"
    const val EMPLOYMENT_STATUS = "employmentStatus"
    const val DATE_FROM = "dateFrom"
    const val DATE_TO = "dateTo"
    const val PRICE_MIN = "priceMin"
    const val PRICE_MAX = "priceMax"
    const val PAYMENT_PERIOD = "paymentPeriod"
}

/**
 * The exact repeated query representation is kept pure for tests and reused by both data
 * sources. Each list item becomes its own key instead of a comma-joined value.
 */
internal fun HomeSearchQuery.toQueryParameters(includeProfileFields: Boolean): List<Pair<String, String>> {
    val query = normalized()
    return buildList {
        query.q.takeIf(String::isNotEmpty)?.let { add(HomeQueryKeys.QUERY to it) }
        query.professionIds.forEach { add(HomeQueryKeys.PROFESSION_ID to it) }
        query.cityIds.forEach { add(HomeQueryKeys.CITY_ID to it) }
        query.experiences.forEach { add(HomeQueryKeys.EXPERIENCE to it.name) }
        if (includeProfileFields) {
            query.employmentStatuses.forEach { add(HomeQueryKeys.EMPLOYMENT_STATUS to it.name) }
        } else {
            query.employmentTypes.forEach { add(HomeQueryKeys.EMPLOYMENT_TYPE to it.name) }
            query.dateFrom?.let { add(HomeQueryKeys.DATE_FROM to it) }
            query.dateTo?.let { add(HomeQueryKeys.DATE_TO to it) }
            query.priceMin?.let { add(HomeQueryKeys.PRICE_MIN to it.toString()) }
            query.priceMax?.let { add(HomeQueryKeys.PRICE_MAX to it.toString()) }
            query.paymentPeriod?.let { add(HomeQueryKeys.PAYMENT_PERIOD to it.name) }
        }
    }
}

internal fun URLBuilder.appendHomeQuery(
    query: HomeSearchQuery,
    includeProfileFields: Boolean,
) {
    query.toQueryParameters(includeProfileFields).forEach { (key, value) -> parameters.append(key, value) }
}
