package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTickList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Consumer;

@Mixin(EntityTickList.class)
public interface EntityTickListInvoker {
    @Invoker("add")
    void manaitamtk$invokeAdd(Entity entity);

    @Invoker("remove")
    void manaitamtk$invokeRemove(Entity entity);

    @Invoker("contains")
    boolean manaitamtk$invokeContains(Entity entity);

    @Invoker("forEach")
    void manaitamtk$invokeForEach(Consumer<Entity> consumer);
}
