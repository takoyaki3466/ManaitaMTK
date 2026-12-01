package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKReconciler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerLevel.class, priority = Integer.MAX_VALUE)
public abstract class ServerLevelMixin {

    /**
     * 即死宣告された個体は本来のtickを実行させず、死亡演出だけを進めます。
     * (相手のtick内にある「回復」「復活」処理を一切動かさない)
     */
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$tickNonPassenger(Entity entity, CallbackInfo ci) {
        if (MTKReconciler.interceptEntityTick((ServerLevel) (Object) this, entity)) {
            ci.cancel();
        }
    }
}
