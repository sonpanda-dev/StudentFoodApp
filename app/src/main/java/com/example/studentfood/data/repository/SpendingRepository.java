package com.example.studentfood.data.repository;

import android.content.Context;
import com.example.studentfood.domain.model.Budget;
import com.example.studentfood.domain.model.FoodExpense;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SpendingRepository {
    private static SpendingRepository instance;

    private SpendingRepository(Context context) {}

    public static synchronized SpendingRepository getInstance(Context context) {
        if (instance == null) instance = new SpendingRepository(context);
        return instance;
    }

    public void getTotalSpending(String userId, long start, long end, Consumer<Double> callback) {
        callback.accept(0.0);
    }

    public void getBudget(String userId, int month, int year, Consumer<Budget> callback) {
        callback.accept(null);
    }

    public void getExpensesByMonth(String userId, long start, long end, Consumer<List<FoodExpense>> callback) {
        callback.accept(new ArrayList<>());
    }

    public void addExpense(FoodExpense expense, Consumer<Long> callback) {
        callback.accept(0L);
    }

    public void setBudget(Budget budget, Consumer<Long> callback) {
        callback.accept(0L);
    }

    public void deleteExpense(String expenseId, String userId, Consumer<Boolean> callback) {
        callback.accept(true);
    }
}
