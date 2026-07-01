package com.example.studentfood.presentation.ui.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.data.manager.UserManager;
import com.example.studentfood.domain.model.FoodExpense;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.viewmodel.SpendingViewModel;
import com.example.studentfood.presentation.viewmodel.UserViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

public class AddExpenseDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_DEFAULT_NOTE = "default_note";
    private static final String ARG_PLACE_ID = "place_id";

    private TextInputEditText etAmount, etNote;
    private ChipGroup cgMealType;
    private SpendingViewModel spendingViewModel;
    private UserViewModel userViewModel;

    public static AddExpenseDialogFragment newInstance(String defaultNote) {
        return newInstance(defaultNote, null);
    }

    public static AddExpenseDialogFragment newInstance(String defaultNote, String placeId) {
        AddExpenseDialogFragment fragment = new AddExpenseDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_DEFAULT_NOTE, defaultNote);
        args.putString(ARG_PLACE_ID, placeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bs_add_expense, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etAmount = view.findViewById(R.id.etAmount);
        etNote = view.findViewById(R.id.etNote);
        cgMealType = view.findViewById(R.id.cgMealType);

        if (getArguments() != null) {
            String defaultNote = getArguments().getString(ARG_DEFAULT_NOTE);
            if (defaultNote != null) {
                etNote.setText(defaultNote);
            }
        }

        spendingViewModel = new ViewModelProvider(requireActivity()).get(SpendingViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnSave).setOnClickListener(v -> saveExpense());
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }

    private void saveExpense() {
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        amountStr = amountStr.replace(".", "").replace(",", "");
        if (amountStr.isEmpty()) {
            etAmount.setError("Vui lòng nhập số tiền");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            etAmount.setError("Số tiền không hợp lệ");
            return;
        }
        if (amount <= 0) {
            etAmount.setError("Số tiền phải lớn hơn 0");
            return;
        }

        User currentUser = userViewModel.getCurrentUser().getValue();
        if (currentUser == null) {
            currentUser = UserManager.getUser(requireContext());
        }
        if (currentUser == null) {
            Toast.makeText(getContext(), "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            return;
        }

        String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";
        String mealType = "Khác";
        int checkedChipId = cgMealType.getCheckedChipId();
        if (checkedChipId != View.NO_ID) {
            Chip chip = cgMealType.findViewById(checkedChipId);
            if (chip != null) {
                mealType = chip.getText().toString();
            }
        }

        FoodExpense expense = new FoodExpense();
        expense.setUserId(currentUser.getUserId());
        if (getArguments() != null) {
            expense.setPlaceId(getArguments().getString(ARG_PLACE_ID));
        }
        expense.setAmount(amount);
        expense.setNote(note);
        expense.setMealType(mealType);
        expense.setExpenseDate(System.currentTimeMillis());
        expense.setCreatedAt(System.currentTimeMillis());

        spendingViewModel.addExpense(expense);
        Toast.makeText(getContext(), "Đã thêm khoản chi", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
