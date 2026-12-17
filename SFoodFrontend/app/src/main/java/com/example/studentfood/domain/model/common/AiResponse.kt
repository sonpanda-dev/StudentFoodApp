package com.example.studentfood.domain.model.common

import com.example.studentfood.domain.model.place.AiPlaceRecommendation
import java.io.Serializable

/**
 * Domain model representing AI response
 * Can be either plain text or contain place recommendations
 */
class AiResponse(@JvmField val message: String?, @JvmField val recommendations: MutableList<AiPlaceRecommendation?>?) :
    Serializable {
    fun hasRecommendations(): Boolean {
        return recommendations != null && !recommendations.isEmpty()
    }

    companion object {
        @JvmStatic
        fun text(message: String?): AiResponse {
            return AiResponse(message, null)
        }

        @JvmStatic
        fun withRecommendations(
            message: String?,
            recommendations: MutableList<AiPlaceRecommendation?>?
        ): AiResponse {
            return AiResponse(message, recommendations)
        }
    }
}
