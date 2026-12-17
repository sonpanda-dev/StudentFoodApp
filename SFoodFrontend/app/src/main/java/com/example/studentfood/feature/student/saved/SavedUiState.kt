package com.example.studentfood.feature.student.saved

import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Promotion
import com.example.studentfood.domain.model.place.Review

/**
 * Bộ lọc danh mục cho màn hình Đã lưu.
 */
enum class SavedFilter(
    val key: String,
    val label: String
) {
    ALL("all", "Tất cả"),
    PLACES("places", "Quán ăn"),
    DEALS("deals", "Ưu đãi"),
    FOODS("foods", "Món ăn"),
    POSTS("posts", "Bài viết"),
    VIDEOS("videos", "Video"),
    REVIEWS("reviews", "Đánh giá");

    companion object {
        fun fromKey(key: String?): SavedFilter {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: ALL
        }
    }
}

/**
 * Mô hình type-safe cho từng mục đã lưu, giữ các chỉ số tương tác ở dạng bất biến
 * để Compose recompose chính xác khi người dùng thích/chia sẻ hoặc nhận đồng bộ thời gian thực.
 */
sealed interface SavedItem {
    val stableKey: String
    val targetId: String?
    val targetType: String

    data class PlaceItem(
        val place: Place
    ) : SavedItem {
        override val stableKey: String = "place_${place.placeId ?: place.hashCode()}"
        override val targetId: String? = place.placeId
        override val targetType: String = "PLACE"
    }

    data class DealItem(
        val promotion: Promotion
    ) : SavedItem {
        override val stableKey: String = "deal_${promotion.promoId ?: promotion.hashCode()}"
        override val targetId: String? = promotion.promoId
        override val targetType: String = "PROMOTION"
    }

    data class FoodItem(
        val food: MenuItem
    ) : SavedItem {
        override val stableKey: String = "food_${food.itemId ?: food.hashCode()}"
        override val targetId: String? = food.itemId
        override val targetType: String = "ITEM_FOOD"
    }

    data class PostItem(
        val post: Post,
        val isLiked: Boolean = post.isLiked,
        val likeCount: Int = post.likeCount,
        val isShared: Boolean = post.isShared,
        val shareCount: Int = post.shareCount,
        val commentCount: Int = post.commentCount
    ) : SavedItem {
        override val stableKey: String = "post_${post.id ?: post.hashCode()}"
        override val targetId: String? = post.id
        override val targetType: String = "POST"
    }

    data class VideoItem(
        val post: Post,
        val likeCount: Int = post.likeCount
    ) : SavedItem {
        override val stableKey: String = "video_${post.id ?: post.hashCode()}"
        override val targetId: String? = post.id
        override val targetType: String = "VIDEO"
    }

    data class ReviewItem(
        val review: Review,
        val isLiked: Boolean = review.isLiked,
        val likeCount: Int = review.likeCount,
        val isShared: Boolean = review.isShared,
        val shareCount: Int = review.shareCount,
        val commentCount: Int = review.commentCount
    ) : SavedItem {
        override val stableKey: String = "review_${review.reviewId ?: review.hashCode()}"
        override val targetId: String? = review.reviewId
        override val targetType: String = "REVIEW"
    }
}

/**
 * Trạng thái bất biến (immutable) cho toàn bộ màn hình Đã lưu.
 */
data class SavedUiState(
    val selectedFilter: SavedFilter = SavedFilter.ALL,
    val items: List<SavedItem> = emptyList(),
    val expandedKeys: Set<String> = emptySet(),
    val itemPendingDelete: SavedItem? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
