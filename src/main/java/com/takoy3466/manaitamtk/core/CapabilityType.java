package com.takoy3466.manaitamtk.core;

import com.takoy3466.manaitamtk.capability.api.CapabilityDataType;
import net.minecraftforge.common.capabilities.Capability;

public class CapabilityType<CAPABILITY, TYPE> {
    private final Capability<CAPABILITY> capability;
    private final CapabilityDataType<TYPE> dataType;


    private CapabilityType(Capability<CAPABILITY> capability, CapabilityDataType<TYPE> dataType) {
        this.capability = capability;
        this.dataType = dataType;
    }

    public static <T, V> CapabilityType<T, V> of(Capability<T> capability, CapabilityDataType<V> dataType) {
        return new CapabilityType<>(capability, dataType);
    }

    public Capability<CAPABILITY> getCapability() {
        return capability;
    }

    public CapabilityDataType<TYPE> getDataType() {
        return dataType;
    }
}
