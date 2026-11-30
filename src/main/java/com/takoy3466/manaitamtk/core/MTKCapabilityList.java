package com.takoy3466.manaitamtk.core;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public class MTKCapabilityList {

    public static final List<CapabilityType<?, ?>> CAPABILITIES = new ArrayList<>();

    public static final Map<ResourceLocation, CapabilityType<?,?>> ID_TO_CAPABILITY = new HashMap<>();
    public static final Map<CapabilityType<?, ?>, ResourceLocation> CAPABILITY_TO_ID = new IdentityHashMap<>();
}
