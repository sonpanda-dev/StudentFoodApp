package com.example.studentfood.domain.model.place

import com.example.studentfood.domain.model.common.Image
import java.io.Serializable
import java.util.Locale

/**
 * Model MenuItem: Món ăn trong thực đơn của một quán.
 */
class MenuItem : Serializable {
    var itemId: String? = null
    var placeId: String? = null
    var menuCategoryId: String? = null
    var categoryName: String? = null
    var itemName: String? = null
    var description: String? = null
    var price: Double = 0.0
    var originalPrice: Double = 0.0
    var soldCount: Int = 0
    var isAvailable: Boolean = true
    var isSignature: Boolean = false
    var isActive: Boolean = true
    var sortOrder: Int = 0
    var createdAt: Long
    var updatedAt: Long

    // Ảnh món ăn (Object) + alias URL
    var image: Image? = null
    var imageUrl: String? = null
        get() = field ?: image?.url

    // Thống kê / UI
    var likes: Int = 0
    var rating: Float = 0f

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
    }

    // ================== ALIASES ==================
    fun getName(): String? {
        return itemName
    }

    fun getFormattedPrice(): String {
        return if (price > 0) {
            String.format(Locale.getDefault(), "%,.0fđ", price)
        } else {
            "Miễn phí"
        }
    }
}
