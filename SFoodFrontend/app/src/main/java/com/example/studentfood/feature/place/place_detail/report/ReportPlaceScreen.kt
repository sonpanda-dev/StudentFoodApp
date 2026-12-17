package com.example.studentfood.feature.place.place_detail.report

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.PlaceReport
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

const val MAX_REPORT_EVIDENCE_IMAGES = 5

val REPORT_TYPE_OPTIONS: List<Pair<PlaceReport.ReportType, String>> = listOf(
    PlaceReport.ReportType.CLOSED to "Địa điểm đã đóng cửa",
    PlaceReport.ReportType.WRONG_LOCATION to "Sai vị trí",
    PlaceReport.ReportType.WRONG_NAME to "Sai tên",
    PlaceReport.ReportType.INCORRECT_INFO to "Thông tin không chính xác",
    PlaceReport.ReportType.DUPLICATE to "Trùng địa điểm",
    PlaceReport.ReportType.OTHER to "Lý do khác"
)

@Immutable
data class ReportPlaceUiState(
    val placeName: String = "",
    val placeAddress: String = "",
    val selectedReportType: PlaceReport.ReportType? = null,
    val description: String = "",
    val descriptionError: String? = null,
    val evidenceImages: List<Uri> = emptyList(),
    val isSubmitting: Boolean = false
)

@Composable
fun ReportPlaceScreen(
    uiState: ReportPlaceUiState,
    onBackClick: () -> Unit,
    onReportTypeSelect: (PlaceReport.ReportType) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddImagesClick: () -> Unit,
    onRemoveImage: (Int) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Báo cáo địa điểm",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.spacingM, vertical = dimens.spacingXs),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
            ) {
                // Place Info Card
                Card(
                    shape = RoundedCornerShape(dimens.radiusM),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingM)
                    ) {
                        Text(
                            text = uiState.placeName.ifBlank { "Địa điểm" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (uiState.placeAddress.isNotBlank()) {
                            Text(
                                text = uiState.placeAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = dimens.spacing3xs)
                            )
                        }
                    }
                }

                // Report Type Card
                Card(
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingL)
                    ) {
                        Text(
                            text = "Lý do báo cáo",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(dimens.spacingS))
                        REPORT_TYPE_OPTIONS.forEach { (type, label) ->
                            val selected = uiState.selectedReportType == type
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(dimens.radiusS))
                                    .clickable { onReportTypeSelect(type) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onReportTypeSelect(type) }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Description Card
                Card(
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingL),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        Text(
                            text = "Mô tả chi tiết",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StudentTextField(
                            value = uiState.description,
                            onValueChange = onDescriptionChange,
                            label = "Vui lòng mô tả vấn đề bạn gặp phải",
                            errorText = uiState.descriptionError,
                            singleLine = false,
                            maxLines = 6
                        )
                    }
                }

                // Evidence Images Card
                Card(
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingL),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hình ảnh bằng chứng",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Thêm hình ảnh để giúp Admin xác minh báo cáo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = dimens.spacing3xs)
                                )
                            }
                            Text(
                                text = "${uiState.evidenceImages.size}/$MAX_REPORT_EVIDENCE_IMAGES",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (uiState.evidenceImages.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                                itemsIndexed(uiState.evidenceImages) { idx, uri ->
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(dimens.radiusM))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = "Bằng chứng ${idx + 1}",
                                            placeholder = painterResource(R.drawable.ic_placeholder),
                                            error = painterResource(R.drawable.ic_placeholder),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.65f))
                                                .clickable { onRemoveImage(idx) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Xóa ảnh",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onAddImagesClick,
                            enabled = uiState.evidenceImages.size < MAX_REPORT_EVIDENCE_IMAGES,
                            shape = RoundedCornerShape(dimens.radiusM),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimens.inputFieldHeight)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Thêm hình ảnh",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "Tối đa $MAX_REPORT_EVIDENCE_IMAGES hình ảnh • Không bắt buộc",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Info notice banner
                Surface(
                    shape = RoundedCornerShape(dimens.radiusM),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingM),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(dimens.iconM)
                        )
                        Spacer(modifier = Modifier.width(dimens.spacingS))
                        Text(
                            text = "Báo cáo của bạn sẽ được xem xét bởi Admin để xác minh và xử lý.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingXs))

                StudentPrimaryButton(
                    text = if (uiState.isSubmitting) "Đang gửi..." else "Gửi báo cáo",
                    isLoading = uiState.isSubmitting,
                    onClick = onSubmitClick
                )

                Spacer(modifier = Modifier.height(dimens.spacingL))
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "ReportPlaceScreen - Light")
@Composable
private fun ReportPlaceScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        ReportPlaceScreen(
            uiState = ReportPlaceUiState(
                placeName = "Phở Bát Đàn",
                placeAddress = "123 Bát Đàn, Hoàn Kiếm, Hà Nội",
                selectedReportType = PlaceReport.ReportType.INCORRECT_INFO,
                description = "Quán đã đổi giờ mở cửa sang 07:00 - 21:00."
            ),
            onBackClick = {},
            onReportTypeSelect = {},
            onDescriptionChange = {},
            onAddImagesClick = {},
            onRemoveImage = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true, name = "ReportPlaceScreen - Dark")
@Composable
private fun ReportPlaceScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        ReportPlaceScreen(
            uiState = ReportPlaceUiState(
                placeName = "Phở Bát Đàn",
                placeAddress = "123 Bát Đàn, Hoàn Kiếm, Hà Nội",
                selectedReportType = PlaceReport.ReportType.CLOSED
            ),
            onBackClick = {},
            onReportTypeSelect = {},
            onDescriptionChange = {},
            onAddImagesClick = {},
            onRemoveImage = {},
            onSubmitClick = {}
        )
    }
}
