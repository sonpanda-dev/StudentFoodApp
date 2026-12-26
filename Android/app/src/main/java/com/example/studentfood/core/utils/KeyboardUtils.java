package com.example.studentfood.core.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

public final class KeyboardUtils {

    private KeyboardUtils() {}

    /**
     * Ẩn bàn phím mềm dựa trên View bất kỳ.
     */
    public static void hideKeyboard(View view) {
        if (view == null) return;
        InputMethodManager imm = (InputMethodManager) view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        view.clearFocus();
    }

    /**
     * Ẩn bàn phím mềm trên Activity hiện tại.
     */
    public static void hideKeyboard(Activity activity) {
        if (activity == null) return;
        View view = activity.getCurrentFocus();
        if (view == null) {
            view = activity.findViewById(android.R.id.content);
        }
        hideKeyboard(view);
    }

    /**
     * Xử lý tự động ẩn bàn phím khi chạm ra ngoài EditText trên cấp độ Activity dispatchTouchEvent.
     * @param activity Activity nhận sự kiện chạm
     * @param ev MotionEvent từ dispatchTouchEvent
     */
    public static void handleDispatchTouchEvent(Activity activity, MotionEvent ev) {
        if (activity == null || ev == null) return;
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = activity.getCurrentFocus();
            if (v instanceof EditText) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                float x = ev.getRawX();
                float y = ev.getRawY();
                boolean isInside = (x >= location[0] && x <= (location[0] + v.getWidth()) &&
                                    y >= location[1] && y <= (location[1] + v.getHeight()));
                if (!isInside) {
                    v.clearFocus();
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }
                }
            }
        }
    }

    /**
     * Đệ quy gán sự kiện chạm (TouchListener) cho toàn bộ view và container (trừ EditText).
     * Phù hợp cho BottomSheet, Dialog, hoặc Fragment độc lập.
     */
    public static void setupAutoHideKeyboard(View view) {
        if (view == null) return;

        if (!(view instanceof EditText)) {
            view.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    hideKeyboard(v);
                }
                return false;
            });
        }

        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View innerView = viewGroup.getChildAt(i);
                setupAutoHideKeyboard(innerView);
            }
        }
    }

    /**
     * Tự động ẩn bàn phím cho Dialog / BottomSheetDialog khi chạm ra ngoài EditText bên trong Dialog.
     */
    public static void attachToDialog(android.app.Dialog dialog) {
        if (dialog == null || dialog.getWindow() == null) return;
        View decorView = dialog.getWindow().getDecorView();
        if (decorView != null) {
            setupAutoHideKeyboard(decorView);
        }
    }
}
