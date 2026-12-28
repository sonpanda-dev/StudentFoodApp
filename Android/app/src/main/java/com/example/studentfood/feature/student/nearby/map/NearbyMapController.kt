package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.map.MapLibreConfig
import com.example.studentfood.core.media.image.MapBitmapUtils
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

/**
 * Controller thống nhất cho MapLibre GL trên Android:
 * tải CARTO Vector GL Style (Light/Dark khớp Web 1:1), vẽ vòng tròn bán kính GeoJSON,
 * ghim tâm trường đại học (Campus Mode) và xử lý điều hướng camera.
 */
class NearbyMapController(
    private val context: Context,
    private val mapLibreMap: MapLibreMap
) {
    private val geocodingHelper = GeocodingHelper(context)
    private var addressListener: OnAddressChangedListener? = null

    private val debounceHandler = Handler(Looper.getMainLooper())
    private var debounceRunnable: Runnable? = null

    private var lastRadiusCenter: LatLng? = null
    private var lastRadiusKm: Double = 0.0
    private var lastCampusMode: Boolean = false
    private var lastCampusCenter: LatLng? = null
    private var lastCampusLabel: String? = null

    interface OnAddressChangedListener {
        fun onAddressChanged(address: String?)
        fun onCameraMoved(center: LatLng?)
    }

    init {
        setupCameraListeners()
    }

    fun setOnAddressChangedListener(listener: OnAddressChangedListener?) {
        this.addressListener = listener
    }

    private fun setupCameraListeners() {
        val isUserDrag = booleanArrayOf(false)
        mapLibreMap.addOnCameraMoveStartedListener { reason ->
            isUserDrag[0] = (reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE)
            debounceRunnable?.let {
                debounceHandler.removeCallbacks(it)
                debounceRunnable = null
            }
        }

        mapLibreMap.addOnCameraIdleListener {
            if (!isUserDrag[0]) return@addOnCameraIdleListener
            val center = mapLibreMap.cameraPosition.target ?: return@addOnCameraIdleListener

            debounceRunnable?.let { debounceHandler.removeCallbacks(it) }
            val runnable = Runnable {
                val listener = addressListener ?: return@Runnable
                listener.onCameraMoved(center)
                geocodingHelper.getAddressWithDebounce(center) { address ->
                    if (address != null) {
                        addressListener?.onAddressChanged(address)
                    }
                }
            }
            debounceRunnable = runnable
            debounceHandler.postDelayed(runnable, CAMERA_DEBOUNCE_MS)
        }
    }

    fun applyMapStyle(onStyleReady: (Style) -> Unit = {}) {
        val styleUrl = MapLibreConfig.styleUrlForContext(context)
        mapLibreMap.setStyle(styleUrl) { style ->
            syncOverlaysToStyle(style)
            onStyleReady(style)
        }
    }

    @JvmOverloads
    fun animateToLocation(latLng: LatLng, zoom: Double = 15.0) {
        mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoom))
    }

    @JvmOverloads
    fun moveCamera(latLng: LatLng, zoom: Double = 15.0) {
        mapLibreMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoom))
    }

    /**
     * Vẽ vòng tròn bán kính tìm kiếm quanh trường (Campus Mode) hoặc quanh vị trí người dùng.
     */
    fun updateSearchRadiusCircle(center: LatLng?, radiusKm: Double, isCampusMode: Boolean) {
        lastRadiusCenter = center
        lastRadiusKm = radiusKm
        lastCampusMode = isCampusMode
        val style = mapLibreMap.style ?: return
        if (!style.isFullyLoaded) return
        MapLibreConfig.applySearchRadiusCircle(
            style = style,
            center = center,
            radiusKm = radiusKm,
            isCampusMode = isCampusMode,
            isDark = MapLibreConfig.isNightMode(context)
        )
    }

    /**
     * Hiển thị ghim tâm Trường đại học (Campus Mode) đồng bộ 1:1 với Web MapLibre GL.
     */
    fun updateCampusAnchorMarker(center: LatLng?, shortName: String?) {
        lastCampusCenter = center
        lastCampusLabel = shortName
        val style = mapLibreMap.style ?: return
        if (!style.isFullyLoaded) return
        applyCampusAnchorToStyle(style, center, shortName)
    }

    private fun syncOverlaysToStyle(style: Style) {
        MapLibreConfig.applySearchRadiusCircle(
            style = style,
            center = lastRadiusCenter,
            radiusKm = lastRadiusKm,
            isCampusMode = lastCampusMode,
            isDark = MapLibreConfig.isNightMode(context)
        )
        applyCampusAnchorToStyle(style, lastCampusCenter, lastCampusLabel)
    }

    private fun applyCampusAnchorToStyle(style: Style, center: LatLng?, shortName: String?) {
        val valid = center != null &&
            (center.latitude != 0.0 || center.longitude != 0.0) &&
            !shortName.isNullOrBlank()

        val collection = if (valid) {
            val safeLabel = shortName!!.trim()
            val iconId = "sfood_campus_${safeLabel.take(14)}"
            val bmp = MapBitmapUtils.getCampusAnchorBitmap(context, safeLabel)
            style.addImage(iconId, bmp)
            val feature = Feature.fromGeometry(Point.fromLngLat(center!!.longitude, center.latitude))
            feature.addStringProperty("iconId", iconId)
            FeatureCollection.fromFeature(feature)
        } else {
            FeatureCollection.fromFeatures(emptyArray())
        }

        val existing = style.getSourceAs<GeoJsonSource>(CAMPUS_SOURCE_ID)
        if (existing != null) {
            existing.setGeoJson(collection)
            return
        }

        style.addSource(GeoJsonSource(CAMPUS_SOURCE_ID, collection))
        style.addLayer(
            SymbolLayer(CAMPUS_LAYER_ID, CAMPUS_SOURCE_ID).withProperties(
                PropertyFactory.iconImage(Expression.get("iconId")),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true)
            )
        )
    }

    fun clear() {
        debounceRunnable?.let {
            debounceHandler.removeCallbacks(it)
            debounceRunnable = null
        }
        geocodingHelper.clear()
    }

    companion object {
        private const val CAMERA_DEBOUNCE_MS: Long = 800
        private const val CAMPUS_SOURCE_ID = "sfood-campus-anchor-src"
        private const val CAMPUS_LAYER_ID = "sfood-campus-anchor-layer"
    }
}
