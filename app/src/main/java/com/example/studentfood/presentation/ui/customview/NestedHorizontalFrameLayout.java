package com.example.studentfood.presentation.ui.customview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class NestedHorizontalFrameLayout extends FrameLayout {
    private float startX, startY;
    private int touchSlop;

    public NestedHorizontalFrameLayout(@NonNull Context context) {
        super(context);
        init(context);
    }

    public NestedHorizontalFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = e.getX();
                startY = e.getY();
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(e.getX() - startX);
                float dy = Math.abs(e.getY() - startY);
                if (dx > touchSlop && dx > dy) {
                    // Nếu là vuốt ngang, chặn cha (ViewPager2)
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true; // Tự nhận sự kiện này
                } else if (dy > touchSlop) {
                    // Nếu là vuốt dọc, nhường cho cha
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                break;
        }
        return super.onInterceptTouchEvent(e);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Trả về true để tiêu thụ sự kiện, không cho nó bay lên ViewPager2
        return true;
    }
}
