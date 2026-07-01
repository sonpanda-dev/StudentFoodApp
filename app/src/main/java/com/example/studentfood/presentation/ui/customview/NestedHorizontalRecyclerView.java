package com.example.studentfood.presentation.ui.customview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

public class NestedHorizontalRecyclerView extends RecyclerView {

    private float startX, startY;

    public NestedHorizontalRecyclerView(@NonNull Context context) {
        super(context);
    }

    public NestedHorizontalRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public NestedHorizontalRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = e.getX();
                startY = e.getY();
                // Xin quyền ưu tiên ngay khi chạm xuống
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(e.getX() - startX);
                float dy = Math.abs(e.getY() - startY);
                if (dx > dy) {
                    // Nếu đang vuốt ngang nhiều hơn vuốt dọc, giữ quyền ưu tiên (không cho ViewPager2 cuộn)
                    getParent().requestDisallowInterceptTouchEvent(true);
                } else {
                    // Nếu đang vuốt dọc, nhường quyền cho RecyclerView cha hoặc ViewPager2
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
        }
        return super.onInterceptTouchEvent(e);
    }
}
