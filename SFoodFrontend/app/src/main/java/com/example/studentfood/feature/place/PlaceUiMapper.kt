package com.example.studentfood.feature.place

import android.os.Bundle
import androidx.annotation.IdRes
import com.example.studentfood.R
import com.example.studentfood.core.common.Constants
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.core.location.PlaceTransferHolder
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Place.PlaceType
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.max

/**
 * Utility class phục vụ hiển thị dữ liệu của Place lên giao diện UI.
 */
object PlaceUiMapper {
    /**
     * Rút gọn/nhóm các PlaceType thành nhóm chính để hiển thị icon và badge màu sắc.
     */
    @JvmStatic
    fun getDisplayType(place: Place?): PlaceType {
        if (place == null || place.type == null) {
            return PlaceType.UNKNOWN
        }

        return when (place.type) {
            PlaceType.RESTAURANT, PlaceType.STREET_FOOD, PlaceType.CANTEEN, PlaceType.BAKERY -> PlaceType.RESTAURANT
            PlaceType.CAFE -> PlaceType.CAFE
            PlaceType.FAST_FOOD -> PlaceType.FAST_FOOD
            PlaceType.MARKET -> PlaceType.MARKET
            PlaceType.SUPERMARKET -> PlaceType.SUPERMARKET
            PlaceType.CONVENIENCE -> PlaceType.CONVENIENCE
            PlaceType.VENDING -> PlaceType.VENDING
            else -> PlaceType.UNKNOWN
        }
    }

    /**
     * Tính khoảng cách từ người dùng tới quán (đơn vị: km).
     */
    fun calculateDistance(place: Place?, userLat: Double, userLng: Double): Double {
        if (place == null || place.lat == null || place.lon == null) {
            return 0.0
        }
        return LocationUtils.calculateDistance(userLat, userLng, place.lat, place.lon)
    }

    /**
     * Lấy chuỗi định dạng khoảng cách (VD: "450 m" hoặc "2.3 km") phục vụ hiển thị thẻ quán.
     */
    @JvmStatic
    fun getDistanceDisplay(place: Place?, userLat: Double, userLng: Double): String {
        val distanceKm = calculateDistance(place, userLat, userLng)
        return LocationUtils.formatDistance(distanceKm)
    }

    fun getId(place: Place?): String? {
        return if (place != null) place.placeId else null
    }

    @JvmStatic
    fun getName(place: Place?): String {
        return place?.name ?: ""
    }

    /**
     * Trích xuất danh sách link ảnh của quán.
     */
    @JvmStatic
    fun getImageUrls(place: Place?): MutableList<String?> {
        val urls: MutableList<String?> = ArrayList<String?>()
        if (place != null && place.images != null) {
            for (img in place.images) {
                if (img != null) {
                    val url = if (img.url != null) img.url else img.getImageValue()
                    if (url != null && !url.trim { it <= ' ' }.isEmpty()) {
                        urls.add(url)
                    }
                }
            }
        }
        return urls
    }

    /**
     * Lấy link ảnh đại diện (Avatar/Banner chính) của quán.
     */
    @JvmStatic
    fun getAvatarUrl(place: Place?): String? {
        if (place == null || place.images == null || place.images!!.isEmpty()) {
            return null
        }

        // 1. Tìm ảnh có loại là AVATAR hoặc được đánh dấu isPrimary
        for (img in place.images) {
            if (img != null && (img.isPrimary || img.type == Image.ImageType.AVATAR)) {
                val url = if (img.url != null) img.url else img.getImageValue()
                if (url != null && !url.trim { it <= ' ' }.isEmpty()) {
                    return url
                }
            }
        }

        // 2. Fallback: Lấy ảnh hợp lệ đầu tiên trong danh sách
        for (img in place.images) {
            if (img != null) {
                val url = if (img.url != null) img.url else img.getImageValue()
                if (url != null && !url.trim { it <= ' ' }.isEmpty()) {
                    return url
                }
            }
        }

        return null
    }

    /**
     * Định dạng khoảng giá (minPrice - maxPrice) thống nhất toàn ứng dụng.
     */
    fun formatPriceRange(minPrice: Float, maxPrice: Float): String {
        if (minPrice <= 0 && maxPrice <= 0) {
            return "Chưa cập nhật giá"
        }
        val formatter = DecimalFormat("#,###đ")
        if (minPrice > 0 && maxPrice > 0 && minPrice != maxPrice) {
            return formatter.format(minPrice.toDouble()) + " - " + formatter.format(maxPrice.toDouble())
        } else if (minPrice > 0) {
            return "Từ " + formatter.format(minPrice.toDouble())
        } else {
            return "Đến " + formatter.format(maxPrice.toDouble())
        }
    }

    @JvmStatic
    fun formatPriceRange(place: Place?): String {
        if (place == null) return "Chưa cập nhật giá"
        return formatPriceRange(place.minPrice, place.maxPrice)
    }

    /**
     * Kiểm tra quán có món phù hợp với ngân sách ăn uống của sinh viên hay không.
     * - Ưu tiên `minPrice` (giá món rẻ nhất đang bán của quán): khớp khi `minPrice <= ngân sách`.
     * - Fallback sang `maxPrice` nếu quán chỉ có dữ liệu `maxPrice`.
     * - Nếu chưa có dữ liệu giá (`minPrice <= 0 && maxPrice <= 0`): trả về false để không lọt quán chưa cập nhật giá.
     */
    @JvmStatic
    fun matchesBudget(place: Place?, maxBudgetVnd: Int): Boolean {
        if (place == null || maxBudgetVnd <= 0) return true
        val minPrice = place.minPrice
        val maxPrice = place.maxPrice
        return when {
            minPrice > 0f -> minPrice <= maxBudgetVnd
            maxPrice > 0f -> maxPrice <= maxBudgetVnd
            else -> false
        }
    }

    /**
     * Kiểm tra quán có giờ đóng cửa sau 22:00 hay không dựa trên chuỗi openingHours
     * (VD: "10:00-22:30", "08h00-23h00", nhiều khung cách nhau bởi ; hoặc ,).
     * Trả về false khi không parse được dữ liệu giờ.
     */
    @JvmStatic
    fun closesAfter22h(openingHours: String?): Boolean {
        if (openingHours.isNullOrBlank()) return false
        val text = openingHours.trim()
        if (text.contains("24h", ignoreCase = true) || text.contains("24/7")) return true

        val rangePattern = Regex("(\\d{1,2})[:h.](\\d{2})\\s*[-–—]\\s*(\\d{1,2})[:h.](\\d{2})")
        var found = false
        for (match in rangePattern.findAll(text)) {
            found = true
            val closeHour = match.groupValues[3].toIntOrNull() ?: continue
            val closeMinute = match.groupValues[4].toIntOrNull() ?: 0
            if (closeHour > 22 || (closeHour == 22 && closeMinute > 0) || closeHour == 24) {
                return true
            }
        }
        // Trường hợp chỉ có giờ đóng dạng "đến 23h" / "đóng cửa 23:00"
        if (!found) {
            val closeOnlyPattern = Regex("(?:đến|đóng cửa|close)[^\\d]{0,10}(\\d{1,2})[:h.](\\d{2})", RegexOption.IGNORE_CASE)
            val m = closeOnlyPattern.find(text) ?: return false
            val h = m.groupValues[1].toIntOrNull() ?: return false
            val min = m.groupValues[2].toIntOrNull() ?: 0
            return h > 22 || (h == 22 && min > 0) || h == 24
        }
        return false
    }

    /**
     * Kiểm tra quán có mở cửa sau 22:00 hay không — ưu tiên trường cấu trúc (`is24h`, `openTime`, `closeTime`)
     * từ backend, fallback parse chuỗi `openingHours`.
     */
    @JvmStatic
    fun closesAfter22h(place: Place?): Boolean {
        if (place == null) return false
        if (place.is24h) return true
        val closeStr = place.closeTime?.trim()
        if (!closeStr.isNullOrEmpty()) {
            val parts = closeStr.split(":")
            val closeH = parts.getOrNull(0)?.toIntOrNull()
            val closeM = parts.getOrNull(1)?.toIntOrNull() ?: 0
            if (closeH != null) {
                if (closeH > 22 || (closeH == 22 && closeM > 0) || closeH == 24) return true
                // Mở qua đêm (VD: 18:00 - 02:00): closeTime < openTime
                val openH = place.openTime?.trim()?.split(":")?.getOrNull(0)?.toIntOrNull()
                if (openH != null && closeH < openH) return true
                return false
            }
        }
        return closesAfter22h(place.openingHours)
    }

    /**
     * Kiểm tra quán có phù hợp đi nhóm (dựa vào `groupFriendly` từ backend hoặc `amenities` chuẩn).
     */
    @JvmStatic
    fun isGroupFriendly(place: Place?): Boolean {
        if (place == null) return false
        if (place.groupFriendly) return true
        val amenities = place.amenities ?: return false
        return amenities.any { raw ->
            val a = raw?.trim()?.lowercase(Locale.ROOT) ?: return@any false
            a == "group_friendly" || a == "dientich_lon" || a.contains("đi nhóm") || a.contains("nhóm đông")
        }
    }

    /**
     * Kiểm tra quán có chỗ ngồi học tập (dựa vào `studyFriendly` từ backend hoặc `amenities` chuẩn).
     */
    @JvmStatic
    fun isStudyFriendly(place: Place?): Boolean {
        if (place == null) return false
        if (place.studyFriendly) return true
        val amenities = place.amenities ?: return false
        return amenities.any { raw ->
            val a = raw?.trim()?.lowercase(Locale.ROOT) ?: return@any false
            a == "study_space" || a == "cho_ngoi_hoc" || a.contains("học tập") || a.contains("học bài") || a.contains("ổ cắm")
        }
    }

    /**
     * Kiểm tra quán có ưu đãi sinh viên còn hiệu lực thật từ backend (`activeDeal`).
     */
    @JvmStatic
    fun hasStudentDeal(place: Place?): Boolean {
        return place?.hasActiveDeal == true
    }

    /**
     * Nhãn trạng thái mở cửa rút gọn cho badge trên card (null = không đủ dữ liệu, không hiển thị).
     */
    @JvmStatic
    fun openStatusBadge(place: Place?): Pair<String, Boolean>? {
        if (place == null) return null
        val status = com.example.studentfood.feature.place.place_detail.PlaceOpenStatus
            .fromPlace(place)
        return when (status.type) {
            com.example.studentfood.feature.place.place_detail.PlaceOpenStatus.Type.OPEN,
            com.example.studentfood.feature.place.place_detail.PlaceOpenStatus.Type.CLOSING_SOON,
            com.example.studentfood.feature.place.place_detail.PlaceOpenStatus.Type.CLOSING_IN_MINUTES ->
                status.label to true
            com.example.studentfood.feature.place.place_detail.PlaceOpenStatus.Type.CLOSED,
            com.example.studentfood.feature.place.place_detail.PlaceOpenStatus.Type.UNAVAILABLE ->
                status.label to false
            else -> null
        }
    }

    /**
     * Định dạng số lượt check-in: hiện đến hàng trăm (0-999), từ 1000 trở lên đổi thành 'k' (VD: 1k, 1.2k, 15k).
     */
    fun formatCheckInCount(count: Int): String {
        if (count < 1000) {
            return max(0, count).toString()
        }
        val k = count / 1000.0
        if (count % 1000 == 0 || (count % 100 == 0 && count < 10000)) {
            if (count % 1000 == 0) {
                return String.format(Locale.US, "%.0fk", k)
            } else {
                return String.format(Locale.US, "%.1fk", k)
            }
        } else if (k < 10.0) {
            return String.format(Locale.US, "%.1fk", k)
        } else {
            return String.format(Locale.US, "%.0fk", k)
        }
    }

    @JvmStatic
    fun getCheckInDisplay(place: Place?): String {
        if (place == null) return "0"
        return formatCheckInCount(place.checkInCount)
    }

    /**
     * Tạo danh sách mới với bản sao Place được cập nhật checkInCount để DiffUtil nhận biết và rebind ngay lập tức.
     */
    @JvmStatic
    fun cloneWithUpdatedCheckIn(
        source: List<Place?>?,
        placeId: String?,
        newCheckInCount: Int
    ): MutableList<Place?> {
        if (source == null || placeId == null) return source?.toMutableList() ?: ArrayList()
        val result: MutableList<Place?> = ArrayList(source.size)
        var changed = false
        for (p in source) {
            if (p != null && placeId == p.placeId) {
                val copy = Place(p)
                copy.checkInCount = newCheckInCount
                result.add(copy)
                changed = true
            } else {
                result.add(p)
            }
        }
        return if (changed) result else (source as? MutableList<Place?> ?: result)
    }

    /**
     * Kiểm tra Place có thuộc nhóm địa điểm ăn uống/mua sắm đồ ăn hiển thị trên bản đồ hay không.
     */
    fun isFoodPlace(place: Place?): Boolean {
        if (place == null || place.type == null) {
            return false
        }
        val type: PlaceType = place.type!!
        return type == PlaceType.RESTAURANT || type == PlaceType.CAFE || type == PlaceType.STREET_FOOD || type == PlaceType.CANTEEN || type == PlaceType.FAST_FOOD || type == PlaceType.MARKET || type == PlaceType.SUPERMARKET || type == PlaceType.CONVENIENCE || type == PlaceType.BAKERY
    }

    /**
     * Kiểm tra Place có khớp với Chip danh mục dùng chung cho Nearby & Community University Nearby.
     */
    fun matchesNearbyCategoryChip(place: Place?, @IdRes chipId: Int): Boolean {
        if (place == null || place.type == null) {
            return false
        }
        if (chipId == R.id.chipAll || chipId == -1) {
            return isFoodPlace(place)
        }
        val type: PlaceType = place.type!!
        if (chipId == R.id.chipRestaurant) {
            return type == PlaceType.RESTAURANT || type == PlaceType.CANTEEN
        }
        if (chipId == R.id.chipCafe) {
            return type == PlaceType.CAFE
        }
        if (chipId == R.id.chipFastFood) {
            return type == PlaceType.FAST_FOOD || type == PlaceType.STREET_FOOD
        }
        if (chipId == R.id.chipMarket) {
            return type == PlaceType.MARKET || type == PlaceType.SUPERMARKET || type == PlaceType.CONVENIENCE || type == PlaceType.BAKERY
        }
        return isFoodPlace(place)
    }

    /**
     * Kiểm tra Place có thuộc danh mục backend (bảng categories / place_categories) hay không.
     * Ưu tiên khớp categoryId rồi categoryName; nếu Place chưa có dữ liệu danh mục
     * (vd dữ liệu OSM) thì fallback sang khớp từ khóa tên danh mục.
     */
    fun matchesBackendCategory(place: Place?, categoryId: String?, categoryName: String?): Boolean {
        if (place == null) {
            return false
        }
        if (categoryId.isNullOrBlank()) {
            return isFoodPlace(place)
        }

        val ids = place.categoryIds
        if (!ids.isNullOrEmpty() && ids.any { it == categoryId }) {
            return true
        }

        val name = categoryName?.trim()?.lowercase().orEmpty()
        val names = place.categoryNames
        if (name.isNotEmpty() && !names.isNullOrEmpty() &&
            names.any { it?.trim()?.lowercase() == name }
        ) {
            return true
        }

        val hasCategoryData = !ids.isNullOrEmpty() || !names.isNullOrEmpty()
        if (hasCategoryData || name.isEmpty()) {
            return false
        }

        // Fallback cho Place chưa gán danh mục: khớp từ khóa tên danh mục
        // với tên quán / cuisine / loại hình hiển thị.
        val haystack = buildString {
            append(place.name?.lowercase().orEmpty()).append(' ')
            append(place.cuisine?.lowercase().orEmpty()).append(' ')
            append(place.type?.displayName?.lowercase().orEmpty())
        }
        if (haystack.contains(name)) {
            return true
        }
        return name.split(Regex("\\s+"))
            .filter { it.length >= 3 }
            .any { haystack.contains(it) }
    }

    /**
     * Đóng gói Bundle điều hướng sang PlaceDetailFragment dùng chung cho Nearby & Map.
     */
    fun buildPlaceDetailArgs(place: Place, refLat: Double, refLng: Double): Bundle {
        PlaceTransferHolder.setPlace(place)
        val args = Bundle()
        args.putString(Constants.EXTRA_PLACE_ID, place.placeId)
        args.putString("place_id", place.placeId)
        args.putString("extra_place_id", place.placeId)
        args.putParcelable(Constants.EXTRA_PLACE, place)
        args.putString(Constants.DATA_TYPE, Constants.TYPE_OSM_PLACE)

        if (refLat != 0.0 && refLng != 0.0) {
            args.putDouble(Constants.EXTRA_USER_LAT, refLat)
            args.putDouble(Constants.EXTRA_USER_LNG, refLng)
            args.putString(
                Constants.EXTRA_PLACE_DISTANCE,
                getDistanceDisplay(place, refLat, refLng)
            )
        }
        return args
    }
}
