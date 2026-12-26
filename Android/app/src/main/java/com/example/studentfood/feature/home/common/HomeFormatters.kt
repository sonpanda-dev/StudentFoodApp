package com.example.studentfood.feature.home.common

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import com.example.studentfood.R
import com.example.studentfood.core.common.Constants
import com.example.studentfood.core.location.PlaceTransferHolder
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.concurrent.ConcurrentHashMap

private val drawableResCache = ConcurrentHashMap<String, Int>()

private fun resolveCachedDrawableId(context: Context, cleanName: String): Int {
    if (cleanName.isEmpty()) return 0
    return drawableResCache.getOrPut(cleanName) {
        context.resources.getIdentifier(cleanName, "drawable", context.packageName)
    }
}

/**
 * Tạo [ComposeView] chuẩn cho các Fragment host màn hình Compose trong `feature/home`.
 */
fun Fragment.setComposeContent(content: @Composable () -> Unit): View {
    return ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            StudentTheme {
                content()
            }
        }
    }
}

/**
 * Điều hướng an toàn tránh crash nếu destination/action không tồn tại trong graph hiện tại (ví dụ `nav_owner.xml`).
 */
fun NavController.safeNavigate(resId: Int, args: Bundle? = null) {
    try {
        if (args != null) navigate(resId, args) else navigate(resId)
    } catch (_: IllegalArgumentException) {
        // Bỏ qua nếu graph hiện tại (vd Owner) không khai báo đích đến này
    }
}

/**
 * Resolve model ảnh cho Coil [coil.compose.AsyncImage] từ [Category.categoryIcon].
 */
fun resolveCategoryIconModel(context: Context, category: Category?): Any {
    val icon = category?.categoryIcon
    val imageValue = icon?.getImageValue()?.trim().orEmpty()
    if (imageValue.isEmpty()) return R.drawable.ic_placeholder

    if (icon?.isUrl() == true || imageValue.startsWith("http://") || imageValue.startsWith("https://")) {
        return imageValue
    }

    val cleanName = imageValue.removePrefix("@drawable/")
    val resId = resolveCachedDrawableId(context, cleanName)
    return if (resId != 0) resId else R.drawable.ic_placeholder
}

/**
 * Resolve ảnh đại diện người dùng / ảnh địa điểm cho Coil (URL, drawable name, hoặc fallback).
 */
fun resolveImageModel(
    context: Context,
    raw: String?,
    @DrawableRes fallbackRes: Int = R.drawable.ic_user_bg
): Any {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return fallbackRes
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("content://") || trimmed.startsWith("file://")) {
        return trimmed
    }
    val cleanName = trimmed.removePrefix("@drawable/")
    val resId = resolveCachedDrawableId(context, cleanName)
    return if (resId != 0) resId else fallbackRes
}

/**
 * Ảnh đại diện mặc định thống nhất cho toàn bộ nhà hàng/quán ăn khi chưa có hình ảnh.
 */
@DrawableRes
fun resolvePlacePlaceholder(place: Place?): Int = R.drawable.img_place_default

/**
 * Tạo [Bundle] chuẩn để mở `placeDetailFragment` kèm đầy đủ key tương thích ngược.
 */
fun buildPlaceDetailBundle(place: Place, userLat: Double = 0.0, userLng: Double = 0.0): Bundle {
    PlaceTransferHolder.setPlace(place)
    return Bundle().apply {
        putString(Constants.EXTRA_PLACE_ID, place.placeId)
        putString("place_id", place.placeId)
        putString("extra_place_id", place.placeId)
        putParcelable(Constants.EXTRA_PLACE, place)
        putString(Constants.DATA_TYPE, Constants.TYPE_OSM_PLACE)
        if (userLat != 0.0 || userLng != 0.0) {
            putDouble(Constants.EXTRA_USER_LAT, userLat)
            putDouble(Constants.EXTRA_USER_LNG, userLng)
            putString(
                Constants.EXTRA_PLACE_DISTANCE,
                PlaceUiMapper.getDistanceDisplay(place, userLat, userLng)
            )
        }
    }
}
