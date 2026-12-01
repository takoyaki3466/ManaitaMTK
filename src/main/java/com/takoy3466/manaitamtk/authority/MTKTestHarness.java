package com.takoy3466.manaitamtk.authority;

import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * エンティティのtickを一定時間止める仕組みです。
 * ManaitaGodSwordの時間停止と、攻撃手口テスターの「tickを止める」攻撃の再現に使います。
 * MTK装備で守られている個体は、自己修復ループが強制的にtickするので止まりません。
 */
public final class MTKTestHarness {
    private static final Map<Entity, Long> FROZEN_UNTIL = new WeakHashMap<>();

    private MTKTestHarness() {
    }

    public static void freezeTicks(Entity entity, long untilGameTime) {
        synchronized (FROZEN_UNTIL) {
            FROZEN_UNTIL.put(entity, untilGameTime);
        }
    }

    public static boolean isTickFrozen(Entity entity) {
        if (FROZEN_UNTIL.isEmpty()) {
            return false;
        }
        synchronized (FROZEN_UNTIL) {
            Long until = FROZEN_UNTIL.get(entity);
            if (until == null) {
                return false;
            }
            if (entity.level().getGameTime() >= until) {
                FROZEN_UNTIL.remove(entity);
                return false;
            }
            return true;
        }
    }
}
