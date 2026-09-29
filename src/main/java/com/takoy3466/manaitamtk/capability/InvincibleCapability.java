package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.AbstractCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.capability.api.IDataAttachment;
import com.takoy3466.manaitamtk.capability.api.IHasSelfType;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.nbt.CompoundTag;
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

public class InvincibleCapability extends AbstractCapability<Boolean> implements IDataAttachment, IHasSelfType<InvincibleCapability> {
    public InvincibleCapability(Boolean data) {
        super(data, "isInvincible");
    }

    @Override
    public CompoundTag put(CompoundTag tag) {
        tag.putBoolean(getTagName(), getData());
        return tag;
    }

    @Override
    public void set(CompoundTag tag) {
        setData(tag.getBoolean(getTagName()));
    }

    @Override
    public Capability<InvincibleCapability> getSelfType() {
        return MTKCapabilities.INVINCIBLE;
    }

    @Override
    public boolean onInvTick(@NotNull Level level, @NotNull Entity tickEntity, EquipmentSlot slot) {
        if (level.isClientSide()) {
            return false;
        }

        if (tickEntity instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20*20, 0));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20*20, 0));

            if (player.getFoodData().getFoodLevel() < 20) {
                player.getFoodData().setFoodLevel(20);
            }
            player.onUpdateAbilities();
        }
        return false;
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, int key, int scanCode, int action, EquipmentSlot slot) {
        if (level.isClientSide() || !(interactEntity instanceof Player player)) {
            return false;
        }

        ItemStack stack = player.getItemBySlot(slot);
        InvincibleCapability capability = CapabilityUtil.get(stack, getSelfType());

        String modeName = capability.getData() ? "NIGHT VISION and INVISIBILITY ON" : "NIGHT VISION and INVISIBILITY OFF";

        player.displayClientMessage(Component.literal("MODE :" + modeName),true);

        return false;
    }
}
