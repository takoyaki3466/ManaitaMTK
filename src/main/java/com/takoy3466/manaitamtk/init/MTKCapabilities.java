package com.takoy3466.manaitamtk.init;

import com.takoy3466.manaitamtk.capability.*;
import com.takoy3466.manaitamtk.capability.api.CapabilityDataTypes;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.registry.register.CapabilityRegister;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class MTKCapabilities {

    public static final CapabilityType<MTKSwordCapability, Boolean> KILL_SWORD = CapabilityRegister.register(MTKSwordCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN, "kill_sword");

    public static final CapabilityType<InvincibleCapability, Boolean> INVINCIBLE = CapabilityRegister.register(InvincibleCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN, "invincible");

    public static final CapabilityType<FlyCapability, FlyCapability.FlySpeed> FLY = CapabilityRegister.register(FlyCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.FLY_SPEED, "fly");

    public static final CapabilityType<MultipleCapability, Integer> MULTIPLE = CapabilityRegister.register(MultipleCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.INT, "multiple");

    public static final CapabilityType<SpreadGrowCapability, Integer> SPREAD_GROW = CapabilityRegister.register(SpreadGrowCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.INT, "spread_grow");

    public static final CapabilityType<WoodReverseCapability, Boolean> WOOD_REVERSE = CapabilityRegister.register(WoodReverseCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN, "wood_reverse");

    public static final CapabilityType<RangeBreakCapability, Integer> RANGE_BREAK = CapabilityRegister.register(RangeBreakCapability.class, new CapabilityToken<>() {}, CapabilityDataTypes.INT, "range_break");

    public static final CapabilityType<PortableFurnaceCapability, Void> PORTABLE_FURNACE = CapabilityRegister.register(PortableFurnaceCapability.class, new CapabilityToken<>() {}, null, "portable_furnace");

    public static void init() {
    }
}
