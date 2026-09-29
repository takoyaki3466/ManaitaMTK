package com.takoy3466.manaitamtk.item.armor;

import com.takoy3466.manaitamtk.capability.FlyCapability;
import com.takoy3466.manaitamtk.capability.InvincibleCapability;
import com.takoy3466.manaitamtk.core.interfaces.IHasCapability;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HelmetManaita extends armorManaitaCore implements IHasCapability {
    public HelmetManaita() {
        super(Type.HELMET, new Properties());
    }

    //ヘルメットをかぶった時の見た目を設定
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "manaitamtk:textures/models/armor/armor_manaita_layer.png";
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ICapabilityProvider() {
            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                FlyCapability fly = new FlyCapability(FlyCapability.FlySpeed.DEFAULT);
                InvincibleCapability invincible = new InvincibleCapability(true);

                deserializeCapability(stack, fly, invincible);

                if (cap == fly.getSelfType()) {
                    return getLazy(fly);
                }
                if (cap == invincible.getSelfType()) {
                    return getLazy(invincible);
                }
                return LazyOptional.empty();
            }
        };
    }
}
