package com.takoy3466.manaitamtk.client;

import com.takoy3466.manaitamtk.authority.IMTKEntity;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityAccessor;
import com.takoy3466.manaitamtk.mixin.authority.accessor.LivingEntityAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class MTKClientPacketHandler {
    private MTKClientPacketHandler() {
    }

    public static void handleEntityState(int entityId, int flags) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity entity = minecraft.level.getEntity(entityId);
        if (entity instanceof IMTKEntity state) {
            // 不死フラグはクライアント側で装備から計算した値を残す
            int keep = state.manaitamtk$getFlags() & IMTKEntity.FLAG_PROTECTED;
            state.manaitamtk$setFlags(keep | (flags & ~IMTKEntity.FLAG_PROTECTED));
        }
    }

    /**
     * 本人のクライアントから死亡状態を取り除きます(PacketSelfRevive)。
     * 他Modにクライアントの世界から外されていた場合は戻します。
     */
    public static void handleSelfRevive(float health) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return;
        }
        MTKAuthority.bypass(() -> {
            ((EntityAccessor) (Object) player).manaitamtk$setRemovalReason(null);
            ((LivingEntityAccessor) (Object) player).manaitamtk$setDead(false);
            player.deathTime = 0;
            if (health > 0f && Float.isFinite(health)) {
                player.setHealth(health);
            }
            if (minecraft.level.getEntity(player.getId()) != player) {
                minecraft.level.addPlayer(player.getId(), player);
            }
        });
        if (minecraft.screen instanceof DeathScreen) {
            minecraft.setScreen(null);
        }
    }
}
