package com.example.studentfood.feature.community

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.studentfood.R

/**
 * Các tab chính trong màn hình Cộng đồng (Student dùng 5 tab; Owner dùng 3 tab tinh gọn).
 */
enum class CommunityTab(
    val index: Int,
    val label: String,
    val icon: ImageVector? = null,
    @param:DrawableRes val iconRes: Int? = null
) {
    FEED(0, "Bảng tin", iconRes = R.drawable.ic_home),
    VIDEO(1, "Video", iconRes = R.drawable.ic_video_threads),
    GROUP(2, "Nhóm trường", iconRes = R.drawable.ic_group),
    NEARBY(3, "Quanh trường", iconRes = R.drawable.ic_nearby),
    FRIENDS(4, "Bạn bè", icon = Icons.Rounded.People),
    OWNER_REVIEWS(5, "Khách hàng", icon = Icons.Rounded.RateReview);

    companion object {
        val STUDENT_TABS: List<CommunityTab> = listOf(FEED, VIDEO, GROUP, NEARBY, FRIENDS)
        val OWNER_TABS: List<CommunityTab> = listOf(FEED, VIDEO, OWNER_REVIEWS)

        fun fromIndex(index: Int): CommunityTab {
            return entries.firstOrNull { it.index == index } ?: FEED
        }
    }
}

/**
 * Các mục điều hướng trong Drawer của Cộng đồng.
 */
enum class CommunityDrawerAction {
    MY_POSTS,
    SAVED_POSTS,
    SAVED_VIDEOS,
    FILTER_LOCATION,
    MY_REVIEWS,
    SETTINGS
}

/**
 * Trạng thái bất biến (immutable) cho khung màn hình Cộng đồng.
 */
data class CommunityUiState(
    val isLoggedIn: Boolean = true,
    val userName: String = "Sinh viên",
    val userEmail: String = "",
    val userAvatarUrl: String? = null,
    val selectedLocationFilter: String = "",
    val showLocationDialog: Boolean = false
)
