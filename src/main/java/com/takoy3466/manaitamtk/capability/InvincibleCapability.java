package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.core.MTKKeyAction;
import com.takoy3466.manaitamtk.core.keyMapping.MTKKeyNames;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

/**
 * 値(Boolean)は「暗視・透明化を付与するか」を表します。無敵判定自体は Capability の有無で行います(MTKEventHelper#invincibleCancel)。
 */
public class InvincibleCapability extends AbstractCapability<Boolean> implements IDataAttachment, IHasSelfType<InvincibleCapability> {

    public InvincibleCapability(ItemStack stack) {
        super(stack, "isInvincible", CapabilityDataTypes.BOOLEAN, true);
    }

    @Override
    public Capability<InvincibleCapability> getSelfType() {
        return MTKCapabilities.INVINCIBLE.getCapability();
    }

    @Override
    public boolean onInvTick(@NotNull Level level, @NotNull Entity tickEntity, EquipmentSlot slot) {
        if (level.isClientSide() || slot.getType() != EquipmentSlot.Type.ARMOR || !(tickEntity instanceof Player player)) {
            return false;
        }

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2, false, false, false));

        if (getData()) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 20, 0, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 20, 0, false, false, false));
        }

        if (player.getFoodData().getFoodLevel() < 20) {
            player.getFoodData().setFoodLevel(20);
        }
        return false;
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, MTKKeyAction action, EquipmentSlot slot) {
        if (level.isClientSide() || !action.is(MTKKeyNames.HELMET) || slot.getType() != EquipmentSlot.Type.ARMOR) {
            return false;
        }
        if (!(interactEntity instanceof Player player)) {
            return false;
        }

        boolean enabled = !getData();
        setData(enabled);

        if (!enabled) {
            player.removeEffect(MobEffects.NIGHT_VISION);
            player.removeEffect(MobEffects.INVISIBILITY);
        }

        String modeName = enabled ? "NIGHT VISION and INVISIBILITY ON" : "NIGHT VISION and INVISIBILITY OFF";
        player.displayClientMessage(Component.literal("MODE : " + modeName), true);

        return false;
    }
}
