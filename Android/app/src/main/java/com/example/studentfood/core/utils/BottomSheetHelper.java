package com.example.studentfood.core.utils;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.DimenRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studentfood.R;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * Helper chuẩn hóa hành vi cho toàn bộ Modal BottomSheet trong ứng dụng:
 * - Chiều cao wrap_content theo nội dung (không ép match_parent), mở ra là hiện full luôn (STATE_EXPANDED).
 * - Nếu nội dung dài vượt màn hình hoặc khi mở bàn phím, phần nội dung bên trong cuộn mượt.
 * - Kéo xuống là ẩn/đóng ngay lập tức (skipCollapsed = true, hideable = true khi cancelable).
 * - Tự động áp dụng maxWidth trên tablet và bù khoảng đệm bàn phím (IME) không bị trùng Navigation Bar.
 */
public final class BottomSheetHelper {

    private BottomSheetHelper() {
    }

    public static void prepare(@NonNull BottomSheetDialog dialog) {
        prepare(dialog, true, R.dimen.bottom_sheet_max_width, null);
    }

    public static void prepare(@NonNull BottomSheetDialog dialog, boolean cancelable) {
        prepare(dialog, cancelable, R.dimen.bottom_sheet_max_width, null);
    }

    public static void prepare(
            @NonNull BottomSheetDialog dialog,
            boolean cancelable,
            @DimenRes int tabletMaxWidthRes,
            @Nullable Runnable onImeOpened) {
        configureWindow(dialog);
        dialog.setOnShowListener(d ->
                applyConfiguration(dialog, cancelable, tabletMaxWidthRes, onImeOpened));

        if (dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet) != null) {
            applyConfiguration(dialog, cancelable, tabletMaxWidthRes, onImeOpened);
        }
    }

    public static void applyConfiguration(
            @NonNull BottomSheetDialog dialog,
            boolean cancelable,
            @DimenRes int tabletMaxWidthRes,
            @Nullable Runnable onImeOpened) {
        configureWindow(dialog);

        FrameLayout sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (sheet == null) {
            return;
        }

        sheet.setClipToOutline(true);

        ViewGroup.LayoutParams lp = sheet.getLayoutParams();
        if (lp != null && lp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            sheet.setLayoutParams(lp);
        }

        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
        behavior.setFitToContents(true);
        behavior.setDraggable(true);
        behavior.setHideable(cancelable);
        behavior.setSkipCollapsed(true);

        applyTabletMaxWidth(dialog.getContext().getResources(), behavior, tabletMaxWidthRes);

        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.post(() -> {
            int state = behavior.getState();
            if (state == BottomSheetBehavior.STATE_COLLAPSED
                    || state == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        applyContentImeInsets(sheet, behavior, onImeOpened);
    }

    private static void configureWindow(@NonNull BottomSheetDialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                            | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
            );
        }
    }

    private static void applyTabletMaxWidth(
            @NonNull Resources res,
            @NonNull BottomSheetBehavior<View> behavior,
            @DimenRes int tabletMaxWidthRes) {
        if (tabletMaxWidthRes == 0 || !res.getBoolean(R.bool.is_tablet_layout)) {
            return;
        }
        int maxWidth = res.getDimensionPixelSize(tabletMaxWidthRes);
        if (maxWidth > 0) {
            behavior.setMaxWidth(maxWidth);
        }
    }

    private static void applyContentImeInsets(
            @NonNull FrameLayout sheet,
            @NonNull BottomSheetBehavior<View> behavior,
            @Nullable Runnable onImeOpened) {
        if (sheet.getChildCount() == 0) {
            return;
        }
        View contentView = sheet.getChildAt(0);
        Object existingTag = contentView.getTag(R.id.tag_bs_initial_padding_bottom);
        final int initialPaddingBottom;
        if (existingTag instanceof Integer) {
            initialPaddingBottom = (Integer) existingTag;
        } else {
            initialPaddingBottom = contentView.getPaddingBottom();
            contentView.setTag(R.id.tag_bs_initial_padding_bottom, initialPaddingBottom);
        }

        ViewCompat.setOnApplyWindowInsetsListener(contentView, (v, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets navInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());

            // Nếu container/coordinator (adjustResize + fitsSystemWindows) đã đẩy sheet lên trên bàn phím
            // hoặc đã chừa nav bar thì không cộng trùng phần padding đó vào contentView nữa.
            int systemBottomOcclusion = Math.max(imeInsets.bottom, navInsets.bottom);
            int ancestorPaddingBottom = getAncestorPaddingBottom(v);
            int extraBottom = Math.max(0, systemBottomOcclusion - ancestorPaddingBottom);
            int targetPaddingBottom = initialPaddingBottom + extraBottom;

            if (v.getPaddingBottom() != targetPaddingBottom) {
                v.setPadding(
                        v.getPaddingLeft(),
                        v.getPaddingTop(),
                        v.getPaddingRight(),
                        targetPaddingBottom
                );
            }

            if (imeInsets.bottom > 0) {
                int state = behavior.getState();
                if (state == BottomSheetBehavior.STATE_COLLAPSED
                        || state == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                    behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                }
                if (onImeOpened != null) {
                    onImeOpened.run();
                }
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(sheet.getRootView());
    }

    private static int getAncestorPaddingBottom(@NonNull View view) {
        int total = 0;
        android.view.ViewParent parent = view.getParent();
        while (parent instanceof View) {
            View pv = (View) parent;
            total += pv.getPaddingBottom();
            if (pv.getId() == android.R.id.content) {
                break;
            }
            parent = pv.getParent();
        }
        return total;
    }
}
