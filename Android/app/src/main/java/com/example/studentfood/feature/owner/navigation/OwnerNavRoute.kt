package com.example.studentfood.feature.owner.navigation

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.studentfood.R
import com.example.studentfood.feature.student.navigation.StudentNavRoute

/**
 * 4 nested graph thuần quản trị cho vai trò Chủ quán (Owner),
 * tất cả nằm trong 1 [androidx.navigation.compose.NavHost] duy nhất.
 */
object OwnerGraph {
    const val MANAGE = "owner_graph_manage"
    const val MENU = "owner_graph_menu"
    const val REVIEWS = "owner_graph_reviews"
    const val PROFILE = "owner_graph_profile"
}

/**
 * 4 tab điều hướng thuần Chủ quán (2 tab trái + nút Đăng nhanh ở giữa + 2 tab phải).
 */
enum class OwnerTab(
    val graphRoute: String,
    val startRoute: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
) {
    Manage(
        graphRoute = OwnerGraph.MANAGE,
        startRoute = OwnerNavRoute.ManagePlace.route,
        labelRes = R.string.action_owner_shop,
        iconRes = R.drawable.ic_place
    ),
    Menu(
        graphRoute = OwnerGraph.MENU,
        startRoute = OwnerNavRoute.OwnerMenuTab.route,
        labelRes = R.string.action_owner_menu,
        iconRes = R.drawable.ic_menu
    ),
    Reviews(
        graphRoute = OwnerGraph.REVIEWS,
        startRoute = OwnerNavRoute.OwnerReviewsTab.route,
        labelRes = R.string.action_owner_reviews,
        iconRes = R.drawable.ic_comment
    ),
    Profile(
        graphRoute = OwnerGraph.PROFILE,
        startRoute = StudentNavRoute.ProfileMain.route,
        labelRes = R.string.action_user,
        iconRes = R.drawable.ic_user
    )
}

/**
 * Các route đặc thù của phân hệ Chủ quán.
 */
sealed class OwnerNavRoute(val route: String) {

    data object ManagePlace : OwnerNavRoute("owner_manage_place")

    /** Tab 2: Quản lý thực đơn trực tiếp từ thanh điều hướng Owner */
    data object OwnerMenuTab : OwnerNavRoute("owner_menu_tab")

    /** Tab 3: Đánh giá khách hàng & tương tác cộng đồng của quán */
    data object OwnerReviewsTab : OwnerNavRoute("owner_reviews_tab")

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
                ManagePlace.route,
                OwnerMenuTab.route,
                OwnerReviewsTab.route,
                StudentNavRoute.ProfileMain.route
            )
        }

        fun isTopLevelRoute(route: String?): Boolean {
            if (route == null) return false
            return route in TOP_LEVEL_ROUTES
        }
    }
}
