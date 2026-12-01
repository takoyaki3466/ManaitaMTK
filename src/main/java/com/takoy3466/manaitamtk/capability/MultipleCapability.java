package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.core.MTKKeyAction;
import com.takoy3466.manaitamtk.core.keyMapping.MTKKeyNames;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public class MultipleCapability extends AbstractCapability<Integer> implements IDataAttachment, IHasSelfType<MultipleCapability> {

    public MultipleCapability(ItemStack stack) {
        super(stack, "multiple", CapabilityDataTypes.INT, 1);
    }

    @Override
    public Capability<MultipleCapability> getSelfType() {
        return MTKCapabilities.MULTIPLE.getCapability();
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, MTKKeyAction action, EquipmentSlot slot) {
        if (level.isClientSide() || !action.is(MTKKeyNames.MAGNIFICATION) || slot.getType() != EquipmentSlot.Type.HAND) {
            return false;
        }
        if (!(interactEntity instanceof Player player)) {
            return false;
        }

        int next = switch (getData()) {
            case 4 -> 8;
            case 8 -> 16;
            case 16 -> 64;
            default -> 4; // 1, 64 など
        };
        setData(next);

        player.displayClientMessage(Component.literal("MODE : " + next + "x"), true);
        return false;
    }
}
