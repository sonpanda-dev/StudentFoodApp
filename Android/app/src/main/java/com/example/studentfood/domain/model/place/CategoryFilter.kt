package com.example.studentfood.domain.model.place

import java.io.Serializable
import java.util.Objects
import kotlin.Any
import kotlin.Boolean
import kotlin.Int
import kotlin.String

/**
 * Model chứa các tiêu chí lọc cho danh mục sản phẩm/cửa hàng.
 * Được sử dụng để truyền dữ liệu giữa Activity và ViewModel/Repository.
 * Tuân thủ Clean Architecture: thuộc lớp Domain Model.
 */
class CategoryFilter : Serializable {
    // Getters and Setters
    @JvmField
    var minPrice: Float = 0f
    @JvmField
    var maxPrice: Float = 0f
    @JvmField
    var minRating: Float = 0f
    @JvmField
    var sortMode: Int = 0 // 0: Mặc định, 1: Rẻ nhất, 2: Bán chạy, 3: Gần nhất, 4: Đánh giá cao

    // Additional boolean filters
    @JvmField
    var isPartner: Boolean = false
    @JvmField
    var isOpenOnly: Boolean = false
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
        this.sortMode = 0
        this.isPartner = false
        this.isOpenOnly = false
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

    val isDefault: Boolean
        /**
         * Kiểm tra xem bộ lọc có đang ở trạng thái mặc định hay không
         */
        get() = minPrice == 0f && maxPrice == Float.MAX_VALUE && minRating == 0f && sortMode == 0 &&
                !isPartner && !isOpenOnly && !isWifiOnly && !isParkingOnly && !isDeliveryOnly &&
                !isStudentFavOnly && !isNightFoodOnly && !isAirConditionerOnly && !isFreeParkingOnly &&
                !isQrPaymentOnly && !isStudySpaceOnly && !isQuickMealOnly && !isGroupFriendlyOnly

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o == null || javaClass != o.javaClass) return false
        val that = o as CategoryFilter
        return java.lang.Float.compare(that.minPrice, minPrice) == 0 && java.lang.Float.compare(
            that.maxPrice,
            maxPrice
        ) == 0 && java.lang.Float.compare(
            that.minRating,
            minRating
        ) == 0 && sortMode == that.sortMode && isPartner == that.isPartner && isOpenOnly == that.isOpenOnly &&
                isWifiOnly == that.isWifiOnly && isParkingOnly == that.isParkingOnly && isDeliveryOnly == that.isDeliveryOnly &&
                isStudentFavOnly == that.isStudentFavOnly && isNightFoodOnly == that.isNightFoodOnly &&
                isAirConditionerOnly == that.isAirConditionerOnly && isFreeParkingOnly == that.isFreeParkingOnly &&
                isQrPaymentOnly == that.isQrPaymentOnly && isStudySpaceOnly == that.isStudySpaceOnly &&
                isQuickMealOnly == that.isQuickMealOnly && isGroupFriendlyOnly == that.isGroupFriendlyOnly
    }

    override fun hashCode(): Int {
        return Objects.hash(
            minPrice,
            maxPrice,
            minRating,
            sortMode,
            isPartner,
            isOpenOnly,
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
        return "CategoryFilter{" +
                "minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", minRating=" + minRating +
                ", sortMode=" + sortMode +
                ", isPartner=" + isPartner +
                ", isOpenOnly=" + isOpenOnly +
                ", isWifiOnly=" + isWifiOnly +
                ", isParkingOnly=" + isParkingOnly +
                ", isDeliveryOnly=" + isDeliveryOnly +
                ", isStudentFavOnly=" + isStudentFavOnly +
                ", isNightFoodOnly=" + isNightFoodOnly +
                '}'
    }
}
