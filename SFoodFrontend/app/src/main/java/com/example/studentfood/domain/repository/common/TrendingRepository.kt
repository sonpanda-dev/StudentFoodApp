package com.example.studentfood.domain.repository.common

import com.example.studentfood.domain.model.common.TrendingDish

interface TrendingRepository {
    suspend fun getTrendingDishes(universityId: String? = null, limit: Int = 10): List<TrendingDish>
}
