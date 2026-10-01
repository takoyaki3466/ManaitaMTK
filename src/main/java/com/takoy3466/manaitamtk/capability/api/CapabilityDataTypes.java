package com.takoy3466.manaitamtk.capability.api;

import com.takoy3466.manaitamtk.capability.FlyCapability;
import com.takoy3466.manaitamtk.core.mtkTier.MTKTier;

public class CapabilityDataTypes {

    public static final CapabilityDataType<Integer> INT = new CapabilityDataType<>(1);
    public static final CapabilityDataType<Boolean> BOOLEAN = new CapabilityDataType<>(false);
    public static final CapabilityDataType<Float> FLOAT = new CapabilityDataType<>(0f);

    public static final CapabilityDataType<MTKTier> MTK_TIER = new CapabilityDataType<>(MTKTier.DEFAULT);
    public static final CapabilityDataType<FlyCapability.FlySpeed> FLY_SPEED = new CapabilityDataType<>(FlyCapability.FlySpeed.DEFAULT);
}
