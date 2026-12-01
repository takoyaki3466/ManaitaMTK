package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntitySectionStorage.class)
public interface EntitySectionStorageInvoker {
    @Invoker("getSection")
    EntitySection<?> manaitamtk$invokeGetSection(long sectionKey);
}
