package com.example.studentfood.feature.place

import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Place.PlaceType

/**
 * UI State đại diện cho toàn bộ trạng thái giao diện danh sách địa điểm (Home & Tabs).
 */
class PlaceUiState @JvmOverloads constructor(
    all: List<Place?>? = emptyList(),
    markets: List<Place?>? = emptyList(),
    vending: List<Place?>? = emptyList(),
    cafe: List<Place?>? = emptyList(),
    fastFood: List<Place?>? = emptyList(),
    restaurant: List<Place?>? = emptyList(),
    nearby: List<Place?>? = emptyList(),
    topRated: List<Place?>? = emptyList(),
    featured: List<Place?>? = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    @JvmField
    val all: MutableList<Place?> = all?.toMutableList() ?: ArrayList()
    @JvmField
    val markets: MutableList<Place?> = markets?.toMutableList() ?: ArrayList()
    @JvmField
    val vending: MutableList<Place?> = vending?.toMutableList() ?: ArrayList()
    @JvmField
    val cafe: MutableList<Place?> = cafe?.toMutableList() ?: ArrayList()
    @JvmField
    val fastFood: MutableList<Place?> = fastFood?.toMutableList() ?: ArrayList()
    @JvmField
    val restaurant: MutableList<Place?> = restaurant?.toMutableList() ?: ArrayList()
    @JvmField
    val nearby: MutableList<Place?> = nearby?.toMutableList() ?: ArrayList()
    @JvmField
    val topRated: MutableList<Place?> = topRated?.toMutableList() ?: ArrayList()
    @JvmField
    val featured: MutableList<Place?> = featured?.toMutableList() ?: ArrayList()

    val allPlaces: MutableList<Place?>
        get() = all
    val nearbyPlaces: MutableList<Place?>
        get() = nearby
    val topRatedPlaces: MutableList<Place?>
        get() = topRated
    val featuredPlaces: MutableList<Place?>
        get() = featured

    fun getIsLoading(): Boolean = isLoading

    fun getPlacesByType(type: PlaceType?): MutableList<Place?> {
        if (type == null) return all
        return when (type) {
            PlaceType.MARKET, PlaceType.SUPERMARKET, PlaceType.CONVENIENCE -> markets
            PlaceType.VENDING -> vending
            PlaceType.CAFE -> cafe
            PlaceType.FAST_FOOD, PlaceType.STREET_FOOD -> fastFood
            PlaceType.RESTAURANT, PlaceType.CANTEEN, PlaceType.BAKERY -> restaurant
            else -> all
        }
    }

    val isEmpty: Boolean
        get() = all.isEmpty()

    fun hasData(): Boolean = !isEmpty

    fun hasError(): Boolean = !errorMessage.isNullOrEmpty()

    fun copyWith(isLoading: Boolean, errorMessage: String?): PlaceUiState {
        return PlaceUiState(
            all, markets, vending, cafe, fastFood, restaurant,
            nearby, topRated, featured, isLoading, errorMessage
        )
    }

    companion object {
        fun loading(oldState: PlaceUiState?): PlaceUiState {
            return (oldState ?: PlaceUiState()).copyWith(true, null)
        }

        fun success(
            all: List<Place?>?,
            markets: List<Place?>?,
            vending: List<Place?>?,
            cafe: List<Place?>?,
            fastFood: List<Place?>?,
            restaurant: List<Place?>?,
            nearby: List<Place?>?,
            topRated: List<Place?>?,
            featured: List<Place?>?
        ): PlaceUiState {
            return PlaceUiState(
                all, markets, vending, cafe, fastFood, restaurant,
                nearby, topRated, featured, false, null
            )
        }

        fun error(oldState: PlaceUiState?, message: String?): PlaceUiState {
            return (oldState ?: PlaceUiState()).copyWith(false, message)
        }
    }
}
