package com.takoy3466.manaitamtk.authority;

import com.mojang.logging.LogUtils;
import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityAccessor;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityTickListInvoker;
import com.takoy3466.manaitamtk.mixin.authority.accessor.ServerLevelAccessor;
import com.takoy3466.manaitamtk.network.MTKNetwork;
import com.takoy3466.manaitamtk.network.PacketEntityMTKState;
import net.minecraft.core.BlockPos;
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
 * 他Modが「どうやって」攻撃したかは問わず、レベルtickの最後に「あるべき状態」と比べてずれていたら戻します。
 * <ul>
 *     <li>不死の個体: HP>0 / dead=false / 破棄理由なし / ワールドの管理リストにいる / tickが進んでいる(止められていたら強制tick) / 奈落にいない</li>
 *     <li>即死させた個体: 死亡演出を進め、除去後もワールドに戻されていないか確認し、戻されていたら再度外す</li>
 * </ul>
 * 一度きりの攻撃には必ず勝ち、毎tick攻撃し続ける相手ともtickの最後に直す分だけ優位に立ちます。
 */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MTKReconciler {
    private static final Logger LOGGER = LogUtils.getLogger();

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
                snapshot(level);
            } else {
                reconcile(level);
            }
        } catch (Throwable throwable) {
            LOGGER.error("[ManaitaMTK] reconcile failed", throwable);
        }
    }

    private static List<LivingEntity> protectedIn(ServerLevel level) {
        List<LivingEntity> result = new ArrayList<>(level.players());
        for (LivingEntity entity : PROTECTED.toArray(new LivingEntity[0])) {
            if (entity != null && entity.level() == level && !(entity instanceof Player)) {
                result.add(entity);
            }
        }
        return result;
    }

    private static void snapshot(ServerLevel level) {
        for (LivingEntity entity : protectedIn(level)) {
            ((IMTKEntity) entity).manaitamtk$setTickSnapshot(entity.tickCount);
        }
    }

    private static void reconcile(ServerLevel level) {
        for (LivingEntity entity : protectedIn(level)) {
            // tickを止められていても、装備の判定はここで最新にする
            MTKAuthority.refreshProtection(entity);
            if (!MTKAuthority.isProtected(entity)) {
                if (!(entity instanceof Player)) {
                    PROTECTED.remove(entity);
                }
                continue;
            }
            restore(entity);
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
     * 不死の個体の状態を「生きている」に戻します。
     */
    public static void restore(LivingEntity entity) {
        MTKAuthority.bypass(() -> {
            IMTKEntity state = (IMTKEntity) entity;

            float raw = MTKAuthority.rawHealth(entity);
            if (raw > 0f && Float.isFinite(raw)) {
                state.manaitamtk$setGuardHealth(raw);
            } else {
                float guard = state.manaitamtk$getGuardHealth();
                float restored = guard > 0f && Float.isFinite(guard) ? guard : Math.max(1f, entity.getMaxHealth());
                MTKAuthority.rawSetHealth(entity, restored);
            }

            if (MTKAuthority.rawDead(entity)) {
                MTKAuthority.rawSetDead(entity, false);
            }
            if (entity.deathTime > 0) {
                entity.deathTime = 0;
            }

            Entity.RemovalReason reason = state.manaitamtk$getRawRemovalReason();
            if (reason != null && reason.shouldDestroy()) {
                ((EntityAccessor) (Object) entity).manaitamtk$setRemovalReason(null);
            }

            if (entity.level() instanceof ServerLevel level) {
                MTKWorldSurgery.ensurePresent(level, entity);
            }
        });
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

    /** 即死させた個体がワールドに戻るのを、イベント経路でも拒否する */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onJoin(EntityJoinLevelEvent event) {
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
        if (event.getEntity() instanceof ServerPlayer player && MTKAuthority.isSuspended(player)) {
            MTKNetwork.sendToPlayer(player, new PacketEntityMTKState(player.getId(), MTKAuthority.flags(player)));
        }
    }
}
