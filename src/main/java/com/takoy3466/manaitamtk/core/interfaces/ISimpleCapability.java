package com.takoy3466.manaitamtk.core.interfaces;

import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
import com.takoy3466.manaitamtk.capability.api.IHasSelfType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ISimpleCapability<CAP extends AbstractCapability<?>> extends IHasCapability {

    @NotNull
    default ICapabilityProvider initCapability(ItemStack stack, Capability<CAP> capabilityType, CAP initialize) {
        return new ICapabilityProvider() {
            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                deserializeCapability(stack, initialize);

                if (cap == capabilityType) {
                    LazyOptional.of(() -> initialize).cast();
                }

                return LazyOptional.empty();
            }
        };
    }

    @NotNull
    default <U extends AbstractCapability<?> & IHasSelfType<?>> ICapabilityProvider initCapability(ItemStack stack, U initialize) {
        return new ICapabilityProvider() {
            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                deserializeCapability(stack, initialize);

                if (cap == initialize.getSelfType()) {
                    LazyOptional.of(() -> initialize).cast();
                }

                return LazyOptional.empty();
            }
        };
    }
}
