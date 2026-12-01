package com.takoy3466.manaitamtk.client;

import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * ManaitaGodSwordの「不安定なシンギュラリティ」の見た目を決める値です。
 * <p>
 * 普段は静止(0)。約2.6秒ごとに0.4秒ほど細かく振動し、その途中の一瞬だけ色が反転します。
 * 値はアイテムモデルの overrides (manaitamtk:singularity) で、揺れ方4種 × 通常/反転 の8モデルに対応します。
 */
@OnlyIn(Dist.CLIENT)
public final class MTKSingularityVisual {
    private static final long PERIOD = 2600L;
    private static final long SHAKE = 420L;
    private static final long INVERT_START = 260L;
    private static final long INVERT_END = 120L;
    private static final long FRAME = 40L;

    private MTKSingularityVisual() {
    }

    public static float phase(int seed) {
        // 持っている個体ごとに少しタイミングをずらす
        long time = Util.getMillis() + (seed * 397L & 0x3FFL);
        long local = time % PERIOD;
        if (local < PERIOD - SHAKE) {
            return 0f;
        }
        int frame = (int) ((time / FRAME) % 4L);
        boolean inverted = local >= PERIOD - INVERT_START && local < PERIOD - INVERT_END;
        int index = frame + 1 + (inverted ? 4 : 0);
        return index / 10f + 0.001f;
    }
}
