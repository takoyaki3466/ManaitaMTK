package com.takoy3466.manaitamtk.capability.api;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface IUseHoverText {

    Component appendHoverText(ItemStack stack);
}
