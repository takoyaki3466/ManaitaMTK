package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SynchedEntityData.DataItem.class)
public interface DataItemAccessor {
    @Invoker("setValue")
    void manaitamtk$invokeSetValue(Object value);

    @Invoker("setDirty")
    void manaitamtk$invokeSetDirty(boolean dirty);
}
