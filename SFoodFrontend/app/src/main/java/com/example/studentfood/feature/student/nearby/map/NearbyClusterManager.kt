package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import com.example.studentfood.domain.model.place.Place
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.ClusterManager.OnClusterItemClickListener
import java.lang.Double
import kotlin.Boolean
import kotlin.String

/**
 * Quản lý gom nhóm marker (clustering) và các tương tác liên quan trên bản đồ.
 */
class NearbyClusterManager(context: Context, googleMap: GoogleMap?) {
    private val clusterManager: ClusterManager<NearbyClusterItem?>
    private val googleMap: GoogleMap?
    private val context: Context
    private val itemsByPlaceId: MutableMap<String?, NearbyClusterItem?> =
        HashMap<String?, NearbyClusterItem?>()
    private val itemsWithoutId: MutableList<NearbyClusterItem?> = ArrayList<NearbyClusterItem?>()

    private var renderer: NearbyClusterRenderer? = null

    init {
        this.context = context
        this.googleMap = googleMap
        this.clusterManager = ClusterManager<NearbyClusterItem?>(context, googleMap)
        setupClusterManager()
    }

    private fun setupClusterManager() {
        renderer = NearbyClusterRenderer(context, googleMap, clusterManager)
        clusterManager.setRenderer(renderer)

        googleMap!!.setOnCameraIdleListener(clusterManager)
        googleMap.setOnMarkerClickListener(clusterManager)
    }

    /**
     * Highlight một item và di chuyển camera tới vị trí đó.
     */
    fun highlightItem(item: NearbyClusterItem?) {
        if (item == null) return
        if (renderer != null) {
            renderer!!.setSelectedItem(item)
        }
        if (googleMap != null) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(item.getPosition(), 17f))
        }
    }

    /** Focus bản đồ và marker vào địa điểm được chọn từ danh sách.  */
    fun focusPlace(place: Place?) {
        if (place == null || googleMap == null) return

        val placeId = place.placeId
        val item = if (placeId != null) itemsByPlaceId.get(placeId) else null
        if (renderer != null) {
            renderer!!.setSelectedItem(item)
        }

        val latitude = place.lat
        val longitude = place.lon
        if (latitude == null || longitude == null || !Double.isFinite(latitude) || !Double.isFinite(
                longitude
            ) || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180 || (latitude == 0.0 && longitude == 0.0)
        ) {
            return
        }

        val position = if (item != null)
            item.getPosition()
        else
            LatLng(latitude, longitude)
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 17f))
    }

    fun clearHighlight() {
        if (renderer != null) {
            renderer!!.setSelectedItem(null)
        }
    }

    fun setOnClusterItemClickListener(listener: OnClusterItemClickListener<NearbyClusterItem?>?) {
        clusterManager.setOnClusterItemClickListener(listener)
    }

    fun onCameraIdle() {
        clusterManager.onCameraIdle()
    }

    fun updateItems(places: MutableList<Place?>?) {
        val newPlacesById: MutableMap<String?, Place?> = LinkedHashMap<String?, Place?>()
        val newItemsWithoutId: MutableList<NearbyClusterItem?> = ArrayList<NearbyClusterItem?>()

        if (places != null) {
            for (place in places) {
                if (place == null) continue
                val placeId = place.placeId
                if (placeId != null) {
                    newPlacesById.putIfAbsent(placeId, place)
                } else {
                    newItemsWithoutId.add(NearbyClusterItem(place))
                }
            }
        }

        var changed = false

        // Xóa các item không còn trong danh sách mới hoặc đã thay đổi tọa độ
        val iterator = itemsByPlaceId.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val placeId = entry.key
            val oldItem = entry.value
            val newPlace = newPlacesById.get(placeId)

            if (newPlace == null || oldItem == null || !hasSameVisualState(oldItem, newPlace)) {
                clusterManager.removeItem(oldItem)
                iterator.remove()
                changed = true
            }
        }

        // Thêm các item mới chưa có trên bản đồ
        for (entry in newPlacesById.entries) {
            val placeId = entry.key
            if (!itemsByPlaceId.containsKey(placeId)) {
                val newItem = NearbyClusterItem(entry.value!!)
                clusterManager.addItem(newItem)
                itemsByPlaceId.put(placeId, newItem)
                changed = true
            }
        }

        // Diff các item không có placeId (nếu có)
        if (itemsWithoutId != newItemsWithoutId) {
            for (oldItem in itemsWithoutId) {
                clusterManager.removeItem(oldItem)
            }
            itemsWithoutId.clear()
            for (newItem in newItemsWithoutId) {
                clusterManager.addItem(newItem)
                itemsWithoutId.add(newItem)
            }
            changed = true
        }

        if (changed) {
            clusterManager.cluster()
        }
    }

    private fun hasSameVisualState(oldItem: NearbyClusterItem, newPlace: Place): Boolean {
        val newLat: kotlin.Double = (if (newPlace.lat != null) newPlace.lat else 0.0)!!
        val newLon: kotlin.Double = (if (newPlace.lon != null) newPlace.lon else 0.0)!!
        val oldPos = oldItem.getPosition()
        if (Double.compare(oldPos.latitude, newLat) != 0 || Double.compare(oldPos.longitude, newLon) != 0) {
            return false
        }
        val oldPlace = oldItem.place
        val oldAvatar = com.example.studentfood.feature.place.PlaceUiMapper.getAvatarUrl(oldPlace)
        val newAvatar = com.example.studentfood.feature.place.PlaceUiMapper.getAvatarUrl(newPlace)
        return oldPlace?.type == newPlace.type && oldAvatar == newAvatar
    }

    fun clear() {
        if (itemsByPlaceId.isEmpty() && itemsWithoutId.isEmpty()) return
        clusterManager.clearItems()
        itemsByPlaceId.clear()
        itemsWithoutId.clear()
        clusterManager.cluster()
    }
}
