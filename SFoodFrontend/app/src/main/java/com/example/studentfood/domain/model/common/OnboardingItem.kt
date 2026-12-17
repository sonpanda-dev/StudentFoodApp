package com.example.studentfood.domain.model.common

import androidx.annotation.DrawableRes

/**
 * Model đại diện cho một trang nội dung trên màn hình Onboarding.
 */
class OnboardingItem(
    @JvmField val showcaseType: ShowcaseType,
    @JvmField val eyebrow: String,
    @JvmField @field:DrawableRes @get:DrawableRes @param:DrawableRes val eyebrowIconRes: Int,
    @JvmField val title: String,
    @JvmField val description: String,
    @field:DrawableRes @get:DrawableRes @param:DrawableRes val imageRes: Int,
    @JvmField val highlightPrimary: String,
    @JvmField val highlightSecondary: String
) {
    /**
     * Loại minh họa trực quan cho từng bước Onboarding.
     */
    enum class ShowcaseType {
        DISCOVER,
        COMMUNITY,
        REWARDS
    }

    constructor(
        title: String,
        description: String,
        @DrawableRes imageRes: Int
    ) : this(
        ShowcaseType.DISCOVER,
        "",
        imageRes,
        title,
        description,
        imageRes,
        "",
        ""
    )
}
