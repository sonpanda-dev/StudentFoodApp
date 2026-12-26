package com.example.studentfood.feature.student.nearby.map

import com.example.studentfood.domain.model.place.Place
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem
import java.util.Objects

class NearbyClusterItem @JvmOverloads constructor(
    place: Place,
    snippet: String? = if (place.address != null) place.address else ""
) : ClusterItem {
    @JvmField
    val place: Place?
    private val position: LatLng
    private val title: String
    private val snippet: String

    init {
        this.place = place
        val lat: Double = (if (place.lat != null) place.lat else 0.0)!!
        val lon: Double = (if (place.lon != null) place.lon else 0.0)!!
        this.position = LatLng(lat, lon)
        this.title = (if (place.name != null) place.name else "Quán ăn")!!
        this.snippet = if (snippet != null) snippet else ""
    }

    override fun getPosition(): LatLng {
        return position
    }

    override fun getTitle(): String? {
        return title
    }

    override fun getSnippet(): String? {
        return snippet
    }

    override fun getZIndex(): Float? {
        return 0f
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o !is NearbyClusterItem) return false
        val that = o
        val thisId = if (place != null) place.placeId else null
        val thatId = if (that.place != null) that.place.placeId else null
        if (thisId != null || thatId != null) {
            return thisId == thatId && position == that.position
        }
        return position == that.position && title == that.title
    }

    override fun hashCode(): Int {
        val id = if (place != null) place.placeId else null
        return if (id != null) Objects.hash(id, position) else Objects.hash(position, title)
    }
}