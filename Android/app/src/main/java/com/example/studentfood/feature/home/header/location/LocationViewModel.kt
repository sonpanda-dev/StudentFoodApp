package com.example.studentfood.feature.home.header.location

import android.content.Context
import android.location.Address
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.domain.model.common.Location
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.repository.common.LocationHistoryRepository
import com.example.studentfood.domain.repository.common.LocationRepository
import com.example.studentfood.domain.repository.common.UniversityRepository
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val geocodingHelper: GeocodingHelper,
    private val universityRepository: UniversityRepository,
    private val locationHistoryRepository: LocationHistoryRepository,
    @ApplicationContext context: Context
) : ViewModel() {

    private val appContext: Context = context.applicationContext

    private val selectedAddress = MutableLiveData<String?>()
    private val selectedLatLng = MutableLiveData<LatLng?>()
    private val currentLocationFix = MutableLiveData<LatLng?>()
    private val currentLocationRequestInProgress = MutableLiveData<Boolean?>(false)
    private val locationChangedSignificantly = MutableLiveData<Boolean?>(false)

    // Gợi ý địa điểm tìm kiếm (Triple-layer: Đại học -> Geocoder -> Lịch sử)
    private val suggestions = MutableLiveData<MutableList<LocationSuggestionItem?>?>(ArrayList())
    private var searchJob: Job? = null
    private var instantUniJob: Job? = null
    private var currentSearchQuery = ""

    private var locationUpdatesJob: Job? = null
    private var currentLocationJob: Job? = null

    private var lastSignificantLocation: LatLng? = null
    private var isFirstLocation = true
    var isManualSelection: Boolean = false
        private set
    private var initialLocationFetchStarted = false
    private var forceResolveNextGpsLocation = false
    private var geocodeGeneration = 0

    fun startLocationUpdates() {
        Log.d(TAG, "Starting location updates requested")

        if (selectedAddress.value == null) {
            selectedAddress.value = "Đang xác định vị trí..."
        }

        if (!locationRepository.isLocationUpdatesRunning()) {
            locationRepository.startLocationUpdates()
        }

        if (locationUpdatesJob?.isActive != true) {
            locationUpdatesJob = viewModelScope.launch {
                try {
                    locationRepository.observeLocationUpdates()
                        .asFlow()
                        .flowOn(Dispatchers.IO)
                        .collect { location -> onLocationReceived(location) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Error receiving location stream", e)
                }
            }
        }

        if (selectedLatLng.value == null && !initialLocationFetchStarted) {
            initialLocationFetchStarted = true
            fetchCachedLocation()
        }
    }

    private fun stopLocationUpdates() {
        locationRepository.stopLocationUpdates()
        locationUpdatesJob?.cancel()
        locationUpdatesJob = null
    }

    fun getCurrentLocation() {
        requestCurrentLocation()
    }

    private fun requestCurrentLocation() {
        forceResolveNextGpsLocation = true
        if (currentLocationJob?.isActive == true) return

        currentLocationFix.value = null
        currentLocationRequestInProgress.value = true
        isManualSelection = false
        currentLocationJob = viewModelScope.launch {
            try {
                val domainLocation = withTimeout(CURRENT_LOCATION_TIMEOUT_MS) {
                    withContext(Dispatchers.IO) {
                        locationRepository.getCurrentLocation().await()
                    }
                }
                currentLocationJob = null
                initialLocationFetchStarted = false
                if (domainLocation != null) {
                    val latLng = LatLng(domainLocation.latitude, domainLocation.longitude)
                    setGpsLocation(latLng)
                    currentLocationFix.value = latLng
                }
                currentLocationRequestInProgress.value = false
            } catch (e: TimeoutCancellationException) {
                currentLocationJob = null
                initialLocationFetchStarted = false
                currentLocationRequestInProgress.value = false
                Log.w(TAG, "Unable to acquire location", e)
                if (selectedLatLng.value == null) {
                    selectedAddress.value = "Không lấy được vị trí"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentLocationJob = null
                initialLocationFetchStarted = false
                currentLocationRequestInProgress.value = false
                Log.w(TAG, "Unable to acquire location", e)
                if (selectedLatLng.value == null) {
                    selectedAddress.value = "Không lấy được vị trí"
                }
            }
        }
    }

    private fun fetchCachedLocation() {
        viewModelScope.launch {
            try {
                val domainLocation = withContext(Dispatchers.IO) {
                    locationRepository.getCachedLocation().await()
                }
                if (isManualSelection) return@launch
                if (domainLocation != null && selectedLatLng.value == null) {
                    setGpsLocation(LatLng(domainLocation.latitude, domainLocation.longitude))
                }
                requestCurrentLocation()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isManualSelection) return@launch
                Log.d(TAG, "No cached location available, requesting fresh update", e)
                requestCurrentLocation()
            }
        }
    }

    private fun onLocationReceived(location: Location?) {
        if (location == null || isManualSelection) return
        setGpsLocation(LatLng(location.latitude, location.longitude))
    }

    private fun setGpsLocation(latLng: LatLng?) {
        if (latLng == null) return

        val isFirst = isFirstLocation
        val forceResolve = forceResolveNextGpsLocation
        forceResolveNextGpsLocation = false
        val significantChange = isFirst || forceResolve || hasLocationChangedSignificantly(latLng)
        val shouldResolveAddress = isFirst || significantChange

        if (significantChange) {
            lastSignificantLocation = latLng
        }

        val address = when {
            shouldResolveAddress -> "Đang lấy địa chỉ..."
            selectedAddress.value.isNullOrBlank() -> "Đang xác định vị trí..."
            else -> selectedAddress.value
        }

        updateLocationState(latLng, address, significantChange)
        if (shouldResolveAddress) {
            requestAddress(latLng)
        }
    }

    fun setManualLocation(latLng: LatLng?, address: String?) {
        if (latLng == null) return
        isManualSelection = true
        forceResolveNextGpsLocation = false
        lastSignificantLocation = latLng
        geocodeGeneration++
        currentLocationJob?.cancel()
        currentLocationJob = null
        initialLocationFetchStarted = false
        currentLocationRequestInProgress.value = false

        val finalAddress = address?.takeIf { it.isNotBlank() } ?: "Vị trí đã chọn"
        updateLocationState(latLng, finalAddress, true)
    }

    fun setLocation(latLng: LatLng?, address: String?) {
        if (latLng == null) return
        if (address != null) {
            setManualLocation(latLng, address)
        } else {
            setGpsLocation(latLng)
        }
    }

    fun setSelectedLatLng(latitude: Double, longitude: Double) {
        setManualLocation(LatLng(latitude, longitude), "Vị trí đã chọn")
    }

    private fun requestAddress(latLng: LatLng) {
        val requestGeneration = ++geocodeGeneration
        selectedAddress.value = "Đang lấy địa chỉ..."

        geocodingHelper.getAddress(latLng) { address ->
            if (requestGeneration != geocodeGeneration) return@getAddress
            val resolvedAddress = address?.takeIf { it.isNotBlank() } ?: String.format(
                Locale.getDefault(),
                "Vị trí: %.4f, %.4f",
                latLng.latitude,
                latLng.longitude
            )
            selectedAddress.value = resolvedAddress
        }
    }

    private fun updateLocationState(
        newLocation: LatLng,
        address: String?,
        significantChange: Boolean
    ) {
        locationChangedSignificantly.value = significantChange
        selectedAddress.value = address
        isFirstLocation = false
        selectedLatLng.value = newLocation
    }

    private fun hasLocationChangedSignificantly(newLocation: LatLng): Boolean {
        if (isFirstLocation) return true
        val baseline = lastSignificantLocation ?: selectedLatLng.value ?: return true
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            baseline.latitude,
            baseline.longitude,
            newLocation.latitude,
            newLocation.longitude,
            results
        )
        return results[0] >= DISTANCE_THRESHOLD_METERS
    }

    val isGpsEnabled: Boolean
        get() = locationRepository.isGpsEnabled()

    fun getSelectedAddress(): LiveData<String?> = selectedAddress

    fun getSelectedLatLng(): LiveData<LatLng?> = selectedLatLng

    fun getCurrentLocationFix(): LiveData<LatLng?> = currentLocationFix

    fun getCurrentLocationRequestInProgress(): LiveData<Boolean?> = currentLocationRequestInProgress

    fun getLocationChangedSignificantly(): LiveData<Boolean?> = locationChangedSignificantly

    val currentLatLng: LatLng?
        get() = selectedLatLng.value

    fun hasLocation(): Boolean = selectedLatLng.value != null

    fun resetManualSelection() {
        isManualSelection = false
    }

    // ==================== SEARCH PIPELINE ====================

    fun onSearchQueryChanged(rawQuery: String?) {
        val query = rawQuery?.trim().orEmpty()
        currentSearchQuery = query

        if (query.isEmpty()) {
            instantUniJob?.cancel()
            searchJob?.cancel()
            loadHistorySuggestions()
            return
        }

        // Instant layer: Trường đại học trong bộ nhớ
        instantUniJob?.cancel()
        instantUniJob = viewModelScope.launch {
            try {
                val uniResults = withContext(Dispatchers.IO) {
                    val unis = universityRepository.searchUniversities(query).await()
                    mapUniversitiesToSuggestions(unis, 5)
                }
                if (currentSearchQuery == query && uniResults.isNotEmpty()) {
                    suggestions.value = uniResults.toMutableList()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore instant university search errors
            }
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            try {
                val results = searchCombinedSuggestions(query)
                if (currentSearchQuery == query) {
                    suggestions.value = results.toMutableList()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error in location search pipeline", e)
            }
        }
    }

    private suspend fun searchCombinedSuggestions(query: String): List<LocationSuggestionItem?> =
        coroutineScope {
            val uniDeferred = async(Dispatchers.IO) {
                try {
                    val unis = universityRepository.searchUniversities(query).await()
                    mapUniversitiesToSuggestions(unis, 4)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }
            }

            val geoDeferred = async(Dispatchers.IO) {
                try {
                    val addresses = GeocodingHelper.searchAddressesSync(appContext, query, 5)
                    addresses.orEmpty().filterNotNull().map { mapAddressToSuggestion(it) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }
            }

            val uniItems = uniDeferred.await()
            val geoItems = geoDeferred.await()
            val merged = ArrayList<LocationSuggestionItem?>(uniItems)
            for (geoItem in geoItems) {
                val duplicate = merged.filterNotNull().any { isDuplicateSuggestion(it, geoItem) }
                if (!duplicate) {
                    merged.add(geoItem)
                }
            }
            merged.toList()
        }

    private fun isDuplicateSuggestion(
        item1: LocationSuggestionItem,
        item2: LocationSuggestionItem
    ): Boolean {
        return item1.fullAddress.equals(item2.fullAddress, ignoreCase = true) ||
            item1.title.equals(item2.title, ignoreCase = true)
    }

    private fun mapAddressToSuggestion(addr: Address): LocationSuggestionItem {
        val fullAddress = addr.getAddressLine(0)?.trim().orEmpty()
        val commaIndex = fullAddress.indexOf(',')
        val title = if (commaIndex > 0) fullAddress.substring(0, commaIndex).trim() else fullAddress
        val subtitle = if (commaIndex > 0) fullAddress.substring(commaIndex + 1).trim() else ""
        return LocationSuggestionItem(
            title = title,
            subtitle = subtitle,
            fullAddress = fullAddress,
            latLng = LatLng(addr.latitude, addr.longitude),
            type = LocationSuggestionItem.Type.ADDRESS
        )
    }

    private fun mapUniversitiesToSuggestions(
        universities: List<University>?,
        limit: Int
    ): List<LocationSuggestionItem> {
        if (universities.isNullOrEmpty()) return emptyList()
        return universities.take(limit).map { u ->
            val shortName = u.shortName?.trim().orEmpty()
            val name = u.name?.trim().orEmpty()
            val addr = u.address?.trim().orEmpty()
            val province = u.province?.trim().orEmpty()
            val title = if (shortName.isNotEmpty() &&
                !name.uppercase(Locale.getDefault()).startsWith(shortName.uppercase(Locale.getDefault()))
            ) {
                "$shortName - $name"
            } else {
                name
            }
            val subtitle = addr.ifEmpty { province }
            val fullAddress = if (addr.isNotEmpty()) "$name, $addr" else name
            val latLng = if (u.hasCoordinates()) LatLng(u.latitude!!, u.longitude!!) else null
            LocationSuggestionItem(
                title = title,
                subtitle = subtitle,
                fullAddress = fullAddress,
                latLng = latLng,
                type = LocationSuggestionItem.Type.UNIVERSITY
            )
        }
    }

    private fun buildHistorySuggestions(): List<LocationSuggestionItem?> {
        val history = locationHistoryRepository.getHistoryAddresses().orEmpty()
        return history.mapNotNull { raw ->
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return@mapNotNull null
            val entry = locationHistoryRepository.getLocation(trimmed)
            val latLng = entry?.let { LatLng(it.latitude, it.longitude) }
            val comma = trimmed.indexOf(',')
            val title = if (comma > 0) trimmed.substring(0, comma).trim() else trimmed
            val subtitle = if (comma > 0) trimmed.substring(comma + 1).trim() else ""
            LocationSuggestionItem(
                title = title,
                subtitle = subtitle,
                fullAddress = trimmed,
                latLng = latLng,
                type = LocationSuggestionItem.Type.HISTORY
            )
        }
    }

    fun loadHistorySuggestions() {
        suggestions.value = buildHistorySuggestions().toMutableList()
    }

    fun getSuggestions(): LiveData<MutableList<LocationSuggestionItem?>?> = suggestions

    fun saveToHistory(address: String?, lat: Double, lng: Double) {
        val trimmed = address?.trim().orEmpty()
        if (trimmed.isEmpty()) return
        locationHistoryRepository.saveLocation(trimmed, lat, lng)
    }

    override fun onCleared() {
        stopLocationUpdates()
        geocodingHelper.clear()
        searchJob?.cancel()
        instantUniJob?.cancel()
        currentLocationJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val TAG = "LocationViewModel"
        private const val DISTANCE_THRESHOLD_METERS = 300.0
        private const val CURRENT_LOCATION_TIMEOUT_MS = 18_000L
        private const val SEARCH_DEBOUNCE_MS = 350L
    }
}
