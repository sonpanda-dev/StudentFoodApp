package com.example.studentfood.feature.auth.university

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.studentfood.core.ui.components.StudentErrorState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentSelectableCard
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Stateful Route kết nối [SelectUniversityViewModel] và callback điều hướng.
 */
@Composable
fun SelectUniversityRoute(
    viewModel: SelectUniversityViewModel,
    onBack: () -> Unit,
    onUniversitySelected: (User?) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var backPressedTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        viewModel.loadUniversities()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SelectUniversityEvent.UniversityConfirmed -> {
                    val uniName = event.updatedUser?.universityShortName.orEmpty()
                    Toast.makeText(context, "Đã chọn trường: $uniName", Toast.LENGTH_SHORT).show()
                    onUniversitySelected(event.updatedUser)
                }

                is SelectUniversityEvent.ShowError -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    BackHandler {
        val now = System.currentTimeMillis()
        if (now - backPressedTime < 2000L) {
            onBack()
        } else {
            backPressedTime = now
            Toast.makeText(
                context,
                "Nhấn lần nữa để quay lại màn hình đăng nhập",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    SelectUniversityScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onRetry = viewModel::loadUniversities,
        onUniversityClick = viewModel::selectUniversity,
        onConfirmClick = viewModel::confirmSelection
    )
}

/**
 * Stateless UI của màn hình Chọn trường đại học, đồng bộ hoàn toàn với `StudentTheme` & `Component.kt`.
 */
@Composable
fun SelectUniversityScreen(
    uiState: SelectUniversityUiState,
    onSearchQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onUniversityClick: (University) -> Unit,
    onConfirmClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val selectedUniversity = uiState.selectedUniversity

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(dimens.spacingM)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_school),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.avatarSizeXl)
                )
                Spacer(modifier = Modifier.size(dimens.spacingM))
                Column {
                    Text(
                        text = "Bạn đang học tại trường nào?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Chọn trường để tham gia cộng đồng sinh viên của trường",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingM))

            // SEARCH (dùng chung StudentSearchField từ ui/theme/Component.kt)
            StudentSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Tìm kiếm trường đại học"
            )

            Spacer(modifier = Modifier.height(dimens.spacingM))

            // SECTION HEADER (đồng bộ phong cách HomeCategorySection)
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
                    text = "Danh sách các trường",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(dimens.spacingS))

            // CONTENT
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.isLoading -> LoadingShimmer()
                    uiState.errorMessage != null -> ErrorView(
                        message = uiState.errorMessage,
                        onRetry = onRetry
                    )

                    else -> UniversityList(
                        universities = uiState.universities,
                        selectedUniversity = selectedUniversity,
                        onUniversityClick = onUniversityClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingS))

            // CONFIRM BUTTON (dùng chung StudentPrimaryButton từ ui/theme/Component.kt)
            val buttonText = when {
                selectedUniversity != null -> "Xác nhận: ${selectedUniversity.shortName}"
                else -> "Chọn trường đại học"
            }
            StudentPrimaryButton(
                text = buttonText,
                onClick = onConfirmClick,
                enabled = selectedUniversity != null,
                isLoading = uiState.isConfirming
            )
        }
    }
}

@Composable
private fun LoadingShimmer() {
    val dimens = StudentTheme.dimens
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
    ) {
        repeat(8) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(dimens.radiusM))
                    .background(StudentTheme.colors.shimmerBase)
            )
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    StudentErrorState(
        title = "Không thể tải danh sách trường",
        message = message,
        onRetry = onRetry,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun UniversityList(
    universities: List<University>,
    selectedUniversity: University?,
    onUniversityClick: (University) -> Unit
) {
    val dimens = StudentTheme.dimens
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
    ) {
        items(
            items = universities,
            key = { it.id ?: it.shortName ?: it.name ?: it.hashCode().toString() }
        ) { university ->
            UniversityItem(
                university = university,
                isSelected = isSameUniversity(university, selectedUniversity),
                onClick = { onUniversityClick(university) }
            )
        }
    }
}

private fun isSameUniversity(a: University?, b: University?): Boolean {
    if (a == null || b == null) return false
    val aId = a.id?.trim()
    val bId = b.id?.trim()
    if (!aId.isNullOrEmpty() && !bId.isNullOrEmpty()) {
        return aId.equals(bId, ignoreCase = true)
    }
    val aShort = a.shortName?.trim()
    val bShort = b.shortName?.trim()
    if (!aShort.isNullOrEmpty() && !bShort.isNullOrEmpty()) {
        return aShort.equals(bShort, ignoreCase = true)
    }
    return false
}

@Composable
private fun UniversityItem(
    university: University,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    StudentSelectableCard(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UniversityLogo(university.logoUrl)

            Spacer(modifier = Modifier.size(dimens.spacingM))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${university.name.orEmpty()} (${university.shortName.orEmpty()})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(dimens.spacing3xs))
                Text(
                    text = university.address?.takeIf { it.isNotEmpty() } ?: university.province.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UniversityLogo(logoUrl: String?) {
    val dimens = StudentTheme.dimens
    Box(
        modifier = Modifier
            .size(dimens.avatarSizeS)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!logoUrl.isNullOrEmpty()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_school),
                error = painterResource(R.drawable.ic_school),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(dimens.avatarSizeS)
                    .clip(CircleShape)
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_school),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconM)
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun createMockUniversities(): List<University> = listOf(
    University().apply {
        id = "1"
        name = "Đại học Bách khoa Hà Nội"
        shortName = "BKHN"
        address = "1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội"
        province = "Hà Nội"
    },
    University().apply {
        id = "2"
        name = "Đại học Quốc gia Hà Nội"
        shortName = "VNU"
        address = "144 Xuân Thủy, Cầu Giấy, Hà Nội"
        province = "Hà Nội"
    },
    University().apply {
        id = "3"
        name = "Đại học Kinh tế Quốc dân"
        shortName = "NEU"
        address = "207 Giải Phóng, Hai Bà Trưng, Hà Nội"
        province = "Hà Nội"
    }
)

@Preview(showBackground = true, showSystemUi = true, name = "University List - Light")
@Composable
private fun UniversityListPreview() {
    val universities = createMockUniversities()
    StudentTheme(darkTheme = false) {
        SelectUniversityScreen(
            uiState = SelectUniversityUiState(
                universities = universities,
                selectedUniversity = universities.first()
            ),
            onSearchQueryChange = {},
            onRetry = {},
            onUniversityClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Loading State - Dark")
@Composable
private fun LoadingStatePreview() {
    StudentTheme(darkTheme = true) {
        SelectUniversityScreen(
            uiState = SelectUniversityUiState(isLoading = true),
            onSearchQueryChange = {},
            onRetry = {},
            onUniversityClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Error State - Light")
@Composable
private fun ErrorStatePreview() {
    StudentTheme(darkTheme = false) {
        SelectUniversityScreen(
            uiState = SelectUniversityUiState(
                errorMessage = "Không thể tải danh sách trường. Vui lòng thử lại!"
            ),
            onSearchQueryChange = {},
            onRetry = {},
            onUniversityClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "University List - Dark")
@Composable
private fun UniversityListDarkPreview() {
    val universities = createMockUniversities()
    StudentTheme(darkTheme = true) {
        SelectUniversityScreen(
            uiState = SelectUniversityUiState(
                universities = universities,
                selectedUniversity = universities[1]
            ),
            onSearchQueryChange = {},
            onRetry = {},
            onUniversityClick = {},
            onConfirmClick = {}
        )
    }
}
