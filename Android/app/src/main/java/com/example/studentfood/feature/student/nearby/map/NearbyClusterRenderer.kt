package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import com.example.studentfood.core.media.image.MapBitmapUtils
import com.example.studentfood.core.media.image.MapBitmapUtils.OnBitmapReadyListener
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.resolvePlacePlaceholder
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.student.nearby.map.MarkerType.Companion.fromPlaceType
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer

class NearbyClusterRenderer(
    private val context: Context,
    map: GoogleMap?,
    clusterManager: ClusterManager<NearbyClusterItem?>?
) : DefaultClusterRenderer<NearbyClusterItem?>(
    context, map, clusterManager
) {
    private var selectedItem: NearbyClusterItem? = null

    fun setSelectedItem(item: NearbyClusterItem?) {
        val oldSelected = this.selectedItem
        this.selectedItem = item

        if (oldSelected != null) {
            val oldMarker = getMarker(oldSelected)
            if (oldMarker != null) {
                oldMarker.zIndex = 0f
                updateMarkerIcon(oldSelected, oldMarker)
            }
        }

        if (selectedItem != null) {
            val newMarker = getMarker(selectedItem)
            if (newMarker != null) {
                newMarker.zIndex = 2f
                updateMarkerIcon(selectedItem, newMarker)
            }
        }
    }

    override fun onBeforeClusterItemRendered(
        item: NearbyClusterItem,
        markerOptions: MarkerOptions
    ) {
        val place = item.place
        val imageUrl = resolveImageUrl(place)
        val placeholderRes = resolvePlacePlaceholder(place)
        val type = fromPlaceType(place?.type)
        val selected = isSelectedItem(item)

        val icon = MapBitmapUtils.getCachedMarker(imageUrl, placeholderRes, type, selected)
            ?: MapBitmapUtils.getDefaultMarker(context, placeholderRes, type, selected)

        markerOptions
            .icon(icon)
            .anchor(0.5f, 1.0f)
            .zIndex(if (selected) 2f else 0f)
    }

    override fun onClusterItemRendered(item: NearbyClusterItem, marker: Marker) {
        super.onClusterItemRendered(item, marker)
        refreshMarkerIconIfNeeded(item, marker)
    }

    override fun onClusterItemUpdated(item: NearbyClusterItem, marker: Marker) {
        super.onClusterItemUpdated(item, marker)
        updateMarkerIcon(item, marker)
    }

    private fun refreshMarkerIconIfNeeded(item: NearbyClusterItem, marker: Marker) {
        val place = item.place
        val imageUrl = resolveImageUrl(place)
        if (imageUrl.isNullOrBlank()) return

        val placeholderRes = resolvePlacePlaceholder(place)
        val type = fromPlaceType(place?.type)
        val selected = isSelectedItem(item)

        if (MapBitmapUtils.getCachedMarker(imageUrl, placeholderRes, type, selected) == null) {
            updateMarkerIcon(item, marker)
        }
    }

    /**
     * Cập nhật icon marker (`marker_*` + ảnh đại diện địa điểm) từ cache hoặc tải bất đồng bộ.
     */
    fun updateMarkerIcon(item: NearbyClusterItem?, marker: Marker?) {
        if (item == null || marker == null) return
        val selected = isSelectedItem(item)
        marker.zIndex = if (selected) 2f else 0f

        val place = item.place
        val imageUrl = resolveImageUrl(place)
        val placeholderRes = resolvePlacePlaceholder(place)
        val type = fromPlaceType(place?.type)

        MapBitmapUtils.createCustomMarker(
            context,
            imageUrl,
            placeholderRes,
            type,
            selected,
            OnBitmapReadyListener { descriptor: BitmapDescriptor? ->
                if (descriptor == null) return@OnBitmapReadyListener
                val activeMarker = getMarker(item)
                if (activeMarker == null || activeMarker != marker) return@OnBitmapReadyListener
                try {
                    if (marker.isVisible) {
                        marker.setIcon(descriptor)
                    }
                } catch (_: IllegalArgumentException) {
                    // Marker có thể đã bị xóa khỏi bản đồ trong lúc chờ tải ảnh
                }
            }
        )
    }

    private fun resolveImageUrl(place: Place?): String? {
        if (place == null) return null

        val avatarUrl = PlaceUiMapper.getAvatarUrl(place)
        if (!avatarUrl.isNullOrBlank()) {
            return avatarUrl
        }

        val images = place.images
        if (!images.isNullOrEmpty()) {
            for (img in images) {
                val value = img?.url?.takeIf { it.isNotBlank() } ?: img?.getImageValue()
                if (!value.isNullOrBlank()) {
                    return value
                }
            }
        }
        return null
    }

    private fun isSelectedItem(item: NearbyClusterItem?): Boolean {
        val currentSelected = selectedItem ?: return false
        if (item == null) return false
        val selectedId = currentSelected.place?.placeId
        val itemId = item.place?.placeId
        return if (selectedId != null) (selectedId == itemId) else currentSelected === item
    }

    override fun shouldRenderAsCluster(cluster: Cluster<NearbyClusterItem?>): Boolean {
        // Gom nhóm khi có từ 5 marker trở lên để giảm tải
        return cluster.size > 5
    }
}
