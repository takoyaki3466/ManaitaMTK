package com.takoy3466.manaitamtk.KeyMapping;

import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.core.MTKKeyAction;
import com.takoy3466.manaitamtk.core.keyMapping.KeyMappingRegister;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

import java.awt.event.KeyEvent;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class MTKKeyMappings {
    public static final KeyMappingRegister KEY = KeyMappingRegister.create(ManaitaMTK.MOD_ID);

    public static KeyMapping HelmetKey = KEY.register("helmetsetting",KeyEvent.VK_V);
    public static KeyMapping FlySpeedKey = KEY.register("flyspeedsetting",KeyEvent.VK_Z);
    public static KeyMapping MagnificationKey = KEY.register("magnification_key",KeyEvent.VK_G);
    public static KeyMapping MTKSwitcherOpenKey = KEY.register("mtk_switcher_open_key", GLFW.GLFW_KEY_X);
    public static KeyMapping MTKSwitcherSelectKey = KEY.register("mtk_switcher_select_key", KeyEvent.VK_C);
    public static KeyMapping SwitchExterminationKey = KEY.register("mtk_switch_extermination", KeyEvent.VK_M);

    /**
     * 押されたキーに対応する MTKKeyAction を返します。該当が無ければ null。
     */
    @Nullable
    public static MTKKeyAction getAction(int key, int scanCode) {
        if (HelmetKey.matches(key, scanCode)) return MTKKeyAction.HELMET;
        if (FlySpeedKey.matches(key, scanCode)) return MTKKeyAction.FLY_SPEED;
        if (MagnificationKey.matches(key, scanCode)) return MTKKeyAction.MAGNIFICATION;
        if (SwitchExterminationKey.matches(key, scanCode)) return MTKKeyAction.SWITCH_EXTERMINATION;
        if (MTKSwitcherOpenKey.matches(key, scanCode)) return MTKKeyAction.SWITCHER_OPEN;
        if (MTKSwitcherSelectKey.matches(key, scanCode)) return MTKKeyAction.SWITCHER_SELECT;
        return null;
    }
}
