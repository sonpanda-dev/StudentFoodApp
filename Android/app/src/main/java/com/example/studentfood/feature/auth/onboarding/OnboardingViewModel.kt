package com.example.studentfood.feature.auth.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.R
import com.example.studentfood.domain.model.common.OnboardingItem
import com.example.studentfood.domain.model.common.OnboardingItem.ShowcaseType
import com.example.studentfood.domain.usecase.common.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel của màn hình Onboarding, dùng StateFlow + Channel cho sự kiện một lần.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _events = Channel<OnboardingEvent>(Channel.BUFFERED)
    val events: Flow<OnboardingEvent> = _events.receiveAsFlow()

    init {
        initOnboardingItems()
    }

    fun initOnboardingItems() {
        if (_uiState.value.items.isNotEmpty()) return

        val items = listOf(
            OnboardingItem(
                ShowcaseType.DISCOVER,
                "Khám phá quanh trường",
                R.drawable.ic_location,
                "Khám phá ẩm thực",
                "Tìm kiếm những món ăn ngon nhất quanh khu vực trường học của bạn.",
                R.drawable.ic_search,
                "Bản đồ trực quan",
                "Giá sinh viên rõ ràng"
            ),
            OnboardingItem(
                ShowcaseType.COMMUNITY,
                "Review thật • Chất sinh viên",
                R.drawable.ic_community,
                "Cộng đồng sinh viên",
                "Chia sẻ đánh giá và kinh nghiệm ăn uống cùng bạn bè.",
                R.drawable.ic_check_circle,
                "Review xác thực GPS",
                "Hội bạn cùng gu"
            ),
            OnboardingItem(
                ShowcaseType.REWARDS,
                "Đặc quyền thẻ sinh viên",
                R.drawable.ic_promo,
                "Ưu đãi đặc quyền",
                "Nhận voucher và khuyến mãi dành riêng cho sinh viên.",
                R.drawable.ic_promo,
                "Voucher độc quyền",
                "Check-in tích điểm"
            )
        )
        _uiState.update { it.copy(items = items) }
    }

    fun setCurrentPage(page: Int) {
        _uiState.update { it.copy(currentPage = page) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            completeOnboardingUseCase.execute()
            _events.send(OnboardingEvent.Completed)
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            completeOnboardingUseCase.execute()
            _events.send(OnboardingEvent.Skipped)
        }
    }
}
