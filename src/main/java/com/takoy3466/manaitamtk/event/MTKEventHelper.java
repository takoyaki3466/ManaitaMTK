package com.takoy3466.manaitamtk.event;

import com.takoy3466.manaitamtk.capability.InvincibleCapability;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.api.IDataAttachment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.NonNullConsumer;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Optional;
import java.util.function.Function;

public class MTKEventHelper {

    public static void invincibleCancel(LivingEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity == null) {
            return;
        }

        boolean isCancel = false;
        for (EquipmentSlot slot : MTKSubscribeEvent.SLOTS) {
            Optional<InvincibleCapability> capability = livingEntity.getItemBySlot(slot).getCapability(MTKCapabilities.INVINCIBLE).resolve();
            if (capability.isPresent()) {
                isCancel = true;
                break;
            }
        }

        event.setCanceled(isCancel);
    }

    public static <T> void execute(Capability<T> cap, ItemStack stack, NonNullConsumer<? super T> consumer) {
        stack.getCapability(cap).ifPresent(consumer);
    }

    public static <T extends IDataAttachment> boolean attachmentExecute(ItemStack stack, Capability<T> capability, Function<T, Boolean> function) {
        if (stack.isEmpty()) {
            return false;
        }

        T t = stack.getCapability(capability).resolve().orElseThrow(() -> new IllegalStateException("Capability " + capability + " is not attached to ItemStack: " + stack));
        return function.apply(t);
    }
}
