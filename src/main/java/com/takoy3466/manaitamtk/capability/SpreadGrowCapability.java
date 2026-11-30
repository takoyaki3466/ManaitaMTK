package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.config.MTKConfig;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.ToolUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
    private static final Component HOVER_TEXT = Component.translatable("item.manaitamtk.manaita_hoe.hover_text");

    public SpreadGrowCapability(ItemStack stack) {
        // configはアイテム生成時にはまだ読み込まれていないことがあるので、値が必要になった時点で読む
        super(stack, "radius", CapabilityDataTypes.INT, () -> MTKConfig.CROP_GROWTH_RADIUS.get());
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

        ToolUtil.spreadGrow(level, pos, getData());
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);

        return true;
    }

    @Override
    public Component appendHoverText(ItemStack stack) {
        return Component.literal(HOVER_TEXT.getString() + getData()).withStyle(ChatFormatting.GRAY);
    }
}
