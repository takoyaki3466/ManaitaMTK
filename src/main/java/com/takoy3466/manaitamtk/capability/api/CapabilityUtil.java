package com.takoy3466.manaitamtk.capability.api;

import com.takoy3466.manaitamtk.core.CapabilityType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class CapabilityUtil {

    private CapabilityUtil() {
    }

    @NotNull
    public static <T> T get(ItemStack stack, Capability<T> capability) {
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot get capability from an empty ItemStack.");
        }

        return stack.getCapability(capability).resolve().orElseThrow(() -> new IllegalStateException("Capability " + capability.getName() + " is not attached to ItemStack: " + stack));
    }

    @NotNull
    public static <T> T get(ItemStack stack, CapabilityType<T, ?> capability) {
        return get(stack, capability.getCapability());
    }

    public static <T> Optional<T> getOptional(ItemStack stack, Capability<T> capability) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return stack.getCapability(capability).resolve();
    }

    public static <T> Optional<T> getOptional(ItemStack stack, CapabilityType<T, ?> capability) {
        return getOptional(stack, capability.getCapability());
    }

    public static <T> boolean isPresent(ItemStack stack, Capability<T> capability) {
        return !stack.isEmpty() && stack.getCapability(capability).isPresent();
    }

    public static <T> boolean isPresent(ItemStack stack, CapabilityType<T, ?> capability) {
        return isPresent(stack, capability.getCapability());
    }

    /**
     * Capabilityの値を取得します。Capabilityが無い場合はデータ型のデフォルト値を返します。
     */
    @Nullable
    public static <TYPE, CAP extends AbstractCapability<TYPE>> TYPE getValue(ItemStack stack, CapabilityType<CAP, TYPE> capabilityType) {
        CapabilityDataType<TYPE> dataType = capabilityType.getDataType();
        return getValue(stack, capabilityType.getCapability(), dataType == null ? null : dataType.getDefaultValue());
    }

    public static <TYPE, CAP extends AbstractCapability<TYPE>> TYPE getValue(ItemStack stack, Capability<CAP> capability, TYPE fallback) {
        return getOptional(stack, capability).map(AbstractCapability::getData).orElse(fallback);
    }

    /**
     * Capabilityの値を書き込みます。Capabilityが無ければ何もせず false を返します。
     */
    public static <TYPE, CAP extends AbstractCapability<TYPE>> boolean setValue(ItemStack stack, CapabilityType<CAP, TYPE> capabilityType, TYPE value) {
        Optional<CAP> capability = getOptional(stack, capabilityType);
        capability.ifPresent(cap -> cap.setData(value));
        return capability.isPresent();
    }
}
