package com.takoy3466.manaitamtk.init;

import com.takoy3466.manaitamtk.capability.*;
import com.takoy3466.manaitamtk.capability.api.CapabilityDataTypes;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.registry.register.CapabilityRegister;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class MTKCapabilities {

    public static final CapabilityType<MTKSwordCapability, Boolean> KILL_SWORD = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN);

    public static final CapabilityType<InvincibleCapability, Boolean> INVINCIBLE = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN);

    public static final CapabilityType<FlyCapability, FlyCapability.FlySpeed> FLY = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.FLY_SPEED);

    public static final CapabilityType<MultipleCapability, Integer> MULTIPLE = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.INT);

    public static final CapabilityType<SpreadGrowCapability, Integer> SPREAD_GROW = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.INT);

    public static final CapabilityType<WoodReverseCapability, Boolean> WOOD_REVERSE = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN);

    public static final CapabilityType<RangeBreakCapability, Integer> RANGE_BREAK = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.INT);

    public static final CapabilityType<PortableFurnaceCapability, Boolean> PORTABLE_FURNACE = CapabilityRegister.register(new CapabilityToken<>() {}, CapabilityDataTypes.BOOLEAN);
}
