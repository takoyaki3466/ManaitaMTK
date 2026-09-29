package com.takoy3466.manaitamtk.capability.api;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public final class CapabilityUtil {

    private CapabilityUtil() {
    }

    @NotNull
    public static <T> T get(ItemStack stack, Capability<T> capability) {
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot get capability from an empty ItemStack.");
        }

        return stack.getCapability(capability).resolve().orElseThrow(() -> new IllegalStateException("Capability " + capability + " is not attached to ItemStack: " + stack));
    }

    public static <T> boolean isPresent(ItemStack stack, Capability<T> capability) {
        return stack.isEmpty() || stack.getCapability(capability).isPresent();
    }
}
