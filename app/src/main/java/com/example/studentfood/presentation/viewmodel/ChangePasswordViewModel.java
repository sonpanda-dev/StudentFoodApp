package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.UserRepository;
import com.example.studentfood.domain.usecase.ChangePasswordUseCase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChangePasswordViewModel extends AndroidViewModel {

    private final ChangePasswordUseCase changePasswordUseCase;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final MutableLiveData<ChangePasswordUseCase.Result> changePasswordResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public ChangePasswordViewModel(@NonNull Application application) {
        super(application);
        UserRepository userRepository = new UserRepository(
                AppDatabase.getInstance(application).userDao()
        );
        changePasswordUseCase = new ChangePasswordUseCase(userRepository);
    }

    public LiveData<ChangePasswordUseCase.Result> getChangePasswordResult() {
        return changePasswordResult;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public void changePassword(String userId, String currentPassword, String newPassword, String confirmPassword) {
        loading.setValue(true);
        executorService.execute(() -> {
            ChangePasswordUseCase.Result result = changePasswordUseCase.execute(
                    userId,
                    currentPassword,
                    newPassword,
                    confirmPassword
            );
            changePasswordResult.postValue(result);
            loading.postValue(false);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
