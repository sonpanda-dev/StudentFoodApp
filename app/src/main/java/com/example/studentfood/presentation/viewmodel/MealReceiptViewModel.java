package com.example.studentfood.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studentfood.domain.model.MealReceipt;
import com.example.studentfood.data.repository.MealReceiptRepository;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealReceiptViewModel extends ViewModel {
    private final MealReceiptRepository repository;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<MealReceipt>> _receipts = new MutableLiveData<>();
    public LiveData<List<MealReceipt>> getReceipts() { return _receipts; }

    private final MutableLiveData<Double> _totalSpending = new MutableLiveData<>();
    public LiveData<Double> getTotalSpending() { return _totalSpending; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() { return _isLoading; }

    public MealReceiptViewModel(MealReceiptRepository repository) {
        this.repository = repository;
    }

    public void loadData(String userId) {
        _isLoading.setValue(true);
        executorService.execute(() -> {
            // Lấy dữ liệu tháng hiện tại
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            long start = cal.getTimeInMillis();
            cal.add(Calendar.MONTH, 1);
            long end = cal.getTimeInMillis();

            List<MealReceipt> list = repository.getByUserId(userId);
            double total = repository.getTotalSpending(userId, start, end);

            _receipts.postValue(list);
            _totalSpending.postValue(total);
            _isLoading.postValue(false);
        });
    }

    public void addReceipt(MealReceipt receipt) {
        executorService.execute(() -> {
            repository.insert(receipt);
            loadData(receipt.getUserId());
        });
    }

    public void deleteReceipt(String receiptId, String userId) {
        executorService.execute(() -> {
            repository.delete(receiptId);
            loadData(userId);
        });
    }
}
