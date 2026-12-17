package com.example.studentfood.feature.profile

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.base.BaseViewModel
import com.example.studentfood.domain.model.user.StudentProfile
import com.example.studentfood.domain.repository.user.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

/**
 * ViewModel quản lý hồ sơ sinh viên và bảng xếp hạng.
 *
 * Threading:
 * UI -> ViewModel -> Coroutines -> Dispatchers.IO -> Repository / Room -> Main -> LiveData -> UI
 */
@HiltViewModel
class StudentViewModel @Inject constructor(
    application: Application,
    private val studentRepository: StudentRepository
) : BaseViewModel(application) {
    private val studentProfile = MutableLiveData<StudentProfile?>()
    private val leaderboard = MutableLiveData<MutableList<StudentProfile?>?>()

    fun getStudentProfile(): LiveData<StudentProfile?> {
        return studentProfile
    }

    fun getLeaderboard(): LiveData<MutableList<StudentProfile?>?> {
        return leaderboard
    }

    fun loadStudentProfile(userId: String?) {
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                val student = withContext(Dispatchers.IO) {
                    studentRepository.getStudentProfile(userId).await()
                }
                studentProfile.setValue(student)
                isLoading.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue(throwable.message)
                isLoading.setValue(false)
            }
        }
    }

    fun loadLeaderboard() {
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    studentRepository.getLeaderboard(10).await()
                }
                leaderboard.setValue(list?.toMutableList())
                isLoading.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue(throwable.message)
                isLoading.setValue(false)
            }
        }
    }

    fun plusPoints(userId: String?, points: Float) {
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    studentRepository.updatePoints(userId, points.toInt()).await()
                }
                loadStudentProfile(userId)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue(throwable.message)
                isLoading.setValue(false)
            }
        }
    }
}