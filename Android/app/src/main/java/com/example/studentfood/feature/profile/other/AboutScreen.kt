package com.example.studentfood.feature.profile.other

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

@Composable
fun AboutScreen(
    versionName: String,
    onBackClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onWebsiteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProfileOtherTopBar(
                    title = stringResource(R.string.menu_about),
                    onBackClick = onBackClick
                )
            },
            bottomBar = {
                Text(
                    text = "© 2024 Student Food Team",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = dimens.spacingM)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimens.spacingL),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(dimens.spacingM))

                AsyncImage(
                    model = R.mipmap.ic_launcher_round,
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(dimens.spacingM))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = stringResource(R.string.about_version, versionName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(dimens.spacingM))

                Text(
                    text = stringResource(R.string.about_app_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = dimens.spacingS)
                )

                Spacer(modifier = Modifier.height(dimens.spacingXl))

                Card(
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsMenuRow(
                            iconRes = R.drawable.ic_policy,
                            title = stringResource(R.string.title_terms),
                            onClick = onTermsClick
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(horizontal = dimens.spacingM)
                        )
                        SettingsMenuRow(
                            iconRes = R.drawable.ic_lock,
                            title = stringResource(R.string.menu_privacy_policy),
                            onClick = onPrivacyClick
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(horizontal = dimens.spacingM)
                        )
                        SettingsMenuRow(
                            iconRes = R.drawable.ic_global,
                            title = stringResource(R.string.title_website),
                            onClick = onWebsiteClick
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "AboutScreen - Light")
@Composable
private fun AboutScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        AboutScreen("1.0.0", {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "AboutScreen - Dark")
@Composable
private fun AboutScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        AboutScreen("1.0.0", {}, {}, {}, {})
    }
}
