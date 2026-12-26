package com.example.studentfood.feature.student.nearby.map

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior

/** Bottom sheet behavior with a one-gesture lock for list-to-top gestures.  */
class NearbyBottomSheetBehavior : BottomSheetBehavior<View?> {
    private var nestedScrollLockedForGesture = false

    constructor() : super()

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    fun setNestedScrollLockedForGesture(locked: Boolean) {
        nestedScrollLockedForGesture = locked
    }

    override fun onNestedPreScroll(
        coordinatorLayout: CoordinatorLayout,
        child: View,
        target: View,
        dx: Int,
        dy: Int,
        consumed: IntArray,
        type: Int
    ) {
        if (nestedScrollLockedForGesture && type == ViewCompat.TYPE_TOUCH) {
            return
        }
        super.onNestedPreScroll(coordinatorLayout, child, target, dx, dy, consumed, type)
    }
}
