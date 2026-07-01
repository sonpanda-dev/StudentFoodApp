package com.example.studentfood.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studentfood.domain.model.RegisterData;

public class RegisterViewModel extends ViewModel {
    private final MutableLiveData<RegisterData> registerData = new MutableLiveData<>(new RegisterData());

    public LiveData<RegisterData> getRegisterData() {
        return registerData;
    }

    public void updateData(RegisterData data) {
        registerData.setValue(data);
    }
}
