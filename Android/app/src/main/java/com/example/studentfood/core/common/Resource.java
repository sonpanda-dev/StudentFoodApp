package com.example.studentfood.core.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A generic class that holds a value with its loading status.
 */
public class Resource<T> {

    @NonNull
    public final Status status;

    @Nullable
    public final T data;

    @Nullable
    public final Throwable error;

    @Nullable
    public final String message;

    public enum Status {
        SUCCESS, ERROR, LOADING
    }

    private Resource(@NonNull Status status, @Nullable T data, @Nullable Throwable error, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.error = error;
        this.message = message;
    }

    public static <T> Resource<T> success(@NonNull T data) {
        return new Resource<>(Status.SUCCESS, data, null, null);
    }

    public static <T> Resource<T> error(@Nullable String msg, @Nullable Throwable error) {
        return new Resource<>(Status.ERROR, null, error, msg != null ? msg : (error != null ? error.getMessage() : "Unknown error"));
    }

    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null, null);
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isLoading() {
        return status == Status.LOADING;
    }

    public boolean isError() {
        return status == Status.ERROR;
    }
}
