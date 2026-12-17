package com.example.studentfood.feature.profile.other

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import com.example.studentfood.core.ui.theme.StudentTheme

@Immutable
data class FaqItemUi(
    val question: String,
    val answer: String
)

internal val DEFAULT_FAQ_ITEMS = listOf(
    FaqItemUi(
        question = "Làm sao để tìm quán ăn ngon gần trường của tôi?",
        answer = "Bạn chỉ cần bật GPS và mở mục Gần đây hoặc Trang chủ. Ứng dụng sẽ tự động lọc và sắp xếp các quán ăn, quán nước theo khoảng cách gần nhất."
    ),
    FaqItemUi(
        question = "Check-in tại quán ăn có tác dụng gì?",
        answer = "Mỗi lượt check-in giúp cộng đồng biết địa điểm đang hoạt động sôi nổi và giúp bạn tích lũy lịch sử ghé quán (mỗi quán giới hạn 1 lượt check-in mỗi 2 giờ)."
    ),
    FaqItemUi(
        question = "Làm thế nào để đóng góp món ăn hoặc ảnh cho quán?",
        answer = "Mở trang Chi tiết quán ăn, kéo xuống mục Ảnh từ cộng đồng hoặc Thực đơn rồi nhấn nút Đóng góp. Dữ liệu sẽ được Admin duyệt nhanh chóng."
    ),
    FaqItemUi(
        question = "Tôi là chủ quán, làm sao để đăng ký quản lý cửa hàng?",
        answer = "Vào mục Cá nhân → Đăng ký làm Chủ quán, nhập số giấy phép kinh doanh và tải ảnh chụp giấy phép lên để đội ngũ Admin xác thực tài khoản."
    ),
    FaqItemUi(
        question = "Làm sao bật đăng nhập nhanh bằng vân tay?",
        answer = "Vào mục Cá nhân → Bảo mật & Đăng nhập → Đăng nhập bằng vân tay và xác thực vân tay của thiết bị để kích hoạt."
    )
)

@Composable
fun FaqScreen(
    items: List<FaqItemUi>,
    onBackClick: () -> Unit,
    onContactSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProfileOtherTopBar(
                    title = stringResource(R.string.title_faq),
                    onBackClick = onBackClick
                )
            },
            bottomBar = {
                Card(
                    onClick = onContactSupportClick,
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingM),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_email),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(dimens.spacingM))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vẫn cần thêm hỗ trợ?",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Gửi góp ý hoặc câu hỏi trực tiếp cho đội ngũ StudentFood",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                item(key = "faq_header") {
                    Text(
                        text = stringResource(R.string.title_faq),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = dimens.spacingXs)
                    )
                }

                itemsIndexed(items) { idx, item ->
                    val expanded = expandedIndex == idx
                    Card(
                        shape = RoundedCornerShape(dimens.radiusM),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedIndex = if (expanded) null else idx
                                }
                                .padding(dimens.spacingM)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.question,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = item.answer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = dimens.spacingS)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "FaqScreen - Light")
@Composable
private fun FaqScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        FaqScreen(DEFAULT_FAQ_ITEMS, {}, {})
    }
}

@Preview(showBackground = true, name = "FaqScreen - Dark")
@Composable
private fun FaqScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        FaqScreen(DEFAULT_FAQ_ITEMS, {}, {})
    }
}
