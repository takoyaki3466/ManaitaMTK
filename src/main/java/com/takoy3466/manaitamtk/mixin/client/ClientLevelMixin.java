package com.takoy3466.manaitamtk.mixin.client;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.client.MTKTimeStopEffect;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientLevel.class, priority = Integer.MAX_VALUE)
public abstract class ClientLevelMixin {

    /**
     * ・時間停止の演出中は、周囲のエンティティをクライアントでも止める(見た目のずれを防ぐ)
     * ・即死宣告された個体は、クライアントでも倒れる演出だけを進める
     */
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$tickNonPassenger(Entity entity, CallbackInfo ci) {
        if (MTKTimeStopEffect.shouldFreeze(entity)) {
            ci.cancel();
            return;
        }
        if (!(entity instanceof LivingEntity living) || entity instanceof Player || !MTKAuthority.isCondemned(entity)) {
            return;
        }
        living.setOldPosAndRot();
        living.tickCount++;
        living.yHeadRotO = living.yHeadRot;
        living.yBodyRotO = living.yBodyRot;
        if (living.deathTime < 20) {
            living.deathTime++;
        }
        living.hurtTime = 0;
        ci.cancel();
    }
}
