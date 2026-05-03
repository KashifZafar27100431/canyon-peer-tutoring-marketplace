package com.canyon.tutoring.util;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.HashMap;
import java.util.Map;

public class MockViewModelFactory implements ViewModelProvider.Factory {

    private final Map<Class<? extends ViewModel>, ViewModel> map = new HashMap<>();

    public MockViewModelFactory(Map<Class<? extends ViewModel>, ViewModel> mocks) {
        if (mocks != null) {
            map.putAll(mocks);
        }
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        ViewModel vm = map.get(modelClass);
        if (vm == null) {
            throw new IllegalArgumentException("No mock ViewModel configured for " + modelClass.getName());
        }
        return (T) vm;
    }
}
