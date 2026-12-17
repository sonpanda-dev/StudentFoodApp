package com.example.studentfood.feature.profile.other

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedbackScreen(
    onBackClick: () -> Unit,
    onSubmitFeedback: (typeLabel: String, content: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val feedbackTypes = listOf(
        stringResource(R.string.feedback_type_bug),
        stringResource(R.string.feedback_type_feature),
        stringResource(R.string.feedback_type_data)
    )
    var selectedIndex by remember { mutableIntStateOf(0) }
    var content by remember { mutableStateOf("") }
    var contentError by remember { mutableStateOf<String?>(null) }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProfileOtherTopBar(
                    title = stringResource(R.string.menu_feedback),
                    onBackClick = onBackClick
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                Text(
                    text = stringResource(R.string.msg_feedback_intro),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stringResource(R.string.msg_feedback_sub),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = stringResource(R.string.label_feedback_type),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacing2xs)
                ) {
                    feedbackTypes.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedIndex == idx,
                            onClick = { selectedIndex = idx },
                            label = { Text(label) }
                        )
                    }
                }

                StudentTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        contentError = null
                    },
                    label = stringResource(R.string.hint_feedback_content),
                    errorText = contentError,
                    singleLine = false,
                    maxLines = 6
                )

                Spacer(modifier = Modifier.height(dimens.spacingS))

                StudentPrimaryButton(
                    text = stringResource(R.string.btn_confirm),
                    onClick = {
                        val trimmed = content.trim()
                        if (trimmed.length < 5) {
                            contentError = "Vui lòng nhập nội dung góp ý (tối thiểu 5 ký tự)"
                            return@StudentPrimaryButton
                        }
                        onSubmitFeedback(feedbackTypes[selectedIndex], trimmed)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "FeedbackScreen - Light")
@Composable
private fun FeedbackScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        FeedbackScreen({}, { _, _ -> })
    }
}

@Preview(showBackground = true, name = "FeedbackScreen - Dark")
@Composable
private fun FeedbackScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        FeedbackScreen({}, { _, _ -> })
    }
}
