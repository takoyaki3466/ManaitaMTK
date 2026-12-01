package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("DATA_HEALTH_ID")
    static EntityDataAccessor<Float> manaitamtk$getDataHealthId() {
        throw new AssertionError();
    }

    @Accessor("dead")
    boolean manaitamtk$isDead();

    @Accessor("dead")
    void manaitamtk$setDead(boolean dead);
}
