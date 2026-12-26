package com.example.studentfood.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.home.common.components.HomeShimmerBox
import com.example.studentfood.feature.home.common.components.rememberHomeShimmerBrush

/**
 * Khung Shimmer đồng bộ giao diện Profile mỗi khi chuyển vào tab Hồ sơ.
 */
@Composable
fun ProfileScreenShimmer(modifier: Modifier = Modifier) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. TopBar skeleton
        item(key = "shimmer_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = dimens.spacingL, end = dimens.spacingL, top = dimens.spacingS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeShimmerBox(
                    modifier = Modifier
                        .width(128.dp)
                        .height(26.dp),
                    shape = RoundedCornerShape(8.dp),
                    brush = brush
                )
                Spacer(modifier = Modifier.weight(1f))
                HomeShimmerBox(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    brush = brush
                )
                Spacer(modifier = Modifier.width(8.dp))
                HomeShimmerBox(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    brush = brush
                )
            }
        }

        // 2. Hero Profile Card skeleton
        item(key = "shimmer_hero_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeShimmerBox(
                            modifier = Modifier.size(68.dp),
                            shape = CircleShape,
                            brush = brush
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(18.dp),
                                shape = RoundedCornerShape(6.dp),
                                brush = brush
                            )
                            HomeShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(13.dp),
                                shape = RoundedCornerShape(6.dp),
                                brush = brush
                            )
                            HomeShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .height(13.dp),
                                shape = RoundedCornerShape(6.dp),
                                brush = brush
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(3) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HomeShimmerBox(
                                    modifier = Modifier.size(38.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    brush = brush
                                )
                                HomeShimmerBox(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(11.dp),
                                    shape = RoundedCornerShape(5.dp),
                                    brush = brush
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Points & Title Card skeleton
        item(key = "shimmer_points_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeShimmerBox(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            brush = brush
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HomeShimmerBox(
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(16.dp),
                                shape = RoundedCornerShape(6.dp),
                                brush = brush
                            )
                            HomeShimmerBox(
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(13.dp),
                                shape = RoundedCornerShape(6.dp),
                                brush = brush
                            )
                        }
                        HomeShimmerBox(
                            modifier = Modifier
                                .width(68.dp)
                                .height(26.dp),
                            shape = CircleShape,
                            brush = brush
                        )
                    }
                    HomeShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        shape = CircleShape,
                        brush = brush
                    )
                }
            }
        }

        // 4. Menu group skeletons
        items(2, key = { "shimmer_group_$it" }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeShimmerBox(
                    modifier = Modifier
                        .width(120.dp)
                        .height(16.dp),
                    shape = RoundedCornerShape(6.dp),
                    brush = brush
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        repeat(3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HomeShimmerBox(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    brush = brush
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                HomeShimmerBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(14.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    brush = brush
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
