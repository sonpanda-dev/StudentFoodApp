package com.example.studentfood.presentation.ui.customview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.HorizontalScrollView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class NestedHorizontalScrollView extends HorizontalScrollView {
    private float startX, startY;
    private int touchSlop;

    public NestedHorizontalScrollView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public NestedHorizontalScrollView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setOverScrollMode(OVER_SCROLL_NEVER);
        setHorizontalScrollBarEnabled(false);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = e.getX();
                startY = e.getY();
                // Khóa ViewPager2 ngay khi chạm vào vùng Shimmer
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(e.getX() - startX);
                float dy = Math.abs(e.getY() - startY);
                if (dx > touchSlop && dx > dy) {
                    // Nếu đang lướt ngang, kiên quyết khóa ViewPager2
                    getParent().requestDisallowInterceptTouchEvent(true);
                } else if (dy > touchSlop) {
                    // Nếu lướt dọc, nhường quyền cho trang chính
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                break;
        }
        return super.onInterceptTouchEvent(e);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            performClick();
        }
        // Luôn xin quyền khi đã bắt đầu chạm vào để tránh bị giật
        if (ev.getAction() == MotionEvent.ACTION_MOVE) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return super.onTouchEvent(ev);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
