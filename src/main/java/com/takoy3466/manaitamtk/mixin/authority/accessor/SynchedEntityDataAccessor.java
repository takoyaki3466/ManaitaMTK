package com.takoy3466.manaitamtk.mixin.authority.accessor;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SynchedEntityData.class)
public interface SynchedEntityDataAccessor {
    @Invoker("getItem")
    <T> SynchedEntityData.DataItem<T> manaitamtk$invokeGetItem(EntityDataAccessor<T> key);

    @Accessor("isDirty")
    void manaitamtk$setIsDirty(boolean dirty);

    @Accessor("itemsById")
    Int2ObjectMap<SynchedEntityData.DataItem<?>> manaitamtk$getItemsById();
}
