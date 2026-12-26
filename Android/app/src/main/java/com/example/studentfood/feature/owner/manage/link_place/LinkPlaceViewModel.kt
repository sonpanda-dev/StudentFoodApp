package com.example.studentfood.feature.owner.manage.link_place

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.repository.place.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class LinkPlaceViewModel @Inject constructor(private val placeRepository: PlaceRepository) :
    ViewModel() {
    private val placesLiveData = MutableLiveData<MutableList<Place?>?>(ArrayList<Place?>())
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val errorMessageLiveData = MutableLiveData<String?>()

    fun getPlacesLiveData(): LiveData<MutableList<Place?>?> {
        return placesLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun getErrorMessageLiveData(): LiveData<String?> {
        return errorMessageLiveData
    }

    fun searchPlaces(query: String?) {
        isLoadingLiveData.setValue(true)
        errorMessageLiveData.setValue(null)

        viewModelScope.launch {
            try {
                val results = withContext(Dispatchers.IO) {
                    if (query == null || query.trim { it <= ' ' }.isEmpty()) {
                        placeRepository.getAll().await()
                    } else {
                        placeRepository.search(query.trim { it <= ' ' }, SEARCH_LIMIT, DEFAULT_OFFSET).await()
                    }
                }
                isLoadingLiveData.setValue(false)
                placesLiveData.setValue(results?.toMutableList() ?: ArrayList())
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                isLoadingLiveData.setValue(false)
                errorMessageLiveData.setValue("Lỗi tải dữ liệu: " + throwable.message)
            }
        }
    }

    companion object {
        private const val SEARCH_LIMIT = 50
        private const val DEFAULT_OFFSET = 0
    }
}