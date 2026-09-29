package com.takoy3466.manaitamtk.core.keyMapping;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeys;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.NotNull;

public class KeyMappingRegister {
    private final String MOD_ID;
    private final String KEY_CATEGORIES;

    public KeyMappingRegister(String modId) {
        this.MOD_ID = modId;
        this.KEY_CATEGORIES = "key." + modId + ".categories";
    }

    public static KeyMappingRegister create(String modId) {
        return new KeyMappingRegister(modId);
    }

    public KeyMapping register(@NotNull String keyName, @NotNull int key) {
        String KEY_NAME = "key." + MOD_ID + "." + keyName;
        KeyMapping keyMapping = new KeyMapping(KEY_NAME, key, KEY_CATEGORIES);
        MTKKeys.MAPPINGS.add(keyMapping);
        return keyMapping;

    }

    public String getCategories() {
        return KEY_CATEGORIES;
    }
}
