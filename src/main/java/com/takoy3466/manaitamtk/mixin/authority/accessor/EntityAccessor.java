package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("removalReason")
    void manaitamtk$setRemovalReason(Entity.RemovalReason reason);

    @Accessor("levelCallback")
    EntityInLevelCallback manaitamtk$getLevelCallback();

    @Invoker("setRemoved")
    void manaitamtk$invokeSetRemoved(Entity.RemovalReason reason);
}
