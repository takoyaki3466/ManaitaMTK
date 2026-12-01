package com.takoy3466.manaitamtk.authority;

import com.takoy3466.manaitamtk.mixin.authority.accessor.DataItemAccessor;
import com.takoy3466.manaitamtk.mixin.authority.accessor.LivingEntityAccessor;
import com.takoy3466.manaitamtk.mixin.authority.accessor.SynchedEntityDataAccessor;
import com.takoy3466.manaitamtk.network.MTKNetwork;
import com.takoy3466.manaitamtk.network.PacketEntityMTKState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/**
 * 不死と即死の判定をまとめたクラスです。
 * <p>
 * 優先順位: 即死の宣告(CONDEMNED) ＞ 不死(PROTECTED)。
 * つまり ManaitaGodSword ＞ MTK装備 ＞ 既存のまな板の剣 です。
 */
public final class MTKAuthority {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ThreadLocal<int[]> BYPASS = ThreadLocal.withInitial(() -> new int[1]);
    private static final ThreadLocal<int[]> PROBE = ThreadLocal.withInitial(() -> new int[1]);

    private MTKAuthority() {
    }

    // ---------------------------------------------------------------- バイパス(自分自身の書き換えは守りを通さない)

    public static boolean isBypassing() {
        return BYPASS.get()[0] > 0;
    }

    public static void bypass(Runnable runnable) {
        int[] depth = BYPASS.get();
        depth[0]++;
        try {
            runnable.run();
        } finally {
            depth[0]--;
        }
    }

    // ---------------------------------------------------------------- 素の観測(自分の守りを外して、他Modも含めた本来の判定を見る)

    public static boolean isProbing() {
        return PROBE.get()[0] > 0;
    }

    /**
     * この中では、生死を「見る」ときの自分の守り(isAlive / getHealth などの上書き)を通しません。
     * 他Modが独自に「死んだ」と判定していないかを調べるために使います。
     */
    public static boolean probe(java.util.function.BooleanSupplier supplier) {
        int[] depth = PROBE.get();
        depth[0]++;
        try {
            return supplier.getAsBoolean();
        } finally {
            depth[0]--;
        }
    }

    // ---------------------------------------------------------------- フラグ

    public static int flags(Object object) {
        return object instanceof IMTKEntity entity ? entity.manaitamtk$getFlags() : 0;
    }

    public static boolean isEffectivelyProtected(int flags) {
        return (flags & IMTKEntity.FLAG_PROTECTED) != 0 && (flags & (IMTKEntity.FLAG_CONDEMNED | IMTKEntity.FLAG_SUSPENDED)) == 0;
    }

    /** MTK装備で守られているか(即死宣告・管理者停止を考慮した最終判定) */
    public static boolean isProtected(Object object) {
        return isEffectivelyProtected(flags(object));
    }

    public static boolean isCondemned(Object object) {
        return (flags(object) & IMTKEntity.FLAG_CONDEMNED) != 0;
    }

    public static boolean isPurged(Object object) {
        return (flags(object) & IMTKEntity.FLAG_PURGED) != 0;
    }

    public static boolean isSuspended(Object object) {
        return (flags(object) & IMTKEntity.FLAG_SUSPENDED) != 0;
    }

    /**
     * フラグを変更します。即死宣告・停止の変更はクライアントにも同期します(不死は各側で装備から計算)。
     */
    public static void setFlag(Entity entity, int flag, boolean value) {
        if (!(entity instanceof IMTKEntity mtk)) {
            return;
        }
        int before = mtk.manaitamtk$getFlags();
        int after = value ? (before | flag) : (before & ~flag);
        if (before == after) {
            return;
        }
        mtk.manaitamtk$setFlags(after);

        int synced = IMTKEntity.FLAG_CONDEMNED | IMTKEntity.FLAG_SUSPENDED;
        if ((flag & synced) != 0 && !entity.level().isClientSide()) {
            syncToTracking(entity);
        }
    }

    public static void syncToTracking(Entity entity) {
        try {
            MTKNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new PacketEntityMTKState(entity.getId(), flags(entity)));
        } catch (Throwable ignored) {
            // ネットワーク未初期化などで失敗しても判定自体には影響しない
        }
    }

    // ---------------------------------------------------------------- 不死の判定(装備から)

    public static boolean wearsProtector(LivingEntity entity) {
        for (EquipmentSlot slot : ARMOR) {
            if (entity.getItemBySlot(slot).getItem() instanceof IMTKProtector) {
                return true;
            }
        }
        return false;
    }

    /**
     * 装備から不死フラグを計算し直します。サーバーでは自己修復ループの監視対象にも登録します。
     */
    public static void refreshProtection(LivingEntity entity) {
        boolean wearing = wearsProtector(entity);
        setFlag(entity, IMTKEntity.FLAG_PROTECTED, wearing);

        if (wearing && entity instanceof IMTKEntity mtk) {
            float raw = rawHealth(entity);
            if (raw > 0f && Float.isFinite(raw)) {
                mtk.manaitamtk$setGuardHealth(raw);
            }
            if (!entity.level().isClientSide()) {
                MTKReconciler.track(entity);
            }
        }
    }

    // ---------------------------------------------------------------- 生の状態(フックを通さない読み書き)

    public static EntityDataAccessor<Float> healthKey() {
        return LivingEntityAccessor.manaitamtk$getDataHealthId();
    }

    public static float rawHealth(LivingEntity entity) {
        Float value = entity.getEntityData().get(healthKey());
        return value == null ? 0f : value;
    }

    /**
     * HPの同期データを直接書き換えます(setHealth も SynchedEntityData#set も通らないので、他Modの守りに止められません)。
     */
    public static void rawSetHealth(LivingEntity entity, float value) {
        SynchedEntityData data = entity.getEntityData();
        SynchedEntityData.DataItem<Float> item = ((SynchedEntityDataAccessor) (Object) data).manaitamtk$invokeGetItem(healthKey());
        DataItemAccessor accessor = (DataItemAccessor) (Object) item;
        accessor.manaitamtk$invokeSetValue(value);
        accessor.manaitamtk$invokeSetDirty(true);
        ((SynchedEntityDataAccessor) (Object) data).manaitamtk$setIsDirty(true);
    }

    public static boolean rawDead(LivingEntity entity) {
        return ((LivingEntityAccessor) (Object) entity).manaitamtk$isDead();
    }

    public static void rawSetDead(LivingEntity entity, boolean dead) {
        ((LivingEntityAccessor) (Object) entity).manaitamtk$setDead(dead);
    }

    /**
     * 他Modの守りを無視して、この個体をワールドに出させないか。
     * プレイヤーは対象外(通常どおりリスポーンできる)。
     */
    public static boolean isBlockedFromWorld(Entity entity) {
        if (entity instanceof Player) {
            return false;
        }
        if (isCondemned(entity)) {
            return true;
        }
        return MTKCondemnedRegistry.isRegistered(entity);
    }
}
