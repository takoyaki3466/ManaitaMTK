package com.takoy3466.manaitamtk.client;

import com.takoy3466.manaitamtk.authority.IMTKEntity;
import net.minecraft.client.Minecraft;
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
}
