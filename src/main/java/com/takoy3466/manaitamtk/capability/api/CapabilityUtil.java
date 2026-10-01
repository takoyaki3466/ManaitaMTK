package com.takoy3466.manaitamtk.capability.api;

import com.takoy3466.manaitamtk.core.CapabilityType;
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

    @NotNull
    public static <T> T get(ItemStack stack, CapabilityType<T, ?> capability) {
        return get(stack, capability.getCapability());
    }

    public static <T> boolean isPresent(ItemStack stack, Capability<T> capability) {
        return !stack.isEmpty() && stack.getCapability(capability).isPresent();
    }

    public static <T> boolean isPresent(ItemStack stack, CapabilityType<T, ?> capability) {
        return !stack.isEmpty() && stack.getCapability(capability.getCapability()).isPresent();
    }

    public static <TYPE, CAP extends AbstractCapability<TYPE>> TYPE getValue(ItemStack stack, CapabilityType<CAP, TYPE> capabilityType) {
        return getValue(stack, capabilityType.getCapability(), capabilityType.getDataType().getDefaultValue());
    }

    public static <TYPE, CAP extends AbstractCapability<TYPE>> TYPE getValue(ItemStack stack, Capability<CAP> capability, TYPE type) {
        if (!isPresent(stack, capability)) {
            return type;
        }

        return get(stack, capability).getData();
    }
}
