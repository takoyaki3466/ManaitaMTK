package com.takoy3466.manaitamtk.item.tool;

import com.takoy3466.manaitamtk.capability.WoodReverseCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ToolManaitaAxe extends AxeItem implements ISimpleCapability<WoodReverseCapability, Boolean> {
    public ToolManaitaAxe() {
        super(MTKToolTierList.MTK_TIER, 1, 2147483647f, new Item.Properties().fireResistant()//燃える耐性を付ける
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag flag) {
        list.add(Component.translatable("item.manaitamtk.manaita_axe.hover_text").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CapabilityProviders.of(new WoodReverseCapability(stack));
    }

    @Override
    public CapabilityType<WoodReverseCapability, Boolean> getCapabilityType() {
        return MTKCapabilities.WOOD_REVERSE;
    }
}
