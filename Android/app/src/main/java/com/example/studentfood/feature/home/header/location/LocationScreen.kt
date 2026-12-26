package com.example.studentfood.feature.home.header.location

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.R
import com.example.studentfood.feature.home.common.components.HomeTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun LocationScreen(
    uiState: LocationUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenMapClick: () -> Unit,
    onSuggestionClick: (LocationSuggestionItem) -> Unit,
    onConfirmClick: () -> Unit
) {
    val dimens = StudentTheme.dimens

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HomeTopBar(title = "Chọn vị trí", onBack = onBack)

            // Search input
            StudentSearchField(
                query = uiState.query,
                onQueryChange = onQueryChange,
                placeholder = "Nhập địa chỉ, tên trường đại học...",
                modifier = Modifier.padding(horizontal = dimens.spacingL, vertical = dimens.spacingXs)
            )

            Spacer(modifier = Modifier.height(dimens.spacingM))

            // Open Map card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL)
                    .clickable(onClick = onOpenMapClick),
                shape = RoundedCornerShape(dimens.radiusL),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(dimens.spacingM))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chọn trên bản đồ",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Ghim chính xác vị trí của bạn bằng bản đồ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingL))

            Text(
                text = uiState.sectionTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = dimens.spacingL)
            )

            Spacer(modifier = Modifier.height(dimens.spacingS))

            if (uiState.suggestions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.query.isBlank()) {
                            "Chưa có lịch sử tìm kiếm vị trí"
                        } else {
                            "Không tìm thấy địa điểm phù hợp"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = dimens.spacingL, vertical = dimens.spacingXs)
                ) {
                    items(
                        items = uiState.suggestions,
                        key = { "${it.type}_${it.fullAddress}_${it.title}" }
                    ) { item ->
                        LocationSuggestionRow(
                            item = item,
                            onClick = { onSuggestionClick(item) }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            StudentPrimaryButton(
                text = "Xác nhận vị trí",
                onClick = onConfirmClick,
                isLoading = uiState.isResolving,
                modifier = Modifier.padding(horizontal = dimens.spacingL, vertical = dimens.spacingM)
            )
        }
    }
}

@Composable
private fun LocationSuggestionRow(
    item: LocationSuggestionItem,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val iconBg = when (item.type) {
        LocationSuggestionItem.Type.UNIVERSITY -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val iconTint = when (item.type) {
        LocationSuggestionItem.Type.UNIVERSITY -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = dimens.spacingM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = iconBg,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (item.type == LocationSuggestionItem.Type.ADDRESS) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (item.type == LocationSuggestionItem.Type.UNIVERSITY) {
                            Icons.Rounded.School
                        } else {
                            Icons.Rounded.History
                        },
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(dimens.spacingM))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewLocationUiState() = LocationUiState(
    query = "Bách Khoa",
    suggestions = listOf(
        LocationSuggestionItem(
            title = "HUST - Đại học Bách khoa Hà Nội",
            subtitle = "Số 1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội",
            fullAddress = "Đại học Bách khoa Hà Nội, Số 1 Đại Cồ Việt",
            latLng = null,
            type = LocationSuggestionItem.Type.UNIVERSITY
        ),
        LocationSuggestionItem(
            title = "144 Xuân Thủy",
            subtitle = "Dịch Vọng Hậu, Cầu Giấy, Hà Nội",
            fullAddress = "144 Xuân Thủy, Dịch Vọng Hậu, Cầu Giấy, Hà Nội",
            latLng = null,
            type = LocationSuggestionItem.Type.HISTORY
        )
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Location Screen - Light")
@Composable
private fun LocationScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        LocationScreen(
            uiState = previewLocationUiState(),
            onBack = {},
            onQueryChange = {},
            onOpenMapClick = {},
            onSuggestionClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Location Screen - Dark")
@Composable
private fun LocationScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        LocationScreen(
            uiState = previewLocationUiState(),
            onBack = {},
            onQueryChange = {},
            onOpenMapClick = {},
            onSuggestionClick = {},
            onConfirmClick = {}
        )
    }
}
