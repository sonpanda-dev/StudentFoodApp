package com.example.studentfood.feature.home.category

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.feature.home.common.components.HomeCategoryShimmer
import com.example.studentfood.feature.home.common.resolveCategoryIconModel
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

private val CategoryItemClipShape = RoundedCornerShape(12.dp)
private val CategoryTileShape = RoundedCornerShape(14.dp)

@Composable
fun HomeCategorySection(
    categories: List<Category>,
    isLoading: Boolean,
    onCategoryClick: (Category) -> Unit,
    onAllCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState()
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Danh mục món ăn",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAllCategoriesClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Xem tất cả",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = studentColors.brandText
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = studentColors.brandText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (isLoading && categories.isEmpty()) {
            HomeCategoryShimmer()
            return
        }

        if (categories.isEmpty()) return

        val visibleColumns = 5
        val screenWidth = LocalConfiguration.current.screenWidthDp.dp
        val itemSpacing = 5.dp
        val availableWidth = screenWidth - dimens.spacingL * 2 - itemSpacing * (visibleColumns - 1)
        val itemWidth = (availableWidth / visibleColumns.toFloat()).coerceIn(62.dp, 76.dp)

        val primaryColor = MaterialTheme.colorScheme.primary
        val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
        val borderColor = remember(primaryColor, studentColors.isDark) {
            primaryColor.copy(alpha = if (studentColors.isDark) 0.28f else 0.16f)
        }
        val tileGradient = remember(studentColors.brandSoftContainer, primaryContainerColor) {
            Brush.verticalGradient(
                colors = listOf(
                    studentColors.brandSoftContainer,
                    primaryContainerColor.copy(alpha = 0.65f)
                )
            )
        }
        val columns = remember(categories) { categories.chunked(2) }

        // Dùng Row + horizontalScroll thay cho LazyHorizontalGrid lồng trong LazyColumn
        // để loại bỏ hoàn toàn chi phí khởi tạo SubcomposeLayout khi cuộn dọc qua mục Danh mục.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = dimens.spacingL),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            for (pair in columns) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.width(itemWidth)
                ) {
                    CategoryGridItem(
                        category = pair[0],
                        onClick = { onCategoryClick(pair[0]) },
                        tileGradient = tileGradient,
                        borderColor = borderColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pair.size > 1) {
                        CategoryGridItem(
                            category = pair[1],
                            onClick = { onCategoryClick(pair[1]) },
                            tileGradient = tileGradient,
                            borderColor = borderColor,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (categories.size > visibleColumns * 2) {
            Spacer(modifier = Modifier.height(8.dp))
            CategoryScrollIndicator(
                scrollState = scrollState,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun CategoryScrollIndicator(
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val studentColors = StudentTheme.colors
    val trackWidth = 42.dp
    val thumbWidth = 16.dp
    Box(
        modifier = modifier
            .width(trackWidth)
            .height(6.dp)
            .clip(CircleShape)
            .background(studentColors.brandSoftContainer)
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val max = scrollState.maxValue
                    val progress = if (max > 0) (scrollState.value.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
                    translationX = (trackWidth - thumbWidth).toPx() * progress
                }
                .width(thumbWidth)
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
fun CategoryGridItem(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tileGradient: Brush? = null,
    borderColor: Color? = null
) {
    val context = LocalContext.current
    val studentColors = StudentTheme.colors
    val iconModel = remember(category.categoryId, category.categoryIcon) {
        resolveCategoryIconModel(context, category)
    }
    val isLocalVector = iconModel is Int
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val resolvedGradient = tileGradient ?: remember(studentColors.brandSoftContainer, primaryContainerColor) {
        Brush.verticalGradient(
            colors = listOf(
                studentColors.brandSoftContainer,
                primaryContainerColor.copy(alpha = 0.65f)
            )
        )
    }
    val resolvedBorderColor = borderColor ?: remember(primaryColor, studentColors.isDark) {
        primaryColor.copy(alpha = if (studentColors.isDark) 0.28f else 0.16f)
    }

    Column(
        modifier = modifier
            .clip(CategoryItemClipShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CategoryTileShape)
                .background(resolvedGradient)
                .border(1.dp, resolvedBorderColor, CategoryTileShape)
                .padding(if (isLocalVector) 10.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            if (iconModel is Int) {
                Image(
                    painter = painterResource(iconModel),
                    contentDescription = category.categoryName,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(primaryColor),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
                val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
                val imageRequest = remember(context, iconModel) {
                    ImageRequest.Builder(context)
                        .data(iconModel)
                        .size(128, 128)
                        .precision(Precision.INEXACT)
                        .error(R.drawable.ic_placeholder)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = imageRequest,
                    contentDescription = category.categoryName,
                    placeholder = placeholderPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = category.categoryName.orEmpty(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Home Category Section - Light")
@Composable
private fun HomeCategorySectionLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            HomeCategorySection(
                categories = listOf(
                    Category("1", "Cơm văn phòng"),
                    Category("2", "Bún & Phở"),
                    Category("3", "Trà sữa"),
                    Category("4", "Cà phê"),
                    Category("5", "Đồ ăn vặt"),
                    Category("6", "Bánh mì"),
                    Category("7", "Lẩu & Nướng"),
                    Category("8", "Gà rán"),
                    Category("9", "Chè & Kem"),
                    Category("10", "Siêu thị")
                ),
                isLoading = false,
                onCategoryClick = {},
                onAllCategoriesClick = {},
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Home Category Section - Dark")
@Composable
private fun HomeCategorySectionDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            HomeCategorySection(
                categories = listOf(
                    Category("1", "Cơm tấm"),
                    Category("2", "Phở bò"),
                    Category("3", "Trà sữa"),
                    Category("4", "Cà phê")
                ),
                isLoading = false,
                onCategoryClick = {},
                onAllCategoriesClick = {},
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}