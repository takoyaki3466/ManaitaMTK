package com.takoy3466.manaitamtk.capability.api;

import com.takoy3466.manaitamtk.capability.FlyCapability;
import com.takoy3466.manaitamtk.core.mtkTier.MTKTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public final class CapabilityDataTypes {

    private CapabilityDataTypes() {
    }

    public static final CapabilityDataType<Integer> INT = new CapabilityDataType<>(1, CompoundTag::putInt, CompoundTag::getInt, FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    public static final CapabilityDataType<Boolean> BOOLEAN = new CapabilityDataType<>(false, CompoundTag::putBoolean, CompoundTag::getBoolean, FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    public static final CapabilityDataType<Float> FLOAT = new CapabilityDataType<>(0f, CompoundTag::putFloat, CompoundTag::getFloat, FriendlyByteBuf::writeFloat, FriendlyByteBuf::readFloat);

    public static final CapabilityDataType<MTKTier> MTK_TIER = new CapabilityDataType<>(MTKTier.DEFAULT, (tag, key, value) -> {
        CompoundTag tierTag = new CompoundTag();
        tierTag.putInt("multiple", value.getMultiple());
        if (value.getName() != null) {
            tierTag.putString("name", value.getName());
        }
        tag.put(key, tierTag);
    }, (tag, key) -> {
        CompoundTag tierTag = tag.getCompound(key);
        return MTKTier.create(tierTag.getInt("multiple"), tierTag.contains("name") ? tierTag.getString("name") : null);
    }, (buf, value) -> {
        buf.writeVarInt(value.getMultiple());
        buf.writeNullable(value.getName(), FriendlyByteBuf::writeUtf);
    }, buf -> MTKTier.create(buf.readVarInt(), buf.readNullable(FriendlyByteBuf::readUtf)));

    public static final CapabilityDataType<FlyCapability.FlySpeed> FLY_SPEED = ofEnum(FlyCapability.FlySpeed.class, FlyCapability.FlySpeed.DEFAULT);

    /**
     * enumをname()で保存するデータ型を作ります。未知の名前が保存されていた場合はdefaultValueを返します。
     */
    public static <E extends Enum<E>> CapabilityDataType<E> ofEnum(Class<E> clazz, E defaultValue) {
        return new CapabilityDataType<>(defaultValue, (tag, key, value) -> tag.putString(key, value.name()), (tag, key) -> {
            try {
                return Enum.valueOf(clazz, tag.getString(key));
            } catch (IllegalArgumentException e) {
                return defaultValue;
            }
        }, FriendlyByteBuf::writeEnum, buf -> buf.readEnum(clazz));
    }
}
