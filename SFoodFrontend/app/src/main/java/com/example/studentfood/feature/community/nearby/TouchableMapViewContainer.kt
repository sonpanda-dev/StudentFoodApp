package com.example.studentfood.feature.community.nearby

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

/**
 * Container bọc ngoài MapView để ngăn các ViewGroup cha (CoordinatorLayout, ViewPager2, v.v.)
 * cướp sự kiện vuốt/chạm (pan, zoom, rotate, tilt) của Google Map.
 */
class TouchableMapViewContainer : FrameLayout {
    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.getActionMasked()) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(false)
            }
        }
        return super.dispatchTouchEvent(ev)
    }
}
