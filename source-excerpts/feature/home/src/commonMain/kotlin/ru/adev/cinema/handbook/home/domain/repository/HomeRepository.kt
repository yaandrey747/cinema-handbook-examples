package ru.adev.cinema.handbook.home.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.domain.models.ads.AdData
import ru.adev.cinema.handbook.domain.models.PublicProfile
import ru.adev.cinema.handbook.home.domain.models.HomeSearchQuery

internal interface HomeRepository {
    fun getAdsPaging(adType: AdType, query: HomeSearchQuery = HomeSearchQuery()): Flow<PagingData<AdData>>
    fun getProfilesPaging(query: HomeSearchQuery = HomeSearchQuery()): Flow<PagingData<PublicProfile>>
}
