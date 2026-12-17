package com.example.studentfood.core.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun rememberStudentShapes(): Shapes {
    val dimens = StudentTheme.dimens
    return Shapes(
        extraSmall = RoundedCornerShape(dimens.radiusS), // 8dp - Chip / SmallComponent
        small = RoundedCornerShape(dimens.radiusM),      // 12dp - Input / MediumComponent
        medium = RoundedCornerShape(dimens.radiusL),     // 16dp - Card / LargeComponent
        large = RoundedCornerShape(20.dp),               // 20dp - Sheet / LargeCard
        extraLarge = RoundedCornerShape(dimens.radiusXl) // 24dp - AlertDialog / DatePickerDialog
    )
}

/** Bo góc riêng cho ModalBottomSheet (chỉ bo 2 góc trên) */
@Composable
fun StudentBottomSheetShape(): RoundedCornerShape {
    val dimens = StudentTheme.dimens
    return RoundedCornerShape(
        topStart = dimens.radiusXl,
        topEnd = dimens.radiusXl,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Shapes Showcase")
@Composable
private fun StudentShapesPreview() {
    StudentTheme(darkTheme = false) {
        val dimens = StudentTheme.dimens
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                listOf(
                    "extraSmall (8dp)" to MaterialTheme.shapes.extraSmall,
                    "small (12dp)" to MaterialTheme.shapes.small,
                    "medium (16dp)" to MaterialTheme.shapes.medium,
                    "large (20dp)" to MaterialTheme.shapes.large,
                    "extraLarge (Dialog 24dp)" to MaterialTheme.shapes.extraLarge,
                    "BottomSheet (top 24dp)" to StudentBottomSheetShape()
                ).forEach { (label, shape) ->
                    Surface(
                        shape = shape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(dimens.spacingM)
                        )
                    }
                }
            }
        }
    }
}
