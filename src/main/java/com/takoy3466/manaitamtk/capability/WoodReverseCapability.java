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

/**
 * 値は今のところ使っていません(将来オン/オフ切り替えを付ける場合用)。
 */
public class WoodReverseCapability extends AbstractCapability<Boolean> implements IDataAttachment, IHasSelfType<WoodReverseCapability> {

    public WoodReverseCapability(ItemStack stack) {
        super(stack, "woodReverse", CapabilityDataTypes.BOOLEAN, true);
    }

    @Override
    public Capability<WoodReverseCapability> getSelfType() {
        return MTKCapabilities.WOOD_REVERSE.getCapability();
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
