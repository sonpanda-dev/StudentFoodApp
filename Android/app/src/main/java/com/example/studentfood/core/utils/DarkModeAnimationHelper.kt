package com.example.studentfood.core.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.graphics.toArgb
import androidx.core.widget.ImageViewCompat
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.AppThemeManager
import com.google.android.material.card.MaterialCardView

/**
 * Helper điều khiển hiệu ứng hoạt họa "Kéo rèm" (Curtain Transition) khi chuyển đổi Dark Mode.
 * Tạo lớp phủ thuần code (không dùng XML layout / ViewBinding).
 */
object DarkModeAnimationHelper {

    const val PREF_NAME = "SHARE_PREFERENCES_APP"
    const val KEY_IS_DARK_MODE = "is_dark_mode"
    const val EXTRA_START_OPEN_CURTAIN = "extra_start_open_curtain"

    private data class CurtainOverlay(
        val root: FrameLayout,
        val curtainLeft: View,
        val curtainRight: View,
        val cardLogo: MaterialCardView,
        val modeIcon: ImageView
    )

    @JvmStatic
    fun initAppTheme(context: Context) {
        val isDark = isDarkMode(context)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    @JvmStatic
    fun isDarkMode(context: Context): Boolean {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (pref.contains(KEY_IS_DARK_MODE)) {
            return pref.getBoolean(KEY_IS_DARK_MODE, false)
        }
        val nightModeFlags =
            context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    @JvmStatic
    fun startCloseCurtainAnimation(activity: Activity, isDarkMode: Boolean) {
        val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
            ?: return

        val screenWidth = activity.resources.displayMetrics.widthPixels
        val halfWidth = (screenWidth + 1) / 2
        val overlay = createCurtainOverlay(activity, halfWidth)

        val surfaceColor = resolveThemeAttrColor(activity, com.google.android.material.R.attr.colorSurface)
        overlay.curtainLeft.setBackgroundColor(surfaceColor)
        overlay.curtainRight.setBackgroundColor(surfaceColor)
        overlay.modeIcon.setImageResource(
            if (isDarkMode) R.drawable.ic_night else R.drawable.ic_weather_sun
        )

        rootView.addView(overlay.root)

        val halfWidthF = screenWidth / 2f
        overlay.curtainLeft.translationX = -halfWidthF
        overlay.curtainRight.translationX = halfWidthF

        overlay.curtainLeft.animate()
            .translationX(0f)
            .setDuration(600)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        overlay.curtainRight.animate()
            .translationX(0f)
            .setDuration(600)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    overlay.cardLogo.animate()
                        .alpha(1.0f)
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(400)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .setListener(object : AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: Animator) {
                                val pref = activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                                pref.edit().putBoolean(KEY_IS_DARK_MODE, isDarkMode).apply()

                                activity.intent.putExtra(EXTRA_START_OPEN_CURTAIN, true)
                                AppCompatDelegate.setDefaultNightMode(
                                    if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
                                    else AppCompatDelegate.MODE_NIGHT_NO
                                )
                            }
                        })
                        .start()
                }
            })
            .start()
    }

    @JvmStatic
    fun checkAndRunOpenCurtainAnimation(activity: Activity) {
        val intent = activity.intent
        if (intent == null || !intent.getBooleanExtra(EXTRA_START_OPEN_CURTAIN, false)) return
        intent.removeExtra(EXTRA_START_OPEN_CURTAIN)

        val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
            ?: return

        val screenWidth = activity.resources.displayMetrics.widthPixels
        val halfWidth = (screenWidth + 1) / 2
        val overlay = createCurtainOverlay(activity, halfWidth)

        val surfaceColor = resolveThemeAttrColor(activity, com.google.android.material.R.attr.colorSurface)
        overlay.curtainLeft.setBackgroundColor(surfaceColor)
        overlay.curtainRight.setBackgroundColor(surfaceColor)
        overlay.modeIcon.setImageResource(
            if (isDarkMode(activity)) R.drawable.ic_night else R.drawable.ic_weather_sun
        )

        rootView.addView(overlay.root)

        val halfWidthF = screenWidth / 2f
        overlay.curtainLeft.translationX = 0f
        overlay.curtainRight.translationX = 0f
        overlay.cardLogo.alpha = 1.0f
        overlay.cardLogo.scaleX = 1.0f
        overlay.cardLogo.scaleY = 1.0f

        overlay.cardLogo.animate()
            .alpha(0f)
            .scaleX(0.3f)
            .scaleY(0.3f)
            .setDuration(300)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    overlay.curtainLeft.animate()
                        .translationX(-halfWidthF)
                        .setDuration(700)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()

                    overlay.curtainRight.animate()
                        .translationX(halfWidthF)
                        .setDuration(700)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .setListener(object : AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: Animator) {
                                rootView.removeView(overlay.root)
                            }
                        })
                        .start()
                }
            })
            .start()
    }

    private fun createCurtainOverlay(activity: Activity, halfWidthPx: Int): CurtainOverlay {
        val density = activity.resources.displayMetrics.density
        val boxSizePx = (88 * density).toInt()
        val iconSizePx = (44 * density).toInt()

        val root = FrameLayout(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isClickable = true
            isFocusable = true
        }

        val curtainLeft = View(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                halfWidthPx,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.START
            )
        }

        val curtainRight = View(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                halfWidthPx,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.END
            )
        }

        val preset = AppThemeManager.currentPreset.value
        val primaryColor = (if (isDarkMode(activity)) preset.darkPrimary else preset.lightPrimary).toArgb()
        val onPrimaryColor = (if (isDarkMode(activity)) preset.darkOnPrimary else androidx.compose.ui.graphics.Color.White).toArgb()

        val modeIcon = ImageView(activity).apply {
            layoutParams = FrameLayout.LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER)
            contentDescription = "Dark Mode Logo"
            ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(onPrimaryColor))
        }

        val cardLogo = MaterialCardView(activity).apply {
            layoutParams = FrameLayout.LayoutParams(boxSizePx, boxSizePx, Gravity.CENTER)
            alpha = 0f
            scaleX = 0.3f
            scaleY = 0.3f
            radius = boxSizePx / 2f
            cardElevation = 0f
            strokeWidth = 0
            setCardBackgroundColor(primaryColor)
            addView(modeIcon)
        }

        root.addView(curtainLeft)
        root.addView(curtainRight)
        root.addView(cardLogo)

        return CurtainOverlay(root, curtainLeft, curtainRight, cardLogo, modeIcon)
    }

    private fun resolveThemeAttrColor(activity: Activity, attrRes: Int): Int {
        val typedValue = TypedValue()
        activity.theme.resolveAttribute(attrRes, typedValue, true)
        return typedValue.data
    }
}
