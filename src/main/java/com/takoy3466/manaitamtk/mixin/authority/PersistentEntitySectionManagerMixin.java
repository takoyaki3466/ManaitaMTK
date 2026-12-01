package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.IMTKEntity;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKReplacementGuard;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 即死させた個体を、新規追加・チャンク読み込みのどちらの経路でもワールドに戻させません。
 * また、守られた個体の「置き換え」で生まれた個体の追加を拒否します(MTKReplacementGuard)。
 */
@Mixin(value = PersistentEntitySectionManager.class, priority = Integer.MAX_VALUE)
public abstract class PersistentEntitySectionManagerMixin {

    @Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$addEntity(EntityAccess access, boolean worldGenSpawned, CallbackInfoReturnable<Boolean> cir) {
        if (access instanceof Entity entity && (MTKAuthority.isBlockedFromWorld(entity) || MTKReplacementGuard.shouldReject(entity))) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("RETURN"))
    private void manaitamtk$afterAddEntity(EntityAccess access, boolean worldGenSpawned, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && access instanceof Entity entity) {
            ((IMTKEntity) entity).manaitamtk$setWasInWorld(true);
            MTKReplacementGuard.recordAdded(entity);
        }
    }
}
