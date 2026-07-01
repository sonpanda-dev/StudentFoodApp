package com.example.studentfood.domain.model;

import java.io.Serializable;

public class Budget implements Serializable {
    private String userId;
    private int month;
    private int year;
    private double limitAmount;

    public Budget() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public double getLimitAmount() { return limitAmount; }
    public void setLimitAmount(double limitAmount) { this.limitAmount = limitAmount; }
}
