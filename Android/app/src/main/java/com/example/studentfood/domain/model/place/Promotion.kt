package com.example.studentfood.domain.model.place

import java.io.Serializable

/**
 * Model Promotion: Bảng tin Ưu đãi / Deal tại quán dành cho sinh viên.
 */
class Promotion : Serializable {
    enum class PromoRefType {
        PLACE,
        MENU_ITEM
    }

    enum class DiscountType {
        INFO,
        PERCENT,
        FIXED,
        FREEBIE,
        COMBO
    }

    @JvmField
    var promoId: String? = null
    @JvmField
    var refId: String? = null
    @JvmField
    var placeName: String? = null
    @JvmField
    var refType: PromoRefType? = PromoRefType.PLACE
    @JvmField
    var title: String? = null
    @JvmField
    var description: String? = null
    @JvmField
    var dealTag: String? = null
    @JvmField
    var conditionText: String? = null
    @JvmField
    var promoCode: String? = null
    @JvmField
    var discountType: DiscountType? = DiscountType.INFO
    @JvmField
    var discountValue: Double = 0.0
    @JvmField
    var minOrderValue: Double = 0.0
    @JvmField
    var quantity: Int = 0
    @JvmField
    var usedCount: Int = 0
    @JvmField
    var confirmCount: Int = 0
    @JvmField
    var reportExpiredCount: Int = 0
    @JvmField
    var saveCount: Int = 0
    @JvmField
    var isSaved: Boolean = false
    @JvmField
    var myVote: String? = null // "STILL_VALID", "EXPIRED", hoặc null
    @JvmField
    var createdBy: String? = null
    @JvmField
    var createdByName: String? = null
    @JvmField
    var createdByRole: String? = null
    @JvmField
    var startDate: Long = 0
    @JvmField
    var endDate: Long = 0
    var isActive: Boolean = true
    @JvmField
    var createdAt: Long
    @JvmField
    var updatedAt: Long

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
    }

    fun resolvedBadge(): String {
        dealTag?.takeIf { it.isNotBlank() }?.let { return it }
        return when (discountType) {
            DiscountType.PERCENT -> if (discountValue > 0) "Giảm ${discountValue.toInt()}%" else "Ưu đãi SV"
            DiscountType.FIXED -> if (discountValue >= 1000) "Giảm ${(discountValue / 1000).toInt()}K"
            else if (discountValue > 0) "Giảm ${discountValue.toInt()}đ" else "Ưu đãi SV"
            DiscountType.FREEBIE -> "Tặng kèm"
            DiscountType.COMBO -> "Combo SV"
            else -> "Ưu đãi SV"
        }
    }

    fun copyForStateUpdate(): Promotion {
        val copy = Promotion()
        copy.promoId = promoId
        copy.refId = refId
        copy.placeName = placeName
        copy.refType = refType
        copy.title = title
        copy.description = description
        copy.dealTag = dealTag
        copy.conditionText = conditionText
        copy.promoCode = promoCode
        copy.discountType = discountType
        copy.discountValue = discountValue
        copy.minOrderValue = minOrderValue
        copy.quantity = quantity
        copy.usedCount = usedCount
        copy.confirmCount = confirmCount
        copy.reportExpiredCount = reportExpiredCount
        copy.saveCount = saveCount
        copy.isSaved = isSaved
        copy.myVote = myVote
        copy.createdBy = createdBy
        copy.createdByName = createdByName
        copy.createdByRole = createdByRole
        copy.startDate = startDate
        copy.endDate = endDate
        copy.isActive = isActive
        copy.createdAt = createdAt
        copy.updatedAt = updatedAt
        return copy
    }
}
