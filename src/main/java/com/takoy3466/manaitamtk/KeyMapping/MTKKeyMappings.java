package com.takoy3466.manaitamtk.KeyMapping;

import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.core.keyMapping.KeyMappingRegister;
import com.takoy3466.manaitamtk.core.keyMapping.MTKKeyNames;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

import java.awt.event.KeyEvent;

@OnlyIn(Dist.CLIENT)
public class MTKKeyMappings {
    public static final KeyMappingRegister KEY = KeyMappingRegister.create(ManaitaMTK.MOD_ID);

    // サーバーへ送るキー(Capabilityの onKeyDown に MTKKeyAction として届く)
    public static KeyMapping HelmetKey = KEY.register(MTKKeyNames.HELMET, KeyEvent.VK_V);
    public static KeyMapping FlySpeedKey = KEY.register(MTKKeyNames.FLY_SPEED, KeyEvent.VK_Z);
    public static KeyMapping MagnificationKey = KEY.register(MTKKeyNames.MAGNIFICATION, KeyEvent.VK_G);
    public static KeyMapping SwitchExterminationKey = KEY.register(MTKKeyNames.SWITCH_EXTERMINATION, KeyEvent.VK_M);

    // クライアント内だけで使うキー
    public static KeyMapping MTKSwitcherOpenKey = KEY.registerLocal(MTKKeyNames.SWITCHER_OPEN, GLFW.GLFW_KEY_X);
    public static KeyMapping MTKSwitcherSelectKey = KEY.registerLocal(MTKKeyNames.SWITCHER_SELECT, KeyEvent.VK_C);
}
