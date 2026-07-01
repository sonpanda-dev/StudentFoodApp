package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.repository.PlaceClaimRepository;
import com.example.studentfood.data.local.dao.PlaceClaimDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.domain.model.PlaceClaim;
import com.example.studentfood.domain.usecase.SubmitPlaceClaimUseCase;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class PlaceClaimViewModel extends AndroidViewModel {

    private final SubmitPlaceClaimUseCase submitPlaceClaimUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> success = new MutableLiveData<>(false);

    public PlaceClaimViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        PlaceClaimDao placeClaimDao = database.placeClaimDao();
        PlaceClaimRepository placeClaimRepository = new PlaceClaimRepository(placeClaimDao);
        this.submitPlaceClaimUseCase = new SubmitPlaceClaimUseCase(placeClaimRepository);
    }

    public void submitClaim(PlaceClaim claim) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        disposables.add(
            submitPlaceClaimUseCase.execute(claim)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    result -> {
                        isLoading.setValue(false);
                        success.setValue(result != -1);
                        if (result == -1) {
                            errorMessage.setValue("Có lỗi xảy ra, vui lòng thử lại");
                        }
                    },
                    error -> {
                        isLoading.setValue(false);
                        errorMessage.setValue(error.getMessage());
                    }
                )
        );
    }

    public MutableLiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public MutableLiveData<Boolean> getSuccess() {
        return success;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
