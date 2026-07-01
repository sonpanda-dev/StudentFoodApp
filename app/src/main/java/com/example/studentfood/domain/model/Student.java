package com.example.studentfood.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model Student: Người dùng sinh viên.
 */
public class Student extends User {

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String university;
    private int rewardPoints;

    // Runtime / Join fields (Not directly in students table)
    private int totalReviews;

    // Relationship IDs (Join tables)
    private List<String> favoriteShopIds = new ArrayList<>();
    private List<String> searchHistory = new ArrayList<>();

    public Student() {
        super();
    }

    // ================== GETTERS & SETTERS ==================

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }

    public List<String> getFavoriteShopIds() { return favoriteShopIds; }
    public void setFavoriteShopIds(List<String> favoriteShopIds) { this.favoriteShopIds = favoriteShopIds; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public List<String> getSearchHistory() { return searchHistory; }
    public void setSearchHistory(List<String> searchHistory) { this.searchHistory = searchHistory; }

    @Override
    public String toString() {
        return "Student{" + "university='" + university + '\'' + ", points=" + rewardPoints + '}';
    }
}
