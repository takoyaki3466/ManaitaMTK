package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerChunkCache.class)
public interface ServerChunkCacheInvoker {
    @Invoker("removeEntity")
    void manaitamtk$invokeRemoveEntity(Entity entity);
}
