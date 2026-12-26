package com.example.studentfood.core.base;

import android.app.Dialog;
import android.widget.Toast;

import androidx.annotation.DimenRes;
import androidx.annotation.NonNull;

import com.example.studentfood.R;
import com.example.studentfood.core.utils.BottomSheetHelper;
import com.example.studentfood.core.utils.KeyboardUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * Base class cho mọi BottomSheetDialogFragment trong ứng dụng.
 * Tự động đồng bộ hành vi:
 * - Mở full nội dung ngay lập tức (STATE_EXPANDED, wrap_content).
 * - Cuộn mượt nếu nội dung dài vượt chiều cao màn hình.
 * - Vuốt xuống ẩn luôn (skipCollapsed = true, hideable = isCancelable()).
 * - Đồng bộ IME insets và maxWidth trên tablet.
 */
public abstract class BaseBottomSheet extends BottomSheetDialogFragment {

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            BottomSheetHelper.applyConfiguration((BottomSheetDialog) dialog, isCancelable(), getTabletMaxWidthDimenRes(), () -> onImeVisibilityChanged(true));
        }
    }

    @DimenRes
    protected int getTabletMaxWidthDimenRes() {
        return R.dimen.bottom_sheet_max_width;
    }

    protected void onImeVisibilityChanged(boolean visible) {
        // Subclass override nếu cần cuộn danh sách khi bàn phím mở
    }

    protected void showToast(@NonNull String message) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    protected void dismissKeyboard() {
        if (getView() != null) {
            KeyboardUtils.hideKeyboard(getView());
        } else if (getActivity() != null) {
            KeyboardUtils.hideKeyboard(getActivity());
        }
    }
}
