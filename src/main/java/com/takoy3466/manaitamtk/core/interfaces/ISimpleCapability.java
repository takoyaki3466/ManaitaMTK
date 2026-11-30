package com.takoy3466.manaitamtk.core.interfaces;

import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.core.CapabilityType;
import net.minecraft.world.item.ItemStack;

/**
 * 1つのNBT窓口Capabilityを持つアイテム用のインターフェースです。
 * initCapabilities では CapabilityProviders.of(new XxxCapability(stack)) を返してください。
 */
public interface ISimpleCapability<CAP extends AbstractCapability<T>, T> {

    CapabilityType<CAP, T> getCapabilityType();

    default T getCapabilityValue(ItemStack stack) {
        return CapabilityUtil.getValue(stack, getCapabilityType());
    }
}
