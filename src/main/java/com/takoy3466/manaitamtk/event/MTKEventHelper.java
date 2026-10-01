package com.takoy3466.manaitamtk.event;

import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.capability.api.IUseHoverText;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.MTKCapabilityList;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.api.IDataAttachment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.function.Consumer;
import java.util.function.Function;

public class MTKEventHelper {

    public static void invincibleCancel(LivingEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity == null) {
            return;
        }

        boolean isCancel = false;
        for (EquipmentSlot slot : MTKSubscribeEvent.ARMOR_SLOTS) {
            if (CapabilityUtil.isPresent(livingEntity.getItemBySlot(slot), MTKCapabilities.INVINCIBLE)) {
                isCancel = true;
                break;
            }
        }

        event.setCanceled(isCancel);
    }

    public static boolean attachmentExecute(ItemStack stack, Function<IDataAttachment, Boolean> function) {
        if (stack.isEmpty()) {
            return false;
        }

        for (CapabilityType<?, ?> capability : MTKCapabilityList.CAPABILITIES) {
            return attachmentExecute(stack, capability.getCapability(), function);
        }

        return false;
    }

    public static boolean attachmentExecute(ItemStack stack, Capability<?> capability, Function<IDataAttachment, Boolean> function) {
        if (stack.isEmpty() || !CapabilityUtil.isPresent(stack, capability)) {
            return false;
        }

        Object object = CapabilityUtil.get(stack, capability);
        if (object instanceof IDataAttachment dataAttachment) {
            return function.apply(dataAttachment);
        }
        return false;
    }

    public static void addHoverText(ItemStack stack, Consumer<IUseHoverText> consumer) {
        if (stack.isEmpty()) {
            return;
        }

        for (CapabilityType<?, ?> capability : MTKCapabilityList.CAPABILITIES) {
            addHoverText(stack, capability.getCapability(), consumer);
        }
    }

    public static void addHoverText(ItemStack stack, Capability<?> capability, Consumer<IUseHoverText> consumer) {
        if (stack.isEmpty() || !CapabilityUtil.isPresent(stack, capability)) {
            return;
        }

        Object object = CapabilityUtil.get(stack, capability);
        if (object instanceof IUseHoverText useHoverText) {
            consumer.accept(useHoverText);
        }
    }
}
