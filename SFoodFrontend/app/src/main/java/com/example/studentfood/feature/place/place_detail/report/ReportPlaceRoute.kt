package com.example.studentfood.feature.place.place_detail.report

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.common.Resource
import com.example.studentfood.domain.model.place.PlaceReport
import com.example.studentfood.domain.repository.user.UserRepository
import kotlin.math.min

@Composable
fun ReportPlaceRoute(
    viewModel: ReportPlaceViewModel,
    userRepository: UserRepository,
    placeId: String?,
    placeName: String?,
    placeAddress: String?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val submitResource by remember(viewModel) { viewModel.getSubmitState().asFlow() }
        .collectAsState(initial = null)

    var uiState by remember(placeName, placeAddress) {
        mutableStateOf(
            ReportPlaceUiState(
                placeName = placeName.orEmpty(),
                placeAddress = placeAddress.orEmpty()
            )
        )
    }

    LaunchedEffect(submitResource) {
        val res = submitResource ?: return@LaunchedEffect
        when (res.status) {
            Resource.Status.LOADING -> {
                uiState = uiState.copy(isSubmitting = true)
            }
            Resource.Status.SUCCESS -> {
                uiState = uiState.copy(isSubmitting = false)
                Toast.makeText(
                    context,
                    "Báo cáo đã được gửi thành công! Admin sẽ xem xét trong thời gian sớm nhất.",
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetState()
                onNavigateBack()
            }
            Resource.Status.ERROR -> {
                uiState = uiState.copy(isSubmitting = false)
                if (!res.message.isNullOrBlank()) {
                    Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                }
            }
            else -> {}
        }
    }

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(MAX_REPORT_EVIDENCE_IMAGES)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val remaining = MAX_REPORT_EVIDENCE_IMAGES - uiState.evidenceImages.size
        val toAdd = uris.take(min(uris.size, remaining.coerceAtLeast(0)))
        if (toAdd.isNotEmpty()) {
            uiState = uiState.copy(evidenceImages = uiState.evidenceImages + toAdd)
        }
        if (uris.size > remaining) {
            Toast.makeText(
                context,
                "Chỉ có thể thêm tối đa $MAX_REPORT_EVIDENCE_IMAGES ảnh",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    ReportPlaceScreen(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onReportTypeSelect = { type ->
            uiState = uiState.copy(selectedReportType = type)
        },
        onDescriptionChange = { text ->
            uiState = uiState.copy(description = text, descriptionError = null)
        },
        onAddImagesClick = {
            if (uiState.evidenceImages.size >= MAX_REPORT_EVIDENCE_IMAGES) {
                Toast.makeText(
                    context,
                    "Đã đạt tối đa $MAX_REPORT_EVIDENCE_IMAGES ảnh",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                multiImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        },
        onRemoveImage = { idx ->
            if (idx in uiState.evidenceImages.indices) {
                val updated = uiState.evidenceImages.toMutableList().apply { removeAt(idx) }
                uiState = uiState.copy(evidenceImages = updated)
            }
        },
        onSubmitClick = {
            val reportType = uiState.selectedReportType
            if (reportType == null) {
                Toast.makeText(context, "Vui lòng chọn lý do báo cáo", Toast.LENGTH_SHORT).show()
                return@ReportPlaceScreen
            }

            val description = uiState.description.trim()
            if (description.isEmpty()) {
                uiState = uiState.copy(descriptionError = "Vui lòng mô tả vấn đề")
                return@ReportPlaceScreen
            }

            val userId = userRepository.getCurrentUserId()
            if (userId.isNullOrBlank()) {
                Toast.makeText(
                    context,
                    "Vui lòng đăng nhập để báo cáo địa điểm",
                    Toast.LENGTH_SHORT
                ).show()
                return@ReportPlaceScreen
            }

            if (placeId.isNullOrBlank()) {
                Toast.makeText(
                    context,
                    "Lỗi: Không tìm thấy thông tin địa điểm",
                    Toast.LENGTH_SHORT
                ).show()
                onNavigateBack()
                return@ReportPlaceScreen
            }

            val evidenceUris = uiState.evidenceImages.mapTo(ArrayList<String?>()) { it.toString() }
            val params = PlaceReport().apply {
                this.placeId = placeId
                this.reportedBy = userId
                this.reportType = reportType
                this.description = description
                setEvidenceImages(evidenceUris.ifEmpty { null })
            }
            viewModel.submitReport(params)
        }
    )
}
