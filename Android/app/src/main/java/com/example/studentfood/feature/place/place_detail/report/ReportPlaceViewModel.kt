package com.example.studentfood.feature.place.place_detail.report

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.Resource
import com.example.studentfood.domain.model.common.Resource.Companion.error
import com.example.studentfood.domain.model.common.Resource.Companion.loading
import com.example.studentfood.domain.model.common.Resource.Companion.success
import com.example.studentfood.domain.model.place.PlaceReport
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class ReportPlaceViewModel @Inject constructor(private val placeUseCases: PlaceUseCases) :
    ViewModel() {
    private val submitState = MutableLiveData<Resource<Boolean?>?>()

    fun getSubmitState(): LiveData<Resource<Boolean?>?> {
        return submitState
    }

    fun submitReport(params: PlaceReport?) {
        submitState.setValue(loading<Boolean?>())

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    placeUseCases.submitPlaceReport(params).await()
                }
                submitState.postValue(success<Boolean?>(true))
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                submitState.postValue(
                    error<Boolean?>(err.message ?: "Có lỗi xảy ra. Vui lòng thử lại.")
                )
            }
        }
    }

    fun resetState() {
        submitState.setValue(null)
    }
}
