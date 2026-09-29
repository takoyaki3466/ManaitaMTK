package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.capability.api.IDataAttachment;
import com.takoy3466.manaitamtk.capability.api.IHasSelfType;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public class MultipleCapability extends AbstractCapability<Integer> implements IDataAttachment, IHasSelfType<MultipleCapability> {
    public MultipleCapability(Integer data) {
        super(data, "multiple");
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
    public Capability<MultipleCapability> getSelfType() {
        return MTKCapabilities.MULTIPLE;
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, int key, int scanCode, int action, EquipmentSlot slot) {
        if (!level.isClientSide() || ! (interactEntity instanceof Player player)) {
            return false;
        }
        ItemStack stack = player.getItemBySlot(slot);

        if (MTKKeyMappings.MagnificationKey.consumeClick()) {

            switch (getMagnification(stack)) {
                case 1, 64 -> setMagnification(stack, 4);
                case 4 -> setMagnification(stack, 8);
                case 8 -> setMagnification(stack, 16);
                case 16 -> setMagnification(stack, 64);
            }

            player.displayClientMessage(Component.literal("MODE : " + getMagnification(stack) + "x"), true);
        }

        return false;
    }

    public int getMagnification(ItemStack stack) {
        MultipleCapability capability = CapabilityUtil.get(stack, getSelfType());
        return capability.getData();
    }

    public void setMagnification(ItemStack stack, int magnification) {
        MultipleCapability capability = CapabilityUtil.get(stack, getSelfType());
        capability.setData(magnification);
    }
}
