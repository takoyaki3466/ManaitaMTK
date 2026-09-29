package com.takoy3466.manaitamtk.item.tool;

import com.takoy3466.manaitamtk.config.MTKConfig;
import com.takoy3466.manaitamtk.capability.SpreadGrowCapability;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

public class ToolManaitaHoe extends HoeItem implements ISimpleCapability<SpreadGrowCapability> {
    public ToolManaitaHoe() {
        super(MTKToolTierList.MTK_TIER, 1, 2147483647f, new Item.Properties().fireResistant());
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return this.initCapability(stack, new SpreadGrowCapability(MTKConfig.CROP_GROWTH_RADIUS.get()));
    }
}
