package com.example.studentfood.presentation.state;

public class UIState<T> {

    public enum Status {
        LOADING,
        SUCCESS,
        EMPTY,
        ERROR
    }

    public final Status status;
    public final T data;
    public final String message;

    private UIState(Status status, T data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    public static <T> UIState<T> loading() {
        return new UIState<>(Status.LOADING, null, null);
    }

    public static <T> UIState<T> success(T data) {
        return new UIState<>(Status.SUCCESS, data, null);
    }

    public static <T> UIState<T> empty() {
        return new UIState<>(Status.EMPTY, null, null);
    }

    public static <T> UIState<T> error(String msg) {
        return new UIState<>(Status.ERROR, null, msg);
    }
}