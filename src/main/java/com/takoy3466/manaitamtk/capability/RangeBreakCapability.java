package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.ToolUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public class RangeBreakCapability extends AbstractCapability<Integer> implements IDataAttachment, IHasSelfType<RangeBreakCapability> {

    public RangeBreakCapability(ItemStack stack) {
        super(stack, "range_break", CapabilityDataTypes.INT, 1);
    }

    @Override
    public Capability<RangeBreakCapability> getSelfType() {
        return MTKCapabilities.RANGE_BREAK.getCapability();
    }

    @Override
    public boolean onRightClickBlock(@NotNull Level level, @NotNull BlockPos pos, @NotNull Direction face, @NotNull Entity interactEntity, InteractionHand hand) {
        if (level.isClientSide() || !(interactEntity instanceof LivingEntity livingEntity)) {
            return false;
        }

        if (!livingEntity.isSteppingCarefully()) {
            return false;
        }

        ToolUtil.rangeBreak(level, pos.getX(), pos.getY(), pos.getZ(), livingEntity, getData());

        return true;
    }
}
