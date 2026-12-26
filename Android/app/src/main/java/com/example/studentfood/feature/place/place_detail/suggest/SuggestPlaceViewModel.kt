package com.example.studentfood.feature.place.place_detail.suggest

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.place.PlaceSuggestion
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class SuggestPlaceViewModel @Inject constructor(
    private val placeUseCases: PlaceUseCases,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    enum class UiState {
        IDLE, LOADING, SUCCESS, ERROR
    }

    private val uiState = MutableLiveData<UiState?>(UiState.IDLE)
    private val errorMessage = MutableLiveData<String?>()
    private val submitSuccess = MutableLiveData<Boolean?>(false)

    private var currentSuggestion: PlaceSuggestion? = null

    fun getUiState(): LiveData<UiState?> {
        return uiState
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun getSubmitSuccess(): LiveData<Boolean?> {
        return submitSuccess
    }

    fun submitSuggestion(suggestion: PlaceSuggestion?) {
        this.currentSuggestion = suggestion

        uiState.setValue(UiState.LOADING)

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    placeUseCases.submitPlaceSuggestion(suggestion).await()
                }
                uiState.setValue(UiState.SUCCESS)
                submitSuccess.setValue(true)

                val user = userRepository.getCurrentUser()
                val userId =
                    if (user != null && user.userId != null) user.userId else userRepository.getCurrentUserId()
                if (userId != null && !userId.trim { it <= ' ' }.isEmpty()) {
                    val name =
                        if (suggestion != null && suggestion.getPlaceName() != null) suggestion.getPlaceName() else "mới"
                    val noti = Notification(
                        UUID.randomUUID().toString(),
                        userId,
                        "Đề xuất quán mới thành công 🍜",
                        "Đề xuất quán ăn '" + name + "' của bạn đã được gửi xét duyệt. Cảm ơn bạn!",
                        Notification.NotificationType.PLACE
                    )
                    noti.setRefType("PLACE")
                    launch(Dispatchers.IO) {
                        try {
                            notificationRepository.createNotification(noti).await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                uiState.setValue(UiState.ERROR)
                errorMessage.setValue(error.message ?: "Có lỗi xảy ra")
            }
        }
    }

    fun resetState() {
        uiState.setValue(UiState.IDLE)
        errorMessage.setValue(null)
        submitSuccess.setValue(false)
    }
}
