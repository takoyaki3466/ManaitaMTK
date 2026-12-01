package com.takoy3466.manaitamtk.authority;

import net.minecraft.world.entity.Entity;

/**
 * 生死に関わる値を「見る」ときに必ず通す関数です。
 * <p>
 * Mixin(メソッドの中身)と、第2段階のバイトコード書き換え(全クラスの呼び出し側)の両方から呼ばれます。
 * 呼び出し側でも判定を挟むので、他Modが getHealth などの中身を書き換えても、最終的な値はここで決まります。
 * <p>
 * 注意: 第2段階の書き換え対象のため、メソッド名と引数の型(ディスクリプタ)を変えないでください。
 * このクラスからは getHealth などフック対象のメソッドを呼ばないでください(無限再帰になります)。
 */
public final class MTKHooks {
    private MTKHooks() {
    }

    /** LivingEntity#getHealth */
    public static float health(float value, Object entity) {
        int flags = MTKAuthority.flags(entity);
        if (flags == 0 || MTKAuthority.isProbing()) {
            return value;
        }
        if ((flags & IMTKEntity.FLAG_CONDEMNED) != 0) {
            return 0f;
        }
        if (MTKAuthority.isEffectivelyProtected(flags)) {
            if (value > 0f && Float.isFinite(value)) {
                return value;
            }
            float guard = ((IMTKEntity) entity).manaitamtk$getGuardHealth();
            return guard > 0f && Float.isFinite(guard) ? guard : 1f;
        }
        return value;
    }

    /** LivingEntity#getMaxHealth (最大HPを0にする攻撃への対策) */
    public static float maxHealth(float value, Object entity) {
        if (MTKAuthority.isProtected(entity) && !MTKAuthority.isProbing() && !(value > 0f && Float.isFinite(value))) {
            return 20f;
        }
        return value;
    }

    /** LivingEntity#isDeadOrDying */
    public static boolean deadOrDying(boolean value, Object entity) {
        int flags = MTKAuthority.flags(entity);
        if (flags == 0 || MTKAuthority.isProbing()) {
            return value;
        }
        if ((flags & IMTKEntity.FLAG_CONDEMNED) != 0) {
            return true;
        }
        if (MTKAuthority.isEffectivelyProtected(flags)) {
            return false;
        }
        return value;
    }

    /** Entity#isAlive */
    public static boolean alive(boolean value, Object entity) {
        int flags = MTKAuthority.flags(entity);
        if (flags == 0 || MTKAuthority.isProbing()) {
            return value;
        }
        if ((flags & IMTKEntity.FLAG_CONDEMNED) != 0) {
            return false;
        }
        if (MTKAuthority.isEffectivelyProtected(flags) && !isLegitimatelyUnloaded(entity)) {
            return true;
        }
        return value;
    }

    /** Entity#isRemoved */
    public static boolean removed(boolean value, Object entity) {
        int flags = MTKAuthority.flags(entity);
        if (flags == 0 || MTKAuthority.isProbing()) {
            return value;
        }
        if ((flags & IMTKEntity.FLAG_PURGED) != 0) {
            return true;
        }
        if (MTKAuthority.isEffectivelyProtected(flags) && !isLegitimatelyUnloaded(entity)) {
            return false;
        }
        return value;
    }

    /** Entity#getRemovalReason */
    public static Entity.RemovalReason removalReason(Entity.RemovalReason value, Object entity) {
        int flags = MTKAuthority.flags(entity);
        if (flags == 0 || MTKAuthority.isProbing()) {
            return value;
        }
        if ((flags & IMTKEntity.FLAG_PURGED) != 0) {
            return value == null ? Entity.RemovalReason.KILLED : value;
        }
        if (MTKAuthority.isEffectivelyProtected(flags) && value != null && value.shouldDestroy()) {
            return null;
        }
        return value;
    }

    /**
     * チャンクのアンロード・ログアウト・次元移動など、破棄を伴わない正規の除去中か。
     * これは邪魔しない(邪魔するとワールドの保存や移動が壊れる)。
     */
    private static boolean isLegitimatelyUnloaded(Object entity) {
        Entity.RemovalReason raw = ((IMTKEntity) entity).manaitamtk$getRawRemovalReason();
        return raw != null && !raw.shouldDestroy();
    }
}
