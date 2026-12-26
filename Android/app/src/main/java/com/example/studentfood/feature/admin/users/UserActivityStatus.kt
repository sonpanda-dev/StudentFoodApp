package com.example.studentfood.feature.admin.users

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.annotation.AttrRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentTheme
import com.google.android.material.color.MaterialColors

/**
 * Trạng thái hoạt động của user, tính từ lần truy cập gần nhất.
 *
 * <= 5 phút   -> ONLINE   "Đang hoạt động"
 * < 1 giờ     -> MINUTES  "Hoạt động vài phút trước"
 * < 24 giờ    -> HOURS    "Hoạt động vài giờ trước"
 * >= 24 giờ   -> DAYS     "Hoạt động vài ngày trước"
 * chưa có     -> UNKNOWN  "Chưa ghi nhận hoạt động"
 */
class UserActivityStatus private constructor(@JvmField val type: Type, val label: String) {
    enum class Type {
        ONLINE, MINUTES, HOURS, DAYS, UNKNOWN
    }

    @Composable
    fun composeColor(): Color {
        val colors = StudentTheme.colors
        return when (type) {
            Type.ONLINE -> colors.statusOpen
            Type.MINUTES, Type.HOURS -> colors.statusClosing
            Type.DAYS -> colors.statusClosed
            Type.UNKNOWN -> colors.statusUnknown
        }
    }

    /** Giữ tương thích nếu có View legacy gọi. */
    fun applyTo(dot: View) {
        val bg = dot.background ?: return
        val mutated = bg.mutate()
        if (mutated is GradientDrawable) {
            mutated.setColor(color(dot.context))
        }
        dot.contentDescription = label
    }

    private fun color(c: Context): Int = when (type) {
        Type.ONLINE -> resolve(c, R.attr.colorStatusOpen)
        Type.MINUTES -> resolve(c, R.attr.colorStatusClosingSoon)
        Type.HOURS -> resolve(c, R.attr.colorStatusClosingInMinutes)
        Type.DAYS -> resolve(c, R.attr.colorStatusClosed)
        Type.UNKNOWN -> resolve(c, R.attr.colorStatusUnknown)
    }

    companion object {
        private const val MINUTE = 60_000L
        private val HOUR: Long = 60 * MINUTE
        private val DAY: Long = 24 * HOUR
        private val ONLINE_WINDOW: Long = 5 * MINUTE

        @JvmOverloads
        fun from(lastAccessAt: Long, now: Long = System.currentTimeMillis()): UserActivityStatus {
            if (lastAccessAt <= 0) {
                return UserActivityStatus(Type.UNKNOWN, "Chưa ghi nhận hoạt động")
            }
            val diff = now - lastAccessAt
            if (diff <= ONLINE_WINDOW) {
                return UserActivityStatus(Type.ONLINE, "Đang hoạt động")
            }
            if (diff < HOUR) {
                return UserActivityStatus(Type.MINUTES, "Hoạt động vài phút trước")
            }
            if (diff < DAY) {
                return UserActivityStatus(Type.HOURS, "Hoạt động vài giờ trước")
            }
            return UserActivityStatus(Type.DAYS, "Hoạt động vài ngày trước")
        }

        private fun resolve(c: Context, @AttrRes attr: Int): Int {
            return MaterialColors.getColor(c, attr, AndroidColor.GRAY)
        }
    }
}
