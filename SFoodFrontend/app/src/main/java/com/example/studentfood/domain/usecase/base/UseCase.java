package com.example.studentfood.domain.usecase.base;

import io.reactivex.rxjava3.core.Single;

/**
 * Base UseCase class for Single results.
 * @param <P> Params type
 * @param <R> Result type
 */
public abstract class UseCase<P, R> {
    public abstract Single<R> execute(P params);
}
