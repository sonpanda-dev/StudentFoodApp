package com.example.studentfood.feature.community.feed.create

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.data.remote.datasource.StorageDataSource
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreatePostViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val notificationRepository: NotificationRepository,
    private val storageDataSource: StorageDataSource,
    private val videoStorageService: VideoStorageService,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val currentUserLiveData = MutableLiveData<User?>()
    private val selectedImagesLiveData = MutableLiveData<MutableList<String>?>(ArrayList())
    private val selectedVideoFlagsLiveData = MutableLiveData<MutableList<Boolean>?>(ArrayList())
    private val selectedMediaPreviewLiveData = MutableLiveData<MutableList<Image?>?>(ArrayList())
    private val selectedLocationLiveData = MutableLiveData<String?>("")
    private val toastMessageLiveData = MutableLiveData<String?>()
    private val postCreatedLiveData = MutableLiveData<Post?>()
    private val visibilityLiveData = MutableLiveData<Post.Visibility?>(Post.Visibility.PUBLIC)
    private val isPostingLiveData = MutableLiveData<Boolean?>(false)

    private var editingPost: Post? = null
    private var targetUniversityId: String? = null
    private var targetUniversityName: String? = null
    private var targetUniversityShortName: String? = null

    init {
        currentUserLiveData.value = userRepository.getCurrentUser()
    }

    fun setTargetUniversity(universityId: String?, universityName: String?) {
        setTargetUniversity(universityId, universityName, null)
    }

    fun setTargetUniversity(
        universityId: String?,
        universityName: String?,
        universityShortName: String?
    ) {
        this.targetUniversityId = universityId
        this.targetUniversityName = universityName
        this.targetUniversityShortName = universityShortName
    }

    fun getTargetUniversityName(): String? {
        if (!targetUniversityName.isNullOrEmpty()) return targetUniversityName
        return currentUserLiveData.value?.universityName
    }

    fun getCurrentUserLiveData(): LiveData<User?> = currentUserLiveData
    fun getSelectedImagesLiveData(): LiveData<MutableList<String>?> = selectedImagesLiveData
    fun getSelectedMediaPreviewLiveData(): LiveData<MutableList<Image?>?> = selectedMediaPreviewLiveData
    fun getSelectedLocationLiveData(): LiveData<String?> = selectedLocationLiveData
    fun getToastMessageLiveData(): LiveData<String?> = toastMessageLiveData
    fun getPostCreatedLiveData(): LiveData<Post?> = postCreatedLiveData
    fun getVisibilityLiveData(): LiveData<Post.Visibility?> = visibilityLiveData
    fun getIsPostingLiveData(): LiveData<Boolean?> = isPostingLiveData

    fun consumePostCreated() {
        postCreatedLiveData.value = null
    }

    fun consumeToastMessage() {
        toastMessageLiveData.value = null
    }

    fun refreshCurrentUser() {
        currentUserLiveData.value = userRepository.getCurrentUser()
    }

    fun resetForCreate() {
        editingPost = null
        postCreatedLiveData.value = null
        toastMessageLiveData.value = null
        selectedImagesLiveData.value = ArrayList()
        selectedVideoFlagsLiveData.value = ArrayList()
        selectedMediaPreviewLiveData.value = ArrayList()
        selectedLocationLiveData.value = ""
        visibilityLiveData.value = Post.Visibility.PUBLIC
        isPostingLiveData.value = false
        currentUserLiveData.value = userRepository.getCurrentUser()
    }

    fun addSelectedMedia(uri: Uri?, isVideo: Boolean) {
        if (uri == null) return
        val currentList = selectedImagesLiveData.value?.toMutableList() ?: ArrayList()
        val videoFlags = selectedVideoFlagsLiveData.value?.toMutableList() ?: ArrayList()
        if (isVideo && videoFlags.contains(true)) {
            toastMessageLiveData.value = "Mỗi bài viết chỉ thêm được một video"
            return
        }
        currentList.add(uri.toString())
        videoFlags.add(isVideo)
        selectedImagesLiveData.value = currentList
        selectedVideoFlagsLiveData.value = videoFlags
        updateMediaPreview(currentList, videoFlags)
    }

    fun setVisibility(visibility: Post.Visibility?) {
        visibilityLiveData.value = visibility
    }

    fun setLocation(location: String?) {
        selectedLocationLiveData.value = location
    }

    fun fetchCurrentLocation(context: Context) {
        if (!locationRepository.isGpsEnabled()) {
            toastMessageLiveData.value = "Vui lòng bật GPS để lấy vị trí"
            return
        }

        viewModelScope.launch {
            isPostingLiveData.value = true
            try {
                val address = withContext(Dispatchers.IO) {
                    val location = locationRepository.getCurrentLocation().await()
                    GeocodingHelper.getAddressSync(
                        context,
                        location.latitude,
                        location.longitude
                    ) ?: "Vị trí không xác định"
                }
                selectedLocationLiveData.value = address
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Fetch location failed", error)
                toastMessageLiveData.value = "Không thể lấy vị trí hiện tại"
            } finally {
                isPostingLiveData.value = false
            }
        }
    }

    fun removeImageAt(position: Int) {
        val currentList = selectedImagesLiveData.value?.toMutableList() ?: return
        if (position in currentList.indices) {
            currentList.removeAt(position)
            val videoFlags = selectedVideoFlagsLiveData.value?.toMutableList() ?: ArrayList()
            if (position in videoFlags.indices) videoFlags.removeAt(position)
            selectedImagesLiveData.value = currentList
            selectedVideoFlagsLiveData.value = videoFlags
            updateMediaPreview(currentList, videoFlags)
        }
    }

    fun setEditPost(post: Post?) {
        if (post == null) return
        this.editingPost = post
        selectedLocationLiveData.value = post.location
        visibilityLiveData.value = post.visibility

        val images = ArrayList<String>()
        val videoFlags = ArrayList<Boolean>()
        post.images?.filterNotNull()?.forEach { img ->
            val v = img.getImageValue()
            if (!v.isNullOrBlank()) {
                images.add(v)
                videoFlags.add(img.type == Image.ImageType.VIDEO)
            }
        }
        selectedImagesLiveData.value = images
        selectedVideoFlagsLiveData.value = videoFlags
        updateMediaPreview(images, videoFlags)
    }

    fun submitPost(content: String?) {
        submitPost("", content)
    }

    fun submitPost(title: String?, content: String?) {
        if (isPostingLiveData.value == true) return
        val images = selectedImagesLiveData.value ?: emptyList()
        val videoFlags = selectedVideoFlagsLiveData.value ?: emptyList()
        val location = selectedLocationLiveData.value
        val currentUser = userRepository.getCurrentUser() ?: currentUserLiveData.value
        if (currentUser != null && currentUserLiveData.value != currentUser) {
            currentUserLiveData.value = currentUser
        }

        val hasContent = !content.isNullOrBlank()
        val hasImages = images.isNotEmpty()

        if (!hasContent && !hasImages) {
            toastMessageLiveData.value = "Hãy nhập nội dung hoặc chọn ảnh"
            return
        }

        val uid = currentUser?.userId
        if (uid.isNullOrBlank()) {
            toastMessageLiveData.value = "Bạn cần đăng nhập để đăng bài"
            return
        }

        val post = editingPost ?: Post()
        if (editingPost == null) {
            post.postId = "POST_${UUID.randomUUID()}"
            post.timestamp = System.currentTimeMillis()
            post.userId = uid
            post.userName = currentUser.fullName
            post.userAvatar = currentUser.avatarUrl
        } else {
            post.isEdited = true
        }
        post.updatedAt = System.currentTimeMillis()
        post.title = title?.trim().orEmpty()
        post.content = content?.trim().orEmpty()
        post.location = location?.trim()?.takeIf { it.isNotEmpty() }
        post.visibility = visibilityLiveData.value ?: Post.Visibility.PUBLIC

        if (!targetUniversityId.isNullOrEmpty()) {
            post.universityId = targetUniversityId
            post.universityName = targetUniversityName
            var shortName = targetUniversityShortName
            if (shortName.isNullOrEmpty() && targetUniversityId == currentUser.getUniversityId()) {
                shortName = currentUser.universityShortName
            }
            post.universityShortName = shortName
        } else if (editingPost == null) {
            post.universityId = null
            post.universityName = null
            post.universityShortName = null
        }

        isPostingLiveData.value = true
        viewModelScope.launch {
            try {
                val success = withContext(Dispatchers.IO) {
                    val uploadedImages = ArrayList<Image>(images.size)
                    for (index in images.indices) {
                        val uriString = images[index]
                        val isVideo = index < videoFlags.size && videoFlags[index]

                        val image = if (uriString.startsWith("http")) {
                            Image().apply {
                                imageId = UUID.randomUUID().toString()
                                refId = post.postId
                                refType = Image.RefType.POST
                                setImageValue(uriString)
                                source = Image.ImageSource.URL
                                type = if (isVideo) Image.ImageType.VIDEO else Image.ImageType.NORMAL
                                sortOrder = index
                                isPrimary = index == 0
                            }
                        } else {
                            val path = "community/posts/$uid/${post.postId}/$index" +
                                if (isVideo) ".mp4" else ".jpg"
                            val url = if (isVideo) {
                                videoStorageService.uploadVideo(path, Uri.parse(uriString)).await()
                            } else {
                                storageDataSource.uploadImage(path, Uri.parse(uriString)).await()
                            }
                            Image().apply {
                                imageId = UUID.randomUUID().toString()
                                refId = post.postId
                                refType = Image.RefType.POST
                                setImageValue(url)
                                source = if (url.startsWith("http")) {
                                    Image.ImageSource.URL
                                } else {
                                    Image.ImageSource.LOCAL
                                }
                                type = if (isVideo) Image.ImageType.VIDEO else Image.ImageType.NORMAL
                                sortOrder = index
                                isPrimary = index == 0
                            }
                        }
                        uploadedImages.add(image)
                    }

                    post.images = uploadedImages
                    post.videoUrl = uploadedImages
                        .firstOrNull { it.type == Image.ImageType.VIDEO }
                        ?.getImageValue()
                    if (editingPost != null) {
                        postRepository.updatePost(post).await()
                        true
                    } else {
                        postRepository.insert(post).await()
                    }
                }

                isPostingLiveData.value = false
                if (success == true) {
                    postCreatedLiveData.value = post
                    if (editingPost == null) {
                        val noti = Notification(
                            UUID.randomUUID().toString(),
                            uid,
                            "Đăng bài viết thành công 🎉",
                            "Bài viết '${post.displayTitle}' của bạn đã được đăng lên bảng tin StudentFood.",
                            Notification.NotificationType.POST
                        ).apply {
                            setRefId(post.postId)
                            setRefType("POST")
                            setActionType("OPEN_POST")
                        }
                        viewModelScope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    notificationRepository.createNotification(noti).await()
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.e(TAG, "Lỗi tạo thông báo đăng bài", e)
                            }
                        }
                    }
                } else {
                    toastMessageLiveData.value = if (editingPost != null) {
                        "Không thể cập nhật bài viết"
                    } else {
                        "Không thể đăng bài viết lên máy chủ"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Failed to upload selected media or save the post", error)
                isPostingLiveData.value = false
                val prefix = if (editingPost != null) "Cập nhật" else "Đăng"
                toastMessageLiveData.value = "$prefix bài thất bại: ${error.localizedMessage}"
            }
        }
    }

    private fun updateMediaPreview(uris: List<String>, videoFlags: List<Boolean>) {
        val previews: MutableList<Image?> = ArrayList()
        for (index in uris.indices) {
            val preview = Image().apply {
                setImageValue(uris[index])
                source = Image.ImageSource.LOCAL
                type = if (index < videoFlags.size && videoFlags[index]) {
                    Image.ImageType.VIDEO
                } else {
                    Image.ImageType.NORMAL
                }
            }
            previews.add(preview)
        }
        selectedMediaPreviewLiveData.value = previews
    }

    companion object {
        private const val TAG = "CreatePostViewModel"
    }
}
