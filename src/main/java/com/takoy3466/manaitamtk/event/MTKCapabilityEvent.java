package com.takoy3466.manaitamtk.event;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * IDataAttachment を実装したCapabilityへイベントを配るクラスです。
 */
public class MTKCapabilityEvent {

    public static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide() || event.getItemStack().isEmpty()) {
            return;
        }
        boolean isCancel = MTKEventHelper.attachmentExecute(event.getItemStack(),
                cap -> cap.onRightClickItem(event.getLevel(), event.getPos(), event.getEntity(), event.getHand())
        );
        if (isCancel) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getItemStack().isEmpty() || event.getFace() == null) {
            return;
        }
        boolean isCancel = MTKEventHelper.attachmentExecute(event.getItemStack(),
                cap -> cap.onRightClickBlock(event.getLevel(), event.getPos(), event.getFace(), event.getEntity(), event.getHand())
        );
        if (isCancel) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    // LeftClickEmpty はクライアントでしか発火しない(キャンセルも不可)
    @SubscribeEvent
    public static void onLeftClickItem(PlayerInteractEvent.LeftClickEmpty event) {
        if (event.getItemStack().isEmpty()) {
            return;
        }
        MTKEventHelper.attachmentExecute(event.getItemStack(),
                cap -> cap.onLeftClickItem(event.getLevel(), event.getPos(), event.getEntity(), event.getHand())
        );
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide() || event.getItemStack().isEmpty() || event.getFace() == null) {
            return;
        }
        boolean isCancel = MTKEventHelper.attachmentExecute(event.getItemStack(),
                cap -> cap.onLeftClickBlock(event.getLevel(), event.getPos(), event.getEntity(), event.getHand())
        );
        if (isCancel) {
            event.setCanceled(true);
        }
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
            MTKEventHelper.attachmentExecute(player.getItemBySlot(slot),
                    cap -> cap.onInvTick(player.level(), player, slot)
            );
        }
    }

    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity == null) {
            return;
        }

        EquipmentSlot slot = event.getSlot();
        ItemStack from = event.getFrom();
        ItemStack to = event.getTo();

        // 外したアイテム → 着けたアイテム の順に配る(外した時の解除処理を先に行うため)
        MTKEventHelper.attachmentExecute(from,
                cap -> cap.onLivingEquipmentChange(entity.level(), entity, slot, to, from)
        );
        MTKEventHelper.attachmentExecute(to,
                cap -> cap.onLivingEquipmentChange(entity.level(), entity, slot, to, from)
        );
    }

    // ツールチップはクライアントでのみ発火する
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        MTKEventHelper.addHoverText(stack, useHoverText -> event.getToolTip().add(useHoverText.appendHoverText(stack)));
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player == null || event.getTarget() == null || player.level().isClientSide()) {
            return;
        }

        boolean isCancel = false;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            isCancel = MTKEventHelper.attachmentExecute(player.getItemBySlot(slot),
                    cap -> cap.onAttackEntity(player.level(), player, event.getTarget())
            ) | isCancel;
        }
        if (isCancel) {
            event.setCanceled(true);
        }
    }
}
