package com.takoy3466.manaitamtk.capability.api;

import com.takoy3466.manaitamtk.core.MTKKeyAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * Capabilityを持つアイテムにイベント処理を付けるためのインターフェースです。
 * イベントは MTKCapabilityEvent から、そのアイテムが持つ全Capabilityに配られます。
 * Capability自身が自分のItemStackを持っているので、値は getData()/setData() で直接読み書きできます。
 * <p>
 * すべてのメソッドの戻り値は既存イベントをキャンセルするかどうかを示しています。
 */
public interface IDataAttachment {

    /** サーバー側で呼ばれます。 */
    default boolean onRightClickItem(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity interactEntity, InteractionHand hand) {
        return false;
    }

    /** サーバー側で呼ばれます。 */
    default boolean onRightClickBlock(@NotNull Level level, @NotNull BlockPos pos, @NotNull Direction face, @NotNull Entity interactEntity, InteractionHand hand) {
        return false;
    }

    /** 注意: 何もない所の左クリック(LeftClickEmpty)はクライアントでしか発火しません。 */
    default boolean onLeftClickItem(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity interactEntity, InteractionHand hand) {
        return false;
    }

    /** サーバー側で呼ばれます。 */
    default boolean onLeftClickBlock(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity interactEntity, InteractionHand hand) {
        return false;
    }

    /**
     * キー入力時にサーバー側で呼ばれます。プレイヤーの全装備スロットのアイテムに配られるので、
     * 必要なら slot で絞り込んでください。
     */
    default boolean onKeyDown(@NotNull Level level, @NotNull Entity interactEntity, MTKKeyAction action, EquipmentSlot slot) {
        return false;
    }

    /** 毎tick、装備スロット(手・防具)にあるアイテムに対してサーバー側で呼ばれます。 */
    default boolean onInvTick(@NotNull Level level, @NotNull Entity tickEntity, EquipmentSlot slot) {
        return false;
    }

    /**
     * 装備が変わったときに、外したアイテム(previousStack)と着けたアイテム(currentStack)の両方のCapabilityに対して呼ばれます。
     * NBTが変わっただけでも発火する点に注意してください。
     */
    default boolean onLivingEquipmentChange(@NotNull Level level, @NotNull Entity interactEntity, EquipmentSlot slot, ItemStack currentStack, ItemStack previousStack) {
        return false;
    }

    /** サーバー側で呼ばれます。 */
    default boolean onAttackEntity(@NotNull Level level, @NotNull Player player, @NotNull Entity target) {
        return false;
    }
}
