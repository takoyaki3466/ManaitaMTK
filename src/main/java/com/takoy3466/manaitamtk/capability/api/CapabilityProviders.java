package com.takoy3466.manaitamtk.capability.api;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Item#initCapabilities で返す ICapabilityProvider を作るヘルパー。
 */
public final class CapabilityProviders {

    private CapabilityProviders() {
    }

    /**
     * 複数のCapabilityをまとめて提供します。LazyOptionalは一度だけ作って使い回します。
     * <pre>
     * return CapabilityProviders.of(new FlyCapability(stack), new InvincibleCapability(stack));
     * </pre>
     */
    public static ICapabilityProvider of(IHasSelfType<?>... capabilities) {
        Map<Capability<?>, LazyOptional<?>> map = new IdentityHashMap<>();
        for (IHasSelfType<?> capability : capabilities) {
            map.put(capability.getSelfType(), LazyOptional.of(() -> capability));
        }

        return new ICapabilityProvider() {
            @Override
            public @NotNull <X> LazyOptional<X> getCapability(@NotNull Capability<X> cap, @Nullable Direction side) {
                LazyOptional<?> lazyOptional = map.get(cap);
                return lazyOptional == null ? LazyOptional.empty() : lazyOptional.cast();
            }
        };
    }

    /**
     * NBT窓口方式に向かない大きな状態(インベントリ等)を持つCapability用です。
     * Forgeの ForgeCaps に保存されるため、ワールド保存とスタックのコピーには対応しますが、クライアントへは同期されません。
     * (メニューを開いている間はコンテナのスロット/データ同期で表示できます)
     */
    public static <C extends INBTSerializable<CompoundTag> & IHasSelfType<?>> ICapabilitySerializable<CompoundTag> serializable(C instance) {
        LazyOptional<C> lazyOptional = LazyOptional.of(() -> instance);

        return new ICapabilitySerializable<>() {
            @Override
            public @NotNull <X> LazyOptional<X> getCapability(@NotNull Capability<X> cap, @Nullable Direction side) {
                return cap == instance.getSelfType() ? lazyOptional.cast() : LazyOptional.empty();
            }

            @Override
            public CompoundTag serializeNBT() {
                return instance.serializeNBT();
            }

            @Override
            public void deserializeNBT(CompoundTag nbt) {
                instance.deserializeNBT(nbt);
            }
        };
    }
}
