package com.takoy3466.manaitamtk.capability.api;

import net.minecraftforge.common.capabilities.Capability;

public interface IHasSelfType<T> {

    Capability<T> getSelfType();
}
