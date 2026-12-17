package com.example.studentfood.feature.home.weather

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.Resource
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.domain.model.common.WeatherFoodSuggestionItem
import com.example.studentfood.domain.usecase.common.GetWeatherFoodSuggestionsUseCase
import com.example.studentfood.domain.usecase.common.GetWeatherFoodSuggestionsUseCase.FoodProfile
import com.example.studentfood.feature.home.header.location.LocationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.Random
import javax.inject.Inject

@HiltViewModel
class WeatherSuggestionViewModel @Inject constructor(private val getWeatherFoodSuggestionsUseCase: GetWeatherFoodSuggestionsUseCase) :
    ViewModel() {
    class HeaderUi(
        val cityDisplayName: String?, val iconUrl: String?, val tempLine: String?,
        val humidityLine: String?, val conditionLine: String?, val profileLine: String?,
        val weatherMain: String?, val isNight: Boolean
    )

    private val random = Random()

    private val header = MutableLiveData<HeaderUi?>()
    private val moodText = MutableLiveData<String?>("")
    private val suggestions = MutableLiveData<Resource<MutableList<WeatherFoodSuggestionItem?>?>?>()

    private var cachedWeather: Weather? = null
    private var cachedProfile: FoodProfile? = null
    private var cachedCityLabel: String? = ""
    private var isProcessing = false

    private var locationViewModel: LocationViewModel? = null

    private var currentLat = 0.0
    private var currentLng = 0.0

    fun setLocationViewModel(locationViewModel: LocationViewModel?) {
        this.locationViewModel = locationViewModel
    }

    fun loadWithData(data: Weather?, cityDisplayName: String?, userLat: Double, userLng: Double) {
        currentLat = userLat
        currentLng = userLng
        cachedCityLabel = cityDisplayName

        processWeatherData(data, cityDisplayName, userLat, userLng)
    }

    fun updateWeatherData(data: Weather?) {
        if (data != null && !isProcessing) {
            cachedWeather = data
            processWeatherData(data, cachedCityLabel, currentLat, currentLng)
        }
    }

    private fun processWeatherData(
        data: Weather?,
        cityDisplayName: String?,
        userLat: Double,
        userLng: Double
    ) {
        if (data == null) {
            suggestions.postValue(
                Resource.error<MutableList<WeatherFoodSuggestionItem?>?>(
                    "Không có dữ liệu thời tiết",
                    null
                )
            )
            return
        }

        if (isProcessing) {
            Log.d(TAG, "Already processing, skipping...")
            return
        }

        isProcessing = true
        suggestions.postValue(Resource.loading<MutableList<WeatherFoodSuggestionItem?>?>())

        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    getWeatherFoodSuggestionsUseCase.execute(
                        GetWeatherFoodSuggestionsUseCase.Params(
                            data,
                            userLat,
                            userLng,
                            12
                        )
                    ).await()
                }
                cachedWeather = data
                var rawCity =
                    if (cityDisplayName != null) cityDisplayName else (if (data.cityName != null) data.cityName else "")
                rawCity = WeatherUiMapper.translateCityName(rawCity)
                cachedCityLabel = rawCity

                cachedProfile = GetWeatherFoodSuggestionsUseCase.classify(data)

                postHeader(data, rawCity, data.temperature, data.humidity, cachedProfile)
                moodText.postValue(
                    WeatherUiMapper.getMoodMessage(
                        cachedProfile,
                        cachedCityLabel,
                        random
                    )
                )
                suggestions.postValue(
                    Resource.success<MutableList<WeatherFoodSuggestionItem?>?>(
                        items.orEmpty().toMutableList()
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error: " + e.message)
                suggestions.postValue(
                    Resource.error<MutableList<WeatherFoodSuggestionItem?>?>(
                        "Lỗi xử lý: " + e.message,
                        e
                    )
                )
            } finally {
                isProcessing = false
            }
        }
    }

    fun shuffleSuggestions() {
        val weather = cachedWeather ?: return

        suggestions.postValue(Resource.loading<MutableList<WeatherFoodSuggestionItem?>?>())
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    getWeatherFoodSuggestionsUseCase.execute(
                        GetWeatherFoodSuggestionsUseCase.Params(
                            weather,
                            currentLat,
                            currentLng,
                            12
                        )
                    ).await()
                }
                moodText.postValue(
                    WeatherUiMapper.getMoodMessage(
                        cachedProfile,
                        cachedCityLabel,
                        random
                    )
                )
                suggestions.postValue(
                    Resource.success<MutableList<WeatherFoodSuggestionItem?>?>(
                        items.orEmpty().toMutableList()
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                suggestions.postValue(
                    Resource.error<MutableList<WeatherFoodSuggestionItem?>?>(
                        "Lỗi đổi món: " + e.message,
                        e
                    )
                )
            }
        }
    }

    val currentLocation: Unit
        get() {
            if (locationViewModel == null) return

            val selectedLocation =
                locationViewModel!!.getSelectedLatLng().getValue()
            if (selectedLocation != null && selectedLocation.latitude != 0.0 && selectedLocation.longitude != 0.0) {
                currentLat = selectedLocation.latitude
                currentLng = selectedLocation.longitude
                return
            }

            // Let the shared Activity-scoped ViewModel own both the GPS request and
            // the coordinates observed by the other tabs.
            locationViewModel!!.startLocationUpdates()
        }

    private fun postHeader(
        weather: Weather,
        city: String?,
        temp: Float,
        hum: Float,
        profile: FoodProfile?
    ) {
        val weatherMain = if (weather.condition != null) weather.condition else "Clear"
        val isNight = WeatherUiMapper.isCurrentlyNight(weather)

        var desc = if (weather.description != null) weather.description else ""
        if (!desc.isEmpty()) {
            desc = desc.substring(0, 1).uppercase(Locale.getDefault()) + desc.substring(1)
        }
        val tempLine = Math.round(temp).toString() + "°C"
        val humLine = WeatherUiMapper.formatHumidity(hum)
        val profileLine = "Gợi ý theo: " + WeatherUiMapper.getProfileLabel(profile)

        val h = HeaderUi(city, null, tempLine, humLine, desc, profileLine, weatherMain, isNight)
        header.postValue(h)
    }

    fun getHeader(): LiveData<HeaderUi?> {
        return header
    }

    fun getMoodText(): LiveData<String?> {
        return moodText
    }

    fun getSuggestions(): LiveData<Resource<MutableList<WeatherFoodSuggestionItem?>?>?> {
        return suggestions
    }

    companion object {
        private const val TAG = "WeatherFoodSuggestionVM"
    }
}
