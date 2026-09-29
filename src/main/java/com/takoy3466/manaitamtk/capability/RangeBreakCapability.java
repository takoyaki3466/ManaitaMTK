package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.capability.api.IDataAttachment;
import com.takoy3466.manaitamtk.capability.api.IHasSelfType;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.ToolUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public class RangeBreakCapability extends AbstractCapability<Integer> implements IDataAttachment, IHasSelfType<RangeBreakCapability> {
    public RangeBreakCapability(Integer data) {
        super(data, "range_break");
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
    public Capability<RangeBreakCapability> getSelfType() {
        return MTKCapabilities.RANGE_BREAK;
    }

    @Override
    public boolean onRightClickBlock(@NotNull Level level, @NotNull BlockPos pos, @NotNull Direction face, @NotNull Entity interactEntity, InteractionHand hand) {
        if (level.isClientSide() || !(interactEntity instanceof LivingEntity livingEntity)) {
            return false;
        }

        if (!livingEntity.isSteppingCarefully()) {
            return false;
        }

        RangeBreakCapability capability = CapabilityUtil.get(livingEntity.getItemInHand(hand), getSelfType());

        ToolUtil.rangeBreak(level, pos.getX(), pos.getY(), pos.getZ(), livingEntity, capability.getData());

        return true;
    }
}
