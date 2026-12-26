package com.example.studentfood.core.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Thanh TopBar dùng chung bằng Jetpack Compose (thay thế `ToolbarApp` / `layout_toolbar.xml`).
 */
@Composable
fun StudentTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showBack: Boolean = true,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack && onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_left),
                        contentDescription = "Quay lại",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (showBack && onBackClick != null) 0.dp else 12.dp)
            )
            actions()
        }
    }
}

@Preview(showBackground = true, name = "StudentTopBar - With Back")
@Composable
private fun StudentTopBarWithBackPreview() {
    StudentTheme(darkTheme = false) {
        StudentTopBar(
            title = "Chi tiết quán ăn",
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "StudentTopBar - No Back")
@Composable
private fun StudentTopBarNoBackPreview() {
    StudentTheme(darkTheme = false) {
        StudentTopBar(
            title = "Cài đặt tài khoản",
            showBack = false
        )
    }
}

@Preview(showBackground = true, name = "StudentTopBar - Dark")
@Composable
private fun StudentTopBarDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentTopBar(
            title = "Thông báo",
            onBackClick = {}
        )
    }
}
