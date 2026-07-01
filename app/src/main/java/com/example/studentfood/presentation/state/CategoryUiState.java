package com.example.studentfood.presentation.state;

import com.example.studentfood.domain.model.CategoryFilter;
import com.example.studentfood.domain.model.Place;
import java.util.ArrayList;
import java.util.List;

public class CategoryUiState {
    public final boolean isLoading;
    public final List<Place> places;
    public final String error;
    public final CategoryFilter filter;
    public final String searchQuery;
    public final String categoryName;
    public final boolean isEmpty;

    public CategoryUiState(boolean isLoading, List<Place> places, String error,
                           CategoryFilter filter, String searchQuery, String categoryName) {
        this.isLoading = isLoading;
        this.places = places != null ? places : new ArrayList<>();
        this.error = error;
        this.filter = filter != null ? filter : new CategoryFilter();
        this.searchQuery = searchQuery != null ? searchQuery : "";
        this.categoryName = categoryName != null ? categoryName : "";
        this.isEmpty = !isLoading && error == null && this.places.isEmpty();
    }

    public boolean isLoading() { return isLoading; }
    public List<Place> getPlaces() { return places; }
    public String getError() { return error; }
    public CategoryFilter getFilter() { return filter; }
    public String getSearchQuery() { return searchQuery; }
    public String getCategoryName() { return categoryName; }
    public boolean isEmpty() { return isEmpty; }

    // Static factory methods để tạo state nhanh
    public static CategoryUiState loading(String categoryName, String searchQuery, CategoryFilter filter) {
        return new CategoryUiState(true, null, null, filter, searchQuery, categoryName);
    }

    public static CategoryUiState success(List<Place> places, String categoryName, String searchQuery, CategoryFilter filter) {
        return new CategoryUiState(false, places, null, filter, searchQuery, categoryName);
    }

    public static CategoryUiState error(String message, String categoryName, String searchQuery, CategoryFilter filter) {
        return new CategoryUiState(false, null, message, filter, searchQuery, categoryName);
    }
}