package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.UserRepository;
import com.example.studentfood.domain.model.User;
import com.example.studentfood.domain.usecase.UpdateProfileUseCase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditProfileViewModel extends AndroidViewModel {

    private final UpdateProfileUseCase updateProfileUseCase;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final MutableLiveData<UpdateProfileUseCase.Result> updateResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public EditProfileViewModel(@NonNull Application application) {
        super(application);
        updateProfileUseCase = new UpdateProfileUseCase(
                new UserRepository(AppDatabase.getInstance(application))
        );
    }

    public LiveData<UpdateProfileUseCase.Result> getUpdateResult() {
        return updateResult;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public void updateProfile(User user, String fullName, String email, String phone, String address, String avatarUri) {
        loading.setValue(true);
        executorService.execute(() -> {
            UpdateProfileUseCase.Result result = updateProfileUseCase.execute(
                    user,
                    fullName,
                    email,
                    phone,
                    address,
                    avatarUri
            );
            updateResult.postValue(result);
            loading.postValue(false);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
