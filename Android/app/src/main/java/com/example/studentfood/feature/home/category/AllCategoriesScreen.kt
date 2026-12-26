package com.example.studentfood.feature.home.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.CategoryGroup
import com.example.studentfood.domain.model.place.CategoryGroup.GroupType
import com.example.studentfood.feature.home.common.components.HomeCategoryShimmer
import com.example.studentfood.feature.home.common.components.HomeTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.launch

private val ALL_CATEGORY_TABS = listOf(
    GroupType.ALL to "Tất cả",
    GroupType.RESTAURANT to "Nhà hàng",
    GroupType.CAFE to "Quán nước",
    GroupType.FAST_FOOD to "Đồ ăn nhanh",
    GroupType.MARKET to "Chợ & Siêu thị"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCategoriesScreen(
    uiState: AllCategoriesUiState,
    initialTabIndex: Int = 0,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCategoryClick: (Category) -> Unit
) {
    val dimens = StudentTheme.dimens
    val safeInitial = initialTabIndex.coerceIn(0, ALL_CATEGORY_TABS.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { ALL_CATEGORY_TABS.size })
    val scope = rememberCoroutineScope()

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HomeTopBar(title = "Tất cả danh mục", onBack = onBack)

            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = dimens.spacingL,
                indicator = { tabPositions ->
                    if (pagerState.currentPage < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                },
                divider = {}
            ) {
                ALL_CATEGORY_TABS.forEachIndexed { index, (_, label) ->
                    val selected = pagerState.currentPage == index
                    Tab(
                        selected = selected,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val tabType = ALL_CATEGORY_TABS[page].first
                val categories: List<Category> = remember(uiState.groups, tabType) {
                    if (tabType == GroupType.ALL) {
                        uiState.groups.firstOrNull { it.groupType == GroupType.ALL }?.categories?.toList()
                            ?: uiState.groups.flatMap { it.categories?.toList().orEmpty() }
                    } else {
                        uiState.groups.firstOrNull { it.groupType == tabType }?.categories?.toList().orEmpty()
                    }
                }

                PullToRefreshBox(
                    isRefreshing = uiState.isLoading && uiState.groups.isNotEmpty(),
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        uiState.isLoading && uiState.groups.isEmpty() -> {
                            Column(modifier = Modifier.padding(top = dimens.spacingL)) {
                                HomeCategoryShimmer()
                                Spacer(modifier = Modifier.height(dimens.spacingL))
                                HomeCategoryShimmer()
                            }
                        }

                        uiState.errorMessage != null && categories.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = uiState.errorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = onRefresh) {
                                        Text("Thử lại")
                                    }
                                }
                            }
                        }

                        categories.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Chưa có danh mục trong mục này",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        else -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                contentPadding = PaddingValues(dimens.spacingL),
                                horizontalArrangement = Arrangement.spacedBy(dimens.spacingM),
                                verticalArrangement = Arrangement.spacedBy(dimens.spacingL),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = categories,
                                    key = { "${tabType}_${it.categoryId ?: it.categoryName.orEmpty()}" }
                                ) { category ->
                                    CategoryGridItem(
                                        category = category,
                                        onClick = { onCategoryClick(category) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewAllCategoriesState() = AllCategoriesUiState(
    isLoading = false,
    groups = listOf(
        CategoryGroup(
            GroupType.ALL,
            "Tất cả",
            listOf(
                Category("1", "Cơm văn phòng"),
                Category("2", "Bún & Phở"),
                Category("3", "Trà sữa"),
                Category("4", "Cà phê"),
                Category("5", "Đồ ăn vặt"),
                Category("6", "Bánh mì"),
                Category("7", "Lẩu nướng"),
                Category("8", "Gà rán")
            )
        )
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "All Categories - Light")
@Composable
private fun AllCategoriesLightPreview() {
    StudentTheme(darkTheme = false) {
        AllCategoriesScreen(
            uiState = previewAllCategoriesState(),
            onBack = {},
            onRefresh = {},
            onCategoryClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "All Categories - Dark")
@Composable
private fun AllCategoriesDarkPreview() {
    StudentTheme(darkTheme = true) {
        AllCategoriesScreen(
            uiState = previewAllCategoriesState(),
            onBack = {},
            onRefresh = {},
            onCategoryClick = {}
        )
    }
}
