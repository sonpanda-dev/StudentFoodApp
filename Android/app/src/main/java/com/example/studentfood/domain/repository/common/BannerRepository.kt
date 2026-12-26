package com.example.studentfood.domain.repository.common

import com.example.studentfood.domain.model.common.Banner

interface BannerRepository {
    suspend fun getActiveBanners(): List<Banner>
}
