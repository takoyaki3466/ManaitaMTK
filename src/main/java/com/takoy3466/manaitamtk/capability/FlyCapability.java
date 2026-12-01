package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.core.MTKKeyAction;
import com.takoy3466.manaitamtk.core.keyMapping.MTKKeyNames;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

public class FlyCapability extends AbstractCapability<FlyCapability.FlySpeed> implements IDataAttachment, IUseHoverText, IHasSelfType<FlyCapability> {
    public static final Component HOVER_TEXT = Component.translatable("item.manaitamtk.helmet_manaita.hover_text");
    public static final Component FIRST_TEXT = Component.translatable("item.manaitamtk.fwai.first_text");

    public FlyCapability(ItemStack stack) {
        super(stack, "flySpeed", CapabilityDataTypes.FLY_SPEED, FlySpeed.DEFAULT);
    }

    @Override
    public Capability<FlyCapability> getSelfType() {
        return MTKCapabilities.FLY.getCapability();
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, MTKKeyAction action, EquipmentSlot slot) {
        if (level.isClientSide() || !action.is(MTKKeyNames.FLY_SPEED) || slot.getType() != EquipmentSlot.Type.ARMOR) {
            return false;
        }
        if (!(interactEntity instanceof Player player)) {
            return false;
        }

        FlySpeed next = getData().getNext();
        setData(next);

        player.displayClientMessage(Component.literal(FIRST_TEXT.getString() + next.getFlySpeed()), true);
        return false;
    }

    @Override
    public boolean onInvTick(@NotNull Level level, @NotNull Entity tickEntity, EquipmentSlot slot) {
        if (level.isClientSide() || slot.getType() != EquipmentSlot.Type.ARMOR || !(tickEntity instanceof Player player)) {
            return false;
        }

        Abilities abilities = player.getAbilities();
        boolean changed = false;

        // ゲームモード変更などで mayfly が外れた場合にも戻す
        if (!abilities.mayfly) {
            abilities.mayfly = true;
            changed = true;
        }

        float speed = getData().getFlySpeed();
        if (abilities.getFlyingSpeed() != speed) {
            abilities.setFlyingSpeed(speed);
            changed = true;
        }

        // 毎tick同期パケットを送らないよう、変化があったときだけ反映する
        if (changed) {
            player.onUpdateAbilities();
        }
        return false;
    }

    @Override
    public boolean onLivingEquipmentChange(@NotNull Level level, @NotNull Entity interactEntity, EquipmentSlot slot, ItemStack currentStack, ItemStack previousStack) {
        if (level.isClientSide() || slot.getType() != EquipmentSlot.Type.ARMOR || !(interactEntity instanceof Player player)) {
            return false;
        }

        Abilities abilities = player.getAbilities();

        if (CapabilityUtil.isPresent(currentStack, MTKCapabilities.FLY)) {
            // 着けた(またはNBTが変わっただけ)。飛行可能にするだけで、強制的に飛ばせはしない
            if (!abilities.mayfly) {
                abilities.mayfly = true;
                player.onUpdateAbilities();
            }
            return false;
        }

        // ここに来るのは「飛行ヘルメットを外した」とき
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }

        abilities.mayfly = false;
        abilities.flying = false;
        abilities.setFlyingSpeed(FlySpeed.DEFAULT.getFlySpeed());
        player.onUpdateAbilities();

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.teleport(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot());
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

        FlySpeed(float flySpeed) {
            this.flySpeed = flySpeed;
        }

        public FlySpeed getNext() {
            return switch (this) {
                case DEFAULT -> LOW;
                case LOW -> MEDIUM;
                case MEDIUM -> EXTREME;
                case EXTREME -> DEFAULT;
            };
        }

        public float getFlySpeed() {
            return flySpeed;
        }
    }
}
