package com.takoy3466.manaitamtk.core;

import com.takoy3466.manaitamtk.capability.api.CapabilityDataType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.Nullable;

public class CapabilityType<CAPABILITY, TYPE> {
    private final Class<CAPABILITY> capabilityClass;
    private final Capability<CAPABILITY> capability;
    @Nullable
    private final CapabilityDataType<TYPE> dataType;
    private final ResourceLocation id;

    private CapabilityType(Class<CAPABILITY> capabilityClass, Capability<CAPABILITY> capability, @Nullable CapabilityDataType<TYPE> dataType, ResourceLocation id) {
        this.capabilityClass = capabilityClass;
        this.capability = capability;
        this.dataType = dataType;
        this.id = id;
    }

    public static <T, V> CapabilityType<T, V> of(Class<T> capabilityClass, Capability<T> capability, @Nullable CapabilityDataType<V> dataType, ResourceLocation id) {
        return new CapabilityType<>(capabilityClass, capability, dataType, id);
    }

    public Class<CAPABILITY> getCapabilityClass() {
        return capabilityClass;
    }

    public Capability<CAPABILITY> getCapability() {
        return capability;
    }

    /**
     * 単一の値を持たないCapability(携帯かまど等)では null です。
     */
    @Nullable
    public CapabilityDataType<TYPE> getDataType() {
        return dataType;
    }

    public ResourceLocation getId() {
        return id;
    }

    @Override
    public String toString() {
        return "CapabilityType[" + id + "]";
    }
}
