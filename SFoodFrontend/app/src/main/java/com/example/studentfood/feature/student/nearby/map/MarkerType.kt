package com.example.studentfood.feature.student.nearby.map

import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Place.PlaceType

enum class MarkerType(@JvmField val iconRes: Int) {
    RESTAURANT(R.drawable.marker_restaurant),
    CAFE(R.drawable.marker_cafe),
    MARKET(R.drawable.marker_market),
    SUPERMARKET(R.drawable.marker_supermarket),
    VENDING_MACHINE(R.drawable.marker_vending),
    FAST_FOOD(R.drawable.marker_fast_food);

    companion object {
        @JvmStatic
        fun fromPlaceType(type: PlaceType?): MarkerType {
            if (type == null) return MarkerType.RESTAURANT
            return when (type) {
                PlaceType.CAFE -> MarkerType.CAFE
                PlaceType.MARKET -> MarkerType.MARKET
                PlaceType.SUPERMARKET, PlaceType.CONVENIENCE -> MarkerType.SUPERMARKET
                PlaceType.VENDING -> MarkerType.VENDING_MACHINE
                PlaceType.FAST_FOOD -> MarkerType.FAST_FOOD
                else -> MarkerType.RESTAURANT
            }
        }
    }
}
