package com.takoy3466.manaitamtk.capability.api;

public class CapabilityDataType<T> {
    private final T defaultValue;

    public CapabilityDataType(T defaultValue) {
        this.defaultValue = defaultValue;
    }

    public T getDefaultValue() {
        return defaultValue;
    }
}
