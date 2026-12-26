package com.example.studentfood.feature.student.navigation

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.studentfood.R
import com.example.studentfood.feature.community.navigation.CommunityNavRoute
import com.example.studentfood.feature.home.navigation.HomeNavRoute

/**
 * 5 nested graph tương ứng với 5 tab Bottom Navigation của vai trò Sinh viên,
 * tất cả nằm trong 1 [androidx.navigation.compose.NavHost] duy nhất.
 */
object StudentGraph {
    const val HOME = "student_graph_home"
    const val NEARBY = "student_graph_nearby"
    const val COMMUNITY = "student_graph_community"
    const val SAVED = "student_graph_saved"
    const val PROFILE = "student_graph_profile"
}

/**
 * 5 tab chính của thanh điều hướng vai trò Sinh viên (khớp `menu_bottom_nav_student.xml`).
 */
enum class StudentTab(
    val graphRoute: String,
    val startRoute: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
) {
    Home(
        graphRoute = StudentGraph.HOME,
        startRoute = HomeNavRoute.Feed.route,
        labelRes = R.string.action_home,
        iconRes = R.drawable.ic_home
    ),
    Nearby(
        graphRoute = StudentGraph.NEARBY,
        startRoute = StudentNavRoute.NearbyMain.route,
        labelRes = R.string.action_nearby,
        iconRes = R.drawable.ic_nearby
    ),
    Community(
        graphRoute = StudentGraph.COMMUNITY,
        startRoute = StudentNavRoute.CommunityMain.route,
        labelRes = R.string.action_community,
        iconRes = R.drawable.ic_community
    ),
    Saved(
        graphRoute = StudentGraph.SAVED,
        startRoute = StudentNavRoute.SavedMain.route,
        labelRes = R.string.action_saved,
        iconRes = R.drawable.ic_saved
    ),
    Profile(
        graphRoute = StudentGraph.PROFILE,
        startRoute = StudentNavRoute.ProfileMain.route,
        labelRes = R.string.action_user,
        iconRes = R.drawable.ic_user
    )
}

/**
 * Toàn bộ route của vai trò Sinh viên trong 1 NavHost duy nhất
 * (tái sử dụng các route sẵn có của [HomeNavRoute] và [CommunityNavRoute]).
 */
sealed class StudentNavRoute(val route: String) {

    // ==================== TAB 1: HOME (bổ sung ngoài HomeNavRoute) ====================
    data object WeatherSuggestion : StudentNavRoute(
        "student_weather_suggestion?lat={lat}&lng={lng}&cityName={cityName}"
    ) {
        const val ARG_LAT = "lat"
        const val ARG_LNG = "lng"
        const val ARG_CITY_NAME = "cityName"

        fun createRoute(lat: Double, lng: Double, cityName: String?): String {
            return "student_weather_suggestion" +
                "?lat=${Uri.encode(lat.toString())}" +
                "&lng=${Uri.encode(lng.toString())}" +
                "&cityName=${Uri.encode(cityName.orEmpty())}"
        }
    }

    // ==================== TAB 2: NEARBY ====================
    data object NearbyMain : StudentNavRoute("student_nearby_main")

    data object AddStreetFood : StudentNavRoute(
        "student_add_street_food?lat={lat}&lng={lng}&address={address}"
    ) {
        const val ARG_LAT = "lat"
        const val ARG_LNG = "lng"
        const val ARG_ADDRESS = "address"

        fun createRoute(lat: Double, lng: Double, address: String?): String {
            return "student_add_street_food" +
                "?lat=${Uri.encode(lat.toString())}" +
                "&lng=${Uri.encode(lng.toString())}" +
                "&address=${Uri.encode(address.orEmpty())}"
        }
    }

    data object LocationPicker : StudentNavRoute(
        "student_location_picker?lat={lat}&lng={lng}&address={address}"
    ) {
        const val ARG_LAT = "lat"
        const val ARG_LNG = "lng"
        const val ARG_ADDRESS = "address"

        fun createRoute(lat: Double? = null, lng: Double? = null, address: String? = null): String {
            return "student_location_picker" +
                "?lat=${Uri.encode(lat?.toString().orEmpty())}" +
                "&lng=${Uri.encode(lng?.toString().orEmpty())}" +
                "&address=${Uri.encode(address.orEmpty())}"
        }
    }

    // ==================== TAB 3: COMMUNITY ====================
    data object CommunityMain : StudentNavRoute(
        "student_community_main?tab={tab}&postId={postId}&videoPostId={videoPostId}&fromSaved={fromSaved}"
    ) {
        const val ARG_TAB = "tab"
        const val ARG_POST_ID = "postId"
        const val ARG_VIDEO_POST_ID = "videoPostId"
        const val ARG_FROM_SAVED = "fromSaved"

        fun createRoute(
            tab: Int = 0,
            postId: String? = null,
            videoPostId: String? = null,
            fromSaved: Boolean = false
        ): String {
            return "student_community_main" +
                "?tab=$tab" +
                "&postId=${Uri.encode(postId.orEmpty())}" +
                "&videoPostId=${Uri.encode(videoPostId.orEmpty())}" +
                "&fromSaved=$fromSaved"
        }
    }

    data object PostFeed : StudentNavRoute("student_post_feed?myPostsOnly={myPostsOnly}") {
        const val ARG_MY_POSTS_ONLY = "myPostsOnly"

        fun createRoute(myPostsOnly: Boolean = true): String =
            "student_post_feed?myPostsOnly=$myPostsOnly"
    }

    // ==================== TAB 4: SAVED ====================
    data object SavedMain : StudentNavRoute("student_saved_main?filter={filter}") {
        const val ARG_FILTER = "filter"

        fun createRoute(filter: String = "all"): String =
            "student_saved_main?filter=${Uri.encode(filter)}"
    }

    // ==================== TAB 5: PROFILE ====================
    data object ProfileMain : StudentNavRoute("student_profile_main")
    data object EditProfile : StudentNavRoute("student_edit_profile")
    data object PointsTitles : StudentNavRoute("student_points_titles")

    data object PublicUserProfile : StudentNavRoute(
        "student_public_user_profile/{userId}?reviewCount={reviewCount}"
    ) {
        const val ARG_USER_ID = "userId"
        const val ARG_REVIEW_COUNT = "reviewCount"

        fun createRoute(userId: String, reviewCount: Int = 0): String =
            "student_public_user_profile/${Uri.encode(userId)}?reviewCount=$reviewCount"
    }

    data object BecomeOwner : StudentNavRoute("student_become_owner")
    data object OwnerClaims : StudentNavRoute("student_owner_claims")
    data object Settings : StudentNavRoute("student_settings")
    data object HelpCenter : StudentNavRoute("student_help_center")
    data object About : StudentNavRoute("student_about")
    data object Feedback : StudentNavRoute("student_feedback")
    data object TermsPolicy : StudentNavRoute("student_terms_policy")
    data object Faq : StudentNavRoute("student_faq")

    // ==================== SHARED CROSS-TAB DESTINATIONS ====================
    data object PlaceDetail : StudentNavRoute(
        "student_place_detail/{placeId}?lat={lat}&lng={lng}&distance={distance}&hasHolder={hasHolder}"
    ) {
        const val ARG_PLACE_ID = "placeId"
        const val ARG_LAT = "lat"
        const val ARG_LNG = "lng"
        const val ARG_DISTANCE = "distance"
        const val ARG_HAS_HOLDER = "hasHolder"

        fun createRoute(
            placeId: String,
            lat: Double = 0.0,
            lng: Double = 0.0,
            distance: String? = null,
            hasHolder: Boolean = false
        ): String {
            return "student_place_detail/${Uri.encode(placeId)}" +
                "?lat=${Uri.encode(lat.toString())}" +
                "&lng=${Uri.encode(lng.toString())}" +
                "&distance=${Uri.encode(distance.orEmpty())}" +
                "&hasHolder=$hasHolder"
        }
    }

    data object Review : StudentNavRoute(
        "student_review?placeId={placeId}&restaurantId={restaurantId}&totalReviews={totalReviews}&myReviews={myReviews}&reviewId={reviewId}"
    ) {
        const val ARG_PLACE_ID = "placeId"
        const val ARG_RESTAURANT_ID = "restaurantId"
        const val ARG_TOTAL_REVIEWS = "totalReviews"
        const val ARG_MY_REVIEWS = "myReviews"
        const val ARG_REVIEW_ID = "reviewId"

        fun createRoute(
            placeId: String? = null,
            restaurantId: String? = null,
            totalReviews: Int = -1,
            myReviews: Boolean = false,
            reviewId: String? = null
        ): String {
            return "student_review" +
                "?placeId=${Uri.encode(placeId.orEmpty())}" +
                "&restaurantId=${Uri.encode(restaurantId.orEmpty())}" +
                "&totalReviews=$totalReviews" +
                "&myReviews=$myReviews" +
                "&reviewId=${Uri.encode(reviewId.orEmpty())}"
        }
    }

    data object SuggestPlace : StudentNavRoute("student_suggest_place")

    data object ReportPlace : StudentNavRoute(
        "student_report_place/{placeId}?placeName={placeName}&placeAddress={placeAddress}"
    ) {
        const val ARG_PLACE_ID = "placeId"
        const val ARG_PLACE_NAME = "placeName"
        const val ARG_PLACE_ADDRESS = "placeAddress"

        fun createRoute(
            placeId: String,
            placeName: String,
            placeAddress: String?
        ): String {
            return "student_report_place/${Uri.encode(placeId)}" +
                "?placeName=${Uri.encode(placeName)}" +
                "&placeAddress=${Uri.encode(placeAddress.orEmpty())}"
        }
    }

    data object ImageFull : StudentNavRoute("student_image_full?url={url}") {
        const val ARG_URL = "url"

        fun createRoute(url: String): String =
            "student_image_full?url=${Uri.encode(url)}"
    }

    companion object {
        const val KEY_PICKED_LAT = "student_picked_lat"
        const val KEY_PICKED_LNG = "student_picked_lng"
        const val KEY_PICKED_ADDRESS = "student_picked_address"

        private val TOP_LEVEL_ROUTES by lazy {
            setOf(
                HomeNavRoute.Feed.route,
                NearbyMain.route,
                CommunityMain.route,
                SavedMain.route,
                ProfileMain.route
            )
        }

        fun isTopLevelRoute(route: String?): Boolean {
            if (route == null) return false
            return route in TOP_LEVEL_ROUTES
        }

        fun isCommunityMainRoute(route: String?): Boolean {
            return route == CommunityMain.route || route == CommunityNavRoute.Main.route
        }
    }
}

/**
 * Sự kiện deep-link phát sinh khi người dùng chạm thông báo đẩy (FCM) hoặc mở Activity bằng Intent.
 */
sealed interface StudentDeepLink {
    val eventId: Long

    data class Chat(
        val userId: String,
        val userName: String = "Trò chuyện",
        override val eventId: Long = System.nanoTime()
    ) : StudentDeepLink

    data class Squad(
        val squadId: String,
        override val eventId: Long = System.nanoTime()
    ) : StudentDeepLink

    data class PublicUserProfile(
        val userId: String,
        override val eventId: Long = System.nanoTime()
    ) : StudentDeepLink

    data class PlaceDetail(
        val placeId: String,
        override val eventId: Long = System.nanoTime()
    ) : StudentDeepLink
}
