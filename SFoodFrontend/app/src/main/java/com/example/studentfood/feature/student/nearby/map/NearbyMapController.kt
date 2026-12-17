package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import com.example.studentfood.R
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.GeocodingHelper.AddressListener
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnCameraIdleListener
import com.google.android.gms.maps.GoogleMap.OnCameraMoveStartedListener
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions

class NearbyMapController(private val context: Context, private val googleMap: GoogleMap) {
    private val geocodingHelper: GeocodingHelper
    private var addressListener: OnAddressChangedListener? = null

    private val debounceHandler = Handler(Looper.getMainLooper())
    private var debounceRunnable: Runnable? = null

    interface OnAddressChangedListener {
        fun onAddressChanged(address: String?)
        fun onCameraMoved(center: LatLng?)
    }

    init {
        this.geocodingHelper = GeocodingHelper(context)
        setupCameraListeners()
    }

    fun setOnAddressChangedListener(listener: OnAddressChangedListener?) {
        this.addressListener = listener
    }

    private fun setupCameraListeners() {
        val isUserDrag = booleanArrayOf(false)
        googleMap.setOnCameraMoveStartedListener(OnCameraMoveStartedListener { reason: Int ->
            isUserDrag[0] = (reason == OnCameraMoveStartedListener.REASON_GESTURE)
            // Cancel pending debounce when camera starts moving
            if (debounceRunnable != null) {
                debounceHandler.removeCallbacks(debounceRunnable!!)
                debounceRunnable = null
            }
        })

        googleMap.setOnCameraIdleListener {
            if (!isUserDrag[0]) return@setOnCameraIdleListener
            val center = googleMap.cameraPosition.target

            // Debounce camera idle event to prevent excessive operations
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

    fun applyMapStyle() {
        val nightModeFlags =
            context.getResources().getConfiguration().uiMode and Configuration.UI_MODE_NIGHT_MASK
        if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
            try {
                googleMap.setMapStyle(
                    MapStyleOptions.loadRawResourceStyle(
                        context,
                        R.raw.map_dark_style
                    )
                )
            } catch (ignored: Exception) {
            }
        } else {
            googleMap.setMapStyle(null)
        }
    }

    @JvmOverloads
    fun animateToLocation(latLng: LatLng, zoom: Float = 15f) {
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoom))
    }

    @JvmOverloads
    fun moveCamera(latLng: LatLng, zoom: Float = 15f) {
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoom))
    }

    fun clear() {
        if (debounceRunnable != null) {
            debounceHandler.removeCallbacks(debounceRunnable!!)
            debounceRunnable = null
        }
        geocodingHelper.clear()
    }

    companion object {
        // Camera movement debounce (ms)
        private const val CAMERA_DEBOUNCE_MS: Long = 800
    }
}
