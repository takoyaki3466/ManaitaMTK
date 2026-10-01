package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.config.MTKConfig;
import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.ToolUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public class SpreadGrowCapability extends AbstractCapability<Integer> implements IDataAttachment, IUseHoverText, IHasSelfType<SpreadGrowCapability> {
    private final Component hoverText = Component.translatable("item.manaitamtk.manaita_hoe.hover_text");

    public SpreadGrowCapability(Integer data) {
        super(data, "radius");
    }

    @Override
    public CompoundTag put(CompoundTag tag) {
        tag.putInt(getTagName(), getData());
        return tag;
    }

    @Override
    public void set(CompoundTag tag) {
        setData(tag.getInt(getTagName()));
    }

    @Override
    public Capability<SpreadGrowCapability> getSelfType() {
        return MTKCapabilities.SPREAD_GROW.getCapability();
    }

    @Override
    public boolean onRightClickBlock(@NotNull Level level, @NotNull BlockPos pos, @NotNull Direction face, @NotNull Entity interactEntity, InteractionHand hand) {
        if (level.isClientSide() || !(interactEntity instanceof Player player)) {
            return false;
        }

        if (!player.isSteppingCarefully()) {
            return false;
        }

        ItemStack stack = player.getItemInHand(hand);
        SpreadGrowCapability capability = CapabilityUtil.get(stack, getSelfType());

        ToolUtil.spreadGrow(level, pos, capability.getData());
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);

        return true;
    }

    @Override
    public Component appendHoverText(ItemStack stack) {
        return Component.literal(hoverText.getString() + MTKConfig.CROP_GROWTH_RADIUS.get()).withStyle(ChatFormatting.GRAY);
    }
}
