package com.takoy3466.manaitamtk.entity;

import com.takoy3466.manaitamtk.init.EntitiesInit;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * ManaitaGodSwordの虹色の雷。見た目と音だけで、火や被害は出しません(即死はMTKExecutorが行う)。
 * 時間停止の白黒演出の最中でも色を保ったまま描画されます(MTKBoltCompositor)。
 */
public class MTKRainbowLightning extends LightningBolt {

    public MTKRainbowLightning(EntityType<? extends LightningBolt> type, Level level) {
        super(type, level);
        this.setVisualOnly(true);
    }

    public static void strike(ServerLevel level, Vec3 position) {
        MTKRainbowLightning bolt = EntitiesInit.RAINBOW_LIGHTNING.get().create(level);
        if (bolt == null) {
            return;
        }
        bolt.moveTo(position);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }
}
