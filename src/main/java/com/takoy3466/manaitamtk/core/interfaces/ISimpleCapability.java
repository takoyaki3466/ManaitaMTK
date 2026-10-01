package com.takoy3466.manaitamtk.core.interfaces;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.core.CapabilityType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ISimpleCapability<CAP extends AbstractCapability<T>, T> extends IHasCapability {

    CapabilityType<CAP, T> getCapabilityType();

    @NotNull
    default <U extends AbstractCapability<?> & IHasSelfType<?>> ICapabilityProvider initCapability(ItemStack stack, U initialize) {
        return new ICapabilityProvider() {
            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                deserializeCapability(stack, initialize);

                if (cap == initialize.getSelfType()) {
                    return LazyOptional.of(() -> initialize).cast();
                }

                return LazyOptional.empty();
            }
        };
    }

    default T getCapabilityValue(ItemStack stack) {
        return CapabilityUtil.getValue(stack, getCapabilityType());
    }
}
