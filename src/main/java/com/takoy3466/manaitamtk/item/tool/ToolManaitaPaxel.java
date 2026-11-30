package com.takoy3466.manaitamtk.item.tool;

import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.RangeBreakCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import com.takoy3466.manaitamtk.util.WeaponUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ToolManaitaPaxel extends TieredItem implements ISimpleCapability<RangeBreakCapability, Integer> {
    private final Component PRESS_TO_SHIFT = Component.translatable("util.manaitamtk.press_to_shift").withStyle(ChatFormatting.GRAY);
    private final Component DESCRIPTION = Component.translatable("item.manaitamtk.manaita_paxel_hover_text");

    public ToolManaitaPaxel() {
        super(MTKToolTierList.MTK_TIER, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public boolean isEnchantable(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment.category == EnchantmentCategory.DIGGER;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity player) {
        WeaponUtil.kill(target);
        return super.hurtEnemy(stack, target, player);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity target) {
            WeaponUtil.kill(target);
        }
        return super.onLeftClickEntity(stack, player, entity);
    }

    //適正ツールの設定
    @Override
    public boolean isCorrectToolForDrops(@NotNull BlockState blockstate) {
        return true;
    }

    //採掘速度の設定
    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState blockstate) {
        return 2147483647f;
    }

    //ピカピカさせる
    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return getCapabilityValue(stack) != 1;
    }

    //ホバーテキストをツールに表示する
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag flag) {
        int range = getCapabilityValue(stack);
        list.add(Component.literal("MODE : " + range + " x " + range)
                .withStyle(ChatFormatting.GRAY));
        if (level == null) return;
        if (level.isClientSide()) {
            if (Screen.hasShiftDown()) {
                list.add(this.DESCRIPTION);
            }else {
                list.add(this.PRESS_TO_SHIFT);
            }
        }
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CapabilityProviders.of(new RangeBreakCapability(stack));
    }

    @Override
    public CapabilityType<RangeBreakCapability, Integer> getCapabilityType() {
        return MTKCapabilities.RANGE_BREAK;
    }
}