package com.example.studentfood.feature.community.nearby

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.student.nearby.NearbyQuickInfoBottomSheet
import com.example.studentfood.feature.student.nearby.NearbySheetSnap
import com.example.studentfood.feature.student.nearby.map.NearbyClusterManager
import com.example.studentfood.feature.student.nearby.map.NearbyMapController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Stateful Compose Route cho Tab Quán ăn quanh trường đại học (Google Maps + bán kính 1km + Clustering).
 */
@Composable
fun UniversityNearbyRoute(
    viewModel: UniversityNearbyViewModel,
    onSelectUniversityClick: () -> Unit,
    onNavigateToPlaceDetail: (place: Place, refLat: Double, refLng: Double) -> Unit,
    onSharePlace: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val primaryColorArgb = MaterialTheme.colorScheme.primary.toArgb()

    val hasUniversity by remember(viewModel) { viewModel.getHasUniversityLiveData().asFlow() }
        .collectAsState(initial = viewModel.getHasUniversityLiveData().value == true)
    val university by remember(viewModel) { viewModel.getUniversityLiveData().asFlow() }
        .collectAsState(initial = viewModel.getUniversityLiveData().value)
    val placesRaw by remember(viewModel) { viewModel.getFilteredPlacesLiveData().asFlow() }
        .collectAsState(initial = viewModel.getFilteredPlacesLiveData().value)
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)
    val categories by remember(viewModel) { viewModel.getCategoriesLiveData().asFlow() }
        .collectAsState(initial = viewModel.getCategoriesLiveData().value.orEmpty())

    val places = remember(placesRaw) { placesRaw?.filterNotNull().orEmpty() }
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var sheetSnap by rememberSaveable { mutableStateOf(NearbySheetSnap.HALF) }
    var selectedPlace by remember { mutableStateOf<Place?>(null) }

    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    var clusterManager by remember { mutableStateOf<NearbyClusterManager?>(null) }
    var mapController by remember { mutableStateOf<NearbyMapController?>(null) }
    var uniCircle by remember { mutableStateOf<Circle?>(null) }
    var uniMarker by remember { mutableStateOf<Marker?>(null) }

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
                Lifecycle.Event.ON_RESUME -> {
                    mapView.onResume()
                    viewModel.loadUniversityAndPlaces()
                }
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            clusterManager?.clear()
            mapController?.clear()
            runCatching { mapView.onPause() }
            runCatching { mapView.onStop() }
            runCatching { mapView.onDestroy() }
        }
    }

    // Vẽ marker trường + vòng tròn bán kính 1km mỗi khi university hoặc map sẵn sàng
    LaunchedEffect(university, googleMap) {
        val map = googleMap ?: return@LaunchedEffect
        val uni = university ?: return@LaunchedEffect
        val lat = uni.latitude ?: return@LaunchedEffect
        val lng = uni.longitude ?: return@LaunchedEffect
        if (lat == 0.0 && lng == 0.0) return@LaunchedEffect

        val pos = LatLng(lat, lng)
        uniCircle?.remove()
        uniMarker?.remove()

        uniCircle = map.addCircle(
            CircleOptions()
                .center(pos)
                .radius(1000.0)
                .strokeWidth(3f)
                .strokeColor(primaryColorArgb)
                .fillColor(AndroidColor.argb(25, 33, 150, 243))
        )
        uniMarker = map.addMarker(
            MarkerOptions()
                .position(pos)
                .title(uni.name ?: "Trường đại học")
                .snippet("Tâm điểm tìm kiếm (Bán kính 1km)")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
                .zIndex(3.0f)
        )
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15.2f))
    }

    // Cập nhật cluster markers khi danh sách quán thay đổi
    LaunchedEffect(places, clusterManager) {
        clusterManager?.updateItems(places.toMutableList())
    }

    val uniLat = university?.latitude ?: 0.0
    val uniLng = university?.longitude ?: 0.0
    val hasFarPlace = remember(places, uniLat, uniLng) {
        if (uniLat == 0.0 && uniLng == 0.0) false
        else places.any { p ->
            val lat = p.lat
            val lon = p.lon
            lat != null && lon != null && LocationUtils.calculateDistance(uniLat, uniLng, lat, lon) > 1.0
        }
    }
    val radiusSummary = if (hasFarPlace) {
        "Địa điểm lân cận trường • ${places.size} quán ăn"
    } else {
        "Bán kính ≤ 1km quanh trường • ${places.size} địa điểm"
    }

    UniversityNearbyScreen(
        hasUniversity = hasUniversity == true,
        university = university,
        radiusSummary = radiusSummary,
        selectedCategoryId = selectedCategoryId,
        categories = categories,
        places = places,
        isLoading = isLoading == true,
        sheetSnap = sheetSnap,
        onSheetSnapChange = { sheetSnap = it },
        onSelectUniversityClick = onSelectUniversityClick,
        onCenterUniversityClick = {
            val map = googleMap ?: return@UniversityNearbyScreen
            if (uniLat != 0.0 || uniLng != 0.0) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(uniLat, uniLng), 15.5f))
            }
        },
        onCategorySelected = { categoryId ->
            selectedCategoryId = categoryId
            viewModel.applyFilter(categoryId)
        },
        onPlaceClick = { place ->
            clusterManager?.focusPlace(place)
            selectedPlace = place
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

                        map.uiSettings.apply {
                            isZoomControlsEnabled = false
                            isMyLocationButtonEnabled = false
                            isCompassEnabled = false
                            isMapToolbarEnabled = false
                        }
                        val density = context.resources.displayMetrics.density
                        map.setPadding(0, (75 * density).toInt(), 0, (140 * density).toInt())

                        val cluster = NearbyClusterManager(context, map)
                        cluster.setOnClusterItemClickListener { item ->
                            val place = item?.place
                            if (place != null) {
                                cluster.highlightItem(item)
                                selectedPlace = place
                            }
                            true
                        }
                        clusterManager = cluster

                        map.setOnMapClickListener {
                            cluster.clearHighlight()
                            selectedPlace = null
                        }
                    }
                }
            }
        )
    }

    val currentSelected = selectedPlace
    if (currentSelected != null) {
        NearbyQuickInfoBottomSheet(
            place = currentSelected,
            refLat = uniLat,
            refLng = uniLng,
            onDismiss = {
                clusterManager?.clearHighlight()
                selectedPlace = null
            },
            onShareClick = { place ->
                val name = PlaceUiMapper.getName(place)
                val addr = place.address?.takeIf { it.isNotBlank() }
                onSharePlace(if (addr != null) "$name\n$addr" else name)
            },
            onDetailClick = { place ->
                clusterManager?.clearHighlight()
                selectedPlace = null
                onNavigateToPlaceDetail(place, uniLat, uniLng)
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
