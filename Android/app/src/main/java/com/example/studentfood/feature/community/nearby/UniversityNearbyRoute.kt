package com.example.studentfood.feature.community.nearby

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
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
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView

/**
 * Stateful Compose Route cho Tab Quán ăn quanh trường đại học (MapLibre GL + bán kính 1km + Price-Pill Clustering).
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

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var clusterManager by remember { mutableStateOf<NearbyClusterManager?>(null) }
    var mapController by remember { mutableStateOf<NearbyMapController?>(null) }

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context)
    }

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

    LaunchedEffect(university, mapLibreMap, mapController) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val controller = mapController ?: return@LaunchedEffect
        val uni = university ?: return@LaunchedEffect
        val lat = uni.latitude ?: return@LaunchedEffect
        val lng = uni.longitude ?: return@LaunchedEffect
        if (lat == 0.0 && lng == 0.0) return@LaunchedEffect

        val pos = LatLng(lat, lng)
        controller.updateSearchRadiusCircle(pos, 1.0, true)
        controller.updateCampusAnchorMarker(pos, uni.shortName?.takeIf { it.isNotBlank() } ?: uni.name)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 14.8))
    }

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
            val map = mapLibreMap ?: return@UniversityNearbyScreen
            if (uniLat != 0.0 || uniLng != 0.0) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(uniLat, uniLng), 15.0))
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
                if (mapLibreMap == null) {
                    view.getMapAsync { map ->
                        mapLibreMap = map
                        val controller = NearbyMapController(context, map)
                        mapController = controller

                        map.uiSettings.apply {
                            isCompassEnabled = false
                            isLogoEnabled = false
                            isAttributionEnabled = true
                            isTiltGesturesEnabled = false
                        }
                        val density = context.resources.displayMetrics.density
                        map.moveCamera(
                            CameraUpdateFactory.paddingTo(
                                0.0,
                                (75 * density).toDouble(),
                                0.0,
                                (140 * density).toDouble()
                            )
                        )

                        val cluster = NearbyClusterManager(context, map)
                        cluster.setOnClusterItemClickListener { item ->
                            val place = item?.place
                            if (place != null) {
                                cluster.highlightItem(item)
                                selectedPlace = place
                            }
                            true
                        }
                        cluster.setOnEmptyMapClickListener {
                            cluster.clearHighlight()
                            selectedPlace = null
                        }
                        clusterManager = cluster

                        controller.applyMapStyle { style ->
                            cluster.onStyleLoaded(style)
                            if (places.isNotEmpty()) {
                                cluster.updateItems(places.toMutableList())
                            }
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
            anchorLabel = university?.shortName?.takeIf { it.isNotBlank() } ?: university?.name,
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
                    val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(${Uri.encode(PlaceUiMapper.getName(place))})")
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Không tìm thấy ứng dụng bản đồ", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Địa điểm chưa có tọa độ bản đồ", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
