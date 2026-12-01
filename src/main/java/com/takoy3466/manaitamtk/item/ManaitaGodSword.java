package com.takoy3466.manaitamtk.item;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKExecutor;
import com.takoy3466.manaitamtk.authority.MTKScheduler;
import com.takoy3466.manaitamtk.authority.MTKTestHarness;
import com.takoy3466.manaitamtk.capability.MTKSwordCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.entity.MTKRainbowLightning;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.item.tool.MTKToolTierList;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityTickListInvoker;
import com.takoy3466.manaitamtk.mixin.authority.accessor.ServerLevelAccessor;
import com.takoy3466.manaitamtk.network.MTKNetwork;
import com.takoy3466.manaitamtk.network.PacketGodSwordEffect;
import com.takoy3466.manaitamtk.util.ManaitaTextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * まな板ゴッドソード。
 * <ul>
 *     <li>攻撃: どんな守りも通さず即死(MTKExecutor)。MTK装備を着た相手にも勝つ</li>
 *     <li>右クリック: 時を止め(周囲の演出・Mobや飛び道具の停止)、半径50の対象に虹色の雷を落として即死させる</li>
 *     <li>敵のみ/全部の切り替えは、まな板の剣と同じ (Shift + 殲滅モード切替キー)</li>
 * </ul>
 */
public class ManaitaGodSword extends SwordItem {
    public static final double RADIUS = 50.0;
    /** 演出全体の長さ(クライアントの時間停止演出と同じ) */
    public static final int EFFECT_TICKS = 80;
    /** 世界が止まってから雷を落とすまで(反転ドームが縮み終わる頃) */
    public static final int STRIKE_DELAY_TICKS = 18;
    /** 周囲のエンティティを止める長さ(色が戻り始める頃まで) */
    public static final int FREEZE_TICKS = 68;
    public static final double EFFECT_RANGE = 64.0;

    public ManaitaGodSword() {
        super(MTKToolTierList.MTK_TIER, 1, 2147483647f, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            boolean killAll = Boolean.TRUE.equals(CapabilityUtil.getValue(stack, MTKCapabilities.KILL_SWORD));
            Set<LivingEntity> targets = collectTargets(serverLevel, player, killAll);

            // 時間停止: 周囲の(プレイヤー以外の)エンティティを止める。MTK装備で守られた個体は止まらない
            long until = serverLevel.getGameTime() + FREEZE_TICKS;
            AABB area = player.getBoundingBox().inflate(RADIUS);
            for (Entity entity : serverLevel.getEntities(player, area, e -> !(e instanceof Player) && e.distanceToSqr(player) <= RADIUS * RADIUS)) {
                MTKTestHarness.freezeTicks(entity, until);
            }

            // 演出は周囲のプレイヤー全員に見せる
            PacketGodSwordEffect packet = new PacketGodSwordEffect(EFFECT_TICKS);
            for (ServerPlayer viewer : serverLevel.players()) {
                if (viewer.distanceToSqr(player) <= EFFECT_RANGE * EFFECT_RANGE) {
                    MTKNetwork.sendToPlayer(viewer, packet);
                }
            }

            // 世界が止まったところで、虹色の雷を落として執行する
            MTKScheduler.schedule(STRIKE_DELAY_TICKS, () -> strike(serverLevel, player, targets));

            player.getCooldowns().addCooldown(this, EFFECT_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void strike(ServerLevel level, Player player, Set<LivingEntity> targets) {
        int struck = 0;
        for (LivingEntity target : targets) {
            if (target.level() != level || MTKAuthority.isCondemned(target)) {
                continue;
            }
            MTKRainbowLightning.strike(level, target.position());
            MTKExecutor.execute(player, target);
            struck++;
        }
        if (struck == 0 && player.level() == level) {
            // 対象がいなくても演出として目の前に落とす
            Vec3 front = player.position().add(player.getLookAngle().multiply(6, 0, 6));
            MTKRainbowLightning.strike(level, front);
        }
    }

    /**
     * 対象の収集。通常の検索に加えて、tickリストからも直接拾う
     * (他Modが検索結果から自分を隠していても見つけるため)。
     */
    private static Set<LivingEntity> collectTargets(ServerLevel level, Player player, boolean killAll) {
        Set<LivingEntity> targets = new LinkedHashSet<>();
        AABB area = player.getBoundingBox().inflate(RADIUS);

        List<LivingEntity> found = level.getEntitiesOfClass(LivingEntity.class, area, entity -> isTarget(entity, player, killAll));
        targets.addAll(found);

        try {
            ((EntityTickListInvoker) (Object) ((ServerLevelAccessor) (Object) level).manaitamtk$getEntityTickList()).manaitamtk$invokeForEach(entity -> {
                if (entity instanceof LivingEntity living && area.intersects(living.getBoundingBox()) && isTarget(living, player, killAll)) {
                    targets.add(living);
                }
            });
        } catch (Throwable ignored) {
            // tickリストを走査中などで使えない場合は通常の検索結果だけを使う
        }
        return targets;
    }

    private static boolean isTarget(LivingEntity entity, Player player, boolean killAll) {
        if (entity == player || MTKAuthority.isCondemned(entity)) {
            return false;
        }
        if (entity.distanceToSqr(player) > RADIUS * RADIUS) {
            return false;
        }
        return killAll || entity instanceof Enemy;
    }

    // 通常の攻撃経路はPlayerMixin#attackで先に執行される。以下は念のための予備経路
    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return MTKExecutor.execute(player, entity) || super.onLeftClickEntity(stack, player, entity);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        MTKExecutor.execute(attacker, target);
        return true;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> list, @NotNull TooltipFlag flag) {
        list.add(ManaitaTextUtil.toRainbow(Component.translatable("item.manaitamtk.manaita_god_sword.hover_text_attack")));

        if (level != null && level.isClientSide()) {
            list.add(Component.literal("Press Shift + " + MTKKeyMappings.SwitchExterminationKey.getKey().getDisplayName().getString()).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CapabilityProviders.of(new MTKSwordCapability(stack, true));
    }
}
