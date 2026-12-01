package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKReconciler;
import com.takoy3466.manaitamtk.authority.MTKVitality;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerList.class, priority = Integer.MAX_VALUE)
public abstract class PlayerListMixin {

    /**
     * MTK装備中のプレイヤーは強制リスポーン(=別のプレイヤーオブジェクトへの差し替え)させない。
     * ただしエンドからの帰還(keepEverything=true)は死亡ではないので本来どおり通す。
     */
    @Inject(method = "respawn", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$respawn(ServerPlayer player, boolean keepEverything, CallbackInfoReturnable<ServerPlayer> cir) {
        if (!keepEverything && !MTKAuthority.isBypassing() && MTKAuthority.isProtected(player)) {
            MTKVitality.markAttacked(player);
            MTKReconciler.restore(player);
            cir.setReturnValue(player);
        }
    }
}
