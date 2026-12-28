package com.example.studentfood.feature.owner.manage.link_place

import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.map.MapLibreConfig
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.student.nearby.map.NearbyClusterManager
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import java.util.Locale

@Composable
fun LinkPlaceRoute(
    viewModel: LinkPlaceViewModel,
    onBackClick: () -> Unit,
    onConfirmClaimPlace: (Place) -> Unit
) {
    val context = LocalContext.current

    val placesRaw by remember(viewModel) { viewModel.getPlacesLiveData().asFlow() }
        .collectAsState(initial = emptyList())
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessageLiveData().asFlow() }
        .collectAsState(initial = null)

    var searchQuery by remember { mutableStateOf("") }
    var isMapView by remember { mutableStateOf(false) }
    var placePendingConfirm by remember { mutableStateOf<Place?>(null) }

    LaunchedEffect(Unit) {
        viewModel.searchPlaces("")
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val places = remember(placesRaw) { placesRaw?.filterNotNull().orEmpty() }

    LinkPlaceScreen(
        query = searchQuery,
        isMapView = isMapView,
        isLoading = isLoading == true,
        places = places,
        onBackClick = onBackClick,
        onQueryChange = { next ->
            searchQuery = next
            viewModel.searchPlaces(next.trim())
        },
        onToggleMapView = { isMapView = !isMapView },
        onPlaceClick = { place -> placePendingConfirm = place }
    )

    placePendingConfirm?.let { target ->
        AlertDialog(
            onDismissRequest = { placePendingConfirm = null },
            title = { Text("Yêu cầu xác thực") },
            text = {
                Text(
                    "Để quản lý nhà hàng \"${PlaceUiMapper.getName(target)}\", " +
                        "bạn cần gửi minh chứng sở hữu cho Admin."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        placePendingConfirm = null
                        onConfirmClaimPlace(target)
                    }
                ) {
                    Text("Tiếp tục")
                }
            },
            dismissButton = {
                TextButton(onClick = { placePendingConfirm = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
fun LinkPlaceScreen(
    query: String,
    isMapView: Boolean,
    isLoading: Boolean,
    places: List<Place>,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleMapView: () -> Unit,
    onPlaceClick: (Place) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Liên kết địa điểm",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            ) {
                // Hàng tìm kiếm + nút chuyển chế độ Bản đồ / Danh sách
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    StudentSearchField(
                        query = query,
                        onQueryChange = onQueryChange,
                        placeholder = "Tìm tên hoặc địa chỉ nhà hàng...",
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onToggleMapView,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(
                                    if (isMapView) R.drawable.ic_menu else R.drawable.ic_map
                                ),
                                contentDescription = if (isMapView) "Xem danh sách" else "Xem bản đồ",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Nội dung: Bản đồ hoặc Danh sách
                if (isMapView) {
                    LinkPlaceMapContainer(
                        places = places,
                        onMarkerPlaceClick = onPlaceClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    when {
                        isLoading -> {
                            LazyColumn(
                                contentPadding = PaddingValues(dimens.spacingM),
                                verticalArrangement = Arrangement.spacedBy(dimens.spacingS),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(6) { LinkPlaceShimmerCard() }
                            }
                        }
                        places.isEmpty() -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(dimens.spacing2xl),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_empty),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(100.dp)
                                )
                                Spacer(modifier = Modifier.height(dimens.spacingM))
                                Text(
                                    text = "Không tìm thấy",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(dimens.spacingXs))
                                Text(
                                    text = "Không tìm thấy nhà hàng phù hợp với từ khóa của bạn.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        else -> {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    horizontal = dimens.spacingM,
                                    vertical = dimens.spacingS
                                ),
                                verticalArrangement = Arrangement.spacedBy(dimens.spacingS),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(
                                    items = places,
                                    key = { it.placeId ?: it.hashCode().toString() }
                                ) { place ->
                                    LinkPlaceItemCard(
                                        place = place,
                                        onClick = { onPlaceClick(place) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkPlaceItemCard(
    place: Place,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val avatarUrl = PlaceUiMapper.getAvatarUrl(place)
    val displayName = PlaceUiMapper.getName(place).ifBlank { "Nhà hàng" }
    val ratingText = String.format(Locale.getDefault(), "%.1f", place.rating)

    Card(
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = avatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_place,
                contentDescription = displayName,
                placeholder = painterResource(R.drawable.ic_place),
                error = painterResource(R.drawable.ic_place),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(dimens.radiusM))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(dimens.spacingM))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = place.address?.takeIf { it.isNotBlank() } ?: "Chưa cập nhật địa chỉ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = ratingText,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LinkPlaceShimmerCard() {
    val base = StudentTheme.colors.shimmerBase
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(base)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(base)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(base)
                )
            }
        }
    }
}

@Composable
private fun LinkPlaceMapContainer(
    places: List<Place>,
    onMarkerPlaceClick: (Place) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context)
    }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var clusterManager by remember { mutableStateOf<NearbyClusterManager?>(null) }

    DisposableEffect(lifecycleOwner, mapView) {
        var created = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> if (!created) {
                    mapView.onCreate(Bundle())
                    created = true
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
            lifecycleOwner.lifecycle.removeObserver(observer)
            clusterManager?.clear()
            runCatching { mapView.onPause() }
            runCatching { mapView.onStop() }
            runCatching { mapView.onDestroy() }
        }
    }

    LaunchedEffect(mapLibreMap, clusterManager, places) {
        val map = mapLibreMap ?: return@LaunchedEffect
        clusterManager?.updateItems(places.toMutableList())
        if (places.isEmpty()) return@LaunchedEffect
        val validPoints = places.mapNotNull { place ->
            val lat = place.lat
            val lng = place.lon
            if (lat != null && lng != null && (lat != 0.0 || lng != 0.0)) LatLng(lat, lng) else null
        }
        if (validPoints.size == 1) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(validPoints[0], 15.5))
        } else if (validPoints.size >= 2) {
            val builder = LatLngBounds.Builder()
            validPoints.forEach { builder.include(it) }
            runCatching {
                map.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100))
            }
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            if (mapLibreMap == null) {
                view.getMapAsync { map ->
                    mapLibreMap = map
                    map.uiSettings.apply {
                        isLogoEnabled = false
                        isAttributionEnabled = true
                    }
                    val cluster = NearbyClusterManager(context, map)
                    cluster.setOnClusterItemClickListener { item ->
                        val p = item?.place
                        if (p != null) onMarkerPlaceClick(p)
                        true
                    }
                    clusterManager = cluster
                    map.setStyle(MapLibreConfig.styleUrlForContext(context)) { style ->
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

@Preview(showBackground = true, name = "LinkPlaceScreen - Light")
@Composable
private fun LinkPlaceLightPreview() {
    StudentTheme(darkTheme = false) {
        LinkPlaceScreen(
            query = "",
            isMapView = false,
            isLoading = false,
            places = listOf(
                Place().apply {
                    placeId = "1"
                    name = "Bún Bò Huế O Xuân"
                    address = "144 Xuân Thủy, Cầu Giấy, Hà Nội"
                    rating = 4.6f
                }
            ),
            onBackClick = {},
            onQueryChange = {},
            onToggleMapView = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, name = "LinkPlaceScreen - Dark")
@Composable
private fun LinkPlaceDarkPreview() {
    StudentTheme(darkTheme = true) {
        LinkPlaceScreen(
            query = "phở",
            isMapView = false,
            isLoading = false,
            places = emptyList(),
            onBackClick = {},
            onQueryChange = {},
            onToggleMapView = {},
            onPlaceClick = {}
        )
    }
}
