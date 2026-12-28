package com.example.studentfood.feature.home.header.map

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.core.map.MapLibreConfig
import com.example.studentfood.core.media.image.MapBitmapUtils
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.home.weather.WeatherViewModel
import com.example.studentfood.feature.place.PlaceViewModel
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private const val MANUAL_PIN_SOURCE_ID = "sfood-map-route-manual-pin-src"
private const val MANUAL_PIN_LAYER_ID = "sfood-map-route-manual-pin-layer"
private const val MANUAL_PIN_IMAGE_ID = "sfood-map-route-manual-pin-img"

@Composable
fun MapRoute(
    locationViewModel: LocationViewModel,
    weatherViewModel: WeatherViewModel,
    placeViewModel: PlaceViewModel,
    onBack: () -> Unit,
    onConfirmLocation: (address: String, latLng: LatLng) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val geocodingHelper = remember(context) { GeocodingHelper(context) }

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var waitingForFix by remember { mutableStateOf(false) }

    var uiState by remember {
        val initialLatLng = locationViewModel.getSelectedLatLng().value
            ?: locationViewModel.currentLatLng
            ?: LatLng(21.0285, 105.8542)
        val initialAddr = locationViewModel.getSelectedAddress().value
            ?.takeIf { it.isNotBlank() }
            ?: "Đang xác định vị trí..."
        mutableStateOf(MapUiState(address = initialAddr, selectedLatLng = initialLatLng))
    }

    val currentLocationFix by remember(locationViewModel) {
        locationViewModel.getCurrentLocationFix().asFlow()
    }.collectAsState(initial = null)
    val isLocating by remember(locationViewModel) {
        locationViewModel.getCurrentLocationRequestInProgress().asFlow()
    }.collectAsState(initial = false)

    fun updateManualPin(style: Style?, latLng: LatLng?) {
        if (style == null || !style.isFullyLoaded) return
        val collection = if (latLng != null) {
            FeatureCollection.fromFeature(
                Feature.fromGeometry(Point.fromLngLat(latLng.longitude, latLng.latitude))
            )
        } else {
            FeatureCollection.fromFeatures(emptyArray())
        }
        val existing = style.getSourceAs<GeoJsonSource>(MANUAL_PIN_SOURCE_ID)
        if (existing != null) {
            existing.setGeoJson(collection)
            return
        }
        style.addImage(MANUAL_PIN_IMAGE_ID, MapBitmapUtils.getBrandPinBitmap(context))
        style.addSource(GeoJsonSource(MANUAL_PIN_SOURCE_ID, collection))
        style.addLayer(
            SymbolLayer(MANUAL_PIN_LAYER_ID, MANUAL_PIN_SOURCE_ID).withProperties(
                PropertyFactory.iconImage(MANUAL_PIN_IMAGE_ID),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconAllowOverlap(true)
            )
        )
    }

    fun reverseGeocode(latLng: LatLng) {
        uiState = uiState.copy(selectedLatLng = latLng, address = "Đang tìm địa chỉ...")
        geocodingHelper.getAddressWithDebounce(latLng) { resolved ->
            val addr = resolved?.takeIf { it.isNotBlank() } ?: "Không xác định được địa chỉ"
            uiState = uiState.copy(address = addr, selectedLatLng = latLng)
            val province = GeocodingHelper.getProvinceSafe(context, latLng.latitude, latLng.longitude)
            if (!province.isNullOrBlank()) {
                weatherViewModel.preferredCityName = province
            }
            weatherViewModel.getWeatherByLocation(latLng.latitude, latLng.longitude, true)
            placeViewModel.loadPlaces(
                latLng.latitude,
                latLng.longitude,
                PlaceViewModel.DEFAULT_SEARCH_RADIUS_METERS,
                true
            )
        }
    }

    fun moveToLocation(latLng: LatLng) {
        updateManualPin(mapLibreMap?.style, null)
        uiState = uiState.copy(isManualPinMode = false, selectedLatLng = latLng)
        mapLibreMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15.5))
        reverseGeocode(latLng)
    }

    LaunchedEffect(currentLocationFix) {
        val fix = currentLocationFix ?: return@LaunchedEffect
        if (waitingForFix && mapLibreMap != null) {
            waitingForFix = false
            moveToLocation(fix)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            waitingForFix = true
            locationViewModel.getCurrentLocation()
        } else {
            Toast.makeText(
                context,
                "Cần quyền truy cập vị trí để sử dụng tính năng này",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context)
    }

    DisposableEffect(lifecycleOwner, mapView) {
        var created = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> {
                    if (!created) {
                        mapView.onCreate(Bundle())
                        created = true
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (!created) {
                        mapView.onCreate(Bundle())
                        created = true
                    }
                    mapView.onStart()
                }
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            geocodingHelper.clear()
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { mapView.onPause() }
            runCatching { mapView.onStop() }
            runCatching { mapView.onDestroy() }
        }
    }

    MapScreen(
        uiState = uiState.copy(isLocating = isLocating == true),
        onBack = onBack,
        onMyLocationClick = {
            if (!LocationHelper.hasLocationPermission(context)) {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                waitingForFix = true
                locationViewModel.getCurrentLocation()
                locationViewModel.currentLatLng?.let { cached ->
                    moveToLocation(cached)
                }
            }
        },
        onConfirmClick = {
            val targetLatLng = uiState.selectedLatLng ?: return@MapScreen
            val addr = uiState.address.trim()
            if (addr.isEmpty() || addr.startsWith("Đang")) {
                Toast.makeText(context, "Vui lòng đợi xác định địa chỉ", Toast.LENGTH_SHORT).show()
                return@MapScreen
            }
            locationViewModel.saveToHistory(addr, targetLatLng.latitude, targetLatLng.longitude)
            locationViewModel.setManualLocation(targetLatLng, addr)
            onConfirmLocation(addr, targetLatLng)
        }
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                if (mapLibreMap == null) {
                    view.getMapAsync { map ->
                        mapLibreMap = map
                        map.uiSettings.apply {
                            isCompassEnabled = true
                            isLogoEnabled = false
                            isAttributionEnabled = true
                        }

                        map.setStyle(MapLibreConfig.styleUrlForContext(context)) { style ->
                            MapLibreConfig.enableLocationComponentSafely(context, map, style)
                            val startLatLng = uiState.selectedLatLng ?: LatLng(21.0285, 105.8542)
                            map.moveCamera(CameraUpdateFactory.newLatLngZoom(startLatLng, 15.5))
                            reverseGeocode(startLatLng)
                        }

                        map.addOnCameraMoveStartedListener {
                            if (!uiState.isManualPinMode) {
                                uiState = uiState.copy(isMovingCamera = true)
                            }
                        }

                        map.addOnCameraIdleListener {
                            if (!uiState.isManualPinMode) {
                                uiState = uiState.copy(isMovingCamera = false)
                                val center = map.cameraPosition.target ?: return@addOnCameraIdleListener
                                reverseGeocode(center)
                            }
                        }

                        map.addOnMapClickListener { clickedLatLng ->
                            updateManualPin(map.style, clickedLatLng)
                            uiState = uiState.copy(isManualPinMode = true)
                            map.animateCamera(CameraUpdateFactory.newLatLng(clickedLatLng))
                            reverseGeocode(clickedLatLng)
                            true
                        }
                    }
                }
            }
        )
    }
}
