package com.takoy3466.manaitamtk.item;

import com.takoy3466.manaitamtk.capability.PortableFurnaceCapability;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import com.takoy3466.manaitamtk.core.mtkTier.MTKTier;
import com.takoy3466.manaitamtk.core.abstracts.AbstractItemMultipler;
import com.takoy3466.manaitamtk.core.interfaces.IHasMenuProvider;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.menu.PortableFurnaceMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

public class PortableFurnace extends AbstractItemMultipler implements ISimpleCapability<PortableFurnaceCapability, Boolean>, IHasMenuProvider<PortableFurnaceMenu> {
    public PortableFurnace(MTKTier mtkTier) {
        super(new Properties(), mtkTier);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        String displayName = Component.translatable("item.manaitamtk.portable_furnace.title").getString() + " x" + getMultiple();
        return this.openMenu(level, player, displayName, hand);
    }

    @Override
    public PortableFurnaceMenu setMenu(int id, Inventory inventory, Player player, ItemStack stack) {
        return new PortableFurnaceMenu(id, inventory, stack);
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return this.initCapability(stack, new PortableFurnaceCapability(getMTKTier()));
    }

    @Override
    public CapabilityType<PortableFurnaceCapability, Boolean> getCapabilityType() {
        return MTKCapabilities.PORTABLE_FURNACE;
    }
}
