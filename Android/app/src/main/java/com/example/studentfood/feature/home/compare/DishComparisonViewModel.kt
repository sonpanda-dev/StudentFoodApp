package com.example.studentfood.feature.home.compare

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.dto.DtoMapUtils
import com.example.studentfood.data.remote.api.CompareApiService
import com.example.studentfood.data.remote.api.MenuApiService
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.roundToLong

@HiltViewModel
class DishComparisonViewModel @Inject constructor(
    private val compareApiService: CompareApiService,
    private val placeRepository: PlaceRepository,
    private val reviewRepository: ReviewRepository,
    private val menuApiService: MenuApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(DishComparisonUiState())
    val uiState: StateFlow<DishComparisonUiState> = _uiState.asStateFlow()

    private var lastLat: Double? = null
    private var lastLng: Double? = null

    fun initialize(initialQuery: String?, userLat: Double?, userLng: Double?, areaLabel: String?) {
        val clean = initialQuery?.trim()?.takeIf { it.isNotEmpty() } ?: "Bánh mì"
        lastLat = userLat?.takeIf { it != 0.0 }
        lastLng = userLng?.takeIf { it != 0.0 }
        _uiState.update {
            it.copy(
                query = clean,
                inputQuery = clean,
                areaLabel = areaLabel?.takeIf { lbl -> lbl.isNotBlank() } ?: "Quanh khu vực"
            )
        }
        loadComparison()
    }

    fun onInputChange(value: String) {
        _uiState.update { it.copy(inputQuery = value) }
    }

    fun submitQuery(query: String) {
        val clean = query.trim().ifEmpty { return }
        _uiState.update { it.copy(query = clean, inputQuery = clean, pinnedPlaceIds = emptyList()) }
        loadComparison()
    }

    fun selectRadius(radiusKm: Double?) {
        _uiState.update { it.copy(radiusKm = radiusKm, pinnedPlaceIds = emptyList()) }
        loadComparison()
    }

    fun selectSort(sort: DishCompareSort) {
        _uiState.update { state ->
            val reSorted = state.summary?.let { sum ->
                sum.copy(items = DishComparisonLogic.sortItems(sum.items, sort))
            }
            state.copy(sortOption = sort, summary = reSorted)
        }
    }

    fun togglePinPlace(placeId: String) {
        _uiState.update { state ->
            val current = state.pinnedPlaceIds
            val next = when {
                current.contains(placeId) -> current - placeId
                current.size >= 3 -> current.drop(1) + placeId
                else -> current + placeId
            }
            state.copy(pinnedPlaceIds = next)
        }
    }

    fun pinTopThree() {
        val topIds = _uiState.value.summary?.items?.take(3)?.map { it.placeId }.orEmpty()
        _uiState.update { it.copy(pinnedPlaceIds = topIds) }
    }

    fun clearPins() {
        _uiState.update { it.copy(pinnedPlaceIds = emptyList()) }
    }

    fun loadComparison() {
        val state = _uiState.value
        val query = state.query.trim().ifEmpty { "Bánh mì" }
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val remoteSummary = withContext(Dispatchers.IO) {
                    try {
                        val res = compareApiService.compareDishes(
                            query,
                            lastLat,
                            lastLng,
                            state.radiusKm,
                            null,
                            state.sortOption.apiValue
                        ).await()
                        val data = res?.getData()
                        if (res != null && res.isSuccess() && data != null) {
                            DishComparisonLogic.fromApiDto(data)
                        } else {
                            null
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (err: Exception) {
                        Log.d(TAG, "Compare API unavailable, using live hybrid aggregation: ${err.message}")
                        null
                    }
                }

                val finalSummary = remoteSummary ?: withContext(Dispatchers.IO) {
                    buildHybridFallbackComparison(
                        query = query,
                        userLat = lastLat,
                        userLng = lastLng,
                        radiusKm = state.radiusKm,
                        sort = state.sortOption
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        summary = finalSummary.copy(
                            items = DishComparisonLogic.sortItems(finalSummary.items, it.sortOption)
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.w(TAG, "loadComparison error: ${err.message}")
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun buildHybridFallbackComparison(
        query: String,
        userLat: Double?,
        userLng: Double?,
        radiusKm: Double?,
        sort: DishCompareSort
    ): DishComparisonSummaryUi {
        val searchPlaces = runCatching { placeRepository.search(query, 30, 0).await() }
            .getOrDefault(emptyList())
        val activePlaces = runCatching { placeRepository.getActiveApproved(60, 0).await() }
            .getOrDefault(emptyList())

        val placeMap = LinkedHashMap<String, Place>()
        (searchPlaces + activePlaces).forEach { p ->
            val pid = p?.placeId ?: return@forEach
            placeMap.putIfAbsent(pid, p)
        }

        val inRadius = placeMap.values.filter { p ->
            if (radiusKm != null && userLat != null && userLng != null && p.lat != null && p.lon != null) {
                val distKm = DishComparisonLogic.haversineKm(userLat, userLng, p.lat!!, p.lon!!)
                distKm <= radiusKm
            } else {
                true
            }
        }

        val directMatched = inRadius.filter { p ->
            val hay = listOfNotNull(
                p.name,
                p.cuisine,
                p.description,
                p.landmarkHint,
                p.categoryNames?.filterNotNull()?.joinToString(" ")
            ).joinToString(" ")
            DishComparisonLogic.matchesDishQuery(hay, query)
        }

        val inspectPool = (directMatched + inRadius.filter { p ->
            directMatched.none { it.placeId == p.placeId }
        }).take(16)

        data class RawEntry(
            val place: Place,
            val dishId: String?,
            val matchedDishName: String,
            val dishImageUrl: String?,
            val recordedPrice: Long,
            val priceSource: String,
            val priceSourceLabel: String,
            val priceUpdatedAtMs: Long,
            val distanceKm: Double?,
            val avgPortion: Float?,
            val portionCount: Int,
            val avgTaste: Float?,
            val avgPriceRating: Float?
        )

        val entries = ArrayList<RawEntry>()
        for (place in inspectPool) {
            val placeId = place.placeId ?: continue
            val menuData = runCatching {
                menuApiService.getRestaurantMenu(placeId, false).await()?.getData()
            }.getOrNull()
            val reviews = runCatching {
                reviewRepository.getByTarget(placeId, "PLACE").await()
            }.getOrDefault(emptyList())

            // Extract matched menu item if available
            var bestMenuDishName: String? = null
            var bestMenuPrice: Long? = null
            var bestMenuImage: String? = null
            var bestMenuId: String? = null

            if (menuData != null) {
                val allItems = ArrayList<Map<String, Any?>>()
                val cats = menuData["categories"] as? List<Map<String, Any?>>
                cats?.forEach { cat ->
                    val items = cat["items"] as? List<Map<String, Any?>>
                    if (items != null) allItems.addAll(items)
                }
                val uncat = menuData["uncategorizedItems"] as? List<Map<String, Any?>>
                if (uncat != null) allItems.addAll(uncat)

                for (row in allItems) {
                    val name = DtoMapUtils.str(row, "name") ?: continue
                    val desc = DtoMapUtils.str(row, "description").orEmpty()
                    val price = DtoMapUtils.dblObj(row, "price")?.roundToLong() ?: continue
                    if (price <= 0L) continue
                    if (DishComparisonLogic.matchesDishQuery("$name $desc", query)) {
                        if (bestMenuPrice == null || price < bestMenuPrice) {
                            bestMenuPrice = price
                            bestMenuDishName = name
                            bestMenuImage = DtoMapUtils.str(row, "imageUrl")
                            bestMenuId = DtoMapUtils.str(row, "itemId")
                        }
                    }
                }
            }

            // Aggregate portion/taste/price from reviews + latest student spent price for matching dish
            val portionVals = reviews.mapNotNull { it.portionRating }.filter { it > 0f }
            val tasteVals = reviews.mapNotNull { it.tasteRating }.filter { it > 0f }
            val priceVals = reviews.mapNotNull { it.priceRating }.filter { it > 0f }

            val latestRevForDish = reviews
                .filter { rev ->
                    val spent = rev.spentAmount ?: 0L
                    spent >= 5000L && (
                        rev.orderedItems.orEmpty().any { DishComparisonLogic.matchesDishQuery(it, query) } ||
                            DishComparisonLogic.matchesDishQuery("${rev.title.orEmpty()} ${rev.getReviewText().orEmpty()}", query)
                        )
                }
                .maxByOrNull { it.timestamp }

            val isDirect = directMatched.any { it.placeId == placeId }
            if (bestMenuPrice == null && latestRevForDish == null && !isDirect) continue

            val coverUrl = place.images?.firstOrNull()?.getImageValue()
            var finalPrice = bestMenuPrice
            var source = "PLACE_RANGE"
            var sourceLabel = "Mức giá tham khảo quán"
            var dishName = bestMenuDishName ?: "$query · ${place.name.orEmpty()}"
            var updatedMs = place.updatedAt.takeIf { it > 0L } ?: System.currentTimeMillis()

            if (bestMenuPrice != null) {
                source = "MENU_ITEM"
                sourceLabel = "Thực đơn quán"
            }

            if (latestRevForDish?.spentAmount != null && (finalPrice == null || source == "PLACE_RANGE")) {
                finalPrice = latestRevForDish.spentAmount
                source = "STUDENT_REVIEW"
                sourceLabel = "Review thực tế SV"
                updatedMs = latestRevForDish.timestamp.takeIf { it > 0L } ?: updatedMs
                val matchedDish = latestRevForDish.orderedItems.orEmpty()
                    .firstOrNull { DishComparisonLogic.matchesDishQuery(it, query) }
                if (!matchedDish.isNullOrBlank()) dishName = matchedDish
            }

            if (finalPrice == null) {
                finalPrice = resolvePlaceRepresentativePrice(place)
            }
            if (finalPrice == null || finalPrice <= 0L) continue

            val distKm = if (userLat != null && userLng != null && place.lat != null && place.lon != null) {
                DishComparisonLogic.haversineKm(userLat, userLng, place.lat!!, place.lon!!)
            } else {
                null
            }

            entries.add(
                RawEntry(
                    place = place,
                    dishId = bestMenuId,
                    matchedDishName = dishName,
                    dishImageUrl = bestMenuImage ?: coverUrl,
                    recordedPrice = finalPrice,
                    priceSource = source,
                    priceSourceLabel = sourceLabel,
                    priceUpdatedAtMs = updatedMs,
                    distanceKm = distKm,
                    avgPortion = if (portionVals.isNotEmpty()) portionVals.average().toFloat() else null,
                    portionCount = portionVals.size,
                    avgTaste = if (tasteVals.isNotEmpty()) tasteVals.average().toFloat() else null,
                    avgPriceRating = if (priceVals.isNotEmpty()) priceVals.average().toFloat() else null
                )
            )
        }

        val sampleCount = entries.size
        if (sampleCount == 0) {
            return DishComparisonSummaryUi(
                query = query,
                sampleCount = 0,
                averagePrice = null,
                lowestRecordedPrice = null,
                lowestRecordedPlaceId = null,
                lowestRecordedPlaceName = null,
                lowestRecordedUpdatedAtMs = null,
                highestRecordedPrice = null,
                latestPriceUpdatedAtMs = null,
                placesWithPortionReviews = 0,
                dominantPortionLabel = "Chưa đủ đánh giá khẩu phần",
                bestValuePlaceId = null,
                bestValuePlaceName = null,
                bestValueScore = null,
                hasSufficientDataForLowestClaim = false,
                dataConfidenceNote = "Chưa ghi nhận quán nào bán món \"$query\" trong phạm vi đã chọn. Hãy thử món phổ biến khác hoặc mở rộng bán kính.",
                items = emptyList()
            )
        }

        val avgPrice = (entries.sumOf { it.recordedPrice }.toDouble() / sampleCount).roundToLong()
        val lowest = entries.minBy { it.recordedPrice }
        val highest = entries.maxBy { it.recordedPrice }
        val latestMs = entries.maxOf { it.priceUpdatedAtMs }
        val hasSufficient = sampleCount >= DishComparisonLogic.MIN_SAMPLE_FOR_LOWEST_CLAIM

        var placesWithPortion = 0
        val portionFreq = HashMap<String, Int>()

        val uiItems = entries.map { e ->
            val diffPct = if (avgPrice > 0L) {
                (((e.recordedPrice - avgPrice).toDouble() / avgPrice.toDouble()) * 100.0).toInt()
            } else {
                0
            }
            val (pTier, pLabel) = DishComparisonLogic.classifyPortion(e.avgPortion, e.portionCount)
            if (pTier != "UNRATED") {
                placesWithPortion++
                portionFreq[pLabel] = (portionFreq[pLabel] ?: 0) + 1
            }

            val valCalc = DishComparisonLogic.computeValueForMoney(
                price = e.recordedPrice,
                avgPrice = avgPrice,
                avgPortion = e.avgPortion,
                avgTaste = e.avgTaste,
                avgPriceRating = e.avgPriceRating,
                placeRating = e.place.rating,
                diffPct = diffPct,
                portionLabel = pLabel
            )

            DishComparisonItemUi(
                placeId = e.place.placeId.orEmpty(),
                placeName = e.place.name.orEmpty(),
                placeAddress = e.place.address,
                placeCoverUrl = e.place.images?.firstOrNull()?.getImageValue(),
                isOpenNow = e.place.isActive,
                distanceKm = e.distanceKm,
                dishId = e.dishId,
                matchedDishName = e.matchedDishName,
                dishImageUrl = e.dishImageUrl,
                recordedPrice = e.recordedPrice,
                priceSource = e.priceSource,
                priceSourceLabel = e.priceSourceLabel,
                priceUpdatedAtMs = e.priceUpdatedAtMs,
                priceFreshness = DishComparisonLogic.resolveFreshness(e.priceUpdatedAtMs),
                priceDiffPercent = diffPct,
                isLowestRecorded = hasSufficient && e.recordedPrice == lowest.recordedPrice,
                avgPortionRating = e.avgPortion,
                portionTier = pTier,
                portionLabel = pLabel,
                portionReviewCount = e.portionCount,
                avgTasteRating = e.avgTaste,
                avgPriceRating = e.avgPriceRating,
                placeRating = e.place.rating,
                totalReviews = e.place.totalReviews,
                valueForMoneyScore = valCalc.score,
                valueTier = valCalc.tier,
                valueLabel = valCalc.label,
                valueBreakdownNote = valCalc.note
            )
        }

        val sorted = DishComparisonLogic.sortItems(uiItems, sort)
        val bestValue = sorted.maxByOrNull { it.valueForMoneyScore }
        val dominantPortion = portionFreq.maxByOrNull { it.value }?.key ?: "Chưa đủ đánh giá khẩu phần"

        val confidenceNote = if (hasSufficient) {
            "Tổng hợp từ $sampleCount quán quanh khu vực. Giá luôn gắn nguồn và thời điểm cập nhật gần nhất."
        } else {
            "Mới ghi nhận dữ liệu từ $sampleCount quán cho món \"$query\" (cần tối thiểu ${DishComparisonLogic.MIN_SAMPLE_FOR_LOWEST_CLAIM} quán để so sánh mức thấp nhất khu vực)."
        }

        return DishComparisonSummaryUi(
            query = query,
            sampleCount = sampleCount,
            averagePrice = avgPrice,
            lowestRecordedPrice = lowest.recordedPrice,
            lowestRecordedPlaceId = lowest.place.placeId,
            lowestRecordedPlaceName = lowest.place.name,
            lowestRecordedUpdatedAtMs = lowest.priceUpdatedAtMs,
            highestRecordedPrice = highest.recordedPrice,
            latestPriceUpdatedAtMs = latestMs,
            placesWithPortionReviews = placesWithPortion,
            dominantPortionLabel = dominantPortion,
            bestValuePlaceId = bestValue?.placeId,
            bestValuePlaceName = bestValue?.placeName,
            bestValueScore = bestValue?.valueForMoneyScore,
            hasSufficientDataForLowestClaim = hasSufficient,
            dataConfidenceNote = confidenceNote,
            items = sorted
        )
    }

    private fun resolvePlaceRepresentativePrice(place: Place): Long? {
        val min = place.minPrice.toLong()
        val max = place.maxPrice.toLong()
        return when {
            min > 0L && max > 0L -> (min + max) / 2L
            min > 0L -> min
            max > 0L -> max
            else -> null
        }
    }

    companion object {
        private const val TAG = "DishComparisonVM"
    }
}
