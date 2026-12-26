package com.example.studentfood.feature.home.header.map

import android.Manifest
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.R
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.home.weather.WeatherViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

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

    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    var manualMarker by remember { mutableStateOf<Marker?>(null) }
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
        manualMarker?.remove()
        manualMarker = null
        uiState = uiState.copy(isManualPinMode = false, selectedLatLng = latLng)
        googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
        reverseGeocode(latLng)
    }

    LaunchedEffect(currentLocationFix) {
        val fix = currentLocationFix ?: return@LaunchedEffect
        if (waitingForFix && googleMap != null) {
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

    val mapView = remember { MapView(context) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(Bundle())
                Lifecycle.Event.ON_START -> mapView.onStart()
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
                if (googleMap == null) {
                    view.getMapAsync { map ->
                        googleMap = map
                        val isNight = (context.resources.configuration.uiMode and
                            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
                        if (isNight) {
                            runCatching {
                                map.setMapStyle(MapStyleOptions.loadRawResourceStyle(context, R.raw.map_dark_style))
                            }
                        }

                        map.uiSettings.apply {
                            isZoomControlsEnabled = false
                            isMyLocationButtonEnabled = false
                            isCompassEnabled = true
                        }

                        val startLatLng = uiState.selectedLatLng ?: LatLng(21.0285, 105.8542)
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(startLatLng, 16f))
                        reverseGeocode(startLatLng)

                        map.setOnCameraMoveStartedListener {
                            if (!uiState.isManualPinMode) {
                                uiState = uiState.copy(isMovingCamera = true)
                            }
                        }

                        map.setOnCameraIdleListener {
                            if (!uiState.isManualPinMode) {
                                uiState = uiState.copy(isMovingCamera = false)
                                val center = map.cameraPosition.target
                                reverseGeocode(center)
                            }
                        }

                        map.setOnMapClickListener { clickedLatLng ->
                            manualMarker?.remove()
                            val icon = createMarkerDescriptor(context, R.drawable.ic_maker)
                            val opts = MarkerOptions()
                                .position(clickedLatLng)
                                .draggable(true)
                                .apply { if (icon != null) icon(icon) }
                            manualMarker = map.addMarker(opts)
                            uiState = uiState.copy(isManualPinMode = true)
                            map.animateCamera(CameraUpdateFactory.newLatLng(clickedLatLng))
                            reverseGeocode(clickedLatLng)
                        }

                        map.setOnMarkerDragListener(object : GoogleMap.OnMarkerDragListener {
                            override fun onMarkerDragStart(marker: Marker) = Unit
                            override fun onMarkerDrag(marker: Marker) = Unit
                            override fun onMarkerDragEnd(marker: Marker) {
                                reverseGeocode(marker.position)
                            }
                        })
                    }
                }
            }
        )
    }
}

private fun createMarkerDescriptor(context: Context, resId: Int): BitmapDescriptor? {
    val drawable = ContextCompat.getDrawable(context, resId) ?: return null
    val width = drawable.intrinsicWidth.coerceAtLeast(72)
    val height = drawable.intrinsicHeight.coerceAtLeast(72)
    drawable.setBounds(0, 0, width, height)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}
