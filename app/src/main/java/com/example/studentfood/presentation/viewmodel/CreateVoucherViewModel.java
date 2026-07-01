package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.repository.PromotionRepository;
import com.example.studentfood.data.local.dao.PromotionDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.domain.model.Promotion;
import com.example.studentfood.domain.usecase.CreatePromotionUseCase;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class CreateVoucherViewModel extends AndroidViewModel {

    private final CreatePromotionUseCase createPromotionUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> success = new MutableLiveData<>(false);

    public CreateVoucherViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        PromotionDao promotionDao = database.promotionDao();
        PromotionRepository promotionRepository = new PromotionRepository(promotionDao);
        this.createPromotionUseCase = new CreatePromotionUseCase(promotionRepository);
    }

    public void createVoucher(Promotion promotion) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        disposables.add(
            createPromotionUseCase.isDuplicateCode(promotion.getPromoCode())
                .flatMap(isDuplicate -> {
                    if (isDuplicate) {
                        return Single.error(new Exception("Mã voucher đã tồn tại"));
                    }
                    return createPromotionUseCase.execute(promotion);
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    result -> {
                        isLoading.setValue(false);
                        success.setValue(result);
                        if (!result) {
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
