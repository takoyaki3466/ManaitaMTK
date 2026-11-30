package com.takoy3466.manaitamtk.item.tool;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.capability.MTKSwordCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.interfaces.ISimpleCapability;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.WeaponUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ToolManaitaSword extends SwordItem implements ISimpleCapability<MTKSwordCapability, Boolean> {
    private final Component KEY = Component.literal("Press Shift + ");

    public ToolManaitaSword() {
        super(MTKToolTierList.MTK_TIER, 1, 2147483647f, new Item.Properties().fireResistant());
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

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> list, TooltipFlag flag) {
        list.add(Component.translatable("item.manaitamtk.manaita_sword_hover_text")
                .withStyle(ChatFormatting.GRAY));
        list.add(Component.literal(this.KEY.getString() + MTKKeyMappings.SwitchExterminationKey.getKey().getDisplayName().getString()));
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CapabilityProviders.of(new MTKSwordCapability(stack));
    }


    @Override
    public CapabilityType<MTKSwordCapability, Boolean> getCapabilityType() {
        return MTKCapabilities.KILL_SWORD;
    }
}
