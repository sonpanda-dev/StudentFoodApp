package com.example.studentfood.feature.home.compare

import androidx.compose.runtime.Immutable
import com.example.studentfood.data.dto.DtoMapUtils
import com.example.studentfood.feature.place.place_detail.review.ReviewStructuredMeta
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class DishCompareSort(val apiValue: String, val label: String) {
    VALUE("value", "Đáng tiền nhất"),
    PRICE_ASC("price_asc", "Giá thấp nhất"),
    PORTION_DESC("portion_desc", "Khẩu phần lớn"),
    DISTANCE("distance", "Gần nhất"),
    FRESHNESS("freshness", "Mới cập nhật")
}

@Immutable
data class DishComparisonItemUi(
    val placeId: String,
    val placeName: String,
    val placeAddress: String?,
    val placeCoverUrl: String?,
    val isOpenNow: Boolean,
    val distanceKm: Double?,
    val dishId: String?,
    val matchedDishName: String,
    val dishImageUrl: String?,
    val recordedPrice: Long,
    val priceSource: String,
    val priceSourceLabel: String,
    val priceUpdatedAtMs: Long,
    val priceFreshness: String,
    val priceDiffPercent: Int,
    val isLowestRecorded: Boolean,
    val avgPortionRating: Float?,
    val portionTier: String,
    val portionLabel: String,
    val portionReviewCount: Int,
    val avgTasteRating: Float?,
    val avgPriceRating: Float?,
    val placeRating: Float?,
    val totalReviews: Int,
    val valueForMoneyScore: Int,
    val valueTier: String,
    val valueLabel: String,
    val valueBreakdownNote: String
)

@Immutable
data class DishComparisonSummaryUi(
    val query: String,
    val sampleCount: Int,
    val averagePrice: Long?,
    val lowestRecordedPrice: Long?,
    val lowestRecordedPlaceId: String?,
    val lowestRecordedPlaceName: String?,
    val lowestRecordedUpdatedAtMs: Long?,
    val highestRecordedPrice: Long?,
    val latestPriceUpdatedAtMs: Long?,
    val placesWithPortionReviews: Int,
    val dominantPortionLabel: String,
    val bestValuePlaceId: String?,
    val bestValuePlaceName: String?,
    val bestValueScore: Int?,
    val hasSufficientDataForLowestClaim: Boolean,
    val dataConfidenceNote: String,
    val items: List<DishComparisonItemUi>
)

@Immutable
data class DishComparisonUiState(
    val query: String = "Bánh mì",
    val inputQuery: String = "Bánh mì",
    val radiusKm: Double? = null,
    val sortOption: DishCompareSort = DishCompareSort.VALUE,
    val isLoading: Boolean = true,
    val summary: DishComparisonSummaryUi? = null,
    val pinnedPlaceIds: List<String> = emptyList(),
    val areaLabel: String = "Quanh khu vực"
)

object DishComparisonLogic {

    const val MIN_SAMPLE_FOR_LOWEST_CLAIM = 3

    val POPULAR_DISHES = listOf(
        "Cơm gà",
        "Bánh mì",
        "Xôi",
        "Bún bò",
        "Phở",
        "Cơm tấm",
        "Bún đậu",
        "Trà sữa",
        "Bánh tráng",
        "Nem chua rán"
    )

    val RADIUS_OPTIONS: List<Pair<Double?, String>> = listOf(
        null to "Toàn khu vực",
        1.0 to "≤ 1km",
        3.0 to "≤ 3km",
        5.0 to "≤ 5km"
    )

    fun normalizeVietnamese(input: String?): String {
        if (input.isNullOrBlank()) return ""
        val lower = input.lowercase(Locale.ROOT).replace('đ', 'd')
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun matchesDishQuery(haystack: String, query: String): Boolean {
        val normHay = normalizeVietnamese(haystack)
        val normQuery = normalizeVietnamese(query)
        if (normQuery.isBlank()) return true
        if (normHay.isBlank()) return false
        if (normHay.contains(normQuery)) return true
        val tokens = normQuery.split(" ").filter { it.length >= 2 }
        if (tokens.isEmpty()) return false
        return tokens.all { normHay.contains(it) }
    }

    fun formatDistance(distanceKm: Double?): String? {
        if (distanceKm == null || distanceKm.isNaN()) return null
        return if (distanceKm < 1.0) {
            "${(distanceKm * 1000.0).roundToInt().coerceAtLeast(50)}m"
        } else {
            String.format(Locale.US, "%.1fkm", distanceKm)
        }
    }

    fun formatPriceUpdated(timestampMs: Long?): String {
        if (timestampMs == null || timestampMs <= 0L) return "Chưa rõ ngày cập nhật"
        val diffDays = ((System.currentTimeMillis() - timestampMs) / 86_400_000L).coerceAtLeast(0L)
        return when {
            diffDays == 0L -> "Cập nhật hôm nay"
            diffDays == 1L -> "Cập nhật hôm qua"
            diffDays <= 7L -> "Cập nhật $diffDays ngày trước"
            else -> "Cập nhật ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestampMs))}"
        }
    }

    fun resolveFreshness(timestampMs: Long?): String {
        if (timestampMs == null || timestampMs <= 0L) return "NEEDS_UPDATE"
        val diffDays = (System.currentTimeMillis() - timestampMs) / 86_400_000L
        return when {
            diffDays <= 14L -> "FRESH"
            diffDays <= 60L -> "RECENT"
            else -> "NEEDS_UPDATE"
        }
    }

    fun freshnessLabel(freshness: String): String = when (freshness) {
        "FRESH" -> "Mới cập nhật"
        "RECENT" -> "Gần đây"
        else -> "Cần cập nhật giá"
    }

    fun classifyPortion(avgPortion: Float?, count: Int): Pair<String, String> {
        if (avgPortion == null || count <= 0) return "UNRATED" to "Chưa đủ đánh giá khẩu phần"
        return when {
            avgPortion >= 4.3f -> "LARGE" to "Khẩu phần lớn"
            avgPortion >= 3.3f -> "MEDIUM" to "Khẩu phần vừa"
            else -> "SMALL" to "Khẩu phần ít"
        }
    }

    data class ValueCalc(val score: Int, val tier: String, val label: String, val note: String)

    fun computeValueForMoney(
        price: Long,
        avgPrice: Long,
        avgPortion: Float?,
        avgTaste: Float?,
        avgPriceRating: Float?,
        placeRating: Float?,
        diffPct: Int,
        portionLabel: String
    ): ValueCalc {
        val ratio = if (avgPrice > 0L) price.toDouble() / avgPrice.toDouble() else 1.0
        val priceComp = (28.0 + (1.0 - ratio) * 40.0).coerceIn(8.0, 40.0)
        val portionComp = ((avgPortion ?: 3.5f) / 5.0) * 25.0
        val qualityBase = avgTaste ?: placeRating?.takeIf { it > 0f } ?: 4.0f
        val qualityComp = (qualityBase / 5.0) * 25.0
        val fairnessBase = avgPriceRating ?: if (ratio <= 1.0) 4.2f else 3.6f
        val fairnessComp = (fairnessBase / 5.0) * 10.0

        val score = (priceComp + portionComp + qualityComp + fairnessComp)
            .roundToInt()
            .coerceIn(10, 99)

        val (tier, label) = when {
            score >= 80 -> "EXCELLENT" to "Rất đáng tiền"
            score >= 68 -> "GOOD" to "Đáng tiền"
            score >= 55 -> "FAIR" to "Hợp lý"
            else -> "LOW" to "Cân nhắc"
        }

        val notes = ArrayList<String>()
        when {
            diffPct <= -5 -> notes.add("rẻ hơn ${abs(diffPct)}% so với TB")
            diffPct >= 8 -> notes.add("cao hơn $diffPct% so với TB")
            else -> notes.add("sát mức giá TB")
        }
        if (avgPortion != null) {
            notes.add("${portionLabel.lowercase(Locale.getDefault())} (${ReviewStructuredMeta.formatScore(avgPortion)}/5)")
        }
        notes.add("đánh giá ${ReviewStructuredMeta.formatScore(qualityBase)}★")
        return ValueCalc(score, tier, label, notes.joinToString(" · "))
    }

    fun sortItems(items: List<DishComparisonItemUi>, sort: DishCompareSort): List<DishComparisonItemUi> {
        return when (sort) {
            DishCompareSort.PRICE_ASC -> items.sortedWith(
                compareBy<DishComparisonItemUi> { it.recordedPrice }
                    .thenByDescending { it.valueForMoneyScore }
            )
            DishCompareSort.PORTION_DESC -> items.sortedWith(
                compareByDescending<DishComparisonItemUi> { it.avgPortionRating ?: 0f }
                    .thenByDescending { it.valueForMoneyScore }
            )
            DishCompareSort.DISTANCE -> items.sortedBy { it.distanceKm ?: 999.0 }
            DishCompareSort.FRESHNESS -> items.sortedByDescending { it.priceUpdatedAtMs }
            DishCompareSort.VALUE -> items.sortedWith(
                compareByDescending<DishComparisonItemUi> { it.valueForMoneyScore }
                    .thenBy { it.recordedPrice }
            )
        }
    }

    fun parseInstantMs(raw: String?): Long {
        if (raw.isNullOrBlank()) return System.currentTimeMillis()
        return try {
            Instant.parse(raw).toEpochMilli()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return 6371.0 * c
    }

    @Suppress("UNCHECKED_CAST")
    fun fromApiDto(dto: Map<String, Any?>): DishComparisonSummaryUi {
        val rawItems = dto["items"] as? List<Map<String, Any?>> ?: emptyList()
        val mappedItems = rawItems.mapNotNull { row ->
            val placeId = DtoMapUtils.str(row, "placeId") ?: return@mapNotNull null
            val recordedPrice = DtoMapUtils.dblObj(row, "recordedPrice")?.toLong() ?: return@mapNotNull null
            val updatedAtMs = parseInstantMs(DtoMapUtils.str(row, "priceUpdatedAt"))
            DishComparisonItemUi(
                placeId = placeId,
                placeName = DtoMapUtils.str(row, "placeName") ?: "Quán sinh viên",
                placeAddress = DtoMapUtils.str(row, "placeAddress"),
                placeCoverUrl = DtoMapUtils.str(row, "placeCoverUrl"),
                isOpenNow = DtoMapUtils.boolVal(row, "isOpenNow", true),
                distanceKm = DtoMapUtils.dblObj(row, "distanceKm"),
                dishId = DtoMapUtils.str(row, "dishId"),
                matchedDishName = DtoMapUtils.str(row, "matchedDishName") ?: "",
                dishImageUrl = DtoMapUtils.str(row, "dishImageUrl"),
                recordedPrice = recordedPrice,
                priceSource = DtoMapUtils.str(row, "priceSource") ?: "PLACE_RANGE",
                priceSourceLabel = DtoMapUtils.str(row, "priceSourceLabel") ?: "Mức giá quán",
                priceUpdatedAtMs = updatedAtMs,
                priceFreshness = DtoMapUtils.str(row, "priceFreshness") ?: resolveFreshness(updatedAtMs),
                priceDiffPercent = DtoMapUtils.intVal(row, "priceDiffPercent", 0),
                isLowestRecorded = DtoMapUtils.boolVal(row, "isLowestRecorded", false),
                avgPortionRating = DtoMapUtils.dblObj(row, "avgPortionRating")?.toFloat(),
                portionTier = DtoMapUtils.str(row, "portionTier") ?: "UNRATED",
                portionLabel = DtoMapUtils.str(row, "portionLabel") ?: "Chưa đủ đánh giá khẩu phần",
                portionReviewCount = DtoMapUtils.intVal(row, "portionReviewCount", 0),
                avgTasteRating = DtoMapUtils.dblObj(row, "avgTasteRating")?.toFloat(),
                avgPriceRating = DtoMapUtils.dblObj(row, "avgPriceRating")?.toFloat(),
                placeRating = DtoMapUtils.dblObj(row, "placeRating")?.toFloat(),
                totalReviews = DtoMapUtils.intVal(row, "totalReviews", 0),
                valueForMoneyScore = DtoMapUtils.intVal(row, "valueForMoneyScore", 60),
                valueTier = DtoMapUtils.str(row, "valueTier") ?: "GOOD",
                valueLabel = DtoMapUtils.str(row, "valueLabel") ?: "Đáng tiền",
                valueBreakdownNote = DtoMapUtils.str(row, "valueBreakdownNote") ?: ""
            )
        }

        return DishComparisonSummaryUi(
            query = DtoMapUtils.str(dto, "query") ?: "",
            sampleCount = DtoMapUtils.intVal(dto, "sampleCount", mappedItems.size),
            averagePrice = DtoMapUtils.dblObj(dto, "averagePrice")?.toLong(),
            lowestRecordedPrice = DtoMapUtils.dblObj(dto, "lowestRecordedPrice")?.toLong(),
            lowestRecordedPlaceId = DtoMapUtils.str(dto, "lowestRecordedPlaceId"),
            lowestRecordedPlaceName = DtoMapUtils.str(dto, "lowestRecordedPlaceName"),
            lowestRecordedUpdatedAtMs = DtoMapUtils.str(dto, "lowestRecordedUpdatedAt")?.let { parseInstantMs(it) },
            highestRecordedPrice = DtoMapUtils.dblObj(dto, "highestRecordedPrice")?.toLong(),
            latestPriceUpdatedAtMs = DtoMapUtils.str(dto, "latestPriceUpdatedAt")?.let { parseInstantMs(it) },
            placesWithPortionReviews = DtoMapUtils.intVal(dto, "placesWithPortionReviews", 0),
            dominantPortionLabel = DtoMapUtils.str(dto, "dominantPortionLabel") ?: "Chưa đủ đánh giá khẩu phần",
            bestValuePlaceId = DtoMapUtils.str(dto, "bestValuePlaceId"),
            bestValuePlaceName = DtoMapUtils.str(dto, "bestValuePlaceName"),
            bestValueScore = DtoMapUtils.intObj(dto, "bestValueScore"),
            hasSufficientDataForLowestClaim = DtoMapUtils.boolVal(dto, "hasSufficientDataForLowestClaim", false),
            dataConfidenceNote = DtoMapUtils.str(dto, "dataConfidenceNote") ?: "",
            items = mappedItems
        )
    }
}
