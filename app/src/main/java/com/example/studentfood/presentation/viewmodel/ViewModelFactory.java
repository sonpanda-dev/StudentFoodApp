package com.example.studentfood.presentation.viewmodel;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.PlaceRepository;
import com.example.studentfood.data.repository.CategoryRepository;
import com.example.studentfood.data.repository.MealReceiptRepository;
import com.example.studentfood.domain.usecase.GetCategoriesUseCase;
import com.example.studentfood.domain.usecase.GetMealReceiptsUseCase;
import com.example.studentfood.domain.usecase.GetPlaceUseCase;
import com.example.studentfood.domain.usecase.SavePlaceUseCase;

public class ViewModelFactory implements ViewModelProvider.Factory {
    private final GetPlaceUseCase getPlaceUseCase;
    private final SavePlaceUseCase savePlaceUseCase;
    private final GetCategoriesUseCase getCategoriesUseCase;
    private final MealReceiptRepository mealReceiptRepository;

    public ViewModelFactory(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        PlaceRepository placeRepository = new PlaceRepository(db.placeDao());
        CategoryRepository categoryRepository = CategoryRepository.getInstance(context);
        this.mealReceiptRepository = new MealReceiptRepository(db.mealReceiptDao());
        
        this.getPlaceUseCase = new GetPlaceUseCase(placeRepository);
        this.savePlaceUseCase = new SavePlaceUseCase(placeRepository);
        this.getCategoriesUseCase = new GetCategoriesUseCase(categoryRepository);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(EditPlaceViewModel.class)) {
            return (T) new EditPlaceViewModel(getPlaceUseCase, savePlaceUseCase, getCategoriesUseCase);
        }
        if (modelClass.isAssignableFrom(MealReceiptViewModel.class)) {
            return (T) new MealReceiptViewModel(mealReceiptRepository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
