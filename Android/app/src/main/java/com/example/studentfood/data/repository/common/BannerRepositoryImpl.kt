package com.example.studentfood.data.repository.common

import com.example.studentfood.data.dto.DtoMapUtils
import com.example.studentfood.data.remote.api.BannerApiService
import com.example.studentfood.domain.model.common.Banner
import com.example.studentfood.domain.repository.common.BannerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BannerRepositoryImpl @Inject constructor(
    private val bannerApiService: BannerApiService
) : BannerRepository {

    override suspend fun getActiveBanners(): List<Banner> = withContext(Dispatchers.IO) {
        val res = bannerApiService.getActiveBanners().await()
        if (!res.isSuccess) {
            throw RuntimeException(res.message ?: "Không thể tải danh sách banner")
        }
        val rows = res.data.orEmpty()
        buildList {
            rows.filterNotNull().forEachIndexed { index, row ->
                val imageUrl = DtoMapUtils.str(row, "imageUrl")?.trim().orEmpty()
                if (imageUrl.isNotEmpty()) {
                    val id = DtoMapUtils.str(row, "bannerId") ?: (index + 1).toString()
                    add(
                        Banner(
                            id = id,
                            title = DtoMapUtils.str(row, "title"),
                            imageUrl = imageUrl,
                            actionTarget = DtoMapUtils.str(row, "actionTarget"),
                            sortOrder = DtoMapUtils.intVal(row, "sortOrder", 0)
                        )
                    )
                }
            }
        }
    }
}
