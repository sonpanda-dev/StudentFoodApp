package com.example.studentfood.feature.home.weather

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.UiState
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.domain.repository.common.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@HiltViewModel
class WeatherViewModel @Inject constructor(private val weatherRepository: WeatherRepository) :
    ViewModel() {
    private val weatherUiState = MutableLiveData<UiState<Weather?>?>(UiState.loading<Weather?>())

    private var lastLat = 0.0
    private var lastLng = 0.0
    var preferredCityName: String? = null
    private var lastUpdateTime: Long = 0
    private var lastRequestTime: Long = 0

    fun getWeatherByLocation(lat: Double, lng: Double, force: Boolean) {
        val now = System.currentTimeMillis()

        if (!force && now - lastRequestTime < DEBOUNCE_DELAY_MS) {
            return
        }
        lastRequestTime = now

        if (!force && isSameLocation(
                lat,
                lng
            ) && weatherUiState.getValue() != null && weatherUiState.getValue()!!
                .getStatus() == UiState.Status.SUCCESS && !isCacheExpired(now)
        ) {
            Log.d(TAG, "Using cached weather")
            return
        }

        lastLat = lat
        lastLng = lng

        weatherUiState.setValue(UiState.loading<Weather?>())

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    weatherRepository.getWeatherByCoords(lat, lng).await()
                }
                lastUpdateTime = System.currentTimeMillis()
                var resultWeather = data
                if (preferredCityName != null && !preferredCityName!!.isEmpty()) {
                    // SỬA TẠI ĐÂY: Dùng withCityName thay vì setCityName
                    resultWeather = data!!.withCityName(preferredCityName)
                }
                weatherUiState.setValue(UiState.success<Weather?>(resultWeather))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weather API error", e)
                weatherUiState.setValue(UiState.error<Weather?>("Không thể tải thông tin thời tiết"))
            }
        }
    }

    fun refresh() {
        if (lastLat != 0.0 && lastLng != 0.0) {
            getWeatherByLocation(lastLat, lastLng, true)
        }
    }

    private fun isSameLocation(lat: Double, lng: Double): Boolean {
        if (lastLat == 0.0 && lastLng == 0.0) return false
        return calculateDistance(lat, lng, lastLat, lastLng) <= MAX_DISTANCE_METERS
    }

    private fun isCacheExpired(now: Long): Boolean {
        return now - lastUpdateTime > CACHE_DURATION_MS
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371
        val latDistance = Math.toRadians(lat2 - lat1)
        val lonDistance = Math.toRadians(lon2 - lon1)
        val a = (sin(latDistance / 2) * sin(latDistance / 2)
                + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(lonDistance / 2) * sin(
            lonDistance / 2
        ))

        // SỬA TẠI ĐÂY: Chuẩn hóa lại công thức Haversine
        val c = 2 * atan2(sqrt(a), sqrt(1.0 - a))

        return R * c * 1000
    }

    fun getWeatherUiState(): LiveData<UiState<Weather?>?> {
        return weatherUiState
    }

    companion object {
        private const val TAG = "WeatherViewModel"
        private val CACHE_DURATION_MS = 5 * 60 * 1000L // 5 phút
        private const val MAX_DISTANCE_METERS = 100.0
        private const val DEBOUNCE_DELAY_MS = 1000L
    }
}