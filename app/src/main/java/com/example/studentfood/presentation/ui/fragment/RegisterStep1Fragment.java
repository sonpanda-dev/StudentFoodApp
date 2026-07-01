package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.databinding.FragmentRegisterStep1Binding;
import com.example.studentfood.domain.model.RegisterData;
import com.example.studentfood.presentation.ui.activity.RegisterActivity;
import com.example.studentfood.presentation.viewmodel.RegisterViewModel;

public class RegisterStep1Fragment extends Fragment {

    private FragmentRegisterStep1Binding binding;
    private RegisterViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterStep1Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);

        // Load existing data if any
        viewModel.getRegisterData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                binding.etFullName.setText(data.getFullName());
                binding.etUsername.setText(data.getUsername());
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            if (validate()) {
                RegisterData data = viewModel.getRegisterData().getValue();
                if (data != null) {
                    data.setFullName(binding.etFullName.getText().toString().trim());
                    data.setUsername(binding.etUsername.getText().toString().trim());
                    viewModel.updateData(data);
                }
                if (getActivity() instanceof RegisterActivity) {
                    ((RegisterActivity) getActivity()).goToStep(2);
                }
            }
        });
    }

    private boolean validate() {
        String fullName = binding.etFullName.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();

        boolean isValid = true;

        if (fullName.isEmpty()) {
            binding.etFullName.setError("Vui lòng nhập họ tên");
            isValid = false;
        } else {
            binding.etFullName.setError(null);
        }

        if (username.isEmpty()) {
            binding.etUsername.setError("Vui lòng nhập tên đăng nhập");
            isValid = false;
        } else {
            binding.etUsername.setError(null);
        }

        return isValid;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
