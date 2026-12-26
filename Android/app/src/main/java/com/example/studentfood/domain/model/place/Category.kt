package com.example.studentfood.domain.model.place

import com.example.studentfood.domain.model.common.Image

/**
 * Domain model representing a food category
 */
class Category {
    @JvmField
    var categoryId: String? = null
    @JvmField
    var categoryName: String? = null
    @JvmField
    var categoryIcon: Image? = null
    @JvmField
    var categoryImage: Image? = null
    @JvmField
    var sortOrder: Int = 0
    @JvmField
    var isActive: Boolean = true
    @JvmField
    var subCategories: MutableList<SubCategory>? = null

    constructor()

    constructor(categoryId: String?, categoryName: String?) {
        this.categoryId = categoryId
        this.categoryName = categoryName
    }

    fun setSubCategories(subs: List<SubCategory>?) {
        this.subCategories = subs?.toMutableList()
    }

    fun getSubCategories(): List<SubCategory>? {
        return subCategories
    }

    /**
     * Sub-category within a category
     */
    class SubCategory {
        @JvmField
        var id: String? = null
        @JvmField
        var subId: String? = null
        @JvmField
        var name: String? = null
        @JvmField
        var subName: String? = null

        constructor()

        constructor(id: String?, name: String?) {
            this.id = id
            this.subId = id
            this.name = name
            this.subName = name
        }
    }
}
