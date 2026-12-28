package com.example.studentfood.feature.student.nearby

import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.place.place_detail.PlaceOpenStatus
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

data class NearbyRadiusOption(
    val km: Double,
    val label: String,
    val cameraZoom: Float
)

data class NearbyBudgetOption(
    val id: String,
    val label: String,
    val shortLabel: String,
    val minPriceVnd: Int? = null,
    val maxPriceVnd: Int? = null
)

data class ReliableOpenStatusUi(
    val hasReliableHours: Boolean,
    val isVerifiedOpen: Boolean,
    val statusType: PlaceOpenStatus.Type,
    val label: String,
    val hoursText: String?
)

data class NearbyFeaturedDishUi(
    val itemId: String,
    val name: String,
    val priceVnd: Long?,
    val photoUrl: String?,
    val isSignature: Boolean = false,
    val recommendCount: Int = 0
)

data class NearbyReviewSnippetUi(
    val reviewId: String,
    val authorName: String,
    val authorUniversity: String? = null,
    val rating: Float,
    val spentAmountVnd: Long? = null,
    val portionRating: Float? = null,
    val diningMode: String? = null,
    val content: String,
    val photoUrl: String? = null,
    val isVerifiedCheckin: Boolean = false
)

data class NearbyPlacePreviewUi(
    val placeId: String,
    val avgPriceVnd: Long? = null,
    val avgSpentFromReviewsVnd: Long? = null,
    val featuredDishes: List<NearbyFeaturedDishUi> = emptyList(),
    val foodPhotos: List<String> = emptyList(),
    val recentReviews: List<NearbyReviewSnippetUi> = emptyList()
)

object NearbyMapHelpers {

    val RADIUS_OPTIONS: List<NearbyRadiusOption> = listOf(
        NearbyRadiusOption(0.5, "500m", 16.0f),
        NearbyRadiusOption(1.0, "1km", 15.0f),
        NearbyRadiusOption(2.0, "2km", 14.2f),
        NearbyRadiusOption(3.0, "3km", 13.6f),
        NearbyRadiusOption(5.0, "5km", 12.8f)
    )

    val BUDGET_OPTIONS: List<NearbyBudgetOption> = listOf(
        NearbyBudgetOption("ALL", "Mọi mức giá", "Tất cả", null, null),
        NearbyBudgetOption("UNDER_20K", "Dưới 20K", "< 20K", 0, 20_000),
        NearbyBudgetOption("20_35K", "20K – 35K", "20–35K", 20_000, 35_000),
        NearbyBudgetOption("35_50K", "35K – 50K", "35–50K", 35_000, 50_000),
        NearbyBudgetOption("OVER_50K", "Trên 50K", "> 50K", 50_000, null)
    )

    fun cameraZoomForRadius(radiusKm: Double): Float {
        return RADIUS_OPTIONS.minByOrNull { kotlin.math.abs(it.km - radiusKm) }?.cameraZoom ?: 14.5f
    }

    /**
     * Đánh giá trạng thái mở cửa trung thực:
     * CHỈ trả về hasReliableHours = true khi có dữ liệu giờ hoạt động rõ ràng hoặc liveStatus cộng đồng.
     * Nếu quán chưa rõ giờ mở (PlaceOpenStatus.Type.UNKNOWN), tuyệt đối không xếp vào "Đang mở".
     */
    fun evaluateReliableOpenStatus(place: Place): ReliableOpenStatusUi {
        val status = PlaceOpenStatus.fromPlace(place)
        val hoursText = when {
            place.is24h -> "Mở cửa 24/7"
            !place.openTime.isNullOrBlank() && !place.closeTime.isNullOrBlank() ->
                "${place.openTime} – ${place.closeTime}"
            !place.openingHours.isNullOrBlank() -> place.openingHours?.trim()
            else -> null
        }

        val hasReliable = status.type != PlaceOpenStatus.Type.UNKNOWN
        val isVerifiedOpen = status.type == PlaceOpenStatus.Type.OPEN ||
            status.type == PlaceOpenStatus.Type.CLOSING_SOON ||
            status.type == PlaceOpenStatus.Type.CLOSING_IN_MINUTES
        val label = if (status.type == PlaceOpenStatus.Type.UNKNOWN) {
            "Chưa rõ giờ mở"
        } else {
            status.label
        }

        return ReliableOpenStatusUi(
            hasReliableHours = hasReliable,
            isVerifiedOpen = hasReliable && isVerifiedOpen,
            statusType = status.type,
            label = label,
            hoursText = hoursText
        )
    }

    fun resolveEffectiveAveragePriceVnd(place: Place): Long? {
        val min = place.minPrice.takeIf { it > 0f }?.roundToLong()
        val max = place.maxPrice.takeIf { it > 0f }?.roundToLong()
        return when {
            min != null && max != null -> (min + max) / 2L
            min != null -> min
            max != null -> max
            else -> null
        }
    }

    fun matchesBudgetOption(place: Place, budgetOptionId: String): Boolean {
        if (budgetOptionId.isBlank() || budgetOptionId == "ALL") return true
        val option = BUDGET_OPTIONS.firstOrNull { it.id == budgetOptionId } ?: return true
        val avg = resolveEffectiveAveragePriceVnd(place) ?: return false
        val min = place.minPrice.takeIf { it > 0f }?.roundToLong() ?: avg
        val max = place.maxPrice.takeIf { it > 0f }?.roundToLong() ?: avg

        val optMin = option.minPriceVnd?.toLong()
        val optMax = option.maxPriceVnd?.toLong()
        return when {
            optMin != null && optMax != null ->
                (avg in optMin..optMax) || (min <= optMax && max >= optMin)
            optMax != null -> avg <= optMax || min <= optMax
            optMin != null -> avg >= optMin || max >= optMin
            else -> true
        }
    }

    fun formatVnd(amount: Long?): String {
        if (amount == null || amount <= 0L) return "Đang cập nhật"
        val nf = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return "${nf.format(amount)}đ"
    }

    fun formatShortK(amount: Long?): String {
        if (amount == null || amount <= 0L) return ""
        return if (amount >= 1000L) "${(amount + 500L) / 1000L}K" else "${amount}đ"
    }

    fun diningModeLabel(mode: String?): String? = when (mode?.uppercase(Locale.ROOT)) {
        "DINE_IN" -> "Ăn tại quán"
        "TAKEAWAY" -> "Mang về"
        "DELIVERY" -> "Giao hàng"
        else -> null
    }
}
