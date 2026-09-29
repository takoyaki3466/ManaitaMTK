package com.takoy3466.manaitamtk.init;

import com.takoy3466.manaitamtk.capability.*;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class MTKCapabilities {

    public static final Capability<MTKSwordCapability> KILL_SWORD = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<InvincibleCapability> INVINCIBLE = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<FlyCapability> FLY = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<MultipleCapability> MULTIPLE = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<SpreadGrowCapability> SPREAD_GROW = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<WoodReverseCapability> WOOD_REVERSE = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<RangeBreakCapability> RANGE_BREAK = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<PortableFurnaceCapability> PORTABLE_FURNACE = CapabilityManager.get(new CapabilityToken<>() {
    });
}
