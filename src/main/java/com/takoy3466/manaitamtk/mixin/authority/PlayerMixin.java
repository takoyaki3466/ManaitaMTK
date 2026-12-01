package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKExecutor;
import com.takoy3466.manaitamtk.item.ManaitaGodSword;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Player.class, priority = Integer.MAX_VALUE)
public abstract class PlayerMixin {

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$die(DamageSource source, CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this)) {
            ci.cancel();
        }
    }

    /**
     * ManaitaGodSwordの攻撃は、攻撃イベント(他Modがキャンセルできる)より前にここで執行します。
     */
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$attack(Entity target, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.level().isClientSide() || !(self.getMainHandItem().getItem() instanceof ManaitaGodSword)) {
            return;
        }
        if (MTKExecutor.execute(self, target)) {
            ci.cancel();
        }
    }
}
