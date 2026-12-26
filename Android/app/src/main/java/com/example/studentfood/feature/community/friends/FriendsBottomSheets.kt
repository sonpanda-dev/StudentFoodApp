package com.example.studentfood.feature.community.friends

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

internal data class MealPreset(val code: String, val label: String, val template: String)

private val MEAL_PRESETS = listOf(
    MealPreset("LUNCH", "Ăn trưa", "Đang tìm bạn đi ăn trưa quanh trường, ai rảnh đi cùng không?"),
    MealPreset("DINNER", "Ăn tối", "Tối nay có ai muốn đi ăn tối hoặc làm nồi lẩu sinh viên không?"),
    MealPreset("COFFEE", "Trà sữa / Cafe", "Rủ bạn đi uống trà sữa / cafe chạy deadline cùng cho vui!"),
    MealPreset("SNACK", "Ăn vặt / Ghép combo", "Cần ghép đơn/combo gà rán hoặc ăn vặt chia tiền siêu hời!")
)

private val SQUAD_EMOJIS = listOf(
    "🍢" to "Lẩu nướng",
    "🧋" to "Trà sữa",
    "🍜" to "Bún phở",
    "🍗" to "Ăn vặt",
    "🥗" to "Healthy",
    "☕" to "Cafe"
)

/**
 * Pure Compose BottomSheet phát tín hiệu tìm bạn đi ăn (Food Buddy).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateFoodBuddySheet(
    defaultLocation: String,
    onDismiss: () -> Unit,
    onSubmit: (mealType: String, message: String, location: String) -> Unit
) {
    val context = LocalContext.current
    var selectedMeal by remember { mutableStateOf(MEAL_PRESETS.first()) }
    var message by remember { mutableStateOf(MEAL_PRESETS.first().template) }
    var location by remember { mutableStateOf(defaultLocation) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        CreateFoodBuddySheetContent(
            selectedMealCode = selectedMeal.code,
            message = message,
            location = location,
            onMealSelected = { preset ->
                selectedMeal = preset
                message = preset.template
            },
            onMessageChange = { message = it },
            onLocationChange = { location = it },
            onSubmitClick = {
                val trimmedMsg = message.trim()
                if (trimmedMsg.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập lời nhắn rủ bạn đi ăn", Toast.LENGTH_SHORT).show()
                    return@CreateFoodBuddySheetContent
                }
                val finalLoc = location.trim().ifEmpty { defaultLocation }
                onSubmit(selectedMeal.code, trimmedMsg, finalLoc)
                onDismiss()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CreateFoodBuddySheetContent(
    selectedMealCode: String,
    message: String,
    location: String,
    onMealSelected: (MealPreset) -> Unit,
    onMessageChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onSubmitClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Rủ Bạn Đi Ăn Cùng (Food Buddy)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Chọn bữa ăn và phát tín hiệu để bạn bè quanh trường kết nối đi cùng bạn.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MEAL_PRESETS.forEach { preset ->
                val selected = selectedMealCode == preset.code
                FilterChip(
                    selected = selected,
                    onClick = { onMealSelected(preset) },
                    label = {
                        Text(
                            text = preset.label,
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

        Spacer(modifier = Modifier.height(dimens.spacingM))

        StudentTextField(
            value = message,
            onValueChange = onMessageChange,
            label = "Lời nhắn rủ bạn đi ăn",
            singleLine = false,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(dimens.spacingS))

        StudentTextField(
            value = location,
            onValueChange = onLocationChange,
            label = "Khu vực / Địa điểm dự kiến"
        )

        Spacer(modifier = Modifier.height(dimens.spacingL))

        StudentPrimaryButton(
            text = "Phát tín hiệu tìm bạn đi ăn",
            onClick = onSubmitClick
        )
    }
}

/**
 * Pure Compose BottomSheet tạo hội ăn uống mới ([FoodieSquad]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSquadSheet(
    onDismiss: () -> Unit,
    onSubmit: (name: String, emoji: String, description: String) -> Unit
) {
    var selectedEmoji by remember { mutableStateOf(SQUAD_EMOJIS.first().first) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        CreateSquadSheetContent(
            selectedEmoji = selectedEmoji,
            name = name,
            description = description,
            nameError = nameError,
            onEmojiSelected = { selectedEmoji = it },
            onNameChange = {
                name = it
                if (nameError != null) nameError = null
            },
            onDescriptionChange = { description = it },
            onSubmitClick = {
                val trimmed = name.trim()
                if (trimmed.isEmpty()) {
                    nameError = "Vui lòng nhập tên hội nhóm"
                    return@CreateSquadSheetContent
                }
                onSubmit(trimmed, selectedEmoji, description.trim())
                onDismiss()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CreateSquadSheetContent(
    selectedEmoji: String,
    name: String,
    description: String,
    nameError: String?,
    onEmojiSelected: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSubmitClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Tạo hội ăn uống mới",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        Text(
            text = "Chọn biểu tượng chủ đề",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SQUAD_EMOJIS.forEach { (emoji, label) ->
                val selected = selectedEmoji == emoji
                FilterChip(
                    selected = selected,
                    onClick = { onEmojiSelected(emoji) },
                    label = { Text("$emoji $label", style = MaterialTheme.typography.labelMedium) },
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

        Spacer(modifier = Modifier.height(dimens.spacingM))

        StudentTextField(
            value = name,
            onValueChange = onNameChange,
            label = "Tên hội nhóm",
            errorText = nameError
        )

        Spacer(modifier = Modifier.height(dimens.spacingS))

        StudentTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = "Mô tả ngắn (tùy chọn)",
            singleLine = false,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(dimens.spacingL))

        StudentPrimaryButton(
            text = "Tạo hội nhóm ngay",
            onClick = onSubmitClick
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Friends BottomSheets - Light")
@Composable
private fun FriendsSheetsLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreateFoodBuddySheetContent(
                    selectedMealCode = "LUNCH",
                    message = MEAL_PRESETS.first().template,
                    location = "Quanh trường ĐH GTVT (UTC)",
                    onMealSelected = {},
                    onMessageChange = {},
                    onLocationChange = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Create Squad Sheet - Dark")
@Composable
private fun CreateSquadDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreateSquadSheetContent(
                    selectedEmoji = "🍢",
                    name = "Team Buffet Lẩu 139k",
                    description = "Chuyên săn kèo lẩu nướng giá sinh viên mỗi cuối tuần",
                    nameError = null,
                    onEmojiSelected = {},
                    onNameChange = {},
                    onDescriptionChange = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}
