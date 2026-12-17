package com.example.studentfood.feature.student.nearby

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.student.nearby.map.NearbyClusterManager
import com.example.studentfood.feature.student.nearby.map.NearbyMapController
import com.example.studentfood.feature.student.nearby.map.NearbyMarkerManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import kotlin.math.abs

/**
 * Stateful Compose Route cho màn hình Lân cận:
 * nối [NearbyViewModel], [LocationViewModel], [PlaceViewModel], Google Maps [MapView],
 * clustering ([NearbyClusterManager] + [NearbyMarkerManager]) và Quick Info BottomSheet.
 */
@Composable
fun NearbyRoute(
    nearbyViewModel: NearbyViewModel,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    onSearchAddressClick: () -> Unit,
    onNavigateToAddStreetFood: (lat: Double, lng: Double, address: String) -> Unit = { _, _, _ -> },
    onNavigateToPlaceDetail: (place: Place, refLat: Double, refLng: Double) -> Unit,
    onSharePlace: (shareText: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by nearbyViewModel.uiState.collectAsState()
    val selectedLatLng by remember(locationViewModel) {
        locationViewModel.getSelectedLatLng().asFlow()
    }.collectAsState(initial = locationViewModel.getSelectedLatLng().value ?: locationViewModel.currentLatLng)
    val selectedAddress by remember(locationViewModel) {
        locationViewModel.getSelectedAddress().asFlow()
    }.collectAsState(initial = locationViewModel.getSelectedAddress().value)
    val locationChangedSignificantly by remember(locationViewModel) {
        locationViewModel.getLocationChangedSignificantly().asFlow()
    }.collectAsState(initial = false)
    val isLocating by remember(locationViewModel) {
        locationViewModel.getCurrentLocationRequestInProgress().asFlow()
    }.collectAsState(initial = false)
    val placeUiState by remember(placeViewModel) {
        placeViewModel.getUiState().asFlow()
    }.collectAsState(initial = placeViewModel.getUiState().value)
    val isPlacesLoading by remember(placeViewModel) {
        placeViewModel.getIsLoading().asFlow()
    }.collectAsState(initial = placeViewModel.getIsLoading().value)

    var sheetSnap by rememberSaveable { mutableStateOf(nearbyViewModel.savedSheetSnap) }
    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    var clusterManager by remember { mutableStateOf<NearbyClusterManager?>(null) }
    var markerManager by remember { mutableStateOf<NearbyMarkerManager?>(null) }
    var mapController by remember { mutableStateOf<NearbyMapController?>(null) }
    val geocodingHelper = remember(context) { GeocodingHelper(context) }

    var lastMapTopPad by remember { mutableIntStateOf(-1) }
    var lastMapBottomPad by remember { mutableIntStateOf(-1) }

    // Khởi chạy cập nhật vị trí từ ViewModel dùng chung
    LaunchedEffect(locationViewModel) {
        locationViewModel.currentLatLng?.let { nearbyViewModel.updateUserLocation(it) }
        locationViewModel.startLocationUpdates()
    }

    // Đồng bộ trạng thái locating
    LaunchedEffect(isLocating) {
        nearbyViewModel.updateLocatingState(isLocating == true)
    }

    // Đồng bộ địa chỉ đã chọn
    LaunchedEffect(selectedAddress) {
        if (!selectedAddress.isNullOrBlank()) {
            nearbyViewModel.updateCurrentAddress(selectedAddress)
        }
    }

    // Đồng bộ tọa độ đã chọn và tự động tải quán nếu chưa có dữ liệu hợp lệ
    LaunchedEffect(selectedLatLng) {
        val latLng = selectedLatLng ?: return@LaunchedEffect
        nearbyViewModel.updateUserLocation(latLng)
        if (!placeViewModel.hasValidData(latLng.latitude, latLng.longitude) ||
            !placeViewModel.hasAnyData()
        ) {
            placeViewModel.loadPlaces(latLng.latitude, latLng.longitude)
        }
    }

    // Tự động di chuyển camera khi vị trí thay đổi đáng kể
    LaunchedEffect(locationChangedSignificantly) {
        if (locationChangedSignificantly == true) {
            locationViewModel.currentLatLng?.let { nearbyViewModel.animateToLocation(it) }
        }
    }

    // Đồng bộ danh sách quán từ PlaceViewModel dùng chung
    LaunchedEffect(placeUiState, isPlacesLoading) {
        nearbyViewModel.syncPlacesFromSharedState(placeUiState, isPlacesLoading == true)
    }

    // Đồng bộ marker trên bản đồ theo danh sách quán đã lọc (danh mục + bộ lọc nhanh)
    LaunchedEffect(uiState.filteredPlaces, clusterManager) {
        clusterManager?.updateItems(uiState.filteredPlaces.toMutableList())
    }

    // Thực thi lệnh di chuyển / animate camera
    LaunchedEffect(uiState.animateCameraTo, uiState.moveCameraTo, googleMap) {
        val map = googleMap ?: return@LaunchedEffect
        var handled = false
        uiState.animateCameraTo?.let { target ->
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 15f))
            handled = true
        }
        uiState.moveCameraTo?.let { target ->
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, 15f))
            handled = true
        }
        if (handled) {
            nearbyViewModel.clearCameraCommands()
        }
    }

    // Hiển thị thông báo lỗi (nếu có)
    LaunchedEffect(uiState.errorMessage) {
        val msg = uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, "Lỗi: $msg", Toast.LENGTH_SHORT).show()
            nearbyViewModel.clearError()
        }
    }

    // Hiển thị thông báo thành công (ghim quán vỉa hè, báo trạng thái đang bán)
    LaunchedEffect(uiState.actionMessage) {
        val msg = uiState.actionMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            nearbyViewModel.clearActionMessage()
        }
    }

    // Xin quyền vị trí khi bấm MyLocation
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enableMyLocationSafely(context, googleMap)
            locationViewModel.getCurrentLocation()
            sheetSnap = NearbySheetSnap.HALF
            nearbyViewModel.savedSheetSnap = NearbySheetSnap.HALF
        } else {
            Toast.makeText(
                context,
                "Cần quyền truy cập vị trí để xác định vị trí của bạn",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Nút Back: đóng quick-info trước, sau đó hạ dần sheet xuống từng nấc
    val shouldInterceptBack = uiState.selectedPlace != null || sheetSnap != NearbySheetSnap.COLLAPSED
    BackHandler(enabled = shouldInterceptBack) {
        when {
            uiState.selectedPlace != null -> {
                clusterManager?.clearHighlight()
                nearbyViewModel.dismissQuickInfo()
            }
            sheetSnap == NearbySheetSnap.EXPANDED -> {
                sheetSnap = NearbySheetSnap.HALF
                nearbyViewModel.savedSheetSnap = NearbySheetSnap.HALF
            }
            sheetSnap == NearbySheetSnap.HALF -> {
                sheetSnap = NearbySheetSnap.COLLAPSED
                nearbyViewModel.savedSheetSnap = NearbySheetSnap.COLLAPSED
            }
        }
    }

    // Lifecycle cho MapView + tự động refresh quán mỗi lần quay lại màn hình (ON_START)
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
                    locationViewModel.getSelectedLatLng().value?.let { current ->
                        placeViewModel.loadPlaces(
                            current.latitude,
                            current.longitude,
                            PlaceViewModel.DEFAULT_SEARCH_RADIUS_METERS,
                            true
                        )
                    }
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
            markerManager?.clear()
            mapController?.clear()
            geocodingHelper.clear()
            runCatching { mapView.onPause() }
            runCatching { mapView.onStop() }
            runCatching { mapView.onDestroy() }
        }
    }

    NearbyScreen(
        uiState = uiState,
        sheetSnap = sheetSnap,
        onSheetSnapChange = { newSnap ->
            sheetSnap = newSnap
            nearbyViewModel.savedSheetSnap = newSnap
        },
        onSearchAddressClick = onSearchAddressClick,
        onMyLocationClick = {
            if (!LocationHelper.hasLocationPermission(context)) {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                enableMyLocationSafely(context, googleMap)
                locationViewModel.getCurrentLocation()
                locationViewModel.currentLatLng?.let { nearbyViewModel.animateToLocation(it) }
                sheetSnap = NearbySheetSnap.HALF
                nearbyViewModel.savedSheetSnap = NearbySheetSnap.HALF
            }
        },
        onPinStreetFoodClick = {
            val mapCenter = googleMap?.cameraPosition?.target
            val fallbackLoc = uiState.userLocation ?: locationViewModel.currentLatLng
            val pinLat = mapCenter?.latitude ?: fallbackLoc?.latitude ?: 21.0282
            val pinLng = mapCenter?.longitude ?: fallbackLoc?.longitude ?: 105.8034
            onNavigateToAddStreetFood(pinLat, pinLng, uiState.currentAddress)
        },
        onCategorySelected = { categoryId ->
            nearbyViewModel.selectCategory(categoryId)
        },
        onSelectBudget = nearbyViewModel::selectBudget,
        onToggleDistanceUnder500m = nearbyViewModel::toggleDistanceUnder500m,
        onToggleOpenNow = nearbyViewModel::toggleOpenNow,
        onToggleOpenAfter22h = nearbyViewModel::toggleOpenAfter22h,
        onToggleHighRating = nearbyViewModel::toggleHighRating,
        onToggleStreetFoodOnly = nearbyViewModel::toggleStreetFoodOnly,
        onToggleStudentDeal = nearbyViewModel::toggleStudentDeal,
        onToggleGroupFriendly = nearbyViewModel::toggleGroupFriendly,
        onToggleStudyFriendly = nearbyViewModel::toggleStudyFriendly,
        onToggleSortMode = nearbyViewModel::toggleSortMode,
        onSelectUniversity = { university ->
            nearbyViewModel.selectUniversity(university)
            if (university == null) {
                // Quay về vị trí hiện tại của người dùng
                locationViewModel.currentLatLng?.let { nearbyViewModel.animateToLocation(it) }
                locationViewModel.getSelectedLatLng().value?.let { latLng ->
                    placeViewModel.loadPlaces(
                        latLng.latitude,
                        latLng.longitude,
                        PlaceViewModel.DEFAULT_SEARCH_RADIUS_METERS,
                        true
                    )
                }
            }
        },
        onResetFilters = nearbyViewModel::resetFilters,
        onPlaceClick = { place ->
            clusterManager?.focusPlace(place)
            nearbyViewModel.showQuickInfo(place)
        },
        onMapInsetsChanged = { topPad, bottomPad ->
            val map = googleMap ?: return@NearbyScreen
            if (lastMapTopPad < 0 ||
                abs(lastMapTopPad - topPad) >= 6 ||
                abs(lastMapBottomPad - bottomPad) >= 6
            ) {
                map.setPadding(0, topPad, 0, bottomPad)
                lastMapTopPad = topPad
                lastMapBottomPad = bottomPad
            }
        }
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                if (googleMap == null) {
                    view.getMapAsync { map ->
                        googleMap = map

                        val controller = NearbyMapController(context, map).also {
                            it.applyMapStyle()
                        }
                        mapController = controller

                        val cluster = NearbyClusterManager(context, map)
                        val markers = NearbyMarkerManager(cluster).also {
                            it.onCustomCategoryFilter { place ->
                                nearbyViewModel.matchesSelectedCategory(place)
                            }
                        }
                        clusterManager = cluster
                        markerManager = markers

                        enableMyLocationSafely(context, map)
                        map.uiSettings.apply {
                            isMyLocationButtonEnabled = false
                            isMapToolbarEnabled = false
                            isCompassEnabled = false
                        }

                        var isUserDrag = false
                        map.setOnCameraMoveStartedListener { reason ->
                            isUserDrag =
                                (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE)
                        }
                        map.setOnCameraIdleListener {
                            cluster.onCameraIdle()
                            if (!isUserDrag) return@setOnCameraIdleListener
                            isUserDrag = false
                            val center = map.cameraPosition.target
                            geocodingHelper.getAddressWithDebounce(center) { resolved ->
                                if (!resolved.isNullOrBlank()) {
                                    nearbyViewModel.updateCurrentAddress(resolved)
                                }
                            }
                        }

                        cluster.setOnClusterItemClickListener { item ->
                            val place = item?.place
                            if (place != null) {
                                cluster.highlightItem(item)
                                nearbyViewModel.showQuickInfo(place)
                            }
                            true
                        }

                        map.setOnMapClickListener {
                            cluster.clearHighlight()
                            nearbyViewModel.dismissQuickInfo()
                        }

                        // Nạp ngay danh sách marker đã lọc nếu có sẵn
                        if (uiState.filteredPlaces.isNotEmpty()) {
                            cluster.updateItems(uiState.filteredPlaces.toMutableList())
                        } else {
                            val existing = placeViewModel.getUiState().value
                            if (existing != null && !existing.all.isNullOrEmpty()) {
                                markers.updatePlaceMarkers(
                                    existing.markets,
                                    existing.vending,
                                    existing.cafe,
                                    existing.fastFood,
                                    existing.restaurant
                                )
                            }
                        }

                        val savedLoc = locationViewModel.getSelectedLatLng().value
                            ?: locationViewModel.currentLatLng
                        if (savedLoc != null) {
                            map.moveCamera(CameraUpdateFactory.newLatLngZoom(savedLoc, 15f))
                            if (!placeViewModel.hasAnyData()) {
                                placeViewModel.loadPlaces(savedLoc.latitude, savedLoc.longitude)
                            }
                        }
                    }
                }
            }
        )
    }

    // BottomSheet thông tin nhanh của quán ăn đang chọn
    val selectedPlace = uiState.selectedPlace
    if (selectedPlace != null) {
        val effectiveLoc = uiState.userLocation ?: locationViewModel.currentLatLng
        val refLat = effectiveLoc?.latitude ?: 0.0
        val refLng = effectiveLoc?.longitude ?: 0.0

        NearbyQuickInfoBottomSheet(
            place = selectedPlace,
            refLat = refLat,
            refLng = refLng,
            isReportingLiveStatus = uiState.isReportingLiveStatus,
            onReportLiveStatus = { place, status ->
                nearbyViewModel.reportLiveStatus(place, status)
            },
            onDismiss = {
                clusterManager?.clearHighlight()
                nearbyViewModel.dismissQuickInfo()
            },
            onShareClick = { place ->
                val name = PlaceUiMapper.getName(place)
                val addr = place.address?.takeIf { it.isNotBlank() }
                val text = if (addr != null) "$name\n$addr" else name
                onSharePlace(text)
            },
            onDetailClick = { place ->
                clusterManager?.clearHighlight()
                nearbyViewModel.dismissQuickInfo()
                onNavigateToPlaceDetail(place, refLat, refLng)
            },
            onDirectionsClick = { place ->
                val lat = place.lat
                val lon = place.lon
                if (lat != null && lon != null && (lat != 0.0 || lon != 0.0)) {
                    val uri = Uri.parse("google.navigation:q=$lat,$lon")
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                        )
                    } catch (_: Exception) {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Không tìm thấy ứng dụng bản đồ", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Địa điểm chưa có tọa độ bản đồ", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@SuppressLint("MissingPermission")
private fun enableMyLocationSafely(context: android.content.Context, googleMap: GoogleMap?) {
    if (googleMap == null) return
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        googleMap.isMyLocationEnabled = true
    }
}
