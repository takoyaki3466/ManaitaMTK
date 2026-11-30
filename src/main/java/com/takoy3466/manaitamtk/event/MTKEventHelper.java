package com.takoy3466.manaitamtk.event;

import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.capability.api.IDataAttachment;
import com.takoy3466.manaitamtk.capability.api.IUseHoverText;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.MTKCapabilityList;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class MTKEventHelper {

    public static void invincibleCancel(LivingEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity == null) {
            return;
        }

        for (EquipmentSlot slot : MTKCapabilityEvent.ARMOR_SLOTS) {
            if (CapabilityUtil.isPresent(livingEntity.getItemBySlot(slot), MTKCapabilities.INVINCIBLE)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /**
     * stackが持つ全ての IDataAttachment なCapabilityに function を実行します。
     * @return どれか1つでも true(=キャンセル)を返したら true
     */
    public static boolean attachmentExecute(ItemStack stack, Function<IDataAttachment, Boolean> function) {
        if (stack.isEmpty()) {
            return false;
        }

        boolean isCancel = false;
        for (CapabilityType<?, ?> capability : MTKCapabilityList.CAPABILITIES) {
            Optional<?> optional = CapabilityUtil.getOptional(stack, capability.getCapability());
            if (optional.isPresent() && optional.get() instanceof IDataAttachment dataAttachment) {
                // 短絡評価で後続のCapabilityが呼ばれなくならないよう、必ず先に実行する
                isCancel = function.apply(dataAttachment) | isCancel;
            }
        }

        return isCancel;
    }

    /**
     * stackが持つ全ての IUseHoverText なCapabilityに consumer を実行します。
     */
    public static void addHoverText(ItemStack stack, Consumer<IUseHoverText> consumer) {
        if (stack.isEmpty()) {
            return;
        }

        for (CapabilityType<?, ?> capability : MTKCapabilityList.CAPABILITIES) {
            Optional<?> optional = CapabilityUtil.getOptional(stack, capability.getCapability());
            if (optional.isPresent() && optional.get() instanceof IUseHoverText useHoverText) {
                consumer.accept(useHoverText);
            }
        }
    }
}
