package com.takoy3466.manaitamtk.item.tool;

import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.RangeBreakCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;


public class ToolManaitaPickaxe extends PickaxeItem implements ISimpleCapability<RangeBreakCapability, Integer> {
    private final Component PRESS_TO_SHIFT = Component.translatable("util.manaitamtk.press_to_shift").withStyle(ChatFormatting.GRAY);
    private final Component DESCRIPTION = Component.translatable("item.manaitamtk.manaita_pickaxe_hover_text");

    public ToolManaitaPickaxe() {
        super(MTKToolTierList.MTK_TIER, 2147483647, 2147483647f, new Item.Properties().fireResistant());
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return getCapabilityValue(stack) != 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag flag) {
        int range = getCapabilityValue(stack);
        list.add(Component.literal("MODE : " + range + " x " + range)
                .withStyle(ChatFormatting.GRAY));
        if (level == null) {
            return;
        }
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