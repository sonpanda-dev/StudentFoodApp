package com.example.studentfood.feature.community.group

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.community.CommunityGroup
import com.example.studentfood.domain.repository.community.CommunityGroupRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class CommunityGroupViewModel @Inject constructor(
    private val repository: CommunityGroupRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val groupsLiveData = MutableLiveData<MutableList<CommunityGroup?>?>()
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    private val actionMessage = MutableLiveData<String?>()

    init {
        Log.d(TAG, "CommunityGroupViewModel constructor called")

        loadGroups()
    }

    // ===================== LOAD DATA =====================
    fun loadGroups() {
        isLoading.setValue(true)

        viewModelScope.launch {
            try {
                val groups = withContext(Dispatchers.IO) {
                    repository.getAllActive().await()
                }
                applyMembershipState(groups?.filterNotNull()?.toMutableList() ?: ArrayList())
                isLoading.setValue(false)
                Log.d(
                    TAG,
                    "Loaded " + (if (groups == null) 0 else groups.size) + " community groups"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error loading groups", error)
                errorMessage.setValue("Không thể tải danh sách nhóm")
                isLoading.setValue(false)
                groupsLiveData.setValue(ArrayList<CommunityGroup?>())
            }
        }
    }

    fun searchGroups(query: String?) {
        if (query == null || query.trim { it <= ' ' }.isEmpty()) {
            loadGroups()
            return
        }

        isLoading.setValue(true)

        viewModelScope.launch {
            try {
                val groups = withContext(Dispatchers.IO) {
                    repository.search(query).await()
                }
                applyMembershipState(groups!!)
                isLoading.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error searching groups", error)
                errorMessage.setValue("Không thể tìm kiếm nhóm")
                isLoading.setValue(false)
            }
        }
    }

    fun loadGroupsByCategory(category: String?) {
        if (category == null || category.trim { it <= ' ' }.isEmpty()) {
            loadGroups()
            return
        }

        isLoading.setValue(true)

        viewModelScope.launch {
            try {
                val groups = withContext(Dispatchers.IO) {
                    repository.getByCategory(category).await()
                }
                applyMembershipState(groups!!)
                isLoading.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error loading groups by category", error)
                errorMessage.setValue("Không thể tải nhóm theo danh mục")
                isLoading.setValue(false)
            }
        }
    }

    private fun applyMembershipState(groups: MutableList<CommunityGroup>) {
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) {
            for (group in groups) group.isJoined = false
            groupsLiveData.setValue(ArrayList<CommunityGroup?>(groups))
            return
        }
        viewModelScope.launch {
            try {
                val joinedIds = withContext(Dispatchers.IO) {
                    repository.getJoinedGroupIds(user.userId).await()
                }
                val joined: MutableSet<String?> = HashSet<String?>(joinedIds)
                for (group in groups) group.isJoined = joined.contains(group.groupId)
                groupsLiveData.setValue(ArrayList<CommunityGroup?>(groups))
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                groupsLiveData.setValue(ArrayList<CommunityGroup?>(groups))
            }
        }
    }

    fun toggleMembership(group: CommunityGroup) {
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) {
            errorMessage.setValue("Bạn cần đăng nhập để tham gia nhóm")
            return
        }
        viewModelScope.launch {
            try {
                val joined = withContext(Dispatchers.IO) {
                    repository.toggleMembership(group.groupId, user.userId).await()
                }
                group.isJoined = joined!!
                group.memberCount = max(0, group.memberCount + (if (joined) 1 else -1))
                val current = groupsLiveData.getValue()
                if (current != null) groupsLiveData.setValue(
                    ArrayList<CommunityGroup?>(
                        current
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                errorMessage.setValue("Không thể cập nhật trạng thái tham gia nhóm")
            }
        }
    }

    fun createGroup(name: String?, description: String?, category: String?) {
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null || user.userId!!.trim { it <= ' ' }.isEmpty()) {
            errorMessage.setValue("Bạn cần đăng nhập để tạo nhóm")
            return
        }
        val normalizedName = if (name == null) "" else name.trim { it <= ' ' }
        if (normalizedName.isEmpty()) {
            errorMessage.setValue("Hãy nhập tên nhóm")
            return
        }
        val group = CommunityGroup()
        group.groupId = UUID.randomUUID().toString()
        group.userId = user.userId
        group.groupName = normalizedName
        group.description = if (description == null) "" else description.trim { it <= ' ' }
        group.category = if (category == null || category.trim { it <= ' ' }
                .isEmpty()) "Chung" else category.trim { it <= ' ' }
        group.memberCount = 1
        group.postCount = 0
        group.isActive = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.insert(group).await()
                }
                actionMessage.setValue("Đã tạo nhóm")
                loadGroups()
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Unable to create community group", error)
                errorMessage.setValue("Không tạo được nhóm lúc này")
            }
        }
    }

    // ===================== GETTERS =====================
    fun getGroupsLiveData(): LiveData<MutableList<CommunityGroup?>?> {
        return groupsLiveData
    }

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun getActionMessage(): LiveData<String?> {
        return actionMessage
    }

    fun clearMessages() {
        actionMessage.setValue(null)
        errorMessage.setValue(null)
    }

    companion object {
        private const val TAG = "CommunityGroupVM"
    }
}
