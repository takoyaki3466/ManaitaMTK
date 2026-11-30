package com.takoy3466.manaitamtk.core.registry.register;

import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.capability.api.CapabilityDataType;
import com.takoy3466.manaitamtk.core.CapabilityType;
import com.takoy3466.manaitamtk.core.MTKCapabilityList;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

public class CapabilityRegister {

    /**
     * Capabilityを登録します。登録したものは MTKCapabilityList.CAPABILITIES に入り、イベントの配布対象になります。
     * @param capabilityClass Capabilityのクラス(RegisterCapabilitiesEventへの登録に使います)
     * @param token new CapabilityToken&lt;&gt;(){} を渡してください
     * @param dataType 値の型。単一の値を持たない場合は null
     * @param name ID(manaitamtk:name)。重複不可
     */
    public static <T, U> CapabilityType<T, U> register(Class<T> capabilityClass, CapabilityToken<T> token, @Nullable CapabilityDataType<U> dataType, String name) {
        ResourceLocation id = new ResourceLocation(ManaitaMTK.MOD_ID, name);

        if (MTKCapabilityList.ID_TO_CAPABILITY.containsKey(id)) {
            throw new IllegalStateException("Duplicate capability id: " + id);
        }

        CapabilityType<T, U> capabilityType = CapabilityType.of(capabilityClass, CapabilityManager.get(token), dataType, id);

        MTKCapabilityList.CAPABILITIES.add(capabilityType);
        MTKCapabilityList.ID_TO_CAPABILITY.put(id, capabilityType);
        MTKCapabilityList.CAPABILITY_TO_ID.put(capabilityType, id);

        return capabilityType;
    }

    /**
     * mod busに登録してください。
     */
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        for (CapabilityType<?, ?> capabilityType : MTKCapabilityList.CAPABILITIES) {
            event.register(capabilityType.getCapabilityClass());
        }
    }

    @Nullable
    public static CapabilityType<?, ?> getCapability(ResourceLocation id) {
        return MTKCapabilityList.ID_TO_CAPABILITY.get(id);
    }

    @Nullable
    public static ResourceLocation getId(CapabilityType<?, ?> capability) {
        return MTKCapabilityList.CAPABILITY_TO_ID.get(capability);
    }
}
