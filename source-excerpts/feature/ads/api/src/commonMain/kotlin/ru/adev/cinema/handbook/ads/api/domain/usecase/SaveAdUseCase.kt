package ru.adev.cinema.handbook.ads.api.domain.usecase

import ru.adev.cinema.handbook.domain.models.ads.AdData
import ru.adev.cinema.handbook.models.ResultResponse

interface SaveAdUseCase {
    suspend fun saveToServer(data: AdData): ResultResponse<String>
    suspend fun saveToDatabase(data: AdData): Result<Long>
}