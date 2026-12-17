package com.example.studentfood.core.common;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * Global RxJava Schedulers for the whole application.
 * This provides a central place to manage threading for RxJava operations.
 */
public final class AppSchedulers {

    private AppSchedulers() {
        // Private constructor to prevent instantiation
    }

    /**
     * Scheduler for I/O tasks (Disk, Network, Database).
     */
    public static Scheduler io() {
        return Schedulers.io();
    }
    /**
     * Scheduler for CPU-intensive tasks.
     */
    public static Scheduler computation() {
        return Schedulers.computation();
    }

    /**
     * Scheduler for the main thread (UI operations).
     */
    public static Scheduler main() {
        return AndroidSchedulers.mainThread();
    }

    /**
     * Wraps a single thread scheduler for sequential background operations if needed.
     */
    public static Scheduler single() {
        return Schedulers.single();
    }
}
