package com.example.studentfood.feature.place.place_detail.highlight

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.place.PlaceHighlight
import com.example.studentfood.domain.repository.place.PlaceHighlightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class PlaceHighlightViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: PlaceHighlightRepository,
    private val storageDataSource: StorageDataSource
) : ViewModel() {
    private val highlights =
        MutableLiveData<MutableList<PlaceHighlight?>?>(ArrayList<PlaceHighlight?>())
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val isSaving = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    private val successMessage = MutableLiveData<String?>()

    private var currentPlaceId: String? = null

    fun load(placeId: String?) {
        if (placeId.isNullOrEmpty()) return
        this.currentPlaceId = placeId
        isLoading.value = true
        viewModelScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    repository.getByPlace(placeId).await()
                }
                isLoading.value = false
                highlights.value = list?.map { it }?.toMutableList() ?: ArrayList()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                isLoading.value = false
                highlights.value = ArrayList()
                errorMessage.value = "Không tải được tin nổi bật"
            }
        }
    }

    /** Tạo mới hoặc cập nhật highlight. coverUri != null -> upload ảnh bìa lên R2 trước.  */
    fun save(highlight: PlaceHighlight?, coverUri: Uri?) {
        if (highlight == null || currentPlaceId == null) return
        highlight.placeId = currentPlaceId
        isSaving.value = true

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val url = if (coverUri != null) {
                        val mime = context.contentResolver.getType(coverUri).orEmpty()
                        val isVideo = mime.startsWith("video/") ||
                            coverUri.toString().lowercase().let {
                                it.endsWith(".mp4") || it.endsWith(".mov") || it.endsWith(".webm")
                            }
                        val ext = if (isVideo) "mp4" else "jpg"
                        val path = "place_highlights/$currentPlaceId/${UUID.randomUUID()}.$ext"
                        storageDataSource.uploadImage(path, coverUri).await()
                    } else {
                        highlight.coverImageUrl.orEmpty()
                    }
                    if (!url.isNullOrBlank()) {
                        highlight.coverImageUrl = url
                    }
                    if (highlight.id.isNullOrEmpty()) {
                        repository.add(highlight).await()
                    } else {
                        repository.update(highlight).await()
                    }
                }
                isSaving.value = false
                successMessage.value = "Đã lưu tin nổi bật"
                load(currentPlaceId)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                isSaving.value = false
                errorMessage.value = "Lưu thất bại: ${error.message.orEmpty()}"
            }
        }
    }

    fun delete(id: String?) {
        if (id.isNullOrEmpty()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(id).await()
                }
                successMessage.value = "Đã xóa tin nổi bật"
                load(currentPlaceId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errorMessage.value = "Xóa thất bại"
            }
        }
    }

    fun clearMessages() {
        errorMessage.value = null
        successMessage.value = null
    }

    fun getHighlights(): LiveData<MutableList<PlaceHighlight?>?> {
        return highlights
    }

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getIsSaving(): LiveData<Boolean?> {
        return isSaving
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun getSuccessMessage(): LiveData<String?> {
        return successMessage
    }
}
