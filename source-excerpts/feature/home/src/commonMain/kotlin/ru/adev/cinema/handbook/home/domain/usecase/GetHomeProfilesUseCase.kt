package ru.adev.cinema.handbook.home.domain.usecase

import ru.adev.cinema.handbook.home.domain.repository.HomeRepository
import ru.adev.cinema.handbook.home.domain.models.HomeSearchQuery

internal class GetHomeProfilesUseCase(
    private val repository: HomeRepository
) {
    fun get(query: HomeSearchQuery = HomeSearchQuery()) = repository.getProfilesPaging(query)
}
