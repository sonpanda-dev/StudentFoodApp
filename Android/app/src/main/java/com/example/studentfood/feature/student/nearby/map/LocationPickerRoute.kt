package com.example.studentfood.feature.student.nearby.map

import android.Manifest
import android.content.res.Configuration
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
import com.example.studentfood.R
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.home.header.map.MapScreen
import com.example.studentfood.feature.home.header.map.MapUiState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions

/**
 * Stateful Compose Route cho màn hình chọn tọa độ trên bản đồ ([LocationPickerFragment]),
 * tái sử dụng trực tiếp [MapScreen] để đồng nhất thiết kế với luồng Home.
 */
@Composable
fun LocationPickerRoute(
    locationViewModel: LocationViewModel,
    initialLatitude: Double?,
    initialLongitude: Double?,
    initialAddress: String?,
    onBack: () -> Unit,
    onConfirm: (lat: Double, lng: Double, address: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val geocodingHelper = remember(context) { GeocodingHelper(context) }

    val initialSelectedLatLng = remember(initialLatitude, initialLongitude, locationViewModel) {
        if (initialLatitude != null && initialLongitude != null) {
            LatLng(initialLatitude, initialLongitude)
        } else {
            locationViewModel.currentLatLng
        }
    }

    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    var waitingForFix by remember { mutableStateOf(false) }

    var uiState by remember {
        mutableStateOf(
            MapUiState(
                address = initialAddress?.takeIf { it.isNotBlank() } ?: "Đang lấy địa chỉ...",
                selectedLatLng = initialSelectedLatLng
            )
        )
    }

    val currentLocationFix by remember(locationViewModel) {
        locationViewModel.getCurrentLocationFix().asFlow()
    }.collectAsState(initial = null)
    val isLocating by remember(locationViewModel) {
        locationViewModel.getCurrentLocationRequestInProgress().asFlow()
    }.collectAsState(initial = false)

    fun reverseGeocode(latLng: LatLng) {
        uiState = uiState.copy(selectedLatLng = latLng, address = "Đang lấy địa chỉ...")
        geocodingHelper.getAddress(latLng) { resolved ->
            val addr = resolved?.takeIf { it.isNotBlank() } ?: "Không xác định được địa chỉ"
            uiState = uiState.copy(selectedLatLng = latLng, address = addr)
        }
    }

    fun requestCurrentLocation() {
        uiState = uiState.copy(address = "Đang xác định vị trí của bạn...")
        waitingForFix = true
        locationViewModel.getCurrentLocation()
    }

    LaunchedEffect(currentLocationFix, googleMap) {
        val fix = currentLocationFix ?: return@LaunchedEffect
        val map = googleMap ?: return@LaunchedEffect
        if (waitingForFix) {
            waitingForFix = false
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(fix, 17f))
            reverseGeocode(fix)
        }
    }

    LaunchedEffect(isLocating) {
        if (isLocating == false && waitingForFix) {
            waitingForFix = false
            uiState = uiState.copy(address = "Không thể lấy vị trí hiện tại")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            requestCurrentLocation()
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
        var mapCreated = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> {
                    if (!mapCreated) {
                        mapView.onCreate(Bundle())
                        mapCreated = true
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (!mapCreated) {
                        mapView.onCreate(Bundle())
                        mapCreated = true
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
            lifecycleOwner.lifecycle.removeObserver(observer)
            geocodingHelper.clear()
            runCatching { mapView.onPause() }
            runCatching { mapView.onStop() }
            runCatching { mapView.onDestroy() }
        }
    }

    MapScreen(
        uiState = uiState.copy(isLocating = isLocating == true || waitingForFix),
        onBack = onBack,
        onMyLocationClick = {
            if (!LocationHelper.hasLocationPermission(context)) {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                requestCurrentLocation()
            }
        },
        onConfirmClick = {
            val target = uiState.selectedLatLng ?: return@MapScreen
            onConfirm(target.latitude, target.longitude, uiState.address)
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
                                map.setMapStyle(
                                    MapStyleOptions.loadRawResourceStyle(
                                        context,
                                        R.raw.map_dark_style
                                    )
                                )
                            }
                        }

                        map.uiSettings.apply {
                            isZoomControlsEnabled = false
                            isMyLocationButtonEnabled = false
                            isCompassEnabled = true
                        }

                        val startLocation = initialSelectedLatLng ?: DEFAULT_HANOI_LAT_LNG
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(startLocation, 15f))

                        map.setOnCameraMoveStartedListener {
                            uiState = uiState.copy(isMovingCamera = true)
                        }
                        map.setOnCameraIdleListener {
                            uiState = uiState.copy(isMovingCamera = false)
                            reverseGeocode(map.cameraPosition.target)
                        }

                        if (initialSelectedLatLng == null) {
                            requestCurrentLocation()
                        } else {
                            reverseGeocode(initialSelectedLatLng)
                        }
                    }
                }
            }
        )
    }
}

private val DEFAULT_HANOI_LAT_LNG = LatLng(21.0285, 105.8542)
