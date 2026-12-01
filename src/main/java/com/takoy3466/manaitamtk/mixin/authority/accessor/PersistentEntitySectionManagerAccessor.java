package com.takoy3466.manaitamtk.mixin.authority.accessor;

import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;
import java.util.UUID;

@Mixin(PersistentEntitySectionManager.class)
public interface PersistentEntitySectionManagerAccessor {
    @Accessor("visibleEntityStorage")
    EntityLookup<?> manaitamtk$getVisibleEntityStorage();

    @Accessor("sectionStorage")
    EntitySectionStorage<?> manaitamtk$getSectionStorage();

    @Accessor("knownUuids")
    Set<UUID> manaitamtk$getKnownUuids();
}
