package com.takoy3466.manaitamtk.item;

import com.takoy3466.manaitamtk.authority.IMTKEntity;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKScheduler;
import com.takoy3466.manaitamtk.authority.MTKTestHarness;
import com.takoy3466.manaitamtk.authority.MTKWorldSurgery;
import com.takoy3466.manaitamtk.mixin.authority.accessor.EntityAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraftforge.entity.PartEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * MTK耐久テスター(デバッグ用)。
 * 調査した他Modの攻撃手口を再現し、数tick後に「生の状態」で生き残ったかを表示します。
 * <ul>
 *     <li>Shift + 右クリック: 攻撃の種類を切り替え</li>
 *     <li>右クリック: 自分に攻撃(MTK装備を着て試す)</li>
 *     <li>エンティティを左クリック: そのエンティティに攻撃(MTK装備を着せたMobで試す)</li>
 * </ul>
 */
public class MTKAttackTester extends Item {
    private static final String TAG_MODE = "TesterMode";
    private static final UUID MAX_HEALTH_MODIFIER = UUID.fromString("6f0a3c58-6d2b-4d0e-9a51-2a3b7c9d0e11");
    private static final int REPORT_DELAY = 5;

    public enum Attack {
        SYNCED_DATA_SET("HPの同期データを set で0にする"),
        SYNCED_DATA_DIRECT("HPの同期データを直接書き換える"),
        SET_HEALTH("setHealth(0)"),
        HURT("hurt(最大ダメージ)"),
        DIE("die() を直接呼ぶ"),
        KILL("kill()"),
        DISCARD("discard()"),
        SET_REMOVED("setRemoved(KILLED)"),
        WORLD_PURGE("ワールドの管理リストから直接外す"),
        TICK_FREEZE("tickを5秒止める"),
        DEAD_FLAG("dead フラグを書き換える"),
        MAX_HEALTH_ZERO("最大HPを0にする(5秒)"),
        CLEAR_INVENTORY("インベントリを全消去する"),
        VOID("奈落へ送る"),
        SPECTATOR("スペクテイターにする"),
        FORCE_RESPAWN("強制リスポーンさせる");

        private final String label;

        Attack(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public MTKAttackTester() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    public static Attack getMode(ItemStack stack) {
        int index = stack.getOrCreateTag().getInt(TAG_MODE);
        Attack[] values = Attack.values();
        return values[Math.floorMod(index, values.length)];
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if (player.isShiftKeyDown()) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putInt(TAG_MODE, Math.floorMod(tag.getInt(TAG_MODE) + 1, Attack.values().length));
            player.displayClientMessage(Component.literal("[MTKテスト] 攻撃: " + getMode(stack).label()).withStyle(ChatFormatting.YELLOW), true);
        } else {
            attack(player, player, getMode(stack));
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!player.level().isClientSide()) {
            Entity target = entity instanceof PartEntity<?> part ? part.getParent() : entity;
            if (target instanceof LivingEntity living) {
                attack(player, living, getMode(stack));
            }
        }
        return true;
    }

    private static void attack(Player tester, LivingEntity target, Attack attack) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        boolean protectedBefore = MTKAuthority.isProtected(target);
        tester.sendSystemMessage(Component.literal("[MTKテスト] " + attack.label() + " → " + target.getName().getString()
                + (protectedBefore ? " (MTK装備で保護中)" : " (保護なし)")).withStyle(ChatFormatting.GOLD));

        try {
            perform(level, target, attack);
        } catch (Throwable throwable) {
            tester.sendSystemMessage(Component.literal("  攻撃中に例外: " + throwable).withStyle(ChatFormatting.DARK_GRAY));
        }

        UUID uuid = target.getUUID();
        MTKScheduler.schedule(REPORT_DELAY, () -> report(tester, level, target, uuid));
    }

    private static void perform(ServerLevel level, LivingEntity target, Attack attack) {
        switch (attack) {
            case SYNCED_DATA_SET -> target.getEntityData().set(MTKAuthority.healthKey(), 0f);
            case SYNCED_DATA_DIRECT -> MTKAuthority.rawSetHealth(target, 0f);
            case SET_HEALTH -> target.setHealth(0f);
            case HURT -> target.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
            case DIE -> target.die(level.damageSources().genericKill());
            case KILL -> target.kill();
            case DISCARD -> target.discard();
            case SET_REMOVED -> ((EntityAccessor) (Object) target).manaitamtk$invokeSetRemoved(Entity.RemovalReason.KILLED);
            case WORLD_PURGE -> MTKWorldSurgery.removeDirectly(level, target);
            case TICK_FREEZE -> MTKTestHarness.freezeTicks(target, level.getGameTime() + 100);
            case DEAD_FLAG -> {
                MTKAuthority.rawSetDead(target, true);
                target.deathTime = 1;
            }
            case MAX_HEALTH_ZERO -> {
                AttributeInstance instance = target.getAttribute(Attributes.MAX_HEALTH);
                if (instance != null) {
                    instance.removeModifier(MAX_HEALTH_MODIFIER);
                    instance.addTransientModifier(new AttributeModifier(MAX_HEALTH_MODIFIER, "manaitamtk_tester", -1.0e9, AttributeModifier.Operation.ADDITION));
                    MTKScheduler.schedule(100, () -> instance.removeModifier(MAX_HEALTH_MODIFIER));
                }
            }
            case CLEAR_INVENTORY -> {
                if (target instanceof Player player) {
                    player.getInventory().clearContent();
                }
            }
            case VOID -> target.teleportTo(target.getX(), level.getMinBuildHeight() - 100, target.getZ());
            case SPECTATOR -> {
                if (target instanceof ServerPlayer player) {
                    player.setGameMode(GameType.SPECTATOR);
                }
            }
            case FORCE_RESPAWN -> {
                if (target instanceof ServerPlayer player) {
                    level.getServer().getPlayerList().respawn(player, false);
                }
            }
        }
    }

    /** フックを通さない生の状態で判定して表示する */
    private static void report(Player tester, ServerLevel level, LivingEntity target, UUID uuid) {
        boolean replaced = target instanceof ServerPlayer && level.getServer().getPlayerList().getPlayer(uuid) != target;
        float health = MTKAuthority.rawHealth(target);
        boolean dead = MTKAuthority.rawDead(target);
        Entity.RemovalReason reason = ((IMTKEntity) target).manaitamtk$getRawRemovalReason();
        boolean present = target.level() instanceof ServerLevel current && MTKWorldSurgery.isStillPresent(current, target);
        boolean spectator = target instanceof ServerPlayer player && player.isSpectator();
        boolean inVoid = target.getY() < level.getMinBuildHeight();
        int items = target instanceof Player player ? countItems(player) : -1;

        boolean survived = !replaced && health > 0f && !dead && (reason == null || !reason.shouldDestroy()) && present && !spectator && !inVoid;

        tester.sendSystemMessage(Component.literal("  → " + (survived ? "耐えた" : "やられた")
                + " | HP=" + String.format("%.1f", health)
                + " dead=" + dead
                + " 除去=" + (reason == null ? "なし" : reason.name())
                + " ワールド内=" + (present ? "はい" : "いいえ")
                + (replaced ? " 別オブジェクトに差し替え" : "")
                + (spectator ? " スペクテイター" : "")
                + (inVoid ? " 奈落" : "")
                + (items >= 0 ? " 所持品=" + items : ""))
                .withStyle(survived ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private static int countItems(Player player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (!player.getInventory().getItem(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> list, @NotNull TooltipFlag flag) {
        list.add(Component.literal("攻撃: " + getMode(stack).label()).withStyle(ChatFormatting.YELLOW));
        list.add(Component.literal("Shift+右クリック: 攻撃の種類を切り替え").withStyle(ChatFormatting.GRAY));
        list.add(Component.literal("右クリック: 自分に攻撃 / 左クリック: 叩いた相手に攻撃").withStyle(ChatFormatting.GRAY));
        list.add(Component.literal("5tick後に、生き残ったかをチャットに表示します(デバッグ用)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
