package com.example.studentfood.core.base;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;

/**
 * BaseViewModel — base class for all ViewModels in the project.
 *
 * Provides:
 * - CompositeDisposable management to prevent memory leaks.
 * - Common loading and error state management.
 */
public abstract class BaseViewModel extends AndroidViewModel {

    protected final CompositeDisposable disposables = new CompositeDisposable();

    protected final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    protected final MutableLiveData<String> error = new MutableLiveData<>();

    public BaseViewModel(@NonNull Application application) {
        super(application);
    }

    protected void addDisposable(Disposable disposable) {
        disposables.add(disposable);
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    @Override
    protected void onCleared() {
        disposables.clear();
        super.onCleared();
    }
}