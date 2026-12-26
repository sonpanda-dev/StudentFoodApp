package com.example.studentfood.feature.profile.other

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun HelpCenterScreen(
    onBackClick: () -> Unit,
    onFaqClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onCallSupportClick: () -> Unit,
    onEmailSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var searchQuery by remember { mutableStateOf("") }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProfileOtherTopBar(
                    title = stringResource(R.string.menu_help_center),
                    onBackClick = onBackClick
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingL)
            ) {
                Card(
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingL),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
                    ) {
                        Text(
                            text = "Chào bạn, chúng tôi có thể giúp gì?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        StudentSearchField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Tìm kiếm hướng dẫn..."
                        )
                    }
                }

                if (searchQuery.isNotBlank()) {
                    val matches = DEFAULT_FAQ_ITEMS.filter {
                        it.question.contains(searchQuery, ignoreCase = true) ||
                            it.answer.contains(searchQuery, ignoreCase = true)
                    }
                    if (matches.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(dimens.radiusL),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                matches.take(3).forEachIndexed { idx, item ->
                                    SettingsMenuRow(
                                        iconRes = R.drawable.ic_info,
                                        title = item.question,
                                        subtitle = item.answer,
                                        onClick = onFaqClick
                                    )
                                    if (idx < matches.take(3).lastIndex) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                            modifier = Modifier.padding(horizontal = dimens.spacingM)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                    Text(
                        text = "Danh mục hỗ trợ",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
                    ) {
                        HelpHubTile(
                            iconRes = R.drawable.ic_notification,
                            title = "FAQ",
                            subtitle = "Câu hỏi thường gặp",
                            onClick = onFaqClick,
                            modifier = Modifier.weight(1f)
                        )
                        HelpHubTile(
                            iconRes = R.drawable.ic_edit,
                            title = "Góp ý",
                            subtitle = "Báo lỗi & đề xuất",
                            onClick = onFeedbackClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                    Text(
                        text = "Liên hệ trực tiếp",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Card(
                        shape = RoundedCornerShape(dimens.radiusL),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsMenuRow(
                                iconRes = R.drawable.ic_phone,
                                title = "Gọi hỗ trợ",
                                subtitle = "Hotline: 1900 1234",
                                onClick = onCallSupportClick
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                modifier = Modifier.padding(horizontal = dimens.spacingM)
                            )
                            SettingsMenuRow(
                                iconRes = R.drawable.ic_email,
                                title = "Gửi Email",
                                subtitle = "support@studentfood.vn",
                                onClick = onEmailSupportClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpHubTile(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        RoundedCornerShape(dimens.radiusM)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, name = "HelpCenterScreen - Light")
@Composable
private fun HelpCenterLightPreview() {
    StudentTheme(darkTheme = false) {
        HelpCenterScreen({}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "HelpCenterScreen - Dark")
@Composable
private fun HelpCenterDarkPreview() {
    StudentTheme(darkTheme = true) {
        HelpCenterScreen({}, {}, {}, {}, {})
    }
}
