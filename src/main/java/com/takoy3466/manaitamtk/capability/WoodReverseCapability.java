package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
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

public class WoodReverseCapability extends AbstractCapability<Boolean> implements IDataAttachment, IHasSelfType<WoodReverseCapability> {
    public WoodReverseCapability() {
        super(true, "");
    }

    @Override
    public CompoundTag put(CompoundTag tag) {
        return tag;
    }

    @Override
    public void set(CompoundTag tag) {
    }

    @Override
    public Capability<WoodReverseCapability> getSelfType() {
        return MTKCapabilities.WOOD_REVERSE;
    }

    @Override
    public boolean onRightClickBlock(@NotNull Level level, @NotNull BlockPos pos, @NotNull Direction face, @NotNull Entity interactEntity, InteractionHand hand) {
        if (level.isClientSide() || !(interactEntity instanceof LivingEntity livingEntity)) {
            return false;
        }

        if (!livingEntity.isSteppingCarefully()) {
            return false;
        }

        ToolUtil.woodReverse(level, pos, livingEntity, livingEntity.getItemInHand(hand), hand);
        return true;
    }
}
