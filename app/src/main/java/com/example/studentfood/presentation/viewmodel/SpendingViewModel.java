package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.repository.SpendingRepository;
import com.example.studentfood.domain.model.Budget;
import com.example.studentfood.domain.model.FoodExpense;

import java.util.Calendar;
import java.util.List;

public class SpendingViewModel extends AndroidViewModel {
    private final SpendingRepository spendingRepository;
    private final MutableLiveData<Double> currentSpending = new MutableLiveData<>(0.0);
    private final MutableLiveData<Budget> currentBudget = new MutableLiveData<>();
    private final MutableLiveData<List<FoodExpense>> expenses = new MutableLiveData<>();
    private final MutableLiveData<Integer> budgetProgress = new MutableLiveData<>(0);
    private String currentUserId;
    private double lastSpending = 0.0;
    private Budget lastBudget;

    public SpendingViewModel(@NonNull Application application) {
        super(application);
        spendingRepository = SpendingRepository.getInstance(application);
    }

    public void loadSpendingData(String userId) {
        if (userId == null || userId.trim().isEmpty()) return;
        currentUserId = userId;
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        long startMillis = getMonthStartMillis(month, year);
        long endMillis = getNextMonthStartMillis(month, year);

        spendingRepository.getTotalSpending(userId, startMillis, endMillis, total -> {
            synchronized (this) {
                lastSpending = total != null ? total : 0.0;
            }
            currentSpending.postValue(total);
            updateProgress();
        });

        spendingRepository.getBudget(userId, month, year, budget -> {
            synchronized (this) {
                lastBudget = budget;
            }
            currentBudget.postValue(budget);
            updateProgress();
        });

        spendingRepository.getExpensesByMonth(userId, startMillis, endMillis, expenses::postValue);
    }

    public void addExpense(FoodExpense expense) {
        spendingRepository.addExpense(expense, id -> {
            if (id > 0) {
                loadSpendingData(expense.getUserId());
            }
        });
    }

    public void setBudget(String userId, double limit) {
        if (userId == null || userId.trim().isEmpty() || limit < 0) return;
        Calendar cal = Calendar.getInstance();
        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setMonth(cal.get(Calendar.MONTH) + 1);
        budget.setYear(cal.get(Calendar.YEAR));
        budget.setLimitAmount(limit);

        spendingRepository.setBudget(budget, id -> {
            loadSpendingData(userId);
        });
    }

    public void deleteExpense(FoodExpense expense) {
        if (expense == null || currentUserId == null) return;
        spendingRepository.deleteExpense(expense.getExpenseId(), currentUserId, deleted -> {
            if (Boolean.TRUE.equals(deleted)) {
                loadSpendingData(currentUserId);
            }
        });
    }

    private void updateProgress() {
        double spending;
        Budget budget;
        synchronized (this) {
            spending = lastSpending;
            budget = lastBudget;
        }

        if (budget != null && budget.getLimitAmount() > 0) {
            int progress = (int) ((spending / budget.getLimitAmount()) * 100);
            budgetProgress.postValue(Math.min(progress, 100));
        } else {
            budgetProgress.postValue(0);
        }
    }

    private long getMonthStartMillis(int month, int year) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month - 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return cal.getTimeInMillis();
    }

    private long getNextMonthStartMillis(int month, int year) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month - 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.MONTH, 1);
        return cal.getTimeInMillis();
    }

    public LiveData<Double> getCurrentSpending() { return currentSpending; }
    public LiveData<Budget> getCurrentBudget() { return currentBudget; }
    public LiveData<List<FoodExpense>> getExpenses() { return expenses; }
    public LiveData<Integer> getBudgetProgress() { return budgetProgress; }
}
