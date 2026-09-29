package com.takoy3466.manaitamtk.capability.api;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

import java.util.Objects;

public abstract class AbstractCapability<T> implements INBTSerializable<CompoundTag> {
    protected T data;
    protected final String tagName;

    public AbstractCapability(T data, String tagName) {
        this.data = data;
        this.tagName = tagName;
    }

    public String getTagName() {
        return tagName;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        return put(tag);
    }

    public abstract CompoundTag put(CompoundTag tag);

    @Override
    public void deserializeNBT(CompoundTag nbt) {
       set(nbt);
    }

    public abstract void set(CompoundTag tag);

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof AbstractCapability<?> that)) return false;
        return Objects.equals(getData(), that.getData());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getData());
    }
}
