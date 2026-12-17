package com.example.studentfood.feature.place.place_detail

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.TextView
import androidx.annotation.AttrRes
import com.example.studentfood.R
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.color.MaterialColors
import java.util.Calendar
import java.util.Locale
import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.math.max

/**
 * Tính trạng thái mở cửa của quán và áp màu theo theme (attr colorStatus*).
 * 
 * Mapping màu cho chip:
 * - chữ + viền  : colorStatusXxx
 * - nền chip    : colorStatusXxxContainer
 * (colorStatusXxxCard dùng cho nền card nếu sau này cần, đổi ở hàm resolveBackground()).
 */
class PlaceOpenStatus private constructor(val type: Type, val label: String) {
    enum class Type {
        OPEN,
        CLOSING_SOON,
        CLOSING_IN_MINUTES,
        CLOSED,
        UNKNOWN,
        UNAVAILABLE
    }

    /** Áp chữ + màu theo theme lên chip.  */
    fun applyTo(chip: Chip) {
        val c = chip.getContext()
        val foreground = resolveForeground(c)
        val background = resolveBackground(c)

        chip.setText(label)
        chip.setTextColor(foreground)
        chip.setChipBackgroundColor(ColorStateList.valueOf(background))
        chip.setChipStrokeColor(ColorStateList.valueOf(foreground))
    }

    /** Áp chữ + màu theo theme lên badge card (TextView bên trong MaterialCardView).  */
    fun applyTo(labelView: TextView, containerCard: MaterialCardView) {
        val c = containerCard.getContext()
        val foreground = resolveForeground(c)
        val background = resolveBackground(c)

        labelView.setText(label)
        labelView.setTextColor(foreground)
        containerCard.setCardBackgroundColor(background)
    }

    private fun resolveForeground(c: Context): Int {
        when (type) {
            Type.OPEN -> return color(c, R.attr.colorStatusOpen)
            Type.CLOSING_SOON -> return color(c, R.attr.colorStatusClosingSoon)
            Type.CLOSING_IN_MINUTES -> return color(c, R.attr.colorStatusClosingInMinutes)
            Type.CLOSED -> return color(c, R.attr.colorStatusClosed)
            Type.UNAVAILABLE -> return color(c, R.attr.colorStatusUnavailable)
            Type.UNKNOWN -> return color(c, R.attr.colorStatusUnknown)
            else -> return color(c, R.attr.colorStatusUnknown)
        }
    }

    private fun resolveBackground(c: Context): Int {
        when (type) {
            Type.OPEN -> return color(c, R.attr.colorStatusOpenContainer)
            Type.CLOSING_SOON -> return color(c, R.attr.colorStatusClosingSoonContainer)
            Type.CLOSING_IN_MINUTES -> return color(c, R.attr.colorStatusClosingInMinutesContainer)
            Type.CLOSED -> return color(c, R.attr.colorStatusClosedContainer)
            Type.UNAVAILABLE -> return color(c, R.attr.colorStatusUnavailableContainer)
            Type.UNKNOWN -> return color(c, R.attr.colorStatusUnknownContainer)
            else -> return color(c, R.attr.colorStatusUnknownContainer)
        }
    }

    companion object {
        private const val CLOSING_SOON_MINUTES = 60
        private const val CLOSING_IN_MINUTES = 15

        // Bắt "7:00 - 23:00" kể cả khi chuỗi là "Cả tuần | 7:00 - 23:00", "7h00 – 23h00"
        private val RANGE: Pattern =
            Pattern.compile("(\\d{1,2})[:h.](\\d{2})\\s*[-–—]\\s*(\\d{1,2})[:h.](\\d{2})")

        private val SIMPLE_HHMM: Pattern = Pattern.compile("^(\\d{1,2}):(\\d{2})$")

        /**
         * Tính trạng thái mở cửa ưu tiên trường cấu trúc (`is24h`, `openTime`, `closeTime`)
         * từ backend, fallback về chuỗi `openingHours` nếu quán chưa có giờ chuẩn hóa.
         */
        @JvmOverloads
        fun fromPlace(
            place: com.example.studentfood.domain.model.place.Place?,
            now: Calendar = Calendar.getInstance()
        ): PlaceOpenStatus {
            if (place == null) return PlaceOpenStatus(Type.UNKNOWN, "Chưa rõ")
            when (place.liveStatus?.trim()?.uppercase(Locale.ROOT)) {
                "SELLING_NOW" -> return PlaceOpenStatus(Type.OPEN, "Đang bán")
                "SOLD_OUT" -> return PlaceOpenStatus(Type.CLOSING_IN_MINUTES, "Sắp hết hàng")
                "CLOSED_TODAY" -> return PlaceOpenStatus(Type.CLOSED, "Hôm nay nghỉ")
            }
            if (!place.isActive) return PlaceOpenStatus(Type.UNAVAILABLE, "Tạm ngưng hoạt động")
            if (place.is24h) return PlaceOpenStatus(Type.OPEN, "Mở 24/7")

            val openMin = parseSimpleMinutes(place.openTime)
            val closeMin = parseSimpleMinutes(place.closeTime)
            if (openMin != null && closeMin != null) {
                return evaluateWindow(openMin, closeMin, now)
            }
            return from(place.openingHours, place.isActive, now)
        }

        private fun parseSimpleMinutes(hhmm: String?): Int? {
            if (hhmm.isNullOrBlank()) return null
            val m = SIMPLE_HHMM.matcher(hhmm.trim())
            if (!m.matches()) return null
            val h = m.group(1)?.toIntOrNull() ?: return null
            val min = m.group(2)?.toIntOrNull() ?: return null
            if (h !in 0..24 || min !in 0..59) return null
            return h * 60 + min
        }

        private fun evaluateWindow(open: Int, close: Int, now: Calendar): PlaceOpenStatus {
            val cur = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            if (open == close) {
                return PlaceOpenStatus(Type.OPEN, "Đang mở cửa")
            }

            val isOpen: Boolean
            val minutesToClose: Int
            if (close > open) {
                isOpen = cur >= open && cur < close
                minutesToClose = close - cur
            } else {
                isOpen = cur >= open || cur < close
                minutesToClose = if (cur >= open) (close + 24 * 60 - cur) else (close - cur)
            }

            if (!isOpen) {
                return PlaceOpenStatus(Type.CLOSED, "Đã đóng cửa")
            }
            if (minutesToClose <= CLOSING_IN_MINUTES) {
                return PlaceOpenStatus(
                    Type.CLOSING_IN_MINUTES,
                    String.format(
                        Locale.getDefault(),
                        "Đóng cửa sau %d phút",
                        max(minutesToClose, 1)
                    )
                )
            }
            if (minutesToClose <= CLOSING_SOON_MINUTES) {
                return PlaceOpenStatus(Type.CLOSING_SOON, "Sắp đóng cửa")
            }
            return PlaceOpenStatus(Type.OPEN, "Đang mở cửa")
        }

        @JvmOverloads
        fun from(
            openingHours: String?,
            isActive: Boolean,
            now: Calendar = Calendar.getInstance()
        ): PlaceOpenStatus {
            if (!isActive) {
                return PlaceOpenStatus(Type.UNAVAILABLE, "Tạm ngưng hoạt động")
            }
            if (openingHours == null || openingHours.trim { it <= ' ' }.isEmpty()) {
                return PlaceOpenStatus(Type.UNKNOWN, "Chưa rõ")
            }
            val lower = openingHours.lowercase(Locale.ROOT)
            if (lower.contains("24h") || lower.contains("24/7") || lower.contains("cả ngày")) {
                return PlaceOpenStatus(Type.OPEN, "Mở 24/7")
            }

            val m: Matcher = RANGE.matcher(openingHours)
            if (!m.find()) {
                return PlaceOpenStatus(Type.UNKNOWN, "Chưa rõ")
            }

            val open = m.group(1).toInt() * 60 + m.group(2).toInt()
            val close = m.group(3).toInt() * 60 + m.group(4).toInt()
            return evaluateWindow(open, close, now)
        }

        private fun color(c: Context, @AttrRes attr: Int): Int {
            return MaterialColors.getColor(c, attr, Color.GRAY)
        }
    }
}