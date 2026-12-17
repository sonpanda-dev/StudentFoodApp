package com.example.studentfood.feature.community.navigation

import android.net.Uri

/**
 * Định nghĩa toàn bộ route cho Compose Navigation của phân hệ `feature/community`.
 */
sealed class CommunityNavRoute(val route: String) {
    data object Main : CommunityNavRoute("community_main")
    data object Search : CommunityNavRoute("community_search")
    data object ChatList : CommunityNavRoute("community_chat_list")
    data object MyPosts : CommunityNavRoute("community_my_posts")

    data object ChatDetail : CommunityNavRoute("community_chat_detail/{userId}?userName={userName}") {
        fun createRoute(userId: String, userName: String = "Trò chuyện"): String {
            return "community_chat_detail/${Uri.encode(userId)}?userName=${Uri.encode(userName)}"
        }
    }

    data object SquadDetail : CommunityNavRoute("community_squad_detail/{squadId}") {
        fun createRoute(squadId: String): String {
            return "community_squad_detail/${Uri.encode(squadId)}"
        }
    }

    data object SquadChat : CommunityNavRoute(
        "community_squad_chat/{squadId}?squadName={squadName}&squadEmoji={squadEmoji}&memberCount={memberCount}"
    ) {
        fun createRoute(
            squadId: String,
            squadName: String = "Hội nhóm ẩm thực",
            squadEmoji: String = "🍢",
            memberCount: Int = 48
        ): String {
            return "community_squad_chat/${Uri.encode(squadId)}" +
                "?squadName=${Uri.encode(squadName)}" +
                "&squadEmoji=${Uri.encode(squadEmoji)}" +
                "&memberCount=$memberCount"
        }
    }

    data object FoodBuddyChat : CommunityNavRoute("community_food_buddy_chat/{requestId}") {
        fun createRoute(requestId: String): String {
            return "community_food_buddy_chat/${Uri.encode(requestId)}"
        }
    }
}
