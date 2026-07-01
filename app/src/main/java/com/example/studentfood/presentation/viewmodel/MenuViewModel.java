package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.local.dao.MenuItemDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.repository.MenuItemRepositoryImpl;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.repository.MenuItemRepository;
import com.example.studentfood.domain.usecase.GetMenuItemsUseCase;
import com.example.studentfood.domain.usecase.SaveMenuItemUseCase;

import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MenuViewModel extends AndroidViewModel {

    private final GetMenuItemsUseCase getMenuItemsUseCase;
    private final SaveMenuItemUseCase saveMenuItemUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<List<MenuItem>> menuItems = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> success = new MutableLiveData<>(false);

    public MenuViewModel(@NonNull Application application) {
        super(application);
        MenuItemRepository menuItemRepository = MenuItemRepositoryImpl.getInstance(application);
        
        this.getMenuItemsUseCase = new GetMenuItemsUseCase(menuItemRepository);
        this.saveMenuItemUseCase = new SaveMenuItemUseCase(menuItemRepository);
    }

    public void loadMenuItems(String placeId) {
        isLoading.setValue(true);
        disposables.add(
            getMenuItemsUseCase.execute(placeId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    result -> {
                        menuItems.setValue(result);
                        isLoading.setValue(false);
                    },
                    error -> {
                        errorMessage.setValue("Không thể tải thực đơn");
                        isLoading.setValue(false);
                    }
                )
        );
    }

    public void saveMenuItem(MenuItem menuItem) {
        isLoading.setValue(true);
        disposables.add(
            saveMenuItemUseCase.execute(menuItem)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    () -> {
                        isLoading.setValue(false);
                        success.setValue(true);
                    },
                    error -> {
                        errorMessage.setValue("Không thể lưu món ăn");
                        isLoading.setValue(false);
                    }
                )
        );
    }

    public void updateMenuItem(MenuItem menuItem) {
        isLoading.setValue(true);
        disposables.add(
            saveMenuItemUseCase.update(menuItem)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    () -> {
                        isLoading.setValue(false);
                        success.setValue(true);
                    },
                    error -> {
                        errorMessage.setValue("Không thể cập nhật món ăn");
                        isLoading.setValue(false);
                    }
                )
        );
    }

    public void deleteMenuItem(String itemId) {
        isLoading.setValue(true);
        disposables.add(
            saveMenuItemUseCase.delete(itemId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    () -> {
                        isLoading.setValue(false);
                        success.setValue(true);
                    },
                    error -> {
                        errorMessage.setValue("Không thể xóa món ăn");
                        isLoading.setValue(false);
                    }
                )
        );
    }

    public void updateAvailability(String itemId, boolean available) {
        disposables.add(
            saveMenuItemUseCase.updateAvailability(itemId, available)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    () -> {
                        success.setValue(true);
                    },
                    error -> {
                        errorMessage.setValue("Không thể cập nhật trạng thái");
                    }
                )
        );
    }

    public LiveData<List<MenuItem>> getMenuItems() {
        return menuItems;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getSuccess() {
        return success;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
