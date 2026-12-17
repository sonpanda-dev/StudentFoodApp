package com.example.studentfood.feature.owner.navigation

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.studentfood.R
import com.example.studentfood.feature.home.navigation.HomeNavRoute
import com.example.studentfood.feature.student.navigation.StudentNavRoute

/**
 * 4 nested graph tương ứng với 4 tab điều hướng của vai trò Chủ quán (Owner),
 * tất cả nằm trong 1 [androidx.navigation.compose.NavHost] duy nhất.
 */
object OwnerGraph {
    const val HOME = "owner_graph_home"
    const val MANAGE = "owner_graph_manage"
    const val COMMUNITY = "owner_graph_community"
    const val PROFILE = "owner_graph_profile"
}

/**
 * 4 tab điều hướng chính của Chủ quán (khớp `menu_bottom_nav_owner.xml`, nút giữa mở Trợ lý AI).
 */
enum class OwnerTab(
    val graphRoute: String,
    val startRoute: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
) {
    Home(
        graphRoute = OwnerGraph.HOME,
        startRoute = HomeNavRoute.Feed.route,
        labelRes = R.string.action_home,
        iconRes = R.drawable.ic_home
    ),
    Manage(
        graphRoute = OwnerGraph.MANAGE,
        startRoute = OwnerNavRoute.ManagePlace.route,
        labelRes = R.string.action_owner,
        iconRes = R.drawable.ic_place
    ),
    Community(
        graphRoute = OwnerGraph.COMMUNITY,
        startRoute = StudentNavRoute.CommunityMain.route,
        labelRes = R.string.action_community,
        iconRes = R.drawable.ic_community
    ),
    Profile(
        graphRoute = OwnerGraph.PROFILE,
        startRoute = StudentNavRoute.ProfileMain.route,
        labelRes = R.string.action_user,
        iconRes = R.drawable.ic_user
    )
}

/**
 * Các route đặc thù của phân hệ Chủ quán (các màn hình dùng chung tái sử dụng [HomeNavRoute],
 * [com.example.studentfood.feature.community.navigation.CommunityNavRoute] và [StudentNavRoute]).
 */
sealed class OwnerNavRoute(val route: String) {

    data object ManagePlace : OwnerNavRoute("owner_manage_place")

    data object ManageMenu : OwnerNavRoute("owner_manage_menu/{restaurantId}") {
        const val ARG_RESTAURANT_ID = "restaurantId"

        fun createRoute(restaurantId: String): String =
            "owner_manage_menu/${Uri.encode(restaurantId)}"
    }

    data object EditPlace : OwnerNavRoute(
        "owner_edit_place?restaurantId={restaurantId}&isCreateMode={isCreateMode}"
    ) {
        const val ARG_RESTAURANT_ID = "restaurantId"
        const val ARG_IS_CREATE_MODE = "isCreateMode"

        fun createRoute(restaurantId: String? = null, isCreateMode: Boolean = false): String =
            "owner_edit_place?restaurantId=${Uri.encode(restaurantId.orEmpty())}&isCreateMode=$isCreateMode"
    }

    data object CreateVoucher : OwnerNavRoute("owner_create_voucher/{restaurantId}") {
        const val ARG_RESTAURANT_ID = "restaurantId"

        fun createRoute(restaurantId: String): String =
            "owner_create_voucher/${Uri.encode(restaurantId)}"
    }

    data object LinkPlace : OwnerNavRoute("owner_link_place")

    data object PlaceClaim : OwnerNavRoute("owner_place_claim")

    companion object {
        private val TOP_LEVEL_ROUTES by lazy {
            setOf(
                HomeNavRoute.Feed.route,
                ManagePlace.route,
                StudentNavRoute.CommunityMain.route,
                StudentNavRoute.ProfileMain.route
            )
        }

        fun isTopLevelRoute(route: String?): Boolean {
            if (route == null) return false
            return route in TOP_LEVEL_ROUTES
        }
    }
}
