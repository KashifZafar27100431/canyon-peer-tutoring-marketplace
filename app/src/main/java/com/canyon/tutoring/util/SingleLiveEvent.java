/*
 * SingleLiveEvent.java
 *
 * Purpose: LiveData subclass that emits values exactly once — prevents re-delivery
 *          on re-subscription (e.g., screen rotation, fragment recreation).
 * Layer:   Util
 * Pattern: LiveData / Observer
 *
 * User Stories: All
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A lifecycle-aware observable that sends only new updates after subscription.
 * Used for one-shot navigation/action events (login success, booking result, etc.)
 * so they are not re-delivered on Activity/Fragment recreation.
 *
 * @param <T> the event data type
 */
public class SingleLiveEvent<T> extends MutableLiveData<T> {

    /**
     * Stores the pending instance.
     */
    private final AtomicBoolean pending = new AtomicBoolean(false);

    /**
     * Observes the event, delivering it only once per setValue/postValue call.
     *
     * @param owner    the lifecycle owner
     * @param observer the observer that receives the event exactly once
     */
    @MainThread
    @Override
    public void observe(@NonNull LifecycleOwner owner, @NonNull Observer<? super T> observer) {
        super.observe(owner, t -> {
            if (pending.compareAndSet(true, false)) {
                observer.onChanged(t);
            }
        });
    }

    /**
     * Sets the value and marks a new event as pending.
     *
     * @param value the event value
     */
    @MainThread
    @Override
    public void setValue(@Nullable T value) {
        pending.set(true);
        super.setValue(value);
    }

    /**
     * Posts the value from a background thread and marks a new event as pending.
     *
     * @param value the event value
     */
    @Override
    public void postValue(@Nullable T value) {
        pending.set(true);
        super.postValue(value);
    }
}
