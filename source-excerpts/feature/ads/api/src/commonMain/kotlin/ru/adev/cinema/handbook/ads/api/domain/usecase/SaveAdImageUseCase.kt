package ru.adev.cinema.handbook.ads.api.domain.usecase

import io.github.vinceglb.filekit.PlatformFile
import ru.adev.cinema.handbook.ads.api.domain.models.AdUploadFile
import ru.adev.cinema.handbook.models.ResultResponse

interface SaveAdImageUseCase {
    suspend fun execute(index: Int, file: PlatformFile): ResultResponse<AdUploadFile>
}