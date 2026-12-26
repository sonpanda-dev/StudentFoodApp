package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class NearbyRouteManager(// Bạn có thể đổi tên thành NearbyMapManager nếu muốn
    private val context: Context, private val googleMap: GoogleMap?
) {
    private var startMarker: Marker? = null
    private var destinationMarker: Marker? = null

    /**
     * Hiển thị Marker điểm xuất phát và điểm đến trên bản đồ.
     */
    fun displayMarkers(
        origin: LatLng?,
        destination: LatLng?,
        destTitle: String?,
        destSnippet: String?,
        markerHue: Float
    ) {
        if (googleMap == null || origin == null || destination == null) return
        clear()

        // 1. Start Marker (Vị trí hiện tại)
        startMarker = googleMap.addMarker(
            MarkerOptions()
                .position(origin)
                .title("Vị trí của bạn")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        )

        // 2. Destination Marker (Quán ăn / Điểm đến)
        destinationMarker = googleMap.addMarker(
            MarkerOptions()
                .position(destination)
                .title(destTitle)
                .snippet(destSnippet)
                .icon(BitmapDescriptorFactory.defaultMarker(markerHue))
        )

        if (destinationMarker != null) {
            destinationMarker!!.showInfoWindow()
        }

        // 3. Giữ camera bao trọn cả 2 vị trí
        zoomToFitPoints(origin, destination)
    }

    /**
     * Tự động căn chỉnh Camera để nhìn thấy rõ cả vị trí người dùng và quán ăn
     */
    private fun zoomToFitPoints(origin: LatLng, destination: LatLng) {
        val bounds = LatLngBounds.Builder()
            .include(origin)
            .include(destination)
            .build()

        val padding = (context.getResources().getDisplayMetrics().density * 100).toInt()
        googleMap!!.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
    }

    /**
     * Xóa các marker hiện tại
     */
    fun clear() {
        if (startMarker != null) {
            startMarker!!.remove()
            startMarker = null
        }
        if (destinationMarker != null) {
            destinationMarker!!.remove()
            destinationMarker = null
        }
    }

    fun shutdown() {
        clear()
    }
}