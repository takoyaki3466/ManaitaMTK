package com.takoy3466.manaitamtk.authority;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * ManaitaGodSword の即死(新方式)。既存のまな板の剣の即死(WeaponUtil#kill)とは別物です。
 * <p>
 * 相手の hurt / setHealth / remove などの「守りが仕込まれやすいメソッド」には頼らず、
 * <ol>
 *     <li>独自の状態に「即死宣告」を記録する(以後、生死の判定は常に「死亡」)</li>
 *     <li>HPの同期データを直接0にする</li>
 *     <li>通常の死亡処理(ドロップ・経験値・倒した記録)を一度だけ試す。止められても続行</li>
 *     <li>約1秒の死亡演出の後、ワールドの管理リストから直接外す(MTKWorldSurgery)</li>
 *     <li>UUIDを台帳に記録し、同じ個体の再出現を拒否する</li>
 * </ol>
 * の順で執行します。プレイヤーは除去せず、死亡させて通常どおりリスポーンさせます。
 */
public final class MTKExecutor {
    private static final Logger LOGGER = LogUtils.getLogger();

    private MTKExecutor() {
    }

    /**
     * @return 執行対象だった(=呼び出し元の通常処理を止めてよい)場合 true
     */
    public static boolean execute(@Nullable LivingEntity attacker, Entity target) {
        if (target.level().isClientSide()) {
            return false;
        }

        Entity resolved = target instanceof PartEntity<?> part ? part.getParent() : target;
        if (!(resolved instanceof LivingEntity victim) || victim == attacker) {
            return false;
        }
        if (MTKAuthority.isCondemned(victim)) {
            return true;
        }
        if (!(victim.level() instanceof ServerLevel level)) {
            return false;
        }

        DamageSource source;
        if (attacker instanceof Player player) {
            source = level.damageSources().playerAttack(player);
        } else if (attacker != null) {
            source = level.damageSources().mobAttack(attacker);
        } else {
            source = level.damageSources().genericKill();
        }

        MTKAuthority.bypass(() -> {
            MTKAuthority.setFlag(victim, IMTKEntity.FLAG_CONDEMNED, true);

            // 倒した記録(キルクレジット・プレイヤーキル限定ドロップ)のため
            if (attacker != null) {
                victim.setLastHurtByMob(attacker);
            }
            if (attacker instanceof Player player) {
                victim.setLastHurtByPlayer(player);
            }
            try {
                victim.getCombatTracker().recordDamage(source, Float.MAX_VALUE);
            } catch (Throwable ignored) {
            }

            MTKAuthority.rawSetHealth(victim, 0f);

            // 通常の死亡処理(イベント・ドロップ・経験値・実績)。他Modに止められても以降の処理で必ず倒す
            try {
                victim.die(source);
            } catch (Throwable throwable) {
                LOGGER.debug("[ManaitaMTK] die() threw while executing {}", victim, throwable);
            }

            MTKAuthority.rawSetHealth(victim, 0f);
            MTKAuthority.rawSetDead(victim, true);
            try {
                victim.setPose(Pose.DYING);
            } catch (Throwable ignored) {
            }

            if (victim instanceof ServerPlayer player) {
                // die() を他Modに止められていても、死亡画面は必ず出す
                Component message = player.getCombatTracker().getDeathMessage();
                player.connection.send(new ClientboundPlayerCombatKillPacket(player.getId(), message));
            } else {
                MTKCondemnedRegistry registry = MTKCondemnedRegistry.get(level.getServer());
                if (registry != null) {
                    registry.add(victim.getUUID(), level.getGameTime());
                }
                MTKReconciler.trackCondemned(victim);
            }
        });
        return true;
    }
}
