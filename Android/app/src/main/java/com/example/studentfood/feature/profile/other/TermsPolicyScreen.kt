package com.example.studentfood.feature.profile.other

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun TermsPolicyScreen(
    termsText: String,
    privacyText: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProfileOtherTopBar(
                    title = stringResource(R.string.title_terms),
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
                PolicySectionCard(
                    title = stringResource(R.string.title_terms),
                    body = termsText.ifBlank { "Đang tải điều khoản sử dụng..." }
                )
                PolicySectionCard(
                    title = stringResource(R.string.menu_privacy_policy),
                    body = privacyText.ifBlank { "Đang tải chính sách bảo mật..." }
                )
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    title: String,
    body: String
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationNone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingL),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true, name = "TermsPolicyScreen - Light")
@Composable
private fun TermsPolicyLightPreview() {
    StudentTheme(darkTheme = false) {
        TermsPolicyScreen(
            termsText = "1. Quy định chung khi sử dụng ứng dụng Student Food...",
            privacyText = "Chúng tôi cam kết bảo vệ dữ liệu cá nhân của sinh viên...",
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "TermsPolicyScreen - Dark")
@Composable
private fun TermsPolicyDarkPreview() {
    StudentTheme(darkTheme = true) {
        TermsPolicyScreen(
            termsText = "1. Quy định chung khi sử dụng ứng dụng Student Food...",
            privacyText = "Chúng tôi cam kết bảo vệ dữ liệu cá nhân của sinh viên...",
            onBackClick = {}
        )
    }
}
