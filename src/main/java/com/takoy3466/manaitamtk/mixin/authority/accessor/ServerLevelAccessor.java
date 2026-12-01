package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerLevel.class)
public interface ServerLevelAccessor {
    @Accessor("entityTickList")
    EntityTickList manaitamtk$getEntityTickList();

    @Accessor("entityManager")
    PersistentEntitySectionManager<Entity> manaitamtk$getEntityManager();

    @Invoker("tickNonPassenger")
    void manaitamtk$invokeTickNonPassenger(Entity entity);

    @Invoker("isPositionEntityTicking")
    boolean manaitamtk$invokeIsPositionEntityTicking(BlockPos pos);
}
