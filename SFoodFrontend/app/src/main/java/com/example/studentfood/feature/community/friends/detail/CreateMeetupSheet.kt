package com.example.studentfood.feature.community.friends.detail

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

private val TIME_PRESETS = listOf(
    "19:00 - Tối nay",
    "11:30 - Trưa mai",
    "19:30 - Tối Thứ Sáu",
    "18:30 - Tối Cuối tuần"
)

private val MEMBER_COUNTS = listOf(2, 3, 4, 6)

/**
 * Pure Compose BottomSheet tạo kèo đi ăn trong hội nhóm ([FoodieSquadDetailScreen]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMeetupSheet(
    onDismiss: () -> Unit,
    onSubmit: (title: String, place: String, time: String, targetMembers: Int) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var place by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(TIME_PRESETS.first()) }
    var targetMembers by remember { mutableIntStateOf(4) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        CreateMeetupSheetContent(
            title = title,
            place = place,
            time = time,
            targetMembers = targetMembers,
            onTitleChange = { title = it },
            onPlaceChange = { place = it },
            onTimeChange = { time = it },
            onTargetMembersChange = { targetMembers = it },
            onSubmitClick = {
                val trimmedTitle = title.trim()
                val trimmedPlace = place.trim()
                if (trimmedTitle.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập tiêu đề kèo đi ăn", Toast.LENGTH_SHORT).show()
                    return@CreateMeetupSheetContent
                }
                if (trimmedPlace.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập tên quán / địa điểm", Toast.LENGTH_SHORT).show()
                    return@CreateMeetupSheetContent
                }
                val finalTime = time.trim().ifEmpty { TIME_PRESETS.first() }
                onSubmit(trimmedTitle, trimmedPlace, finalTime, targetMembers)
                onDismiss()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CreateMeetupSheetContent(
    title: String,
    place: String,
    time: String,
    targetMembers: Int,
    onTitleChange: (String) -> Unit,
    onPlaceChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onTargetMembersChange: (Int) -> Unit,
    onSubmitClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Tạo Kèo Đi Ăn Cùng Hội",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        StudentTextField(
            value = title,
            onValueChange = onTitleChange,
            label = "Tiêu đề kèo (vd: Lẩu nướng cuối tuần)"
        )

        Spacer(modifier = Modifier.height(dimens.spacingS))

        StudentTextField(
            value = place,
            onValueChange = onPlaceChange,
            label = "Tên quán / địa điểm"
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        Text(
            text = "Gợi ý thời gian",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TIME_PRESETS.forEach { preset ->
                val selected = time == preset
                FilterChip(
                    selected = selected,
                    onClick = { onTimeChange(preset) },
                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingS))

        StudentTextField(
            value = time,
            onValueChange = onTimeChange,
            label = "Thời gian cụ thể"
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        Text(
            text = "Số người dự kiến",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
            MEMBER_COUNTS.forEach { count ->
                val selected = targetMembers == count
                FilterChip(
                    selected = selected,
                    onClick = { onTargetMembersChange(count) },
                    label = {
                        Text(
                            text = "$count người",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingL))

        StudentPrimaryButton(
            text = "Đăng kèo đi ăn ngay",
            onClick = onSubmitClick
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Create Meetup Sheet - Light")
@Composable
private fun CreateMeetupLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreateMeetupSheetContent(
                    title = "Kèo buffet lẩu 139k cuối tuần",
                    place = "Lẩu Wang - Cầu Giấy",
                    time = TIME_PRESETS.first(),
                    targetMembers = 4,
                    onTitleChange = {},
                    onPlaceChange = {},
                    onTimeChange = {},
                    onTargetMembersChange = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Create Meetup Sheet - Dark")
@Composable
private fun CreateMeetupDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreateMeetupSheetContent(
                    title = "",
                    place = "",
                    time = TIME_PRESETS.first(),
                    targetMembers = 4,
                    onTitleChange = {},
                    onPlaceChange = {},
                    onTimeChange = {},
                    onTargetMembersChange = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}
