package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import com.example.studentfood.core.media.image.MapBitmapUtils
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

class NearbyRouteManager(
    private val context: Context,
    private val mapLibreMap: MapLibreMap?
) {
    fun displayMarkers(
        origin: LatLng?,
        destination: LatLng?,
        destTitle: String?,
        destSnippet: String?,
        markerHue: Float
    ) {
        val map = mapLibreMap ?: return
        if (origin == null || destination == null) return
        val style = map.style ?: return
        if (!style.isFullyLoaded) return

        val pinId = "sfood_route_dest_pin"
        if (style.getImage(pinId) == null) {
            style.addImage(pinId, MapBitmapUtils.getBrandPinBitmap(context))
        }

        val destFeature = Feature.fromGeometry(Point.fromLngLat(destination.longitude, destination.latitude))
        val collection = FeatureCollection.fromFeature(destFeature)
        val existing = style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE_ID)
        if (existing != null) {
            existing.setGeoJson(collection)
        } else {
            style.addSource(GeoJsonSource(ROUTE_SOURCE_ID, collection))
            style.addLayer(
                SymbolLayer(ROUTE_LAYER_ID, ROUTE_SOURCE_ID).withProperties(
                    PropertyFactory.iconImage(pinId),
                    PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                    PropertyFactory.iconAllowOverlap(true)
                )
            )
        }

        zoomToFitPoints(origin, destination)
    }

    private fun zoomToFitPoints(origin: LatLng, destination: LatLng) {
        val bounds = LatLngBounds.Builder()
            .include(origin)
            .include(destination)
            .build()
        val padding = (context.resources.displayMetrics.density * 100).toInt()
        mapLibreMap?.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
    }

    fun clear() {
        val style = mapLibreMap?.style ?: return
        if (!style.isFullyLoaded) return
        style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE_ID)
            ?.setGeoJson(FeatureCollection.fromFeatures(emptyArray()))
    }

    fun shutdown() {
        clear()
    }

    companion object {
        private const val ROUTE_SOURCE_ID = "sfood-route-markers-src"
        private const val ROUTE_LAYER_ID = "sfood-route-markers-layer"
    }
}
