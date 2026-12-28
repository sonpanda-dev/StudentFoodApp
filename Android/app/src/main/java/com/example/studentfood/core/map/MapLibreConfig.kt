package com.example.studentfood.core.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import androidx.core.app.ActivityCompat
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cấu hình MapLibre GL thống nhất 100% giữa Android và Web (CARTO Vector GL Styles,
 * miễn phí hoàn toàn không cần API key / Billing, tự động chuyển đổi Light/Dark).
 */
object MapLibreConfig {
    const val LIGHT_STYLE_URL = "https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json"
    const val DARK_STYLE_URL = "https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json"

    private const val RADIUS_SOURCE_ID = "sfood-search-radius-src"
    private const val RADIUS_FILL_LAYER_ID = "sfood-search-radius-fill"
    private const val RADIUS_LINE_LAYER_ID = "sfood-search-radius-line"

    fun isNightMode(context: Context): Boolean {
        val flags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return flags == Configuration.UI_MODE_NIGHT_YES
    }

    fun styleUrlForContext(context: Context): String {
        return if (isNightMode(context)) DARK_STYLE_URL else LIGHT_STYLE_URL
    }

    /**
     * Tạo GeoJSON Polygon hình tròn trắc địa theo bán kính (km) quanh tâm [center].
     */
    fun createCircleFeature(center: LatLng, radiusKm: Double, steps: Int = 64): Feature {
        val ring = ArrayList<Point>(steps + 1)
        val latRad = center.latitude * PI / 180.0
        val distanceX = radiusKm / (111.32 * cos(latRad).coerceAtLeast(0.01))
        val distanceY = radiusKm / 110.574

        for (i in 0..steps) {
            val theta = (i.toDouble() / steps.toDouble()) * (2.0 * PI)
            val dx = distanceX * cos(theta)
            val dy = distanceY * sin(theta)
            ring.add(Point.fromLngLat(center.longitude + dx, center.latitude + dy))
        }
        return Feature.fromGeometry(Polygon.fromLngLats(listOf(ring)))
    }

    fun applySearchRadiusCircle(
        style: Style,
        center: LatLng?,
        radiusKm: Double,
        isCampusMode: Boolean,
        isDark: Boolean
    ) {
        if (!style.isFullyLoaded) return

        val strokeColor = if (isCampusMode) Color.parseColor("#2563EB") else Color.parseColor("#DC2626")
        val fillColor = if (isCampusMode) Color.parseColor("#3B82F6") else Color.parseColor("#EF4444")
        val fillOpacity = if (isDark) 0.14f else 0.08f

        val collection = if (center == null || (center.latitude == 0.0 && center.longitude == 0.0) || radiusKm <= 0.0) {
            FeatureCollection.fromFeatures(emptyArray())
        } else {
            FeatureCollection.fromFeature(createCircleFeature(center, radiusKm))
        }

        val existing = style.getSourceAs<GeoJsonSource>(RADIUS_SOURCE_ID)
        if (existing != null) {
            existing.setGeoJson(collection)
            style.getLayerAs<FillLayer>(RADIUS_FILL_LAYER_ID)?.setProperties(
                PropertyFactory.fillColor(fillColor),
                PropertyFactory.fillOpacity(fillOpacity)
            )
            style.getLayerAs<LineLayer>(RADIUS_LINE_LAYER_ID)?.setProperties(
                PropertyFactory.lineColor(strokeColor)
            )
            return
        }

        style.addSource(GeoJsonSource(RADIUS_SOURCE_ID, collection))
        style.addLayer(
            FillLayer(RADIUS_FILL_LAYER_ID, RADIUS_SOURCE_ID).withProperties(
                PropertyFactory.fillColor(fillColor),
                PropertyFactory.fillOpacity(fillOpacity)
            )
        )
        style.addLayer(
            LineLayer(RADIUS_LINE_LAYER_ID, RADIUS_SOURCE_ID).withProperties(
                PropertyFactory.lineColor(strokeColor),
                PropertyFactory.lineWidth(2.0f),
                PropertyFactory.lineDasharray(arrayOf(3f, 2f)),
                PropertyFactory.lineOpacity(0.85f)
            )
        )
    }

    @SuppressLint("MissingPermission")
    fun enableLocationComponentSafely(context: Context, map: MapLibreMap, style: Style) {
        if (!style.isFullyLoaded) return
        val granted = ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return

        runCatching {
            val component = map.locationComponent
            if (!component.isLocationComponentActivated) {
                component.activateLocationComponent(
                    LocationComponentActivationOptions.builder(context, style).build()
                )
            }
            component.isLocationComponentEnabled = true
            component.cameraMode = CameraMode.NONE
            component.renderMode = RenderMode.COMPASS
        }
    }
}
