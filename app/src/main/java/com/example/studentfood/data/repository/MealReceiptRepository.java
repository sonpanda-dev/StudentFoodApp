package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.MealReceiptDao;
import com.example.studentfood.data.local.entity.MealReceiptEntity;
import com.example.studentfood.data.local.mapper.MealReceiptMapper;
import com.example.studentfood.domain.model.MealReceipt;

import java.util.ArrayList;
import java.util.List;

public class MealReceiptRepository {

    private final MealReceiptDao mealReceiptDao;

    public MealReceiptRepository(MealReceiptDao mealReceiptDao) {
        this.mealReceiptDao = mealReceiptDao;
    }

    // ========================== WRITE ==========================

    public void insert(MealReceipt receipt) {
        mealReceiptDao.insert(MealReceiptMapper.toEntity(receipt));
    }

    public void insertAll(List<MealReceipt> receipts) {
        List<MealReceiptEntity> entities = new ArrayList<>();
        for (MealReceipt r : receipts) {
            entities.add(MealReceiptMapper.toEntity(r));
        }
        mealReceiptDao.insertAll(entities);
    }

    public void update(MealReceipt receipt) {
        mealReceiptDao.update(MealReceiptMapper.toEntity(receipt));
    }

    public void delete(String receiptId) {
        mealReceiptDao.deleteById(receiptId);
    }

    // ========================== READ ==========================

    public MealReceipt getById(String receiptId) {
        return MealReceiptMapper.toDomain(mealReceiptDao.getById(receiptId));
    }

    public List<MealReceipt> getByUserId(String userId) {
        return mapList(mealReceiptDao.getByUserId(userId));
    }

    public List<MealReceipt> getByPlaceId(String placeId) {
        return mapList(mealReceiptDao.getByPlaceId(placeId));
    }

    public List<MealReceipt> getHistoryInRange(String userId, long startDate, long endDate) {
        return mapList(mealReceiptDao.getHistoryInRange(userId, startDate, endDate));
    }

    public List<MealReceipt> getByMealType(String userId, String mealType) {
        return mapList(mealReceiptDao.getByMealType(userId, mealType));
    }

    // ========================== ANALYTICS ==========================

    public double getTotalSpending(String userId, long startDate, long endDate) {
        return mealReceiptDao.getTotalSpending(userId, startDate, endDate);
    }

    public int countByUser(String userId) {
        return mealReceiptDao.countByUser(userId);
    }

    // ========================== HELPER ==========================

    private List<MealReceipt> mapList(List<MealReceiptEntity> entities) {
        List<MealReceipt> result = new ArrayList<>();
        if (entities == null) return result;

        for (MealReceiptEntity e : entities) {
            result.add(MealReceiptMapper.toDomain(e));
        }
        return result;
    }
}
