package com.example.studentfood.data.repository.common

import com.example.studentfood.data.dto.DtoMapUtils
import com.example.studentfood.data.remote.api.TrendingApiService
import com.example.studentfood.domain.model.common.TrendingDish
import com.example.studentfood.domain.repository.common.TrendingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrendingRepositoryImpl @Inject constructor(
    private val trendingApiService: TrendingApiService
) : TrendingRepository {

    override suspend fun getTrendingDishes(universityId: String?, limit: Int): List<TrendingDish> =
        withContext(Dispatchers.IO) {
            val res = trendingApiService.getTrendingDishes(universityId, limit).await()
            if (!res.isSuccess || res.data == null) {
                return@withContext emptyList()
            }
            res.data.orEmpty().mapNotNull { row ->
                if (row == null) return@mapNotNull null
                val id = DtoMapUtils.str(row, "itemId")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val name = DtoMapUtils.str(row, "name")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                TrendingDish(
                    itemId = id,
                    name = name,
                    placeId = DtoMapUtils.strOrEmpty(row, "placeId"),
                    placeName = DtoMapUtils.strOrEmpty(row, "placeName"),
                    price = DtoMapUtils.dblVal(row, "price", 0.0),
                    imageUrl = DtoMapUtils.strOrEmpty(row, "imageUrl").trim(),
                    mentionCount = DtoMapUtils.intVal(row, "mentionCount", 0)
                )
            }
        }
}
