package com.takoy3466.manaitamtk.event;

import com.takoy3466.manaitamtk.capability.FlyCapability;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.init.EnchantmentsInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class MTKSubscribeEvent {

    // 死ぬ時のイベント
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }

    // 攻撃されたときのイベント
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }

    // ダメージを受けた時のイベント
    @SubscribeEvent
    public static void onPlayerDamage(LivingDamageEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }

    // HP減少を受けた時のイベント
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }

    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        Level level = event.getPlayer().level();

        if (level.isClientSide()) {
            return;
        }

        if (player instanceof ServerPlayer sPlayer) {
            if (sPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE) {
                return;
            }
        }

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack tool = player.getMainHandItem();

        // エンチャントのレベルを取得
        int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(EnchantmentsInit.FORTUNE_MTK.get(), tool);
        if (enchantmentLevel <= 0) return;

        // ドロップ取得
        List<ItemStack> drops = Block.getDrops(state, (ServerLevel) level, pos, level.getBlockEntity(pos), player, tool);

        // イベントをキャンセル & 手動でドロップ
        event.setCanceled(true);
        level.destroyBlock(pos, false); // false = ドロップしない

        // ドロップを enchantmentLevel 倍にして落とす
        for (ItemStack drop : drops) {
            ItemStack multiplied = drop.copy();
            multiplied.setCount(drop.getCount() * enchantmentLevel * 2);
            Block.popResource(level, pos, multiplied);
        }

        // 道具の耐久を減らす
        tool.hurtAndBreak(1, player, player1 -> player1.broadcastBreakEvent(InteractionHand.MAIN_HAND));
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide() || event.getItemStack().isEmpty()) {
            return;
        }
        boolean isCancel = MTKEventHelper.attachmentExecute(event.getItemStack(), MTKCapabilities.KILL_SWORD,
                cap -> cap.onRightClickItem(event.getLevel(), event.getPos(), event.getEntity(), event.getHand())
        );
        event.setCanceled(isCancel);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        if (player.level().isClientSide()) {
            return;
        }

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            MTKEventHelper.attachmentExecute(player.getItemInHand(event.player.getUsedItemHand()), MTKCapabilities.INVINCIBLE,
                    cap -> cap.onInvTick(player.level(), player, slot)
            );
        }
    }

    public static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity == null) {
            return;
        }

        for (EquipmentSlot slot : SLOTS) {
            MTKEventHelper.attachmentExecute(entity.getItemBySlot(slot), MTKCapabilities.FLY,
                    cap -> cap.onLivingEquipmentChange(entity.level(), entity, event.getFrom(), event.getTo())
            );
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getEntity() == null || event.getEntity().level().isClientSide()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }

        FlyCapability flyCapability = stack.getCapability(MTKCapabilities.FLY).resolve().orElseThrow(() -> new IllegalStateException("Capability " + MTKCapabilities.FLY + " is not attached to ItemStack: " + stack));

        event.getToolTip().add(flyCapability.appendHoverText(stack));
    }

    @SubscribeEvent
    public static void onLivingKnockBackEvent(LivingKnockBackEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }

    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        MTKEventHelper.invincibleCancel(event);
    }
}