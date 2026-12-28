package com.example.studentfood.feature.home.navigation

import android.net.Uri

/**
 * Định nghĩa tập trung tất cả route Compose Navigation của `feature/home`
 * (cùng chuẩn thiết kế với `feature/auth/navigation/AuthRoute.kt`).
 */
sealed class HomeNavRoute(val route: String) {

    data object Feed : HomeNavRoute("home_feed")

    data object Location : HomeNavRoute("home_location")

    data object Map : HomeNavRoute("home_map")

    data object Search : HomeNavRoute("home_search")

    data object AllCategories : HomeNavRoute("home_all_categories?tab={tab}") {
        const val ARG_TAB = "tab"

        fun createRoute(tab: String = ""): String =
            "home_all_categories?tab=${Uri.encode(tab)}"
    }

    data object CategoryDetail : HomeNavRoute(
        "home_category_detail?categoryId={categoryId}&categoryName={categoryName}&searchQuery={searchQuery}&maxPrice={maxPrice}&minPrice={minPrice}&scenario={scenario}"
    ) {
        const val ARG_CATEGORY_ID = "categoryId"
        const val ARG_CATEGORY_NAME = "categoryName"
        const val ARG_SEARCH_QUERY = "searchQuery"
        const val ARG_MAX_PRICE = "maxPrice"
        const val ARG_MIN_PRICE = "minPrice"
        const val ARG_SCENARIO = "scenario"

        fun createRoute(
            categoryId: String? = null,
            categoryName: String? = null,
            searchQuery: String? = null,
            maxPrice: Int? = null,
            minPrice: Int? = null,
            scenario: String? = null
        ): String {
            val id = Uri.encode(categoryId.orEmpty())
            val name = Uri.encode(categoryName.orEmpty())
            val query = Uri.encode(searchQuery.orEmpty())
            val maxBudget = maxPrice ?: -1
            val minBudget = minPrice ?: -1
            val scenarioCode = Uri.encode(scenario.orEmpty())
            return "home_category_detail?categoryId=$id&categoryName=$name&searchQuery=$query&maxPrice=$maxBudget&minPrice=$minBudget&scenario=$scenarioCode"
        }
    }

    data object FilterCategory : HomeNavRoute("home_filter_category")

    data object DishCompare : HomeNavRoute("home_dish_compare?q={q}") {
        const val ARG_QUERY = "q"

        fun createRoute(query: String = "Cơm gà"): String =
            "home_dish_compare?q=${Uri.encode(query)}"
    }

    data object Leaderboard : HomeNavRoute("home_leaderboard")

    data object Notification : HomeNavRoute("home_notification")

    data object NotificationDetail : HomeNavRoute(
        "home_notification_detail?title={title}&content={content}&time={time}"
    ) {
        const val ARG_TITLE = "title"
        const val ARG_CONTENT = "content"
        const val ARG_TIME = "time"

        fun createRoute(title: String, content: String, timeMillis: Long): String {
            return "home_notification_detail?title=${Uri.encode(title)}&content=${Uri.encode(content)}&time=$timeMillis"
        }
    }

    companion object {
        const val KEY_FILTER_INITIAL = "filter_initial"
        const val KEY_FILTER_RESULT = "filter_result"
    }
}
