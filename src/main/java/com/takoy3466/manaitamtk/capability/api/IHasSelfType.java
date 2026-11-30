package com.takoy3466.manaitamtk.capability.api;

import net.minecraftforge.common.capabilities.Capability;

public interface IHasSelfType<T> {

    /**
     * このCapability自身の種類を返します。Providerでの照合に使います。
     */
    Capability<T> getSelfType();
}
