package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityLookup.class)
public interface EntityLookupInvoker {
    @Invoker("add")
    void manaitamtk$invokeAdd(EntityAccess entity);

    @Invoker("remove")
    void manaitamtk$invokeRemove(EntityAccess entity);

    @Invoker("getEntity")
    EntityAccess manaitamtk$invokeGetEntity(int id);
}
