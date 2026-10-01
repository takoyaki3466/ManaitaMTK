package com.takoy3466.manaitamtk.core.interfaces;

import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
import com.takoy3466.manaitamtk.core.helper.MTKItemCapabilityHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullConsumer;
import net.minecraftforge.common.util.NonNullLazy;
import org.jetbrains.annotations.NotNull;

public interface IHasCapability {

    @SuppressWarnings("unchecked")
    default <T extends AbstractCapability<?>> boolean deserializeCapability(@NotNull ItemStack stack, @NotNull T... capabilities) {
        return deserializeCapability(stack.getOrCreateTag(), capabilities);
    }

    default <T extends AbstractCapability<?>> boolean deserializeCapability(@NotNull ItemStack stack, @NotNull T capability) {
        return deserializeCapability(stack.getOrCreateTag(), capability);
    }

    @SuppressWarnings("unchecked")
    default <T extends AbstractCapability<?>> boolean deserializeCapability(@NotNull CompoundTag tag, @NotNull T... capabilities) {
        boolean isAllDeserialize = true;

        for (T capability : capabilities) {
            if (!deserializeCapability(tag, capability)) {
                isAllDeserialize = false;
                break;
            }
        }

        return isAllDeserialize;
    }

    default <T extends AbstractCapability<?>> boolean deserializeCapability(@NotNull CompoundTag tag, @NotNull T capability) {
        if (!tag.contains(capability.getTagName())) {
            return false;
        }

        capability.deserializeNBT(tag);
        return true;
    }

    default <T, X> LazyOptional<X> getLazy(T cap) {
        return LazyOptional.of(() -> cap).cast();
    }
}
