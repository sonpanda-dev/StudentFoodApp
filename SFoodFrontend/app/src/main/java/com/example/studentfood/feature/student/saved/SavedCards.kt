package com.example.studentfood.feature.student.saved

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.media.image.AvatarUtils
import com.example.studentfood.core.media.video.VideoThumbnailHelper
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.feature.home.common.resolvePlacePlaceholder
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

private val AvatarSize2Xl = 76.dp
private val VideoCardHeight = 230.dp

// ==================== 1. ITEM SAVED PLACE (khớp item_saved_place.xml) ====================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedPlaceCard(
    item: SavedItem.PlaceItem,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val place = item.place
    val dimens = StudentTheme.dimens
    val placeholderRes = remember(place.placeId, place.type) { resolvePlacePlaceholder(place) }
    val imageUrl = place.primaryImageUrl
    val address = place.address?.takeIf { it.isNotBlank() }.orEmpty()
    val categoryName = place.type?.displayName.orEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusM))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onRemoveClick
            ),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacing2xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. IMAGE QUÁN ĂN (76dp x 76dp, ImageMediumStyle)
            AsyncImage(
                model = imageUrl?.takeIf { it.isNotBlank() } ?: placeholderRes,
                contentDescription = place.name,
                placeholder = painterResource(placeholderRes),
                error = painterResource(placeholderRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(AvatarSize2Xl)
                    .clip(RoundedCornerShape(dimens.radiusM))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            // 2-5. NỘI DUNG GIỮA
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = dimens.spacingS, end = dimens.spacingXs)
            ) {
                // Tên quán
                Text(
                    text = place.name?.takeIf { it.isNotBlank() } ?: "Quán ăn",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Địa chỉ
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Số sao & (số đánh giá)
                Row(
                    modifier = Modifier.padding(top = dimens.spacing3xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(dimens.iconXs)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacing3xs))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", place.rating),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingXs))
                    Text(
                        text = String.format(Locale.getDefault(), "(%d đánh giá)", place.totalReviews),
                        style = MaterialTheme.typography.bodySmall,
                        color = StudentTheme.colors.statusOpen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Danh mục / loại quán (chữ đậm màu primary)
                if (categoryName.isNotBlank()) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = dimens.spacing3xs)
                    )
                }
            }

            // 6. NÚT ĐÃ LƯU / BỎ LƯU (40dp container, icon 24dp)
            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier.size(dimens.iconContainerL)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_saved_filled),
                    contentDescription = "Bỏ lưu",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconL)
                )
            }
        }
    }
}

// ==================== 2. ITEM SAVED FOOD (khớp item_saved_food.xml) ====================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedFoodCard(
    item: SavedItem.FoodItem,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val food = item.food
    val dimens = StudentTheme.dimens
    val rating = if (food.rating > 0f) food.rating else 5.0f
    val description = food.description?.takeIf { it.isNotBlank() } ?: "Món ăn ngon"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusM))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onRemoveClick
            ),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacing2xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. HÌNH ẢNH MÓN ĂN (76dp x 76dp)
            AsyncImage(
                model = food.imageUrl?.takeIf { it.isNotBlank() } ?: R.drawable.img_banner1,
                contentDescription = food.itemName,
                placeholder = painterResource(R.drawable.img_banner1),
                error = painterResource(R.drawable.img_banner1),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(AvatarSize2Xl)
                    .clip(RoundedCornerShape(dimens.radiusM))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            // 2-5. NỘI DUNG GIỮA
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = dimens.spacingS, end = dimens.spacingXs)
            ) {
                // Tên món ăn
                Text(
                    text = food.itemName?.takeIf { it.isNotBlank() } ?: "Món ăn",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Mô tả / quán bán món
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Số sao
                Row(
                    modifier = Modifier.padding(top = dimens.spacing3xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(dimens.iconXs)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacing3xs))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", rating),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Giá tiền (hàng cuối dưới số sao, đậm màu primary)
                Text(
                    text = food.getFormattedPrice().orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = dimens.spacing3xs)
                )
            }

            // 6. NÚT ĐÃ LƯU / BỎ LƯU (40dp container, icon 24dp)
            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier.size(dimens.iconContainerL)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_saved_filled),
                    contentDescription = "Bỏ lưu",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconL)
                )
            }
        }
    }
}

// ==================== 3. ITEM SAVED POST (khớp item_saved_post.xml) ====================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedPostCard(
    item: SavedItem.PostItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onImageClick: (imageUrl: String, position: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val post = item.post
    val dimens = StudentTheme.dimens
    val images = post.imageUrls?.filterNotNull()?.filter { it.isNotBlank() }.orEmpty()
    val universityName = post.universityName?.takeIf { it.isNotBlank() }
    val location = post.location?.takeIf { it.isNotBlank() }
    val displayTitle = post.displayTitle?.takeIf { it.isNotBlank() }
    val content = post.content?.trim().orEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusM))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onRemoveClick
            ),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spacingS)
        ) {
            // 1-3. AVATAR + TÊN TÁC GIẢ + TRƯỜNG ĐẠI HỌC
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingM),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = post.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = post.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(dimens.avatarSizeL)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = dimens.spacingS)
                ) {
                    Text(
                        text = post.userName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (universityName != null) {
                        Row(
                            modifier = Modifier.padding(top = dimens.spacing3xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_school),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimens.iconXs)
                            )
                            Spacer(modifier = Modifier.width(dimens.spacingXs))
                            Text(
                                text = universityName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 4. ĐỊA ĐIỂM GẮN LIỀN VỚI BÀI VIẾT (hàng riêng, icon màu #4CAF50)
            if (location != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacing3xs
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(dimens.iconXs)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingXs))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 5. TIÊU ĐỀ BÀI VIẾT (1 dòng bold)
            if (displayTitle != null) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingXs
                        )
                )
            }

            // 6-7. NỘI DUNG BÀI ĐĂNG (tối đa 2 dòng khi thu gọn) + nút Xem thêm
            if (content.isNotEmpty()) {
                ExpandableXmlBodyText(
                    text = content,
                    isExpanded = isExpanded,
                    onToggleExpand = onToggleExpand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimens.spacingXs)
                )
            }

            // 8. DANH SÁCH ẢNH NGANG
            if (images.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                    contentPadding = PaddingValues(horizontal = dimens.spacingM)
                ) {
                    itemsIndexed(images, key = { idx, url -> "${idx}_$url" }) { index, url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Ảnh bài viết ${index + 1}",
                            placeholder = painterResource(R.drawable.img_banner1),
                            error = painterResource(R.drawable.img_banner1),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 160.dp, height = 128.dp)
                                .clip(RoundedCornerShape(dimens.radiusM))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onImageClick(url, index) }
                        )
                    }
                }
            }

            // 9. DIVIDER ACTION
            HorizontalDivider(
                thickness = dimens.dividerHeight,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = dimens.spacingM)
            )

            // 10. ACTION BUTTONS: LIKE -> COMMENT -> SHARE -> SAVE (chia đều 4 cột)
            XmlSocialActionRow(
                isLiked = item.isLiked,
                likeCount = item.likeCount,
                commentCount = item.commentCount,
                isShared = item.isShared,
                shareCount = item.shareCount,
                onLikeClick = onLikeClick,
                onCommentClick = onCommentClick,
                onShareClick = onShareClick,
                onSaveClick = onRemoveClick
            )
        }
    }
}

// ==================== 4. ITEM SAVED REVIEW (khớp item_saved_review.xml) ====================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedReviewCard(
    item: SavedItem.ReviewItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onMediaClick: (image: Image, position: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val review = item.review
    val dimens = StudentTheme.dimens
    val mediaList = review.images?.filterNotNull().orEmpty()
    val reviewTag = review.tag?.takeIf { it.isNotBlank() }
    val displayTitle = review.displayTitle?.takeIf { it.isNotBlank() }
    val text = review.reviewText?.trim().orEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusM))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onRemoveClick
            ),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spacingS)
        ) {
            // 1-3. AVATAR REVIEWER + TÊN + RATING BAR + ĐIỂM
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingM),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = review.authorAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = review.authorName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(dimens.avatarSizeL)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = dimens.spacingS)
                ) {
                    Text(
                        text = review.authorName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.padding(top = dimens.spacing3xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val filledStars = review.rating.toInt().coerceIn(0, 5)
                        repeat(5) { idx ->
                            Icon(
                                imageVector = if (idx < filledStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = StudentTheme.colors.starGold,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(dimens.spacing3xs))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", review.rating),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = StudentTheme.colors.starGold
                        )
                    }
                }
            }

            // 5. ĐỊA CHỈ / TAG QUÁN ĂN (hàng riêng, icon ic_location màu onSurfaceVariant)
            if (reviewTag != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingXs
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(dimens.iconXs)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacing2xs))
                    Text(
                        text = reviewTag,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 6. TIÊU ĐỀ BÀI REVIEW (1 dòng bold)
            if (displayTitle != null) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingS
                        )
                )
            }

            // 7-8. NỘI DUNG REVIEW (tối đa 2 dòng khi thu gọn) + nút Xem thêm
            if (text.isNotEmpty()) {
                ExpandableXmlBodyText(
                    text = text,
                    isExpanded = isExpanded,
                    onToggleExpand = onToggleExpand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimens.spacingXs)
                )
            }

            // 9. LƯỚI ẢNH / VIDEO CỦA ĐÁNH GIÁ
            if (mediaList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                ReviewMediaPreviewGrid(
                    mediaList = mediaList,
                    onMediaClick = onMediaClick,
                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                )
            }

            // 10. DIVIDER ACTION
            HorizontalDivider(
                thickness = dimens.dividerHeight,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = dimens.spacingM)
            )

            // 11. ACTION BUTTONS: LIKE -> COMMENT -> SHARE -> SAVE (chia đều 4 cột)
            XmlSocialActionRow(
                isLiked = item.isLiked,
                likeCount = item.likeCount,
                commentCount = item.commentCount,
                isShared = item.isShared,
                shareCount = item.shareCount,
                onLikeClick = onLikeClick,
                onCommentClick = onCommentClick,
                onShareClick = onShareClick,
                onSaveClick = onRemoveClick
            )
        }
    }
}

@Composable
private fun ReviewMediaPreviewGrid(
    mediaList: List<Image>,
    onMediaClick: (image: Image, position: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val shown = mediaList.take(4)
    val remaining = (mediaList.size - shown.size).coerceAtLeast(0)

    if (shown.size == 1) {
        ReviewMediaTile(
            image = shown[0],
            extraOverlayCount = 0,
            onClick = { onMediaClick(shown[0], 0) },
            modifier = modifier
                .fillMaxWidth()
                .height(176.dp)
        )
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
        ) {
            val rows = shown.chunked(2)
            rows.forEachIndexed { rowIdx, rowImages ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                ) {
                    rowImages.forEachIndexed { colIdx, img ->
                        val flatIndex = rowIdx * 2 + colIdx
                        val isLast = flatIndex == shown.lastIndex
                        ReviewMediaTile(
                            image = img,
                            extraOverlayCount = if (isLast) remaining else 0,
                            onClick = { onMediaClick(img, flatIndex) },
                            modifier = Modifier
                                .weight(1f)
                                .height(116.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewMediaTile(
    image: Image,
    extraOverlayCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val url = image.getImageValue()?.takeIf { it.isNotBlank() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimens.radiusM))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = url ?: R.drawable.img_banner1,
            contentDescription = null,
            placeholder = painterResource(R.drawable.img_banner1),
            error = painterResource(R.drawable.img_banner1),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (image.isVideo) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Phát video",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (extraOverlayCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.48f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$extraOverlayCount",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

// ==================== 5. ITEM SAVED VIDEO (khớp item_saved_video.xml) ====================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedVideoCard(
    item: SavedItem.VideoItem,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val post = item.post
    val dimens = StudentTheme.dimens
    val context = LocalContext.current
    val rawUrls = post.imageUrls.orEmpty().filterNotNull().filter { it.isNotBlank() }
    val staticImageUrl = rawUrls.firstOrNull { url ->
        val clean = url.lowercase(Locale.ROOT).substringBefore('?')
        !clean.endsWith(".mp4") && !clean.endsWith(".mov") && !clean.endsWith(".mkv") &&
            !clean.endsWith(".webm") && !clean.endsWith(".3gp") &&
            !clean.contains("/videos/") && !clean.contains("/video/upload/")
    }
    val videoSourceUrl = post.videoUrl?.takeIf { it.isNotBlank() }
        ?: rawUrls.firstOrNull { url ->
            val clean = url.lowercase(Locale.ROOT).substringBefore('?')
            clean.endsWith(".mp4") || clean.endsWith(".mov") || clean.endsWith(".mkv") ||
                clean.endsWith(".webm") || clean.endsWith(".3gp") ||
                clean.contains("/videos/") || clean.contains("/video/upload/")
        }

    var videoThumb by remember(videoSourceUrl) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(videoSourceUrl, staticImageUrl) {
        if (staticImageUrl == null && !videoSourceUrl.isNullOrBlank()) {
            VideoThumbnailHelper.load(context, videoSourceUrl) { bmp ->
                videoThumb = bmp
            }
        }
    }

    val formattedLikes = remember(item.likeCount) {
        if (item.likeCount >= 1000) {
            String.format(Locale.getDefault(), "%.1fk", item.likeCount / 1000f)
        } else {
            item.likeCount.toString()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(VideoCardHeight)
            .clip(RoundedCornerShape(dimens.radiusM))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onRemoveClick
            ),
        shape = RoundedCornerShape(dimens.radiusM),
        color = StudentTheme.colors.mediaDarkBg,
        shadowElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val extractedThumb = videoThumb
            if (staticImageUrl != null) {
                AsyncImage(
                    model = staticImageUrl,
                    contentDescription = post.content,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (extractedThumb != null) {
                androidx.compose.foundation.Image(
                    bitmap = extractedThumb.asImageBitmap(),
                    contentDescription = post.content,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StudentTheme.colors.mediaDarkBg)
                )
            }

            // Gradient top (64dp)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(dimens.spacing6xl)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                        )
                    )
            )

            // Gradient bottom (100dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
            )

            // Badge lượt thích góc trên trái
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = dimens.spacingS, top = dimens.spacingS),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.48f)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = dimens.spacingXs,
                        vertical = dimens.spacing3xs
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_like_filled),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(dimens.icon2xs)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacing2xs))
                    Text(
                        text = formattedLikes,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Icon Play ở giữa (36dp, #D9FFFFFF)
            Icon(
                painter = painterResource(R.drawable.ic_video_play),
                contentDescription = "Phát video",
                tint = Color(0xD9FFFFFF),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(dimens.buttonHeightS)
            )

            // Caption + Tác giả ở đáy
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(
                        start = dimens.spacingS,
                        end = dimens.spacingS,
                        bottom = dimens.spacingS
                    )
            ) {
                val caption = post.content?.trim().orEmpty()
                if (caption.isNotEmpty()) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(dimens.spacing2xs))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = AvatarUtils.resolveAvatarSource(context, post.userAvatar),
                        contentDescription = post.userName,
                        placeholder = painterResource(R.drawable.ic_user_bg),
                        error = painterResource(R.drawable.ic_user_bg),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(dimens.iconM)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacing2xs))
                    Text(
                        text = post.userName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE0E0E0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ==================== SHARED HELPERS (khớp XML) ====================

@Composable
private fun ExpandableXmlBodyText(
    text: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var hasOverflow by remember(text) { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                if (!isExpanded && result.hasVisualOverflow) {
                    hasOverflow = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingM)
        )
        if (hasOverflow || isExpanded) {
            Text(
                text = if (isExpanded) "Thu gọn" else "Xem thêm",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = dimens.spacing3xs)
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = dimens.spacingM, vertical = dimens.spacing3xs)
            )
        }
    }
}

/**
 * Hàng 4 nút tương tác chia đều theo đúng thứ tự XML:
 * Like -> Comment -> Share -> Save (`height = 36dp`, icon `16dp`).
 */
@Composable
private fun XmlSocialActionRow(
    isLiked: Boolean,
    likeCount: Int,
    commentCount: Int,
    isShared: Boolean,
    shareCount: Int,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        XmlActionButton(
            iconRes = if (isLiked) R.drawable.ic_like_filled else R.drawable.ic_like,
            label = if (likeCount > 0) likeCount.toString() else "Thích",
            tint = if (isLiked) activeColor else inactiveColor,
            onClick = onLikeClick,
            modifier = Modifier.weight(1f)
        )
        XmlActionButton(
            iconRes = R.drawable.ic_comment,
            label = if (commentCount > 0) commentCount.toString() else "Bình luận",
            tint = inactiveColor,
            onClick = onCommentClick,
            modifier = Modifier.weight(1f)
        )
        XmlActionButton(
            iconRes = if (isShared) R.drawable.ic_share_filled else R.drawable.ic_share,
            label = if (shareCount > 0) shareCount.toString() else "Chia sẻ",
            tint = if (isShared) activeColor else inactiveColor,
            onClick = onShareClick,
            modifier = Modifier.weight(1f)
        )
        XmlActionButton(
            iconRes = R.drawable.ic_saved_filled,
            label = "Đã lưu",
            tint = activeColor,
            onClick = onSaveClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun XmlActionButton(
    iconRes: Int,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = modifier
            .height(dimens.buttonHeightS)
            .clickable(onClick = onClick)
            .padding(horizontal = dimens.spacingXs),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(dimens.iconS)
        )
        Spacer(modifier = Modifier.width(dimens.spacingXs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Saved Items (XML-Matched) - Light")
@Composable
private fun SavedCardsLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SavedPlaceCard(
                    item = SavedItem.PlaceItem(
                        Place().apply {
                            placeId = "p1"
                            name = "Cơm Niêu Sinh Viên UTC"
                            address = "Số 18 Ngõ 102 Cầu Giấy, Hà Nội"
                            rating = 4.9f
                            totalReviews = 150
                            type = Place.PlaceType.RESTAURANT
                        }
                    ),
                    onClick = {},
                    onRemoveClick = {}
                )
                SavedFoodCard(
                    item = SavedItem.FoodItem(
                        MenuItem().apply {
                            itemId = "f1"
                            itemName = "Cơm gà xối mỡ đùi góc tư"
                            description = "Cơm gà Bà Buội - 37 Tạ Quang Bửu"
                            price = 35000.0
                            rating = 4.8f
                        }
                    ),
                    onClick = {},
                    onRemoveClick = {}
                )
                SavedPostCard(
                    item = SavedItem.PostItem(
                        post = Post().apply {
                            postId = "post1"
                            userName = "Hùng Anh"
                            universityName = "ĐH Giao thông Vận tải (UTC)"
                            location = "Khu Cầu Giấy & ĐH GTVT"
                            title = "Cẩm nang cứu đói cuối tháng cho tân sinh viên"
                            content = "Cẩm nang cứu đói cuối tháng cho tân sinh viên: Cơm niêu, bún đậu, cháo lòng cực ngon và hợp túi tiền sinh viên."
                            likeCount = 120
                            commentCount = 15
                            shareCount = 5
                        }
                    ),
                    isExpanded = false,
                    onToggleExpand = {},
                    onClick = {},
                    onRemoveClick = {},
                    onLikeClick = {},
                    onCommentClick = {},
                    onShareClick = {},
                    onImageClick = { _, _ -> }
                )
                SavedReviewCard(
                    item = SavedItem.ReviewItem(
                        review = Review().apply {
                            reviewId = "rev1"
                            authorName = "Nguyen Viet Son"
                            rating = 5.0f
                            tag = "Số 18 Ngõ 102 Cầu Giấy, Hà Nội"
                            title = "Cơm niêu sốt bò tiêu đen cổng sau UTC thơm giòn"
                            reviewText = "Cơm niêu sốt bò tiêu đen cổng sau UTC giòn cháy cạnh, chỉ 35k kèm trà đá miễn phí."
                            likeCount = 120
                            commentCount = 52
                            shareCount = 28
                        }
                    ),
                    isExpanded = false,
                    onToggleExpand = {},
                    onClick = {},
                    onRemoveClick = {},
                    onLikeClick = {},
                    onCommentClick = {},
                    onShareClick = {},
                    onMediaClick = { _, _ -> }
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Saved Items (XML-Matched) - Dark")
@Composable
private fun SavedCardsDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SavedPlaceCard(
                    item = SavedItem.PlaceItem(
                        Place().apply {
                            placeId = "p1"
                            name = "Cơm Niêu Sinh Viên UTC"
                            address = "Số 18 Ngõ 102 Cầu Giấy, Hà Nội"
                            rating = 4.9f
                            totalReviews = 150
                            type = Place.PlaceType.RESTAURANT
                        }
                    ),
                    onClick = {},
                    onRemoveClick = {}
                )
                SavedReviewCard(
                    item = SavedItem.ReviewItem(
                        review = Review().apply {
                            reviewId = "rev1"
                            authorName = "Nguyen Viet Son"
                            rating = 5.0f
                            tag = "Số 18 Ngõ 102 Cầu Giấy, Hà Nội"
                            title = "Cơm niêu sốt bò tiêu đen cổng sau UTC"
                            reviewText = "Giòn cháy cạnh, chỉ 35k kèm trà đá miễn phí."
                            likeCount = 120
                            commentCount = 52
                            shareCount = 28
                        }
                    ),
                    isExpanded = false,
                    onToggleExpand = {},
                    onClick = {},
                    onRemoveClick = {},
                    onLikeClick = {},
                    onCommentClick = {},
                    onShareClick = {},
                    onMediaClick = { _, _ -> }
                )
            }
        }
    }
}
