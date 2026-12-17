package com.example.studentfood.feature.admin.banners

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.api.BannerApiService
import com.example.studentfood.data.remote.api.MediaApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

data class AdminBanner(
    val id: String,
    val title: String,
    val imageUrl: String,
    val actionType: String?,
    val actionTarget: String?,
    val sortOrder: Int,
    val isActive: Boolean,
    val startDate: String?,
    val endDate: String?
)

data class AdminBannersState(
    val banners: List<AdminBanner> = emptyList(),
    val loading: Boolean = false,
    val saving: Boolean = false,
    val isReordering: Boolean = false,
    val hasOrderChanges: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

@HiltViewModel
class AdminBannersViewModel @Inject constructor(
    private val api: BannerApiService,
    private val mediaApi: MediaApiService
) : ViewModel() {
    private val _state = MutableStateFlow(AdminBannersState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { api.getAllBanners().await() }
                val rows = response.data.orEmpty().mapNotNull { m ->
                    val id = m["bannerId"]?.toString() ?: return@mapNotNull null
                    AdminBanner(
                        id,
                        m["title"]?.toString().orEmpty(),
                        m["imageUrl"]?.toString().orEmpty(),
                        m["actionType"]?.toString(),
                        m["actionTarget"]?.toString(),
                        (m["sortOrder"] as? Number)?.toInt() ?: 0,
                        m["isActive"] as? Boolean ?: false,
                        m["startDate"]?.toString(),
                        m["endDate"]?.toString()
                    )
                }
                _state.update { it.copy(banners = rows, loading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = e.message ?: "Không tải được banner"
                    )
                }
            }
        }
    }

    fun uploadImage(resolver: ContentResolver, uri: Uri, onUploaded: (String) -> Unit) {
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalArgumentException("Không đọc được ảnh đã chọn")
                    val mime = resolver.getType(uri) ?: "image/jpeg"
                    val part = MultipartBody.Part.createFormData(
                        "file",
                        "banner_image",
                        bytes.toRequestBody(mime.toMediaTypeOrNull())
                    )
                    val folder = "banners".toRequestBody("text/plain".toMediaTypeOrNull())
                    mediaApi.uploadMedia(part, folder).await()
                }
                val url = response.data?.get("url")?.toString()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                _state.update {
                    it.copy(
                        saving = false,
                        error = if (url.isNullOrBlank()) "Cloudinary không trả về URL ảnh" else null
                    )
                }
                if (!url.isNullOrBlank()) onUploaded(url)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        saving = false,
                        error = e.message ?: "Tải ảnh thất bại"
                    )
                }
            }
        }
    }

    fun save(
        id: String?,
        title: String,
        imageUrl: String,
        actionType: String,
        actionTarget: String,
        sort: Int,
        active: Boolean,
        startDate: String,
        endDate: String
    ) {
        if (title.isBlank() || imageUrl.isBlank()) {
            _state.update { it.copy(error = "Nhập tiêu đề và URL ảnh.") }; return
        }
        val body = mapOf(
            "title" to title.trim(),
            "imageUrl" to imageUrl.trim(),
            "actionType" to actionType.trim().ifBlank { "" },
            "actionTarget" to actionTarget.trim().ifBlank { "" },
            "sortOrder" to sort,
            "isActive" to active,
            "startDate" to startDate.trim().ifBlank { "" },
            "endDate" to endDate.trim().ifBlank { "" })
        _state.update { it.copy(saving = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (id == null) api.createBanner(body).await() else api.updateBanner(id, body).await()
                }
                _state.update {
                    it.copy(
                        saving = false,
                        message = if (id == null) "Đã tạo banner" else "Đã cập nhật banner"
                    )
                }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        saving = false,
                        error = e.message ?: "Không lưu được banner"
                    )
                }
            }
        }
    }

    fun toggle(banner: AdminBanner) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    api.updateBannerStatus(banner.id, mapOf("isActive" to !banner.isActive)).await()
                }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "Không đổi được trạng thái"
                    )
                }
            }
        }
    }

    fun delete(banner: AdminBanner) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    api.deleteBanner(banner.id).await()
                }
                _state.update { it.copy(message = "Đã xóa banner") }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Không xóa được banner") }
            }
        }
    }

    fun startReorder() {
        if (_state.value.banners.size < 2) return
        _state.update {
            it.copy(
                isReordering = true,
                hasOrderChanges = false,
                error = null,
                message = null
            )
        }
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        _state.update { st ->
            if (fromIndex !in st.banners.indices || toIndex !in st.banners.indices || fromIndex == toIndex) return@update st
            val mutable = st.banners.toMutableList()
            val moved = mutable.removeAt(fromIndex)
            mutable.add(toIndex, moved)
            val reindexed = mutable.mapIndexed { idx, item -> item.copy(sortOrder = idx + 1) }
            st.copy(banners = reindexed, hasOrderChanges = true)
        }
    }

    fun cancelReorder() {
        val hadChanges = _state.value.hasOrderChanges
        _state.update { it.copy(isReordering = false, hasOrderChanges = false) }
        if (hadChanges) load()
    }

    fun saveOrder() {
        val ids = _state.value.banners.map { it.id }
        if (ids.isEmpty()) return
        _state.update { it.copy(saving = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    api.reorderBanners(mapOf("orderedIds" to ids)).await()
                }
                val rows = response.data.orEmpty().mapNotNull { m ->
                    val id = m["bannerId"]?.toString() ?: return@mapNotNull null
                    AdminBanner(
                        id,
                        m["title"]?.toString().orEmpty(),
                        m["imageUrl"]?.toString().orEmpty(),
                        m["actionType"]?.toString(),
                        m["actionTarget"]?.toString(),
                        (m["sortOrder"] as? Number)?.toInt() ?: 0,
                        m["isActive"] as? Boolean ?: false,
                        m["startDate"]?.toString(),
                        m["endDate"]?.toString()
                    )
                }
                _state.update {
                    it.copy(
                        banners = if (rows.isNotEmpty()) rows else it.banners,
                        saving = false,
                        isReordering = false,
                        hasOrderChanges = false,
                        message = "Đã lưu thứ tự banner"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        saving = false,
                        error = e.message ?: "Không lưu được thứ tự banner"
                    )
                }
            }
        }
    }
}
