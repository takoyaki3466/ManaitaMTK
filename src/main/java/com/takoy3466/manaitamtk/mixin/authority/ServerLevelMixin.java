package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKReconciler;
import com.takoy3466.manaitamtk.authority.MTKVitality;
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
    /**
     * 不死の個体について「死んだ」演出(死亡=3 / 消滅の煙=60)をクライアントへ送らせない。
     * クライアントは受け取ると自分の側の写しを死亡状態にしてしまい、サーバーと食い違うため。
     */
    @Inject(method = "broadcastEntityEvent", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$broadcastEntityEvent(Entity entity, byte event, CallbackInfo ci) {
        if ((event == 3 || event == 60) && !MTKAuthority.isBypassing() && MTKAuthority.isProtected(entity)) {
            MTKVitality.markAttacked(entity);
            ci.cancel();
        }
    }

    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$tickNonPassenger(Entity entity, CallbackInfo ci) {
        if (MTKReconciler.interceptEntityTick((ServerLevel) (Object) this, entity)) {
            ci.cancel();
        }
    }
}
