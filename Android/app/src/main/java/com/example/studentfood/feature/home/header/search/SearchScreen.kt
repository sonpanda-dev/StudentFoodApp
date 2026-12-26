package com.example.studentfood.feature.home.header.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.studentfood.R
import com.example.studentfood.domain.model.common.SearchHistory
import com.example.studentfood.domain.model.common.TrendingDish
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalCard
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.DecimalFormat

private val SEARCH_BORDER_GRADIENT = listOf(
    Color(0xFF00C2FF),
    Color(0xFFFF00E5),
    Color(0xFFFFCC00)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onHistoryClick: (String) -> Unit,
    onFillSuggestionClick: (String) -> Unit,
    onDeleteHistoryClick: (Int) -> Unit,
    onClearAllHistoryClick: () -> Unit,
    onTrendingClick: (String) -> Unit,
    onCategoryClick: (Category) -> Unit,
    onFeaturedDishClick: (TrendingDish) -> Unit = {},
    onPlaceClick: (Place) -> Unit
) {
    val dimens = StudentTheme.dimens
    val focusRequester = remember { FocusRequester() }
    val searchBorderBrush = remember { Brush.linearGradient(SEARCH_BORDER_GRADIENT) }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // 1. Top Search Bar đồng bộ viền gradient với HomeHeaderSection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dimens.spacingXs, end = dimens.spacingM, top = dimens.spacingS, bottom = dimens.spacingS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = 2.dp,
                            brush = searchBorderBrush,
                            shape = CircleShape
                        )
                        .padding(start = 12.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (uiState.query.isEmpty()) {
                            Text(
                                text = "Tìm món ăn, quán ngon, địa chỉ...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = uiState.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (uiState.query.isNotBlank()) {
                                        onSubmitSearch(uiState.query.trim())
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }

                    if (uiState.query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Xóa từ khóa",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(CircleShape)
                                .clickable { onSubmitSearch(uiState.query.trim()) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tìm",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Nội dung: Chế độ khám phá (khi trống) hoặc Gợi ý tìm kiếm trực tiếp (khi đang gõ)
            if (uiState.query.isBlank()) {
                SearchDiscoveryContent(
                    uiState = uiState,
                    onHistoryClick = onHistoryClick,
                    onDeleteHistoryClick = onDeleteHistoryClick,
                    onClearAllHistoryClick = onClearAllHistoryClick,
                    onTrendingClick = onTrendingClick,
                    onFeaturedDishClick = onFeaturedDishClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                SearchLiveResultsContent(
                    uiState = uiState,
                    onSubmitSearch = onSubmitSearch,
                    onHistoryClick = onHistoryClick,
                    onFillSuggestionClick = onFillSuggestionClick,
                    onCategoryClick = onCategoryClick,
                    onPlaceClick = onPlaceClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchDiscoveryContent(
    uiState: SearchUiState,
    onHistoryClick: (String) -> Unit,
    onDeleteHistoryClick: (Int) -> Unit,
    onClearAllHistoryClick: () -> Unit,
    onTrendingClick: (String) -> Unit,
    onFeaturedDishClick: (TrendingDish) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(
            start = dimens.spacingL,
            end = dimens.spacingL,
            top = dimens.spacingXs,
            bottom = dimens.spacing2xl
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Lịch sử tìm kiếm
        if (uiState.history.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "history_section") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SearchSectionHeader(
                        title = "Lịch sử tìm kiếm",
                        actionText = "Xóa tất cả",
                        actionColor = MaterialTheme.colorScheme.error,
                        onActionClick = onClearAllHistoryClick
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.history.forEach { item ->
                            val text = item.queryText?.trim().orEmpty()
                            if (text.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        dimens.borderWidthS,
                                        MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { onHistoryClick(text) }
                                            .padding(start = 11.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = text,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        item.searchId?.toIntOrNull()?.let { id ->
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Xóa",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onDeleteHistoryClick(id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(dimens.spacingL))
                }
            }
        }

        // 2. Từ khóa phổ biến
        if (uiState.trendingKeywords.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "trending_section") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SearchSectionHeader(title = "Tìm kiếm phổ biến")
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.trendingKeywords.forEach { keyword ->
                            Surface(
                                shape = CircleShape,
                                color = studentColors.brandSoftContainer,
                                border = BorderStroke(
                                    dimens.borderWidthS,
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = if (studentColors.isDark) 0.3f else 0.16f
                                    )
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onTrendingClick(keyword) }
                                        .padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = keyword,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = studentColors.brandText
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(dimens.spacingL))
                }
            }
        }

        // 3. Món ăn nổi bật
        if (uiState.isFeaturedDishesLoading && uiState.featuredDishes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "featured_dishes_shimmer") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SearchSectionHeader(title = "Món ăn nổi bật")
                    Spacer(modifier = Modifier.height(10.dp))
                    HomePlaceVerticalShimmer(count = 3)
                }
            }
        } else if (uiState.featuredDishes.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "featured_dishes_header") {
                SearchSectionHeader(title = "Món ăn nổi bật")
            }

            items(
                items = uiState.featuredDishes,
                key = { it.itemId.ifBlank { "${it.placeId}_${it.name}" } }
            ) { dish ->
                SearchFeaturedDishCard(
                    dish = dish,
                    onClick = { onFeaturedDishClick(dish) }
                )
            }
        }
    }
}

@Composable
private fun SearchFeaturedDishCard(
    dish: TrendingDish,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val context = LocalContext.current
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
    val modelData: Any = dish.imageUrl.ifBlank { R.drawable.img_place_default }
    val request = remember(context, modelData) {
        ImageRequest.Builder(context)
            .data(modelData)
            .size(320, 220)
            .precision(Precision.INEXACT)
            .error(R.drawable.img_place_default)
            .crossfade(false)
            .build()
    }
    val priceText = remember(dish.price) {
        if (dish.price > 0.0) DecimalFormat("#,###đ").format(dish.price) else null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
                    .background(surfaceVariant)
            ) {
                AsyncImage(
                    model = request,
                    contentDescription = dish.name,
                    placeholder = placeholderPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (dish.mentionCount > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.58f)
                    ) {
                        Text(
                            text = "${dish.mentionCount} gợi ý",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (dish.placeName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dish.placeName,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!priceText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchLiveResultsContent(
    uiState: SearchUiState,
    onSubmitSearch: (String) -> Unit,
    onHistoryClick: (String) -> Unit,
    onFillSuggestionClick: (String) -> Unit,
    onCategoryClick: (Category) -> Unit,
    onPlaceClick: (Place) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val trimmedQuery = uiState.query.trim()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = dimens.spacing2xl)
    ) {
        // 1. Dòng tìm kiếm tất cả kết quả cho từ khóa đang gõ
        item(key = "submit_all_row") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSubmitSearch(trimmedQuery) },
                shape = RoundedCornerShape(16.dp),
                color = studentColors.brandSoftContainer,
                border = BorderStroke(
                    dimens.borderWidthS,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Xem tất cả kết quả cho \"$trimmedQuery\"",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = studentColors.brandText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = studentColors.brandText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2. Gợi ý từ lịch sử khớp từ khóa
        if (uiState.matchedHistory.isNotEmpty()) {
            items(
                items = uiState.matchedHistory,
                key = { "hist_$it" }
            ) { keyword ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onHistoryClick(keyword) }
                        .padding(horizontal = dimens.spacingL, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = keyword,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onFillSuggestionClick(keyword) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NorthWest,
                            contentDescription = "Điền từ khóa",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = dimens.spacingL),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }

        // 3. Danh mục liên quan khớp từ khóa
        if (uiState.matchedCategories.isNotEmpty()) {
            item(key = "matched_categories") {
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.padding(horizontal = dimens.spacingL)) {
                    SearchSectionHeader(title = "Danh mục liên quan")
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = dimens.spacingL),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.matchedCategories,
                        key = { "cat_${it.categoryId ?: it.categoryName.orEmpty()}" }
                    ) { category ->
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onCategoryClick(category) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                dimens.borderWidthS,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                text = category.categoryName.orEmpty(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = studentColors.brandText,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Quán ăn gợi ý trực tiếp
        item(key = "live_places_header") {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SearchSectionHeader(
                        title = "Quán ăn phù hợp",
                        badgeText = if (!uiState.isSearchingPlaces && uiState.suggestedPlaces.isNotEmpty()) {
                            "${uiState.suggestedPlaces.size} quán"
                        } else {
                            null
                        }
                    )
                }
                if (uiState.isSearchingPlaces) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        when {
            uiState.isSearchingPlaces && uiState.suggestedPlaces.isEmpty() -> {
                item(key = "live_places_shimmer") {
                    HomePlaceVerticalShimmer(count = 3)
                }
            }

            uiState.suggestedPlaces.isNotEmpty() -> {
                items(
                    items = uiState.suggestedPlaces,
                    key = { it.placeId ?: "${it.name}_${it.address}" }
                ) { place ->
                    HomePlaceVerticalCard(
                        place = place,
                        userLat = uiState.userLat,
                        userLng = uiState.userLng,
                        onClick = { onPlaceClick(place) },
                        modifier = Modifier.padding(
                            horizontal = dimens.spacingL,
                            vertical = 5.dp
                        )
                    )
                }
            }

            uiState.hasSearchedLive -> {
                item(key = "live_places_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingL),
                        shape = RoundedCornerShape(dimens.radiusXl),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            dimens.borderWidthS,
                            MaterialTheme.colorScheme.outlineVariant
                        ),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimens.spacingXl, vertical = dimens.spacing2xl),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = studentColors.brandSoftContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Chưa thấy gợi ý cho \"$trimmedQuery\"",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Bạn có thể thử tìm kiếm toàn bộ hệ thống hoặc đổi từ khóa khác",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            StudentOutlinedSmallButton(
                                text = "Tìm toàn bộ \"$trimmedQuery\"",
                                onClick = { onSubmitSearch(trimmedQuery) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(
    title: String,
    actionText: String? = null,
    actionColor: Color = StudentTheme.colors.brandText,
    onActionClick: (() -> Unit)? = null,
    badgeText: String? = null
) {
    val studentColors = StudentTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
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
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = actionColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        } else if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = studentColors.brandSoftContainer
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = studentColors.brandText,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewSearchUiState() = SearchUiState(
    query = "",
    isCategoriesLoading = false,
    history = listOf(
        SearchHistory().setSearchId("1").setQueryText("Bún đậu"),
        SearchHistory().setSearchId("2").setQueryText("Trà sữa ô long"),
        SearchHistory().setSearchId("3").setQueryText("Cơm tấm")
    ),
    categories = listOf(
        Category("1", "Cơm tấm"),
        Category("2", "Bún & Phở"),
        Category("3", "Trà sữa"),
        Category("4", "Cà phê"),
        Category("5", "Đồ ăn vặt"),
        Category("6", "Bánh mì"),
        Category("7", "Lẩu nướng"),
        Category("8", "Gà rán")
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Search Screen - Light")
@Composable
private fun SearchScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        SearchScreen(
            uiState = previewSearchUiState(),
            onBack = {},
            onQueryChange = {},
            onSubmitSearch = {},
            onHistoryClick = {},
            onFillSuggestionClick = {},
            onDeleteHistoryClick = {},
            onClearAllHistoryClick = {},
            onTrendingClick = {},
            onCategoryClick = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Search Screen - Dark")
@Composable
private fun SearchScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        SearchScreen(
            uiState = previewSearchUiState(),
            onBack = {},
            onQueryChange = {},
            onSubmitSearch = {},
            onHistoryClick = {},
            onFillSuggestionClick = {},
            onDeleteHistoryClick = {},
            onClearAllHistoryClick = {},
            onTrendingClick = {},
            onCategoryClick = {},
            onPlaceClick = {}
        )
    }
}
