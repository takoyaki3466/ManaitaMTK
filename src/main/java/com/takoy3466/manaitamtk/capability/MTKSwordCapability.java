package com.takoy3466.manaitamtk.capability;

import com.takoy3466.manaitamtk.capability.api.*;
import com.takoy3466.manaitamtk.core.MTKKeyAction;
import com.takoy3466.manaitamtk.core.keyMapping.MTKKeyNames;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.util.WeaponUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Predicate;

/**
 * 値(Boolean)は「全生物を対象にするか(true) / 敵のみか(false)」を表します。
 */
public class MTKSwordCapability extends AbstractCapability<Boolean> implements IDataAttachment, IUseHoverText, IHasSelfType<MTKSwordCapability> {
    private static final Component SWORD_TEXT_ENEMY = Component.translatable("gui.overlay.sword.enemy_die").withStyle(ChatFormatting.WHITE);
    private static final Component SWORD_TEXT_ALL = Component.translatable("gui.overlay.sword.all_die").withStyle(ChatFormatting.RED);
    private static final Component MODE = Component.translatable("item.manaitamtk.manaita_sword.hover_text_mode");

    /** ManaitaGodSword用か。trueなら右クリックの処理はアイテム側(新しい即死)に任せる */
    private final boolean godSword;

    public MTKSwordCapability(ItemStack stack) {
        this(stack, false);
    }

    public MTKSwordCapability(ItemStack stack, boolean godSword) {
        super(stack, "isKillAll", CapabilityDataTypes.BOOLEAN, false);
        this.godSword = godSword;
    }

    @Override
    public Capability<MTKSwordCapability> getSelfType() {
        return MTKCapabilities.KILL_SWORD.getCapability();
    }

    @Override
    public boolean onRightClickItem(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity interactEntity, InteractionHand hand) {
        if (this.godSword || level.isClientSide() || !(interactEntity instanceof Player player)) {
            return false;
        }

        Predicate<LivingEntity> allEntity = entity -> entity != player;
        Predicate<LivingEntity> onlyEnemy = entity -> entity != player && entity instanceof Enemy;

        List<LivingEntity> targets = WeaponUtil.selectTargets(LivingEntity.class, level, player, 50, getData() ? allEntity : onlyEnemy);

        WeaponUtil.lightningStriker(targets, level, player);

        return true;
    }

    @Override
    public boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, MTKKeyAction action, EquipmentSlot slot) {
        if (level.isClientSide() || !action.is(MTKKeyNames.SWITCH_EXTERMINATION) || slot.getType() != EquipmentSlot.Type.HAND) {
            return false;
        }
        if (!(interactEntity instanceof Player player) || !player.isShiftKeyDown()) {
            return false;
        }

        setData(!getData());
        return false;
    }

    @Override
    public Component appendHoverText(ItemStack stack) {
        return Component.literal(MODE.getString() + (getData() ? SWORD_TEXT_ALL : SWORD_TEXT_ENEMY).getString());
    }
}
