package com.takoy3466.manaitamtk.authority;

import com.mojang.logging.LogUtils;
import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityAccessor;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityTickListInvoker;
import com.takoy3466.manaitamtk.mixin.authority.accessor.ServerLevelAccessor;
import com.takoy3466.manaitamtk.network.MTKNetwork;
import com.takoy3466.manaitamtk.network.PacketEntityMTKState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.*;

/**
 * 自己修復ループ。
 * <p>
 * 他Modが「どうやって」攻撃したかは問わず、「あるべき状態」と比べてずれていたら戻します。
 * <ul>
 *     <li>不死の個体:
 *         <ol>
 *             <li>HP>0 / dead=false / 破棄理由なし</li>
 *             <li>ワールドへの登録が丸ごと揃っている(一部でも外されていたら登録し直す)</li>
 *             <li>死なせようとする操作があった、または外から見て死んでいるなら、他Modの独自データを確定した状態へ巻き戻す(MTKVitality)</li>
 *             <li>tickが進んでいる(止められていたら強制tick) / 奈落にいない</li>
 *             <li>クライアントに死んだ状態が伝わったら、見た目を作り直す(MTKClientResync)</li>
 *         </ol>
 *     </li>
 *     <li>即死させた個体: 死亡演出を進め、除去後もワールドに戻されていないか確認し、戻されていたら再度外す</li>
 * </ul>
 * レベルtickの開始時(クライアントへ同期される前)と終了時の2回確認します。
 * 開始時の確認で、tickの間(パケット処理・コマンドなど)に受けた攻撃も、クライアントに伝わる前に戻せます。
 */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MTKReconciler {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** 攻撃が続いている間も、この間隔でクライアントの見た目を作り直す */
    private static final int RESYNC_INTERVAL = 40;

    private static final Set<LivingEntity> PROTECTED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<LivingEntity> CONDEMNED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ThreadLocal<boolean[]> FORCING_TICK = ThreadLocal.withInitial(() -> new boolean[1]);

    private MTKReconciler() {
    }

    public static void track(LivingEntity entity) {
        PROTECTED.add(entity);
    }

    public static void trackCondemned(LivingEntity entity) {
        CONDEMNED.add(entity);
    }

    public static boolean isForcingTick() {
        return FORCING_TICK.get()[0];
    }

    // ---------------------------------------------------------------- ServerLevel#tickNonPassenger から呼ばれる

    /**
     * @return true なら本来のtickを止める
     */
    public static boolean interceptEntityTick(ServerLevel level, Entity entity) {
        if (MTKTestHarness.isTickFrozen(entity) && !isForcingTick()) {
            // 攻撃手口テスター: 「tickを止める」攻撃の再現
            return true;
        }
        if (entity instanceof LivingEntity living && !(entity instanceof Player) && MTKAuthority.isCondemned(entity)) {
            tickCondemned(level, living);
            return true;
        }
        return false;
    }

    /** 即死させた個体の死亡演出を1tick進め、20tickで除去します */
    static void tickCondemned(ServerLevel level, LivingEntity living) {
        IMTKEntity state = (IMTKEntity) living;
        long now = level.getGameTime();
        if (state.manaitamtk$getLastDeathTickTime() == now || MTKAuthority.isPurged(living)) {
            return;
        }
        state.manaitamtk$setLastDeathTickTime(now);

        MTKAuthority.bypass(() -> {
            int ticks = state.manaitamtk$getDeathTicks() + 1;
            state.manaitamtk$setDeathTicks(ticks);

            living.setOldPosAndRot();
            living.deathTime = Math.min(ticks, 20);
            living.hurtTime = 0;
            MTKAuthority.rawSetHealth(living, 0f);
            MTKAuthority.rawSetDead(living, true);

            if (ticks >= 20) {
                level.broadcastEntityEvent(living, (byte) 60); // 消滅時の煙
                notifyBossDefeated(living);
                MTKWorldSurgery.purge(level, living);
            }
        });
    }

    /**
     * 本来の死亡演出(tickDeath)の中で行われる「戦闘終了」の処理を補う。
     * 例: エンダードラゴンはtickDeathでドラゴン戦の終了を通知するが、即死ではtickDeathを動かさないため。
     */
    private static void notifyBossDefeated(LivingEntity living) {
        if (living instanceof EnderDragon dragon && dragon.getDragonFight() != null) {
            try {
                dragon.getDragonFight().setDragonKilled(dragon);
            } catch (Throwable throwable) {
                LOGGER.debug("[ManaitaMTK] setDragonKilled failed", throwable);
            }
        }
    }

    // ---------------------------------------------------------------- レベルtick

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        try {
            if (event.phase == TickEvent.Phase.START) {
                // クライアントへ同期される前に、tickの間に受けた攻撃を戻す
                for (LivingEntity entity : protectedIn(level)) {
                    if (refresh(entity)) {
                        heal(level, entity, false);
                        ((IMTKEntity) entity).manaitamtk$setTickSnapshot(entity.tickCount);
                    }
                }
            } else {
                reconcile(level);
            }
        } catch (Throwable throwable) {
            LOGGER.error("[ManaitaMTK] reconcile failed", throwable);
        }
    }

    /** このレベルにいる(はずの)不死の個体。ワールドから外されたプレイヤーも含む */
    private static List<LivingEntity> protectedIn(ServerLevel level) {
        Set<LivingEntity> result = Collections.newSetFromMap(new IdentityHashMap<>());
        result.addAll(level.players());
        for (LivingEntity entity : PROTECTED.toArray(new LivingEntity[0])) {
            if (entity == null || entity.level() != level) {
                continue;
            }
            if (entity instanceof ServerPlayer player && !isCurrentPlayer(level, player)) {
                PROTECTED.remove(entity); // ログアウトやリスポーン前の古いオブジェクト
                continue;
            }
            result.add(entity);
        }
        return new ArrayList<>(result);
    }

    /** サーバーに今つながっている本物のプレイヤーオブジェクトか */
    private static boolean isCurrentPlayer(ServerLevel level, ServerPlayer player) {
        MinecraftServer server = level.getServer();
        return !player.hasDisconnected() && server.getPlayerList().getPlayer(player.getUUID()) == player;
    }

    /** 装備の判定を最新にし、まだ守られているかを返す */
    private static boolean refresh(LivingEntity entity) {
        MTKAuthority.refreshProtection(entity);
        if (MTKAuthority.isProtected(entity)) {
            return true;
        }
        PROTECTED.remove(entity);
        return false;
    }

    private static void reconcile(ServerLevel level) {
        for (LivingEntity entity : protectedIn(level)) {
            // tickを止められていても、装備の判定はここで最新にする
            if (!refresh(entity)) {
                continue;
            }
            heal(level, entity, true);
            forceTickIfSkipped(level, entity);
            rescueFromVoid(level, entity);
        }

        for (LivingEntity entity : CONDEMNED.toArray(new LivingEntity[0])) {
            if (entity == null || entity.level() != level) {
                continue;
            }
            if (MTKAuthority.isPurged(entity)) {
                if (MTKWorldSurgery.isStillPresent(level, entity)) {
                    // 他Modにワールドへ戻された → もう一度外す
                    MTKAuthority.bypass(() -> MTKWorldSurgery.removeDirectly(level, entity));
                } else {
                    CONDEMNED.remove(entity);
                }
            } else {
                // 本来のtick経路を止められていても死亡演出は進める
                tickCondemned(level, entity);
            }
        }
    }

    /**
     * 不死の個体を「生きている状態」へ戻します。
     * @param commit true なら、攻撃がなく生きている場合に今の状態を確定する(レベルtickの終了時)
     */
    private static void heal(ServerLevel level, LivingEntity entity, boolean commit) {
        if (isLegitimatelyAway(entity)) {
            return;
        }
        MTKVitality.State state = MTKVitality.state(entity);

        boolean repaired = restoreCore(entity);
        boolean attacked = repaired || state.attacked;
        boolean alive = MTKVitality.looksAlive(entity);

        if (attacked || !alive) {
            int changed = MTKVitality.rollback(entity, state);
            restoreCore(entity);
            alive = MTKVitality.looksAlive(entity);
            if (!alive) {
                // 確定した状態そのものが壊れている(壊れたセーブなど)
                changed += MTKVitality.resetToDefaults(level, entity);
                restoreCore(entity);
                alive = MTKVitality.looksAlive(entity);
                if (!alive) {
                    MTKVitality.warnOnce(entity, state);
                }
            }
            if (changed > 0 || repaired) {
                state.clientDirty = true;
            }
            state.attacked = false;
        }

        long now = level.getGameTime();
        boolean quiet = !attacked && alive;
        if (state.clientDirty && (quiet || now - state.lastResync >= RESYNC_INTERVAL)) {
            state.clientDirty = false;
            state.lastResync = now;
            MTKClientResync.resync(level, entity);
        }
        if (commit && quiet) {
            MTKVitality.commit(entity, state);
        }
    }

    /** チャンクのアンロード・ログアウト・次元移動などの正規の除去中か(邪魔しない) */
    private static boolean isLegitimatelyAway(LivingEntity entity) {
        Entity.RemovalReason raw = ((IMTKEntity) entity).manaitamtk$getRawRemovalReason();
        return raw != null && !raw.shouldDestroy();
    }

    /**
     * 不死の個体の状態を「生きている」に戻します(コマンド・リスポーンなどからも呼ばれる)。
     */
    public static void restore(LivingEntity entity) {
        restoreCore(entity);
    }

    /**
     * リスポーンボタンが押されたときなど、すぐにクライアントまで復旧させます。
     */
    public static void reviveNow(ServerPlayer player) {
        if (player.level() instanceof ServerLevel level) {
            MTKVitality.markAttacked(player);
            heal(level, player, false);
        }
        MTKClientResync.reviveSelf(player);
    }

    /**
     * HP・死亡フラグ・除去理由・ワールドへの登録を戻します。
     * @return 何か直したら true
     */
    private static boolean restoreCore(LivingEntity entity) {
        boolean[] repaired = {false};
        MTKAuthority.bypass(() -> {
            IMTKEntity state = (IMTKEntity) entity;

            float raw = MTKAuthority.rawHealth(entity);
            if (raw > 0f && Float.isFinite(raw)) {
                state.manaitamtk$setGuardHealth(raw);
            } else {
                float guard = state.manaitamtk$getGuardHealth();
                float restored = guard > 0f && Float.isFinite(guard) ? guard : Math.max(1f, entity.getMaxHealth());
                MTKAuthority.rawSetHealth(entity, restored);
                repaired[0] = true;
            }

            if (MTKAuthority.rawDead(entity)) {
                MTKAuthority.rawSetDead(entity, false);
                repaired[0] = true;
            }
            if (entity.deathTime > 0) {
                entity.deathTime = 0;
                repaired[0] = true;
            }

            Entity.RemovalReason reason = state.manaitamtk$getRawRemovalReason();
            if (reason != null && reason.shouldDestroy()) {
                ((EntityAccessor) (Object) entity).manaitamtk$setRemovalReason(null);
                repaired[0] = true;
            }

            if (entity.level() instanceof ServerLevel level && MTKWorldSurgery.ensurePresent(level, entity)) {
                repaired[0] = true;
            }
        });
        return repaired[0];
    }

    /** tickを飛ばされていたら、こちらで1回tickし直す */
    private static void forceTickIfSkipped(ServerLevel level, LivingEntity entity) {
        IMTKEntity state = (IMTKEntity) entity;
        if (entity.isPassenger() || state.manaitamtk$getTickSnapshot() != entity.tickCount) {
            return;
        }
        if (state.manaitamtk$getRawRemovalReason() != null) {
            return;
        }
        ServerLevelAccessor accessor = (ServerLevelAccessor) (Object) level;
        if (!(entity instanceof Player)) {
            // 誰もいないレベルや、tick範囲外のチャンクでは本来tickしないので何もしない
            if (level.players().isEmpty() || !accessor.manaitamtk$invokeIsPositionEntityTicking(entity.blockPosition())) {
                return;
            }
        }
        if (!((EntityTickListInvoker) (Object) accessor.manaitamtk$getEntityTickList()).manaitamtk$invokeContains(entity)) {
            return;
        }

        boolean[] forcing = FORCING_TICK.get();
        forcing[0] = true;
        try {
            accessor.manaitamtk$invokeTickNonPassenger(entity);
        } catch (Throwable throwable) {
            LOGGER.debug("[ManaitaMTK] forced tick failed for {}", entity, throwable);
        } finally {
            forcing[0] = false;
        }
    }

    /** 奈落に落とされていたらワールドのスポーン地点へ戻す */
    private static void rescueFromVoid(ServerLevel level, LivingEntity entity) {
        if (entity.getY() >= level.getMinBuildHeight() - 32) {
            return;
        }
        BlockPos spawn = level.getSharedSpawnPos();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, spawn.getX(), spawn.getZ());
        if (y <= level.getMinBuildHeight()) {
            y = Math.max(level.getSeaLevel(), level.getMinBuildHeight() + 1);
        }
        int safeY = y;
        MTKAuthority.bypass(() -> {
            entity.setDeltaMovement(Vec3.ZERO);
            entity.fallDistance = 0f;
            entity.teleportTo(spawn.getX() + 0.5, safeY + 1, spawn.getZ() + 0.5);
        });
    }

    // ---------------------------------------------------------------- 補助のイベント(Mixinの守りに加えて二重に)

    /**
     * ワールドに入った時点で不死の判定を計算します。
     * (以前はtickの中でしか計算しておらず、読み込み直後にtickを止められると守りが無い状態になっていた)
     * また、即死させた個体がワールドに戻るのを、イベント経路でも拒否します。
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity living) {
            MTKAuthority.refreshProtection(living);
        }
        if (!event.getLevel().isClientSide() && MTKAuthority.isBlockedFromWorld(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            MTKAuthority.refreshProtection(event.getEntity());
        }
    }

    /** 新しく見えるようになったプレイヤーに、即死宣告・停止の状態を送る */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        Entity target = event.getTarget();
        int flags = MTKAuthority.flags(target) & (IMTKEntity.FLAG_CONDEMNED | IMTKEntity.FLAG_SUSPENDED);
        if (flags != 0 && event.getEntity() instanceof ServerPlayer player) {
            MTKNetwork.sendToPlayer(player, new PacketEntityMTKState(target.getId(), flags));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        MTKAuthority.refreshProtection(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player && MTKAuthority.isSuspended(player)) {
            MTKNetwork.sendToPlayer(player, new PacketEntityMTKState(player.getId(), MTKAuthority.flags(player)));
        }
    }
}
