package com.example.studentfood.feature.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListPrefetchStrategy
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.core.common.UiState
import com.example.studentfood.core.location.PlaceTransferHolder
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.budget.StudentNeedScenarioItem
import com.example.studentfood.feature.home.budget.matchesBudgetOption
import com.example.studentfood.feature.home.common.components.toHomePlaceCardModel
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.home.weather.WeatherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Stateful Route kết nối [HomeViewModel], [LocationViewModel], [PlaceViewModel], [WeatherViewModel]
 * và các callback điều hướng.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeRoute(
    homeViewModel: HomeViewModel,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    weatherViewModel: WeatherViewModel,
    onNavigateToLocation: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToFilterExplore: () -> Unit,
    onNavigateToNotification: () -> Unit,
    onNavigateToWeatherSuggestion: (Weather) -> Unit,
    onNavigateToAllCategories: () -> Unit,
    onNavigateToCategoryDetail: (Category) -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToPublicUserProfile: (String) -> Unit,
    onNavigateToPlaceDetail: (Place, Double, Double) -> Unit,
    onNavigateToPlaceDetailById: (String) -> Unit,
    onNavigateToBudgetFiltered: (Int) -> Unit = { onNavigateToFilterExplore() },
    onNavigateToScenario: (StudentNeedScenarioItem) -> Unit = { onNavigateToFilterExplore() },
    onNavigateToDishCompare: (String) -> Unit = {},
    onNavigateToCategoryById: (String) -> Unit = { onNavigateToAllCategories() }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefetchStrategy = remember { LazyListPrefetchStrategy(nestedPrefetchItemCount = 2) }
    val listState = rememberLazyListState(prefetchStrategy = prefetchStrategy)
    val coroutineScope = rememberCoroutineScope()

    val homeData by homeViewModel.dataState.collectAsState()
    val selectedAddress by remember(locationViewModel) {
        locationViewModel.getSelectedAddress().asFlow()
    }.collectAsState(initial = locationViewModel.getSelectedAddress().value)
    val selectedLatLng by remember(locationViewModel) {
        locationViewModel.getSelectedLatLng().asFlow()
    }.collectAsState(initial = locationViewModel.getSelectedLatLng().value)

    val weatherState by remember(weatherViewModel) {
        weatherViewModel.getWeatherUiState().asFlow()
    }.collectAsState(initial = weatherViewModel.getWeatherUiState().value)

    val isPlacesLoading by remember(placeViewModel) {
        placeViewModel.getIsLoading().asFlow()
    }.collectAsState(initial = placeViewModel.getIsLoading().value)
    val topRatedPlaces by remember(placeViewModel) {
        placeViewModel.getTopRatedPlaces().asFlow()
    }.collectAsState(initial = placeViewModel.getTopRatedPlaces().value)
    val featuredPlaces by remember(placeViewModel) {
        placeViewModel.getFeaturedPlaces().asFlow()
    }.collectAsState(initial = placeViewModel.getFeaturedPlaces().value)
    val nearbyPlaces by remember(placeViewModel) {
        placeViewModel.getPlacesLiveData().asFlow()
    }.collectAsState(initial = placeViewModel.getPlacesLiveData().value)
    val allPoisPlaces by remember(placeViewModel) {
        placeViewModel.getAllPoisLiveData().asFlow()
    }.collectAsState(initial = placeViewModel.getAllPoisLiveData().value)
    val selectedCategoryId by remember(placeViewModel) {
        placeViewModel.getSelectedCategoryId().asFlow()
    }.collectAsState(initial = placeViewModel.getSelectedCategoryId().value)

    var isRefreshing by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun checkPermissionAndStartLocation() {
        if (!hasLocationPermission()) {
            if (!locationViewModel.hasLocation()) {
                showLocationDialog = true
            }
            return
        }
        if (!locationViewModel.isGpsEnabled && !locationViewModel.hasLocation()) {
            showLocationDialog = true
            return
        }
        showLocationDialog = false
        locationViewModel.startLocationUpdates()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted && locationViewModel.isGpsEnabled) {
            showLocationDialog = false
            locationViewModel.startLocationUpdates()
        } else if (!locationViewModel.hasLocation()) {
            showLocationDialog = true
        }
    }

    LaunchedEffect(Unit) {
        checkPermissionAndStartLocation()
        homeViewModel.loadNotificationBadge()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                placeViewModel.refreshRatings()
                homeViewModel.loadNotificationBadge()
                homeViewModel.loadCurrentUserProfile()
                checkPermissionAndStartLocation()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Lắng nghe tọa độ mới để tải địa điểm & thời tiết (PlaceViewModel đảm nhận tải danh sách quán, không gọi trùng từ HomeViewModel)
    LaunchedEffect(selectedLatLng) {
        val latLng = selectedLatLng ?: return@LaunchedEffect
        weatherViewModel.getWeatherByLocation(latLng.latitude, latLng.longitude, false)
        placeViewModel.onLocationChanged(latLng.latitude, latLng.longitude, false)
    }

    // Cache danh sách quán để mở PlaceDetail mượt
    LaunchedEffect(nearbyPlaces) {
        PlaceTransferHolder.cachePlaces(nearbyPlaces)
    }

    // Tắt vòng xoay refresh khi place load xong
    LaunchedEffect(isPlacesLoading) {
        if (isPlacesLoading != true && isRefreshing) {
            isRefreshing = false
        }
    }

    fun triggerRefresh() {
        val latLng = selectedLatLng
        if (latLng == null) {
            locationViewModel.startLocationUpdates()
            isRefreshing = false
            return
        }
        isRefreshing = true
        homeViewModel.refreshAll(latLng.latitude, latLng.longitude)
        placeViewModel.forceLoadPlaces(latLng.latitude, latLng.longitude)
        weatherViewModel.getWeatherByLocation(latLng.latitude, latLng.longitude, true)
        coroutineScope.launch {
            delay(1200L)
            isRefreshing = false
        }
    }

    val resolvedWeather: Weather? = remember(weatherState) {
        if (weatherState?.status == UiState.Status.SUCCESS) weatherState?.data else null
    }

    val userLat = selectedLatLng?.latitude ?: locationViewModel.currentLatLng?.latitude ?: 0.0
    val userLng = selectedLatLng?.longitude ?: locationViewModel.currentLatLng?.longitude ?: 0.0

    val topRatedNonNull = remember(topRatedPlaces) { topRatedPlaces.orEmpty().filterNotNull() }
    val featuredNonNull = remember(featuredPlaces) { featuredPlaces.orEmpty().filterNotNull() }
    val nearbyNonNull = remember(nearbyPlaces) { nearbyPlaces.orEmpty().filterNotNull() }
    val allPoisNonNull = remember(allPoisPlaces) { allPoisPlaces.orEmpty().filterNotNull() }

    val topRatedCards = remember(topRatedNonNull, userLat, userLng) {
        topRatedNonNull.map { it.toHomePlaceCardModel(userLat, userLng) }
    }
    val featuredCards = remember(featuredNonNull, userLat, userLng) {
        featuredNonNull.map { it.toHomePlaceCardModel(userLat, userLng) }
    }
    val selectedBudget = homeData.selectedBudgetMaxPrice
    val nearbyCards = remember(nearbyNonNull, userLat, userLng, selectedBudget) {
        nearbyNonNull
            .filter { selectedBudget == null || PlaceUiMapper.matchesBudget(it, selectedBudget) }
            .map { it.toHomePlaceCardModel(userLat, userLng) }
    }
    // Gộp toàn bộ quán đã tải (all + top rated + featured + nearby), khử trùng lặp,
    // lọc các quán có món trong ngân sách sinh viên và sắp xếp theo đánh giá cho section "Ăn ngon dưới X".
    val budgetCards = remember(allPoisNonNull, topRatedNonNull, featuredNonNull, nearbyNonNull, userLat, userLng, selectedBudget) {
        if (selectedBudget == null) {
            emptyList()
        } else {
            val merged = LinkedHashMap<String, Place>()
            (allPoisNonNull + topRatedNonNull + featuredNonNull + nearbyNonNull).forEach { p ->
                val key = p.placeId?.takeIf { it.isNotBlank() }
                    ?: "${p.name.orEmpty()}_${p.address.orEmpty()}"
                merged.putIfAbsent(key, p)
            }
            merged.values
                .filter { matchesBudgetOption(it, selectedBudget) }
                .sortedWith(
                    compareByDescending<Place> { it.rating }
                        .thenByDescending { it.totalReviews }
                )
                .take(12)
                .map { it.toHomePlaceCardModel(userLat, userLng) }
        }
    }
    val placeLookupMap = remember(allPoisNonNull, topRatedNonNull, featuredNonNull, nearbyNonNull) {
        buildMap(allPoisNonNull.size + topRatedNonNull.size + featuredNonNull.size + nearbyNonNull.size) {
            allPoisNonNull.forEach { p ->
                val key = p.placeId?.takeIf { it.isNotBlank() } ?: "${p.name.orEmpty()}_${p.address.orEmpty()}"
                put(key, p)
            }
            topRatedNonNull.forEach { p ->
                val key = p.placeId?.takeIf { it.isNotBlank() } ?: "${p.name.orEmpty()}_${p.address.orEmpty()}"
                put(key, p)
            }
            featuredNonNull.forEach { p ->
                val key = p.placeId?.takeIf { it.isNotBlank() } ?: "${p.name.orEmpty()}_${p.address.orEmpty()}"
                put(key, p)
            }
            nearbyNonNull.forEach { p ->
                val key = p.placeId?.takeIf { it.isNotBlank() } ?: "${p.name.orEmpty()}_${p.address.orEmpty()}"
                put(key, p)
            }
        }
    }

    val uiState = remember(
        selectedAddress,
        userLat,
        userLng,
        homeData,
        isRefreshing,
        resolvedWeather,
        topRatedCards,
        featuredCards,
        nearbyCards,
        budgetCards,
        selectedCategoryId,
        isPlacesLoading
    ) {
        HomeUiState(
            selectedAddress = selectedAddress?.takeIf { it.isNotBlank() } ?: "Không lấy được vị trí",
            userLat = userLat,
            userLng = userLng,
            unreadNotificationCount = homeData.unreadNotificationCount,
            isRefreshing = isRefreshing,
            userName = homeData.userName,
            universityName = homeData.universityName,
            selectedBudgetMaxPrice = homeData.selectedBudgetMaxPrice,
            banners = homeData.banners,
            isBannersLoading = homeData.isBannersLoading,
            weather = resolvedWeather,
            categories = homeData.categories,
            isCategoriesLoading = homeData.isCategoriesLoading,
            studentDeals = homeData.studentDeals,
            isDealsLoading = homeData.isDealsLoading,
            trendingPlaces = homeData.trendingPlaces,
            trendingDishes = homeData.trendingDishes,
            isTrendingLoading = homeData.isTrendingLoading,
            leaderboard = homeData.leaderboard,
            isLeaderboardLoading = homeData.isLeaderboardLoading,
            topRatedCards = topRatedCards,
            featuredCards = featuredCards,
            nearbyCards = nearbyCards,
            budgetCards = budgetCards,
            selectedCategoryId = selectedCategoryId,
            isPlacesLoading = isPlacesLoading == true
        )
    }

    val stableOnRefresh = remember(selectedLatLng, homeViewModel, placeViewModel, weatherViewModel) {
        { triggerRefresh() }
    }
    val stableOnLogoClick = remember(listState, coroutineScope, stableOnRefresh) {
        {
            coroutineScope.launch {
                listState.animateScrollToItem(0)
            }
            stableOnRefresh()
        }
    }
    val stableOnBannerClick = remember(
        context,
        homeData.studentDeals,
        onNavigateToPlaceDetailById,
        onNavigateToCategoryById,
        onNavigateToBudgetFiltered,
        onNavigateToFilterExplore
    ) {
        { banner: com.example.studentfood.feature.home.banner.BannerItem ->
            val target = banner.targetUrl?.trim().orEmpty()
            if (target.startsWith("studentfood://", ignoreCase = true)) {
                val uri = android.net.Uri.parse(target)
                val host = uri.host?.lowercase().orEmpty()
                val firstSeg = uri.pathSegments.firstOrNull()?.trim().orEmpty()
                when (host) {
                    "place" -> if (firstSeg.isNotEmpty()) onNavigateToPlaceDetailById(firstSeg)
                    "category" -> if (firstSeg.isNotEmpty()) onNavigateToCategoryById(firstSeg)
                    "budget" -> firstSeg.toIntOrNull()?.takeIf { it > 0 }?.let(onNavigateToBudgetFiltered)
                    "promotion", "deal" -> {
                        val matched = homeData.studentDeals.firstOrNull { it.promoId == firstSeg }
                        if (matched != null && matched.placeId.isNotBlank()) {
                            onNavigateToPlaceDetailById(matched.placeId)
                        } else {
                            onNavigateToFilterExplore()
                        }
                    }
                    "external" -> {
                        val extUrl = uri.getQueryParameter("url")?.trim().orEmpty()
                        if (extUrl.startsWith("http://") || extUrl.startsWith("https://")) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(extUrl)))
                            }
                        }
                    }
                }
            } else if (target.startsWith("http://") || target.startsWith("https://")) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(target)))
                }
            }
        }
    }
    val stableOnBudgetSelected = remember(homeViewModel) {
        { maxPrice: Int? -> homeViewModel.selectBudget(maxPrice) }
    }
    val stableOnFilterSelected = remember(placeViewModel) {
        { categoryId: String? -> placeViewModel.setFilterCategoryId(categoryId) }
    }
    val stableOnPlaceCardClick = remember(placeLookupMap, onNavigateToPlaceDetail, onNavigateToPlaceDetailById, userLat, userLng) {
        { placeKey: String ->
            val found = placeLookupMap[placeKey]
            if (found != null) {
                onNavigateToPlaceDetail(found, userLat, userLng)
            } else {
                onNavigateToPlaceDetailById(placeKey)
            }
        }
    }

    HomeScreen(
        uiState = uiState,
        listState = listState,
        onRefresh = stableOnRefresh,
        onLogoClick = stableOnLogoClick,
        onLocationClick = onNavigateToLocation,
        onSearchClick = onNavigateToSearch,
        onFilterClick = onNavigateToFilterExplore,
        onNotificationClick = onNavigateToNotification,
        onWeatherClick = onNavigateToWeatherSuggestion,
        onBannerClick = stableOnBannerClick,
        onCategoryClick = onNavigateToCategoryDetail,
        onAllCategoriesClick = onNavigateToAllCategories,
        onLeaderboardViewAllClick = onNavigateToLeaderboard,
        onLeaderboardUserClick = onNavigateToPublicUserProfile,
        onLeaderboardPlaceClick = onNavigateToPlaceDetailById,
        onFilterSelected = stableOnFilterSelected,
        onBudgetSelected = stableOnBudgetSelected,
        onPlaceClick = stableOnPlaceCardClick,
        onViewAllBudgetClick = onNavigateToBudgetFiltered,
        onScenarioClick = onNavigateToScenario,
        onDishCompareClick = onNavigateToDishCompare,
        onDealClick = { deal ->
            if (deal.placeId.isNotBlank()) {
                stableOnPlaceCardClick(deal.placeId)
            }
        }
    )

    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text("Bật vị trí để tìm quán gần bạn") },
            text = {
                Text("StudentFood cần quyền vị trí hoặc địa chỉ bạn chọn để gợi ý quán ăn ngon quanh khu vực của bạn.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLocationDialog = false
                        if (!hasLocationPermission()) {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        } else if (!locationViewModel.isGpsEnabled) {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            }
                        } else {
                            locationViewModel.startLocationUpdates()
                        }
                    }
                ) {
                    Text("Bật vị trí")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLocationDialog = false
                        onNavigateToLocation()
                    }
                ) {
                    Text("Chọn thủ công")
                }
            }
        )
    }
}
