package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import android.graphics.Color
import com.example.studentfood.domain.model.place.Place
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

/**
 * Quản lý hiển thị & gom cụm (clustering) Price-Pill Marker trên MapLibre GL Android
 * thông qua GPU GeoJsonSource + SymbolLayer + CircleLayer (đồng bộ 1:1 với Web MapLibre GL).
 */
class NearbyClusterManager(
    private val context: Context,
    private val mapLibreMap: MapLibreMap?
) {
    private val itemsByKey = LinkedHashMap<String, NearbyClusterItem>()
    private val registeredIcons = HashSet<String>()
    private var selectedKey: String? = null
    private var onItemClickListener: ((NearbyClusterItem) -> Boolean)? = null
    private var onEmptyMapClickListener: (() -> Unit)? = null
    private var mapClickListener: MapLibreMap.OnMapClickListener? = null

    init {
        setupMapClickListener()
    }

    private fun setupMapClickListener() {
        val map = mapLibreMap ?: return
        val listener = MapLibreMap.OnMapClickListener { latLng ->
            val screenPoint = map.projection.toScreenLocation(latLng)

            // 1) Kiểm tra chạm vào ghim Price-Pill của quán
            val placeFeatures = map.queryRenderedFeatures(screenPoint, PLACES_LAYER_ID)
            val tappedPlaceFeature = placeFeatures.firstOrNull()
            if (tappedPlaceFeature != null && tappedPlaceFeature.hasProperty(PROP_KEY)) {
                val key = tappedPlaceFeature.getStringProperty(PROP_KEY)
                val item = itemsByKey[key]
                if (item != null) {
                    val consumed = onItemClickListener?.invoke(item) ?: false
                    if (consumed) return@OnMapClickListener true
                }
            }

            // 2) Kiểm tra chạm vào vòng cụm (cluster) -> phóng to mượt
            val clusterFeatures = map.queryRenderedFeatures(screenPoint, CLUSTER_CIRCLE_LAYER_ID)
            val tappedCluster = clusterFeatures.firstOrNull()
            if (tappedCluster != null) {
                val geom = tappedCluster.geometry() as? Point
                if (geom != null) {
                    val nextZoom = (map.cameraPosition.zoom + 2.0).coerceAtMost(18.0)
                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(geom.latitude(), geom.longitude()),
                            nextZoom
                        )
                    )
                    return@OnMapClickListener true
                }
            }

            // 3) Chạm vào vùng trống bản đồ
            onEmptyMapClickListener?.invoke()
            false
        }
        mapClickListener = listener
        map.addOnMapClickListener(listener)
    }

    fun setOnClusterItemClickListener(listener: ((NearbyClusterItem?) -> Boolean)?) {
        this.onItemClickListener = if (listener == null) null else { item -> listener(item) }
    }

    fun setOnEmptyMapClickListener(listener: (() -> Unit)?) {
        this.onEmptyMapClickListener = listener
    }

    fun onStyleLoaded(style: Style) {
        registeredIcons.clear()
        ensureLayers(style)
        pushFeaturesToStyle(style)
    }

    fun highlightItem(item: NearbyClusterItem?) {
        if (item == null) return
        selectedKey = resolveItemKey(item.place)
        renderOnCurrentStyle()
        mapLibreMap?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(item.getPosition(), 16.5)
        )
    }

    fun focusPlace(place: Place?) {
        if (place == null || mapLibreMap == null) return
        val key = resolveItemKey(place)
        selectedKey = key
        renderOnCurrentStyle()

        val lat = place.lat
        val lon = place.lon
        if (lat == null || lon == null || !lat.isFinite() || !lon.isFinite() ||
            lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0 || (lat == 0.0 && lon == 0.0)
        ) {
            return
        }
        mapLibreMap.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), 16.5)
        )
    }

    fun clearHighlight() {
        if (selectedKey == null) return
        selectedKey = null
        renderOnCurrentStyle()
    }

    fun updateItems(places: MutableList<Place?>?) {
        itemsByKey.clear()
        if (places != null) {
            for (place in places) {
                if (place == null) continue
                val lat = place.lat ?: continue
                val lon = place.lon ?: continue
                if (!lat.isFinite() || !lon.isFinite() || (lat == 0.0 && lon == 0.0)) continue
                val key = resolveItemKey(place)
                itemsByKey[key] = NearbyClusterItem(place)
            }
        }
        renderOnCurrentStyle()
    }

    fun clear() {
        itemsByKey.clear()
        selectedKey = null
        renderOnCurrentStyle()
        val map = mapLibreMap
        val listener = mapClickListener
        if (map != null && listener != null) {
            map.removeOnMapClickListener(listener)
        }
    }

    private fun resolveItemKey(place: Place?): String {
        val id = place?.placeId?.takeIf { it.isNotBlank() }
        return id ?: "tmp_${System.identityHashCode(place)}"
    }

    private fun renderOnCurrentStyle() {
        val style = mapLibreMap?.style ?: return
        if (!style.isFullyLoaded) return
        ensureLayers(style)
        pushFeaturesToStyle(style)
    }

    private fun ensureLayers(style: Style) {
        if (style.getSource(SOURCE_ID) == null) {
            val options = GeoJsonOptions()
                .withCluster(true)
                .withClusterRadius(42)
                .withClusterMaxZoom(13)
            style.addSource(GeoJsonSource(SOURCE_ID, FeatureCollection.fromFeatures(emptyArray()), options))
        }

        if (style.getLayer(CLUSTER_CIRCLE_LAYER_ID) == null) {
            style.addLayer(
                CircleLayer(CLUSTER_CIRCLE_LAYER_ID, SOURCE_ID)
                    .withProperties(
                        PropertyFactory.circleColor(Color.parseColor("#DC2626")),
                        PropertyFactory.circleRadius(18f),
                        PropertyFactory.circleStrokeColor(Color.WHITE),
                        PropertyFactory.circleStrokeWidth(2.5f)
                    )
                    .withFilter(Expression.has("point_count"))
            )
        }

        if (style.getLayer(CLUSTER_COUNT_LAYER_ID) == null) {
            style.addLayer(
                SymbolLayer(CLUSTER_COUNT_LAYER_ID, SOURCE_ID)
                    .withProperties(
                        PropertyFactory.textField(Expression.toString(Expression.get("point_count"))),
                        PropertyFactory.textSize(12f),
                        PropertyFactory.textColor(Color.WHITE),
                        PropertyFactory.textAllowOverlap(true),
                        PropertyFactory.textIgnorePlacement(true)
                    )
                    .withFilter(Expression.has("point_count"))
            )
        }

        if (style.getLayer(PLACES_LAYER_ID) == null) {
            style.addLayer(
                SymbolLayer(PLACES_LAYER_ID, SOURCE_ID)
                    .withProperties(
                        PropertyFactory.iconImage(Expression.get(PROP_ICON_ID)),
                        PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                        PropertyFactory.iconAllowOverlap(true),
                        PropertyFactory.iconIgnorePlacement(true),
                        PropertyFactory.symbolSortKey(Expression.toNumber(Expression.get(PROP_Z_ORDER)))
                    )
                    .withFilter(Expression.not(Expression.has("point_count")))
            )
        }
    }

    private fun pushFeaturesToStyle(style: Style) {
        val source = style.getSourceAs<GeoJsonSource>(SOURCE_ID) ?: return
        val features = ArrayList<Feature>(itemsByKey.size)

        for ((key, item) in itemsByKey) {
            val pos = item.getPosition()
            val isSelected = key == selectedKey
            val spec = NearbyClusterRenderer.resolvePricePill(context, item.place, isSelected)
            if (registeredIcons.add(spec.iconId) || style.getImage(spec.iconId) == null) {
                style.addImage(spec.iconId, spec.bitmap)
            }
            val feature = Feature.fromGeometry(Point.fromLngLat(pos.longitude, pos.latitude))
            feature.addStringProperty(PROP_KEY, key)
            feature.addStringProperty(PROP_ICON_ID, spec.iconId)
            feature.addNumberProperty(PROP_Z_ORDER, if (isSelected) 100 else 10)
            features.add(feature)
        }

        source.setGeoJson(FeatureCollection.fromFeatures(features))
    }

    companion object {
        private const val SOURCE_ID = "sfood-places-src"
        private const val CLUSTER_CIRCLE_LAYER_ID = "sfood-places-cluster-circle"
        private const val CLUSTER_COUNT_LAYER_ID = "sfood-places-cluster-count"
        private const val PLACES_LAYER_ID = "sfood-places-symbol-layer"
        private const val PROP_KEY = "placeKey"
        private const val PROP_ICON_ID = "iconId"
        private const val PROP_Z_ORDER = "zOrder"
    }
}
