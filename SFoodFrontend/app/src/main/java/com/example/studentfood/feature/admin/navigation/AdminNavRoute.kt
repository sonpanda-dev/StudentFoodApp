package com.example.studentfood.feature.admin.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.studentfood.R
import com.example.studentfood.feature.student.navigation.StudentNavRoute

/**
 * 5 nested graph tương ứng với 5 tab điều hướng của vai trò Quản trị viên (Admin),
 * nằm trong 1 Compose [androidx.navigation.compose.NavHost] duy nhất.
 */
object AdminGraph {
    const val DASHBOARD = "admin_graph_dashboard"
    const val APPROVAL = "admin_graph_approval"
    const val USERS = "admin_graph_users"
    const val COMMUNITY = "admin_graph_community"
    const val PROFILE = "admin_graph_profile"
}

enum class AdminTab(
    val graphRoute: String,
    val startRoute: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val fallbackLabel: String
) {
    Dashboard(
        graphRoute = AdminGraph.DASHBOARD,
        startRoute = AdminNavRoute.Dashboard.route,
        labelRes = R.string.admin_dashboard_tab,
        iconRes = R.drawable.ic_home,
        fallbackLabel = "Tổng quan"
    ),
    Approval(
        graphRoute = AdminGraph.APPROVAL,
        startRoute = AdminNavRoute.Approval.route,
        labelRes = R.string.action_admin,
        iconRes = R.drawable.ic_policy,
        fallbackLabel = "Phê duyệt"
    ),
    Users(
        graphRoute = AdminGraph.USERS,
        startRoute = AdminNavRoute.Users.route,
        labelRes = R.string.admin_active_users,
        iconRes = R.drawable.ic_group,
        fallbackLabel = "Thành viên"
    ),
    Community(
        graphRoute = AdminGraph.COMMUNITY,
        startRoute = AdminNavRoute.Community.route,
        labelRes = R.string.action_community,
        iconRes = R.drawable.ic_community,
        fallbackLabel = "Cộng đồng"
    ),
    Profile(
        graphRoute = AdminGraph.PROFILE,
        startRoute = StudentNavRoute.ProfileMain.route,
        labelRes = R.string.admin_profile_tab,
        iconRes = R.drawable.ic_user,
        fallbackLabel = "Cá nhân"
    )
}

sealed class AdminNavRoute(val route: String) {
    data object Dashboard : AdminNavRoute("admin_dashboard")
    data object Banners : AdminNavRoute("admin_banners")
    data object Categories : AdminNavRoute("admin_categories")
    data object Universities : AdminNavRoute("admin_universities")
    data object Tags : AdminNavRoute("admin_tags")
    data object Places : AdminNavRoute("admin_places")
    data object Reviews : AdminNavRoute("admin_reviews")
    data object System : AdminNavRoute("admin_system")
    data object Approval : AdminNavRoute("admin_approval")
    data object Users : AdminNavRoute("admin_users")
    data object Community : AdminNavRoute("admin_community")

    companion object {
        private val TOP_LEVEL_ROUTES by lazy {
            setOf(
                Dashboard.route,
                Approval.route,
                Users.route,
                Community.route,
                StudentNavRoute.ProfileMain.route
            )
        }

        fun isTopLevelRoute(route: String?): Boolean {
            if (route == null) return false
            return route in TOP_LEVEL_ROUTES
        }
    }
}
