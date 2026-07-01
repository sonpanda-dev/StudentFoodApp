package com.example.studentfood.presentation.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.R;
import com.example.studentfood.databinding.FragmentRegisterStep3Binding;
import com.example.studentfood.domain.model.RegisterData;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.presentation.ui.activity.RegisterActivity;
import com.example.studentfood.presentation.viewmodel.RegisterViewModel;

public class RegisterStep3Fragment extends Fragment {

    private FragmentRegisterStep3Binding binding;
    private RegisterViewModel viewModel;
    private User.Role selectedRole = User.Role.STUDENT;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterStep3Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);

        setupRoleSelection();
        
        // Initial UI state (default to Student)
        selectStudent();

        // Load existing data
        viewModel.getRegisterData().observe(getViewLifecycleOwner(), data -> {
            if (data != null && data.getRole() != null) {
                if (data.getRole() == User.Role.STUDENT) {
                    selectStudent();
                    binding.etUniversity.setText(data.getUniversity());
                } else if (data.getRole() == User.Role.OWNER) {
                    selectOwner();
                    binding.etLicense.setText(data.getLicense());
                }
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof RegisterActivity) {
                ((RegisterActivity) getActivity()).goToStep(2);
            }
        });

        binding.btnRegister.setOnClickListener(v -> {
            if (validate()) {
                RegisterData data = viewModel.getRegisterData().getValue();
                if (data != null) {
                    data.setRole(selectedRole);
                    data.setUniversity(binding.etUniversity.getText().toString().trim());
                    data.setLicense(binding.etLicense.getText().toString().trim());
                    viewModel.updateData(data);
                }
                if (getActivity() instanceof RegisterActivity) {
                    ((RegisterActivity) getActivity()).performRegistration();
                }
            }
        });
    }

    private void setupRoleSelection() {
        binding.cardStudent.setOnClickListener(v -> selectStudent());
        binding.cardOwner.setOnClickListener(v -> selectOwner());
    }

    private void selectStudent() {
        selectedRole = User.Role.STUDENT;
        binding.rbStudent.setChecked(true);
        binding.rbOwner.setChecked(false);
        
        binding.cardStudent.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.light_blue_400));
        binding.cardOwner.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.gray_300));
        
        binding.layoutUniversity.setVisibility(View.VISIBLE);
        binding.layoutLicense.setVisibility(View.GONE);
    }

    private void selectOwner() {
        selectedRole = User.Role.OWNER;
        binding.rbStudent.setChecked(false);
        binding.rbOwner.setChecked(true);
        
        binding.cardOwner.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.light_blue_400));
        binding.cardStudent.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.gray_300));
        
        binding.layoutUniversity.setVisibility(View.GONE);
        binding.layoutLicense.setVisibility(View.VISIBLE);
    }

    private boolean validate() {
        if (selectedRole == User.Role.STUDENT) {
            String uni = binding.etUniversity.getText().toString().trim();
            if (uni.isEmpty()) {
                binding.etUniversity.setError("Vui lòng nhập tên trường");
                return false;
            }
        } else if (selectedRole == User.Role.OWNER) {
            String license = binding.etLicense.getText().toString().trim();
            if (license.isEmpty()) {
                binding.etLicense.setError("Vui lòng nhập mã giấy phép");
                return false;
            }
        }
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
