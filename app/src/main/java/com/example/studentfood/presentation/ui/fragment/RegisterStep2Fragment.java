package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.databinding.FragmentRegisterStep2Binding;
import com.example.studentfood.domain.model.RegisterData;
import com.example.studentfood.presentation.ui.activity.RegisterActivity;
import com.example.studentfood.presentation.viewmodel.RegisterViewModel;

public class RegisterStep2Fragment extends Fragment {

    private FragmentRegisterStep2Binding binding;
    private RegisterViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterStep2Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);

        // Load existing data
        viewModel.getRegisterData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                binding.etEmail.setText(data.getEmail());
                binding.etPhone.setText(data.getPhone());
                binding.etPassword.setText(data.getPassword());
                binding.etConfirmPassword.setText(data.getPassword());
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof RegisterActivity) {
                ((RegisterActivity) getActivity()).goToStep(1);
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            if (validate()) {
                RegisterData data = viewModel.getRegisterData().getValue();
                if (data != null) {
                    data.setEmail(binding.etEmail.getText().toString().trim());
                    data.setPhone(binding.etPhone.getText().toString().trim());
                    data.setPassword(binding.etPassword.getText().toString().trim());
                    viewModel.updateData(data);
                }
                if (getActivity() instanceof RegisterActivity) {
                    ((RegisterActivity) getActivity()).goToStep(3);
                }
            }
        });
    }

    private boolean validate() {
        String email = binding.etEmail.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        boolean isValid = true;

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Email không hợp lệ");
            isValid = false;
        } else {
            binding.etEmail.setError(null);
        }

        if (phone.isEmpty() || phone.length() < 10) {
            binding.etPhone.setError("Số điện thoại không hợp lệ");
            isValid = false;
        } else {
            binding.etPhone.setError(null);
        }

        if (password.isEmpty() || password.length() < 6) {
            binding.etPassword.setError("Mật khẩu phải ít nhất 6 ký tự");
            isValid = false;
        } else {
            binding.etPassword.setError(null);
        }

        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Mật khẩu không khớp");
            isValid = false;
        } else {
            binding.etConfirmPassword.setError(null);
        }

        return isValid;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
