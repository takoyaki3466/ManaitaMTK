package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** MTK装備中はインベントリを一括で消されない */
@Mixin(value = Inventory.class, priority = Integer.MAX_VALUE)
public abstract class InventoryMixin {
    @Shadow
    @Final
    public Player player;

    @Inject(method = "clearContent", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$clearContent(CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this.player)) {
            ci.cancel();
        }
    }

    @Inject(method = "dropAll", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$dropAll(CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this.player)) {
            ci.cancel();
        }
    }
}
