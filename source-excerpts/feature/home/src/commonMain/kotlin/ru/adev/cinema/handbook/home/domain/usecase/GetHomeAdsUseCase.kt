package ru.adev.cinema.handbook.home.domain.usecase

import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.home.domain.repository.HomeRepository
import ru.adev.cinema.handbook.home.domain.models.HomeSearchQuery

internal class GetHomeAdsUseCase(
    private val repository: HomeRepository
) {
    fun get(adType: AdType, query: HomeSearchQuery = HomeSearchQuery()) = repository.getAdsPaging(adType, query)
}
