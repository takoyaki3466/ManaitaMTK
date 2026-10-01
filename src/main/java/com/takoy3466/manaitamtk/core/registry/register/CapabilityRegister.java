package com.takoy3466.manaitamtk.core.registry.register;

import com.takoy3466.manaitamtk.capability.api.CapabilityDataType;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.MTKCapabilityList;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class CapabilityRegister {

    public static <T, U> CapabilityType<T, U> register(CapabilityToken<T> token, CapabilityDataType<U> dataType) {
        CapabilityType<T, U> capabilityType = CapabilityType.of(CapabilityManager.get(token), dataType);
        MTKCapabilityList.CAPABILITIES.add(capabilityType);
        return capabilityType;
    }
}
