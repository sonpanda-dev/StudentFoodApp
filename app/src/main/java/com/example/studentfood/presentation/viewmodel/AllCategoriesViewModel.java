package com.example.studentfood.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.repository.CategoryRepository;
import com.example.studentfood.domain.model.CategoryGroup;
import com.example.studentfood.domain.usecase.GetAllCategoryGroupsUseCase;
import com.example.studentfood.presentation.state.UIState;

import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class AllCategoriesViewModel extends AndroidViewModel {

    private final GetAllCategoryGroupsUseCase getAllCategoryGroupsUseCase;
    private final MutableLiveData<UIState<List<CategoryGroup>>> categoryGroupsState = new MutableLiveData<>();
    private final CompositeDisposable disposables = new CompositeDisposable();

    public AllCategoriesViewModel(@NonNull Application application) {
        super(application);
        getAllCategoryGroupsUseCase = new GetAllCategoryGroupsUseCase(
                new CategoryRepository(application)
        );
    }

    public LiveData<UIState<List<CategoryGroup>>> getCategoryGroupsState() {
        return categoryGroupsState;
    }

    public void loadCategoryGroups() {
        disposables.add(getAllCategoryGroupsUseCase.execute()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(disposable -> categoryGroupsState.setValue(UIState.loading()))
                .subscribe(
                        groups -> categoryGroupsState.setValue(UIState.success(groups)),
                        throwable -> categoryGroupsState.setValue(UIState.error(throwable.getMessage()))
                ));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
