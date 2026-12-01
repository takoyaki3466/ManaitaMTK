package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKVitality;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ServerPlayer.class, priority = Integer.MAX_VALUE)
public abstract class ServerPlayerMixin {

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$die(DamageSource source, CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this)) {
            MTKVitality.markAttacked((ServerPlayer) (Object) this);
            ci.cancel();
        }
    }

    /** MTK装備中はスペクテイターにされない(装備を外せば変更できる) */
    @Inject(method = "setGameMode", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$setGameMode(GameType type, CallbackInfoReturnable<Boolean> cir) {
        if (type == GameType.SPECTATOR && !MTKAuthority.isBypassing() && MTKAuthority.isProtected(this)) {
            cir.setReturnValue(false);
        }
    }
}
