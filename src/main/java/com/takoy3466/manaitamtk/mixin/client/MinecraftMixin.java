package com.takoy3466.manaitamtk.mixin.client;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = Integer.MAX_VALUE)
public abstract class MinecraftMixin {
    @Shadow
    @Nullable
    public LocalPlayer player;

    /** MTK装備中は死亡画面を開かせない(ManaitaGodSwordで宣告された場合は開く) */
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$setScreen(@Nullable Screen screen, CallbackInfo ci) {
        if (screen instanceof DeathScreen && this.player != null && MTKAuthority.isProtected(this.player)) {
            ci.cancel();
        }
    }
}
