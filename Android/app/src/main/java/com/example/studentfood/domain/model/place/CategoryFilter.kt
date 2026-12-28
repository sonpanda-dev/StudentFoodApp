package com.example.studentfood.domain.model.place

import java.io.Serializable
import java.util.Objects

/**
 * Model chứa đầy đủ 6 chiều bộ lọc khám phá quán ăn theo nhu cầu sinh viên:
 * 1. Ngân sách (minPrice / maxPrice)
 * 2. Khoảng cách (maxDistanceKm: 0.5 / 1.0 / 3.0 km)
 * 3. Thời điểm (timeSlot: MORNING / NOON / EVENING / LATE_NIGHT)
 * 4. Nhu cầu ăn uống (mealNeed: FILLING / SNACK / DRINK)
 * 5. Đi cùng ai (groupSize: SOLO / COUPLE / GROUP)
 * 6. Tiện ích quán (isSeatingOnly, isAirConditionerOnly, isWifiOnly, isStudySpaceOnly, isParkingOnly, isQrPaymentOnly, isDeliveryOnly)
 *
 * Tuân thủ Clean Architecture: thuộc lớp Domain Model.
 */
class CategoryFilter : Serializable {

    companion object {
        const val TIME_MORNING = "MORNING"
        const val TIME_NOON = "NOON"
        const val TIME_EVENING = "EVENING"
        const val TIME_LATE_NIGHT = "LATE_NIGHT"

        const val NEED_FILLING = "FILLING"
        const val NEED_SNACK = "SNACK"
        const val NEED_DRINK = "DRINK"

        const val GROUP_SOLO = "SOLO"
        const val GROUP_COUPLE = "COUPLE"
        const val GROUP_FRIENDS = "GROUP"

        const val SCENARIO_BUDGET_25K = "BUDGET_25K"
        const val SCENARIO_NEAR_CAMPUS = "NEAR_CAMPUS"
        const val SCENARIO_GROUP_BILL = "GROUP_BILL"
        const val SCENARIO_LATE_NIGHT = "LATE_NIGHT"
        const val SCENARIO_GOOD_AND_CHEAP = "GOOD_AND_CHEAP"
        const val SCENARIO_STUDY_DEADLINE = "STUDY_DEADLINE"

        // Sort modes
        const val SORT_DEFAULT = 0
        const val SORT_CHEAPEST = 1
        const val SORT_POPULAR = 2
        const val SORT_NEAREST = 3
        const val SORT_TOP_RATED = 4
        const val SORT_GOOD_AND_CHEAP = 5
    }

    // 1. Ngân sách & Đánh giá & Sắp xếp
    @JvmField
    var minPrice: Float = 0f
    @JvmField
    var maxPrice: Float = Float.MAX_VALUE
    @JvmField
    var minRating: Float = 0f
    @JvmField
    var sortMode: Int = SORT_DEFAULT

    // 2. Khoảng cách (km): 0f = không giới hạn, 0.5f = 500m, 1f = 1km, 3f = 3km
    @JvmField
    var maxDistanceKm: Float = 0f

    // 3. Thời điểm: MORNING, NOON, EVENING, LATE_NIGHT
    @JvmField
    var timeSlot: String? = null

    // 4. Nhu cầu ăn uống: FILLING, SNACK, DRINK
    @JvmField
    var mealNeed: String? = null

    // 5. Theo nhóm: SOLO, COUPLE, GROUP
    @JvmField
    var groupSize: String? = null

    // Kịch bản nhu cầu sinh viên đang kích hoạt (nếu có)
    @JvmField
    var studentScenario: String? = null

    // 6. Tiện ích & Trạng thái
    @JvmField
    var isPartner: Boolean = false
    @JvmField
    var isOpenOnly: Boolean = false
    @JvmField
    var isSeatingOnly: Boolean = false
    @JvmField
    var isWifiOnly: Boolean = false
    @JvmField
    var isParkingOnly: Boolean = false
    @JvmField
    var isDeliveryOnly: Boolean = false
    @JvmField
    var isStudentFavOnly: Boolean = false
    @JvmField
    var isNightFoodOnly: Boolean = false
    @JvmField
    var isAirConditionerOnly: Boolean = false
    @JvmField
    var isFreeParkingOnly: Boolean = false
    @JvmField
    var isQrPaymentOnly: Boolean = false
    @JvmField
    var isStudySpaceOnly: Boolean = false
    @JvmField
    var isQuickMealOnly: Boolean = false
    @JvmField
    var isGroupFriendlyOnly: Boolean = false

    init {
        reset()
    }

    fun reset() {
        this.minPrice = 0f
        this.maxPrice = Float.MAX_VALUE
        this.minRating = 0f
        this.sortMode = SORT_DEFAULT
        this.maxDistanceKm = 0f
        this.timeSlot = null
        this.mealNeed = null
        this.groupSize = null
        this.studentScenario = null
        this.isPartner = false
        this.isOpenOnly = false
        this.isSeatingOnly = false
        this.isWifiOnly = false
        this.isParkingOnly = false
        this.isDeliveryOnly = false
        this.isStudentFavOnly = false
        this.isNightFoodOnly = false
        this.isAirConditionerOnly = false
        this.isFreeParkingOnly = false
        this.isQrPaymentOnly = false
        this.isStudySpaceOnly = false
        this.isQuickMealOnly = false
        this.isGroupFriendlyOnly = false
    }

    /**
     * Áp dụng nhanh 1 trong 6 kịch bản nhu cầu sinh viên chuẩn production.
     */
    fun applyScenario(scenario: String) {
        reset()
        val normalized = scenario.trim().uppercase()
        studentScenario = normalized
        when (normalized) {
            SCENARIO_BUDGET_25K -> {
                minPrice = 0f
                maxPrice = 25000f
                mealNeed = NEED_FILLING
                sortMode = SORT_CHEAPEST
            }
            SCENARIO_NEAR_CAMPUS -> {
                maxDistanceKm = 1f
                minRating = 4.0f
                sortMode = SORT_NEAREST
            }
            SCENARIO_GROUP_BILL -> {
                groupSize = GROUP_FRIENDS
                isGroupFriendlyOnly = true
                isSeatingOnly = true
                minRating = 4.0f
                sortMode = SORT_TOP_RATED
            }
            SCENARIO_LATE_NIGHT -> {
                timeSlot = TIME_LATE_NIGHT
                isNightFoodOnly = true
                sortMode = SORT_TOP_RATED
            }
            SCENARIO_GOOD_AND_CHEAP -> {
                maxPrice = 35000f
                minRating = 4.0f
                sortMode = SORT_GOOD_AND_CHEAP
            }
            SCENARIO_STUDY_DEADLINE -> {
                isStudySpaceOnly = true
                isSeatingOnly = true
                isWifiOnly = true
                isAirConditionerOnly = true
                sortMode = SORT_TOP_RATED
            }
            else -> {
                studentScenario = null
            }
        }
    }

    fun activeFilterCount(): Int {
        var count = 0
        if (minPrice > 0f || (maxPrice > 0f && maxPrice < Float.MAX_VALUE)) count++
        if (maxDistanceKm > 0f) count++
        if (!timeSlot.isNullOrBlank() || isNightFoodOnly) count++
        if (!mealNeed.isNullOrBlank()) count++
        if (!groupSize.isNullOrBlank() || isGroupFriendlyOnly) count++
        if (minRating > 0f) count++
        if (sortMode != SORT_DEFAULT) count++
        if (isOpenOnly) count++
        if (isSeatingOnly) count++
        if (isWifiOnly) count++
        if (isAirConditionerOnly) count++
        if (isStudySpaceOnly) count++
        if (isParkingOnly || isFreeParkingOnly) count++
        if (isQrPaymentOnly) count++
        if (isDeliveryOnly) count++
        if (isQuickMealOnly) count++
        if (isStudentFavOnly) count++
        if (isPartner) count++
        return count
    }

    val isDefault: Boolean
        get() = minPrice == 0f &&
            maxPrice == Float.MAX_VALUE &&
            minRating == 0f &&
            sortMode == SORT_DEFAULT &&
            maxDistanceKm == 0f &&
            timeSlot.isNullOrBlank() &&
            mealNeed.isNullOrBlank() &&
            groupSize.isNullOrBlank() &&
            studentScenario.isNullOrBlank() &&
            !isPartner &&
            !isOpenOnly &&
            !isSeatingOnly &&
            !isWifiOnly &&
            !isParkingOnly &&
            !isDeliveryOnly &&
            !isStudentFavOnly &&
            !isNightFoodOnly &&
            !isAirConditionerOnly &&
            !isFreeParkingOnly &&
            !isQrPaymentOnly &&
            !isStudySpaceOnly &&
            !isQuickMealOnly &&
            !isGroupFriendlyOnly

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o == null || javaClass != o.javaClass) return false
        val that = o as CategoryFilter
        return java.lang.Float.compare(that.minPrice, minPrice) == 0 &&
            java.lang.Float.compare(that.maxPrice, maxPrice) == 0 &&
            java.lang.Float.compare(that.minRating, minRating) == 0 &&
            java.lang.Float.compare(that.maxDistanceKm, maxDistanceKm) == 0 &&
            sortMode == that.sortMode &&
            timeSlot == that.timeSlot &&
            mealNeed == that.mealNeed &&
            groupSize == that.groupSize &&
            studentScenario == that.studentScenario &&
            isPartner == that.isPartner &&
            isOpenOnly == that.isOpenOnly &&
            isSeatingOnly == that.isSeatingOnly &&
            isWifiOnly == that.isWifiOnly &&
            isParkingOnly == that.isParkingOnly &&
            isDeliveryOnly == that.isDeliveryOnly &&
            isStudentFavOnly == that.isStudentFavOnly &&
            isNightFoodOnly == that.isNightFoodOnly &&
            isAirConditionerOnly == that.isAirConditionerOnly &&
            isFreeParkingOnly == that.isFreeParkingOnly &&
            isQrPaymentOnly == that.isQrPaymentOnly &&
            isStudySpaceOnly == that.isStudySpaceOnly &&
            isQuickMealOnly == that.isQuickMealOnly &&
            isGroupFriendlyOnly == that.isGroupFriendlyOnly
    }

    override fun hashCode(): Int {
        return Objects.hash(
            minPrice,
            maxPrice,
            minRating,
            maxDistanceKm,
            sortMode,
            timeSlot,
            mealNeed,
            groupSize,
            studentScenario,
            isPartner,
            isOpenOnly,
            isSeatingOnly,
            isWifiOnly,
            isParkingOnly,
            isDeliveryOnly,
            isStudentFavOnly,
            isNightFoodOnly,
            isAirConditionerOnly,
            isFreeParkingOnly,
            isQrPaymentOnly,
            isStudySpaceOnly,
            isQuickMealOnly,
            isGroupFriendlyOnly
        )
    }

    override fun toString(): String {
        return "CategoryFilter(minPrice=$minPrice, maxPrice=$maxPrice, maxDistanceKm=$maxDistanceKm, " +
            "timeSlot=$timeSlot, mealNeed=$mealNeed, groupSize=$groupSize, scenario=$studentScenario)"
    }
}
