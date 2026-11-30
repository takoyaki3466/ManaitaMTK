package com.takoy3466.manaitamtk.item;

import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.MultipleCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import com.takoy3466.manaitamtk.core.interfaces.IHasMenuProvider;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import com.takoy3466.manaitamtk.menu.MTKCraftingTableMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChangeableMagnificationPortableDCT extends Item implements ISimpleCapability<MultipleCapability, Integer>, IHasMenuProvider<MTKCraftingTableMenu> {
    public ChangeableMagnificationPortableDCT() {
        super(new Properties()
                .rarity(Rarity.EPIC)
        );
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            return this.openMenu(level, serverPlayer, "craft " + getCapabilityValue(serverPlayer.getItemInHand(hand)) + "x", hand);
        }
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CapabilityProviders.of(new MultipleCapability(stack));
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return getCapabilityValue(stack) > 1;
    }

    //ホバーテキストをツールに表示する
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> list, TooltipFlag flag) {
        list.add(Component.literal("MODE : " + getCapabilityValue(stack) + "x")
                .withStyle(ChatFormatting.WHITE)
        );
    }

    @Override
    public MTKCraftingTableMenu setMenu(int id, Inventory inv, Player player, ItemStack stack) {
        return new MTKCraftingTableMenu(id, inv, this.createAccess(player), getCapabilityValue(stack));
    }

    @Override
    public CapabilityType<MultipleCapability, Integer> getCapabilityType() {
        return MTKCapabilities.MULTIPLE;
    }
}
