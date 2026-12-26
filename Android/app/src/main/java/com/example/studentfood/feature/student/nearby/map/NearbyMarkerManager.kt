package com.example.studentfood.feature.student.nearby.map

import androidx.annotation.IdRes
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.place.PlaceUiMapper

/**
 * Quản lý hiển thị và lọc các Marker địa điểm trên bản đồ Nearby theo Chip danh mục.
 */
class NearbyMarkerManager(private val clusterManager: NearbyClusterManager) {
    private val allPlaces: MutableList<Place?> = ArrayList<Place?>()
    private val restaurantPlaces: MutableList<Place?> = ArrayList<Place?>()
    private val lastFilteredKeys: MutableList<String?> = ArrayList<String?>()
    private var currentCategoryChipId = R.id.chipAll
    private var customCategoryFilter: ((Place?) -> Boolean)? = null

    fun onCategoryChipSelected(@IdRes chipId: Int) {
        val normalized = if (chipId != 0 && chipId != -1) chipId else R.id.chipAll
        if (this.currentCategoryChipId == normalized) return
        this.currentCategoryChipId = normalized
        updateMarkers()
    }

    /**
     * Đặt bộ lọc danh mục tùy biến (vd danh mục động từ API categories).
     * Khi khác null, ưu tiên dùng thay cho lọc theo chipId tĩnh.
     */
    fun onCustomCategoryFilter(filter: ((Place?) -> Boolean)?) {
        this.customCategoryFilter = filter
        updateMarkers()
    }

    fun updatePlaceMarkers(
        markets: MutableList<Place?>?,
        vending: MutableList<Place?>?,
        cafes: MutableList<Place?>?,
        fastFoods: MutableList<Place?>?,
        restaurants: MutableList<Place?>?
    ) {
        allPlaces.clear()
        if (markets != null) allPlaces.addAll(markets)
        if (vending != null) allPlaces.addAll(vending)
        if (cafes != null) allPlaces.addAll(cafes)
        if (fastFoods != null) allPlaces.addAll(fastFoods)
        if (restaurants != null) allPlaces.addAll(restaurants)
        updateMarkers()
    }

    fun updateRestaurantMarkers(restaurants: MutableList<Place?>?) {
        if (hasSamePlaceIds(this.restaurantPlaces, restaurants)) {
            return
        }
        this.restaurantPlaces.clear()
        if (restaurants != null) this.restaurantPlaces.addAll(restaurants)
        updateMarkers()
    }

    private fun updateMarkers() {
        val allToShow: MutableList<Place?> = ArrayList<Place?>(allPlaces)
        val existingIds: MutableSet<String?> = LinkedHashSet<String?>()
        for (p in allToShow) {
            if (p != null && p.placeId != null) {
                existingIds.add(p.placeId)
            }
        }

        for (r in restaurantPlaces) {
            if (r == null || r.placeId == null) continue
            if (existingIds.add(r.placeId)) {
                allToShow.add(r)
            }
        }

        val filteredPlaces: MutableList<Place?> = ArrayList<Place?>()
        val newFilteredKeys: MutableList<String?> = ArrayList<String?>()
        for (place in allToShow) {
            val matches = customCategoryFilter?.invoke(place)
                ?: PlaceUiMapper.matchesNearbyCategoryChip(place, currentCategoryChipId)
            if (matches) {
                filteredPlaces.add(place)
                newFilteredKeys.add(buildPlaceKey(place))
            }
        }

        if (lastFilteredKeys == newFilteredKeys) {
            return
        }
        lastFilteredKeys.clear()
        lastFilteredKeys.addAll(newFilteredKeys)

        clusterManager.updateItems(filteredPlaces)
    }

    private fun hasSamePlaceIds(
        current: MutableList<Place?>,
        incoming: MutableList<Place?>?
    ): Boolean {
        val incomingSize = if (incoming != null) incoming.size else 0
        if (current.size != incomingSize) return false
        for (i in current.indices) {
            val a = current.get(i)
            val b = incoming!!.get(i)
            if (buildPlaceKey(a) != buildPlaceKey(b)) {
                return false
            }
        }
        return true
    }

    private fun buildPlaceKey(place: Place?): String {
        if (place == null) return "null"
        if (place.placeId != null) {
            return place.placeId + "@" + place.lat + "," + place.lon
        }
        return System.identityHashCode(place).toString() + "@" + place.lat + "," + place.lon
    }

    fun clear() {
        allPlaces.clear()
        restaurantPlaces.clear()
        lastFilteredKeys.clear()
        clusterManager.clear()
    }
}
