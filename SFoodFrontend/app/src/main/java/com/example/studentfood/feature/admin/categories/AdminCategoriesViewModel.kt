package com.example.studentfood.feature.admin.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.api.CategoryApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class AdminCategory(val id: String, val name: String, val icon: String?, val order: Int, val active: Boolean)
data class AdminCategoriesState(
    val categories: List<AdminCategory> = emptyList(),
    val loading: Boolean = false,
    val saving: Boolean = false,
    val isReordering: Boolean = false,
    val hasOrderChanges: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

@HiltViewModel
class AdminCategoriesViewModel @Inject constructor(private val api: CategoryApiService) : ViewModel() {
    private val _state = MutableStateFlow(AdminCategoriesState())
    val state = _state.asStateFlow()
    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { api.getAllCategories().await() }
                val rows = response.data.orEmpty().mapNotNull { dto ->
                    val id = dto["categoryId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" } ?: return@mapNotNull null
                    val name = dto["name"]?.toString()?.takeIf { it != "null" }.orEmpty()
                    val icon = (dto["iconUrl"] ?: dto["icon"])?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                    val order = ((dto["displayOrder"] ?: dto["sortOrder"]) as? Number)?.toInt() ?: 0
                    val active = (dto["active"] as? Boolean) ?: false
                    AdminCategory(id, name, icon, order, active)
                }
                _state.update { it.copy(categories = rows, loading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Không tải được danh mục") }
            }
        }
    }

    fun save(category: AdminCategory?, name: String, icon: String, order: Int, active: Boolean) {
        if (name.isBlank()) { _state.update { it.copy(error = "Tên danh mục không được để trống") }; return }
        val body = mapOf("name" to name.trim(), "icon" to icon.trim(), "sortOrder" to order, "active" to active)
        _state.update { it.copy(saving = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (category == null) api.createCategory(body).await() else api.updateCategory(category.id, body).await()
                }
                _state.update { it.copy(saving = false, message = if (category == null) "Đã tạo danh mục" else "Đã cập nhật danh mục") }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, error = e.message ?: "Không lưu được danh mục") }
            }
        }
    }

    fun toggle(category: AdminCategory) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    api.updateCategoryStatus(category.id, mapOf("active" to !category.active)).await()
                }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Không đổi được trạng thái") }
            }
        }
    }

    fun delete(category: AdminCategory) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    api.deleteCategory(category.id).await()
                }
                _state.update { it.copy(message = "Đã xóa danh mục") }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Không xóa được danh mục") }
            }
        }
    }

    fun startReorder() {
        if (_state.value.categories.size < 2) return
        _state.update { it.copy(isReordering = true, hasOrderChanges = false, error = null, message = null) }
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        _state.update { st ->
            if (fromIndex !in st.categories.indices || toIndex !in st.categories.indices || fromIndex == toIndex) return@update st
            val mutable = st.categories.toMutableList()
            val moved = mutable.removeAt(fromIndex)
            mutable.add(toIndex, moved)
            val reindexed = mutable.mapIndexed { idx, item -> item.copy(order = idx + 1) }
            st.copy(categories = reindexed, hasOrderChanges = true)
        }
    }

    fun cancelReorder() {
        val hadChanges = _state.value.hasOrderChanges
        _state.update { it.copy(isReordering = false, hasOrderChanges = false) }
        if (hadChanges) load()
    }

    fun saveOrder() {
        val ids = _state.value.categories.map { it.id }
        if (ids.isEmpty()) return
        _state.update { it.copy(saving = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    api.reorderCategories(mapOf("orderedIds" to ids)).await()
                }
                val rows = response.data.orEmpty().mapNotNull { dto ->
                    val id = dto["categoryId"]?.toString()?.takeIf { it.isNotBlank() && it != "null" } ?: return@mapNotNull null
                    val name = dto["name"]?.toString()?.takeIf { it != "null" }.orEmpty()
                    val icon = (dto["iconUrl"] ?: dto["icon"])?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                    val order = ((dto["displayOrder"] ?: dto["sortOrder"]) as? Number)?.toInt() ?: 0
                    val active = (dto["active"] as? Boolean) ?: false
                    AdminCategory(id, name, icon, order, active)
                }
                _state.update {
                    it.copy(
                        categories = if (rows.isNotEmpty()) rows else it.categories,
                        saving = false,
                        isReordering = false,
                        hasOrderChanges = false,
                        message = "Đã lưu thứ tự danh mục"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, error = e.message ?: "Không lưu được thứ tự danh mục") }
            }
        }
    }
}
