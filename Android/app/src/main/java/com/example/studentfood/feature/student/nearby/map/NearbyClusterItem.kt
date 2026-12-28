package com.example.studentfood.feature.student.nearby.map

import com.example.studentfood.domain.model.place.Place
import org.maplibre.android.geometry.LatLng
import java.util.Objects

class NearbyClusterItem @JvmOverloads constructor(
    place: Place,
    snippet: String? = place.address ?: ""
) {
    @JvmField
    val place: Place? = place

    private val position: LatLng
    private val title: String
    private val snippet: String

    init {
        val lat = place.lat ?: 0.0
        val lon = place.lon ?: 0.0
        this.position = LatLng(lat, lon)
        this.title = place.name ?: "Quán ăn"
        this.snippet = snippet ?: ""
    }

    fun getPosition(): LatLng = position

    fun getTitle(): String = title

    fun getSnippet(): String = snippet

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NearbyClusterItem) return false
        val thisId = place?.placeId
        val thatId = other.place?.placeId
        if (thisId != null || thatId != null) {
            return thisId == thatId && position == other.position
        }
        return position == other.position && title == other.title
    }

    override fun hashCode(): Int {
        val id = place?.placeId
        return if (id != null) Objects.hash(id, position) else Objects.hash(position, title)
    }
}
