package com.example.studentfood.core.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
private fun Dp.toSp(): TextUnit {
    return with(LocalDensity.current) { this@toSp.toSp() }
}

@Composable
fun rememberStudentTypography(): Typography {
    val dimens = StudentTheme.dimens
    
    // Lưu ý: Đối với Typography trong Compose, thông thường ta định nghĩa sp trực tiếp 
    // hoặc convert từ Dp nếu muốn đồng bộ chặt chẽ với Dimens.kt.
    // Ở đây tôi sử dụng giá trị sp chuẩn từ thiết kế của bạn.
    
    return Typography(
        headlineSmall = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp // Tương đương text_size_title_large
        ),
        titleLarge = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp // Tương đương text_size_title_normal
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp // Tương đương text_size_title_medium
        ),
        titleSmall = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp // Tương đương text_size_title_small
        ),
        bodyLarge = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp // Tương đương text_size_body_large
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp // Tương đương text_size_body_medium
        ),
        bodySmall = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp // Tương đương text_size_body_small
        ),
        labelLarge = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp // Tương đương text_size_label_large
        ),
        labelMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp // Tương đương text_size_label_medium
        ),
        labelSmall = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp // Tương đương text_size_label_small
        )
    )
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Typography - Light")
@Composable
private fun StudentTypographyLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(StudentTheme.dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingS)
            ) {
                Text("Headline Small (24sp Bold)", style = MaterialTheme.typography.headlineSmall)
                Text("Title Large (18sp Bold)", style = MaterialTheme.typography.titleLarge)
                Text("Title Medium (16sp Bold)", style = MaterialTheme.typography.titleMedium)
                Text("Title Small (14sp Bold)", style = MaterialTheme.typography.titleSmall)
                Text("Body Large (16sp Regular)", style = MaterialTheme.typography.bodyLarge)
                Text("Body Medium (14sp Regular)", style = MaterialTheme.typography.bodyMedium)
                Text("Body Small (12sp Regular)", style = MaterialTheme.typography.bodySmall)
                Text("Label Large (14sp Bold)", style = MaterialTheme.typography.labelLarge)
                Text("Label Medium (12sp Bold)", style = MaterialTheme.typography.labelMedium)
                Text("Label Small (11sp Bold)", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Preview(showBackground = true, name = "Typography - Dark")
@Composable
private fun StudentTypographyDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(StudentTheme.dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(StudentTheme.dimens.spacingS)
            ) {
                Text("Headline Small (24sp Bold)", style = MaterialTheme.typography.headlineSmall)
                Text("Title Large (18sp Bold)", style = MaterialTheme.typography.titleLarge)
                Text("Body Medium (14sp Regular)", style = MaterialTheme.typography.bodyMedium)
                Text("Label Small (11sp Bold)", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
