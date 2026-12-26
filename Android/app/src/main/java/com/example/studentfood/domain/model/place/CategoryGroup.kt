package com.example.studentfood.domain.model.place

/**
 * Domain model representing a group of categories
 */
class CategoryGroup {
    enum class GroupType {
        ALL, RESTAURANT, MARKET, VENDING, CAFE, FAST_FOOD
    }

    @JvmField
    var groupType: GroupType? = null
    @JvmField
    var name: String? = null
    @JvmField
    var categories: List<Category>? = null

    constructor()

    constructor(groupType: GroupType?, name: String?, categories: List<Category>?) {
        this.groupType = groupType
        this.name = name
        this.categories = categories
    }

    fun getGroupType(): GroupType? = groupType
    fun setGroupType(type: GroupType?) { groupType = type }

    fun getName(): String? = name
    fun setName(n: String?) { name = n }

    fun getTitle(): String? = name

    fun getCategories(): List<Category>? = categories
    fun setCategories(cats: List<Category>?) { categories = cats }
}
