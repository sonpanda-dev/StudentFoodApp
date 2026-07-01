package com.example.studentfood.utils;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

/**
 * Tránh crash restore state khi nhiều fragment dùng chung layout/id trong ViewPager2.
 */
public final class ViewStateUtils {

    private ViewStateUtils() {}

    public static void disableViewStateSaving(@Nullable View view) {
        if (view == null) return;
        view.setSaveEnabled(false);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                disableViewStateSaving(group.getChildAt(i));
            }
        }
    }
}
