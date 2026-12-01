package com.takoy3466.manaitamtk.mixin.client;

import com.takoy3466.manaitamtk.init.ItemsInit;
import com.takoy3466.manaitamtk.util.ManaitaTextUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @ModifyArg(method = "renderSelectedItemName" + "(Lnet/minecraft/client/gui/GuiGraphics;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;" + "drawString(Lnet/minecraft/client/gui/Font;" + "Lnet/minecraft/network/chat/Component;" + "III)I"), index = 1)
    private Component renderSelectedItemName(Component original) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return original;
        }

        ItemStack stack = minecraft.player.getMainHandItem();

        if (!stack.is(ItemsInit.MANAITA_GOD_SWORD.get())) {
            return original;
        }

        return ManaitaTextUtil.toRainbow(original);
    }
}
