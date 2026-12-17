package com.example.studentfood.feature.home.header.map

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTheme
import com.google.android.gms.maps.model.LatLng

@Composable
fun MapScreen(
    uiState: MapUiState,
    onBack: () -> Unit,
    onMyLocationClick: () -> Unit,
    onConfirmClick: () -> Unit,
    mapContent: @Composable BoxScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    val pinLift by animateDpAsState(
        targetValue = if (uiState.isMovingCamera) (-18).dp else 0.dp,
        animationSpec = tween(180),
        label = "center_pin_lift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live Google Map Layer
        mapContent()

        // 2. Center Pin (khi ở chế độ kéo bản đồ)
        if (!uiState.isManualPinMode) {
            Icon(
                painter = painterResource(R.drawable.ic_maker),
                contentDescription = "Vị trí đang chọn",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-20).dp + pinLift)
                    .size(42.dp)
            )
        }

        // 3. Floating Top Bar
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = dimens.elevationM
        ) {
            Row(
                modifier = Modifier.padding(end = dimens.spacingL),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Chọn vị trí trên bản đồ",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 4. Bottom Controls (My Location FAB + Address Confirmation Card)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(dimens.spacingL)
        ) {
            FloatingActionButton(
                onClick = onMyLocationClick,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.End)
                    .size(48.dp)
            ) {
                if (uiState.isLocating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Vị trí hiện tại"
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingM))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimens.radiusXl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = dimens.elevationL
            ) {
                Column(modifier = Modifier.padding(dimens.spacingL)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_location),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(dimens.spacingM))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Địa chỉ đã chọn",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = uiState.address,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(dimens.spacingM))

                    StudentPrimaryButton(
                        text = "Xác nhận vị trí",
                        onClick = onConfirmClick,
                        enabled = uiState.selectedLatLng != null
                    )
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Map Screen - Light")
@Composable
private fun MapScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        MapScreen(
            uiState = MapUiState(
                address = "144 Xuân Thủy, Dịch Vọng Hậu, Cầu Giấy, Hà Nội",
                selectedLatLng = LatLng(21.0369, 105.7826)
            ),
            onBack = {},
            onMyLocationClick = {},
            onConfirmClick = {}
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Map Screen - Dark")
@Composable
private fun MapScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        MapScreen(
            uiState = MapUiState(
                address = "Số 1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội",
                selectedLatLng = LatLng(21.0056, 105.8433)
            ),
            onBack = {},
            onMyLocationClick = {},
            onConfirmClick = {}
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}
