package com.takoy3466.manaitamtk.item.armor;

import com.takoy3466.manaitamtk.capability.FlyCapability;
import com.takoy3466.manaitamtk.capability.InvincibleCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityProviders;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

public class HelmetManaita extends armorManaitaCore {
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
        return CapabilityProviders.of(new FlyCapability(stack), new InvincibleCapability(stack));
    }
}
