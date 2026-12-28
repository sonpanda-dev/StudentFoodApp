package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import android.graphics.Bitmap
import com.example.studentfood.core.media.image.MapBitmapUtils
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.student.nearby.NearbyMapHelpers
import java.util.Locale

/**
 * Helper tạo key + Bitmap Price-Pill đồng bộ 1:1 với Web MapLibre GL
 * để đăng ký vào MapLibre [org.maplibre.android.maps.Style].
 */
object NearbyClusterRenderer {

    data class PillIconSpec(
        val iconId: String,
        val bitmap: Bitmap
    )

    fun resolvePricePill(
        context: Context,
        place: Place?,
        isSelected: Boolean
    ): PillIconSpec {
        if (place == null) {
            val id = "sfood_pill_default_$isSelected"
            return PillIconSpec(
                iconId = id,
                bitmap = MapBitmapUtils.getPricePillBitmap(context, "Quán", isSelected, false, false)
            )
        }
        val avgPrice = NearbyMapHelpers.resolveEffectiveAveragePriceVnd(place)
        val priceLabel = NearbyMapHelpers.formatShortK(avgPrice)
        val ratingLabel = if (place.rating > 0f) {
            String.format(Locale.US, "%.1f★", place.rating)
        } else {
            ""
        }
        val label = priceLabel.ifBlank { ratingLabel.ifBlank { "Quán" } }
        val openEval = NearbyMapHelpers.evaluateReliableOpenStatus(place)
        val isVerifiedOpen = openEval.hasReliableHours && openEval.isVerifiedOpen
        val isStreet = place.isStreetSpot

        val iconId = "sfood_pill_${label}_${isSelected}_${isStreet}_${isVerifiedOpen}"
        val bitmap = MapBitmapUtils.getPricePillBitmap(
            context,
            label,
            isSelected,
            isStreet,
            isVerifiedOpen
        )
        return PillIconSpec(iconId = iconId, bitmap = bitmap)
    }
}
