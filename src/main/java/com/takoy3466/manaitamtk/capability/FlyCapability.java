package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class FlyCapability extends AbstractCapability<FlyCapability.FlySpeed> implements IDataAttachment, IUseHoverText, IHasSelfType<FlyCapability> {
    public static final Component HOVER_TEXT = Component.translatable("item.manaitamtk.helmet_manaita.hover_text");
    public static final Component FIRST_TEXT = Component.translatable("item.manaitamtk.fwai.first_text");

    public FlyCapability(FlySpeed flySpeed) {
        super(flySpeed, "flySpeed");
    }

    @Override
    public CompoundTag put(CompoundTag tag) {
        tag.putString(getTagName(), getData().name());
        return tag;
    }

    @Override
    public void set(CompoundTag tag) {
        setData(FlySpeed.valueOf(tag.getString(getTagName())));
    }

    @Override
    public Capability<FlyCapability> getSelfType() {
        return MTKCapabilities.FLY.getCapability();
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, int key, int scanCode, int action, EquipmentSlot slot) {
        if (level.isClientSide() || !MTKKeyMappings.FlySpeedKey.consumeClick()) {
            return false;
        }
        if (!(interactEntity instanceof Player player)) {
            return false;
        }

        ItemStack stack = player.getItemBySlot(slot);
        FlyCapability capability = CapabilityUtil.get(stack, getSelfType());
        capability.setData(capability.getData().getNext());

        String s =  switch (getData()) {
            case DEFAULT -> "0.05";
            case LOW -> "0.1";
            case MEDIUM -> "0.2";
            case EXTREME -> "0.6";
        };

        player.displayClientMessage(Component.literal(FIRST_TEXT.getString() + s),true);

        return false;
    }

    @Override
    public boolean onInvTick(@NotNull Level level, @NotNull Entity tickEntity, EquipmentSlot slot) {
        if (!(tickEntity instanceof Player player)) {
            return false;
        }
        if (level.isClientSide()) {
            return false;
        }
        ItemStack stack = player.getItemBySlot(slot);
        FlyCapability capability = CapabilityUtil.get(stack, getSelfType());
        player.getAbilities().setFlyingSpeed(capability.getData().getFlySpeed());
        player.onUpdateAbilities();
        return false;
    }

    @Override
    public boolean onLivingEquipmentChange(@NotNull Level level, @NotNull Entity interactEntity, ItemStack currentStack, ItemStack previousStack) {
        if (interactEntity instanceof Player player) {
            if (player.isCreative() || player.isSpectator()) {
                return false;
            }
            Optional<FlyCapability> previousData = previousStack.getCapability(getSelfType()).resolve();
            Optional<FlyCapability> currentData = currentStack.getCapability(getSelfType()).resolve();


            if (previousData.isEmpty()) {
                if (currentData.isEmpty()) {
                    player.getAbilities().mayfly = false;
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();

                    if (player instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.teleport(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot());
                    }
                }
            }else if (currentData.isPresent()) {
                player.getAbilities().mayfly = true;
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            }
        }

        return false;
    }

    @Override
    public Component appendHoverText(ItemStack stack) {
        return Component.literal(HOVER_TEXT.getString() + getData()).withStyle(ChatFormatting.GRAY);
    }

    public enum FlySpeed {
        DEFAULT(0.05f),
        LOW(0.1f),
        MEDIUM(0.2f),
        EXTREME(0.6f);

        private final float flySpeed;

        public FlySpeed getNext() {
            return switch (this) {
                case DEFAULT -> LOW;
                case LOW -> MEDIUM;
                case MEDIUM -> EXTREME;
                case EXTREME -> DEFAULT;
            };
        }

        FlySpeed(float flySpeed) {
            this.flySpeed = flySpeed;
        }

        public float getFlySpeed() {
            return flySpeed;
        }

    }
}
