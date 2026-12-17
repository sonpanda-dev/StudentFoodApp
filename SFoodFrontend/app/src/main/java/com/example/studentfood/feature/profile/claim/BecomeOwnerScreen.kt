package com.example.studentfood.feature.profile.claim

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.asFlow
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun BecomeOwnerRoute(
    viewModel: BecomeOwnerViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val successMsg by remember(viewModel) { viewModel.getSuccessMessage().asFlow() }
        .collectAsState(initial = null)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)

    var licenseNumber by remember { mutableStateOf("") }
    var licenseError by remember { mutableStateOf<String?>(null) }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImageUris = (selectedImageUris + uris).distinct().take(5)
        }
    }

    LaunchedEffect(successMsg) {
        if (!successMsg.isNullOrBlank()) {
            Toast.makeText(context, successMsg, Toast.LENGTH_LONG).show()
            viewModel.clearMessages()
            onNavigateBack()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    BecomeOwnerScreen(
        licenseNumber = licenseNumber,
        licenseError = licenseError,
        selectedImageUris = selectedImageUris,
        isLoading = isLoading == true,
        onBackClick = onNavigateBack,
        onLicenseChange = {
            licenseNumber = it
            licenseError = null
        },
        onPickImageClick = {
            imagePicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onRemoveImageClick = { index ->
            selectedImageUris = selectedImageUris.toMutableList().apply { removeAt(index) }
        },
        onSubmitClick = {
            val trimmed = licenseNumber.trim()
            if (trimmed.isEmpty()) {
                licenseError = "Vui lòng nhập số giấy phép"
                return@BecomeOwnerScreen
            }
            if (selectedImageUris.isEmpty()) {
                Toast.makeText(context, "Vui lòng tải lên ảnh giấy phép", Toast.LENGTH_SHORT).show()
                return@BecomeOwnerScreen
            }
            viewModel.submitBecomeOwnerRequest(trimmed, selectedImageUris)
        }
    )
}

@Composable
fun BecomeOwnerScreen(
    licenseNumber: String,
    licenseError: String?,
    selectedImageUris: List<Uri>,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onLicenseChange: (String) -> Unit,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: (Int) -> Unit,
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
                            text = "Đăng ký đối tác Chủ quán",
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
                    .padding(dimens.spacingXl),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                Text(
                    text = "Đăng ký đối tác Chủ quán",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Cung cấp số giấy phép kinh doanh và ảnh chụp rõ nét để Admin xác thực và nâng cấp tài khoản cho bạn.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(dimens.spacingXs))

                StudentTextField(
                    value = licenseNumber,
                    onValueChange = onLicenseChange,
                    label = "Số giấy phép kinh doanh *",
                    errorText = licenseError,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                )

                Text(
                    text = "Ảnh chụp giấy phép kinh doanh (Tối đa 5 ảnh)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(selectedImageUris) { index, uri ->
                        Box(modifier = Modifier.size(120.dp)) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Ảnh giấy phép",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(dimens.radiusL))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            IconButton(
                                onClick = { onRemoveImageClick(index) },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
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

                    if (selectedImageUris.size < 5) {
                        item {
                            Card(
                                onClick = { if (!isLoading) onPickImageClick() },
                                shape = RoundedCornerShape(dimens.radiusL),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(120.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_camera),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Thêm ảnh",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingS))

                StudentPrimaryButton(
                    text = if (isLoading) "Đang xử lý..." else "Gửi yêu cầu xác thực",
                    isLoading = isLoading,
                    onClick = onSubmitClick
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "BecomeOwnerScreen - Light")
@Composable
private fun BecomeOwnerLightPreview() {
    StudentTheme(darkTheme = false) {
        BecomeOwnerScreen(
            licenseNumber = "GPKD-2026-001",
            licenseError = null,
            selectedImageUris = emptyList(),
            isLoading = false,
            onBackClick = {},
            onLicenseChange = {},
            onPickImageClick = {},
            onRemoveImageClick = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true, name = "BecomeOwnerScreen - Dark")
@Composable
private fun BecomeOwnerDarkPreview() {
    StudentTheme(darkTheme = true) {
        BecomeOwnerScreen(
            licenseNumber = "",
            licenseError = null,
            selectedImageUris = emptyList(),
            isLoading = false,
            onBackClick = {},
            onLicenseChange = {},
            onPickImageClick = {},
            onRemoveImageClick = {},
            onSubmitClick = {}
        )
    }
}
