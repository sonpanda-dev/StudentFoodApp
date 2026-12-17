package com.example.studentfood.feature.community.video.create

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.media.video.VideoCompressionHelper
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.LocationRepository
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.service.VideoStorageService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel chịu trách nhiệm xử lý upload video ngắn, tạo bài viết Reels độc lập.
 * Tích hợp chuẩn:
 * 1. Kiểm tra giới hạn dung lượng & thời lượng
 * 2. Tự động nén video phía client trước khi upload
 * 3. Hỗ trợ hệ thống Video Storage đa tầng (Firebase / Cloudinary / AWS S3 / R2)
 */
@HiltViewModel
class CreateVideoViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val notificationRepository: NotificationRepository,
    private val videoStorageService: VideoStorageService,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _currentUserLiveData = MutableLiveData<User?>()
    val currentUserLiveData: LiveData<User?> = _currentUserLiveData

    private val _selectedVideoUriLiveData = MutableLiveData<Uri?>(null)
    val selectedVideoUriLiveData: LiveData<Uri?> = _selectedVideoUriLiveData

    private val _videoInfoSummaryLiveData = MutableLiveData("")
    val videoInfoSummaryLiveData: LiveData<String> = _videoInfoSummaryLiveData

    private val _selectedLocationLiveData = MutableLiveData("")
    val selectedLocationLiveData: LiveData<String> = _selectedLocationLiveData

    private val _isUploadingLiveData = MutableLiveData(false)
    val isUploadingLiveData: LiveData<Boolean> = _isUploadingLiveData

    private val _toastMessageLiveData = MutableLiveData<String?>()
    val toastMessageLiveData: LiveData<String?> = _toastMessageLiveData

    private val _videoCreatedLiveData = MutableLiveData<Post?>()
    val videoCreatedLiveData: LiveData<Post?> = _videoCreatedLiveData

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        val user = userRepository.getCurrentUser()
        _currentUserLiveData.value = user
        val userId = user?.userId
        if (!userId.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    userRepository.observeUser(userId)
                        .asFlow()
                        .flowOn(Dispatchers.IO)
                        .collect { observed -> _currentUserLiveData.value = observed }
                } catch (e: CancellationException) {
                    throw e
                } catch (throwable: Exception) {
                    Log.e(TAG, "Error observing user", throwable)
                }
            }
        }
    }

    fun setVideoUri(uri: Uri?, infoSummary: String?) {
        _selectedVideoUriLiveData.value = uri
        _videoInfoSummaryLiveData.value = infoSummary.orEmpty()
    }

    fun setLocation(location: String?) {
        _selectedLocationLiveData.value = location.orEmpty()
    }

    fun fetchCurrentLocation(context: Context) {
        if (!locationRepository.isGpsEnabled()) {
            _toastMessageLiveData.value = "Vui lòng bật GPS để lấy vị trí"
            return
        }

        viewModelScope.launch {
            _isUploadingLiveData.value = true
            try {
                val address = withContext(Dispatchers.IO) {
                    val location = locationRepository.getCurrentLocation().await()
                    GeocodingHelper.getAddressSync(context, location.latitude, location.longitude)
                        ?: "Vị trí không xác định"
                }
                _selectedLocationLiveData.value = address
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Fetch location failed", error)
                _toastMessageLiveData.value = "Không thể lấy vị trí hiện tại"
            } finally {
                _isUploadingLiveData.value = false
            }
        }
    }

    fun submitVideo(caption: String?, context: Context) {
        if (_isUploadingLiveData.value == true) return

        val videoUri = _selectedVideoUriLiveData.value
        if (videoUri == null) {
            _toastMessageLiveData.value = "Vui lòng chọn video để đăng"
            return
        }

        val currentUser = _currentUserLiveData.value
        val currentUserId = currentUser?.userId?.trim()
        if (currentUser == null || currentUserId.isNullOrEmpty()) {
            _toastMessageLiveData.value = "Bạn cần đăng nhập để đăng video"
            return
        }

        val location = _selectedLocationLiveData.value
        val postId = "POST_VID_${UUID.randomUUID()}"
        val trimmedCaption = caption?.trim().orEmpty()
        val now = System.currentTimeMillis()

        val post = Post().apply {
            this.postId = postId
            this.timestamp = now
            updatedAt = now
            userId = currentUserId
            userName = currentUser.fullName
            userAvatar = currentUser.avatarUrl
            title = if (trimmedCaption.isNotEmpty()) {
                if (trimmedCaption.length > 30) "${trimmedCaption.take(30)}..." else trimmedCaption
            } else {
                "Video ngắn"
            }
            content = trimmedCaption
            this.location = location?.trim()?.takeIf { it.isNotEmpty() }
            visibility = Post.Visibility.PUBLIC
        }

        _isUploadingLiveData.value = true
        val path = "community/posts/$currentUserId/$postId/0.mp4"

        viewModelScope.launch {
            try {
                val success = withContext(Dispatchers.IO) {
                    val optimizedUri = VideoCompressionHelper.compressIfNeeded(context, videoUri).await()
                    val downloadUrl = videoStorageService.uploadVideo(path, optimizedUri).await()
                    val videoImage = Image().apply {
                        imageId = UUID.randomUUID().toString()
                        refId = postId
                        refType = Image.RefType.POST
                        setImageValue(downloadUrl)
                        source = if (downloadUrl.startsWith("http")) {
                            Image.ImageSource.URL
                        } else {
                            Image.ImageSource.LOCAL
                        }
                        type = Image.ImageType.VIDEO
                        sortOrder = 0
                        isPrimary = true
                    }

                    post.images = arrayListOf(videoImage)
                    post.videoUrl = downloadUrl
                    postRepository.insert(post).await()
                }

                if (success == true) {
                    _videoCreatedLiveData.value = post
                    val noti = Notification(
                        UUID.randomUUID().toString(),
                        currentUserId,
                        "Đăng video ngắn thành công 🎬",
                        "Video ngắn của bạn đã được tối ưu và đăng lên luồng StudentFood Reels.",
                        Notification.NotificationType.POST
                    ).apply {
                        refId = post.postId
                        refType = "POST"
                        actionType = "OPEN_POST"
                    }
                    try {
                        withContext(Dispatchers.IO) {
                            notificationRepository.createNotification(noti).await()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Lỗi tạo thông báo đăng video", e)
                    }
                } else {
                    _toastMessageLiveData.value = "Không thể lưu video lên máy chủ"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error uploading video", error)
                _toastMessageLiveData.value =
                    "Lỗi khi tải video: ${error.message ?: "Không xác định"}"
            } finally {
                _isUploadingLiveData.value = false
            }
        }
    }

    companion object {
        private const val TAG = "CreateVideoViewModel"
    }
}
