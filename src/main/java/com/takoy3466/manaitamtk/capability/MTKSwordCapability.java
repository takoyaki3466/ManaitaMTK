package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.WeaponUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Predicate;

public class MTKSwordCapability extends AbstractCapability<Boolean> implements IDataAttachment, IUseHoverText, IHasSelfType<MTKSwordCapability> {
    private final Component SWORD_TEXT_ENEMY = Component.translatable("gui.overlay.sword.enemy_die").withStyle(ChatFormatting.WHITE);
    private final Component SWORD_TEXT_ALL = Component.translatable("gui.overlay.sword.all_die").withStyle(ChatFormatting.RED);
    private final Component MODE = Component.translatable("item.manaitamtk.manaita_sword.hover_text_mode");

    public MTKSwordCapability(Boolean data) {
        super(data, "isKillAll");
    }

    @Override
    public CompoundTag put(CompoundTag tag) {
        tag.putBoolean(getTagName(), getData());
        return tag;
    }

    @Override
    public void set(CompoundTag tag) {
        setData(tag.getBoolean(getTagName()));
    }

    @Override
    public Capability<MTKSwordCapability> getSelfType() {
        return MTKCapabilities.KILL_SWORD.getCapability();
    }

    @Override
    public boolean onRightClickItem(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity interactEntity, InteractionHand hand) {
        System.out.println("MTKSwordSync#onRightClickItem");

        if (level.isClientSide() || !(interactEntity instanceof Player player)) {
            return false;
        }

        ItemStack stack = player.getItemInHand(hand);
        MTKSwordCapability capability = CapabilityUtil.get(stack, getSelfType());

        Predicate<LivingEntity> allEntity = entity -> (entity != player) && (entity instanceof LivingEntity);
        Predicate<LivingEntity> onlyEnemy = entity -> (entity != player) && (entity instanceof Enemy);

        List<LivingEntity> targets = capability.getData() ? WeaponUtil.selectTargets(LivingEntity.class, level, player, 50, allEntity) : WeaponUtil.selectTargets(LivingEntity.class, level, player, 50, onlyEnemy);

        WeaponUtil.lightningStriker(targets, level, player);

        return true;
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, int key, int scanCode, int action, EquipmentSlot slot) {
        if (!(interactEntity instanceof Player player)) {
            return false;
        }
        if (MTKKeyMappings.SwitchExterminationKey.consumeClick() && player.isSteppingCarefully()) {
            ItemStack stack = player.getItemBySlot(slot);
            MTKSwordCapability capability = CapabilityUtil.get(stack, getSelfType());
            capability.setData(!capability.getData());
        }

        return true;
    }

    @Override
    public Component appendHoverText(ItemStack stack) {
        MTKSwordCapability capability = CapabilityUtil.get(stack, getSelfType());
        if (capability.getData()) {
            return Component.literal(this.MODE.getString() + this.SWORD_TEXT_ALL.getString());
        } else {
            return Component.literal(this.MODE.getString() + this.SWORD_TEXT_ENEMY.getString());
        }
    }
}
