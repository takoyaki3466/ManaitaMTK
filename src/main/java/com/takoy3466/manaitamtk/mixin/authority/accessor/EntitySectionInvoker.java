package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntitySection.class)
public interface EntitySectionInvoker {
    @Invoker("remove")
    boolean manaitamtk$invokeRemove(EntityAccess entity);
}
