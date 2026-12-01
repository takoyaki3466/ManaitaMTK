package com.takoy3466.manaitamtk.core.keyMapping;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeys;
import com.takoy3466.manaitamtk.core.MTKKeyAction;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KeyMapping を登録し、それぞれに対応する MTKKeyAction を自動で作って結び付けます。
 * <ul>
 *     <li>register: 押されたらサーバーへ送るキー(Capabilityの onKeyDown に届く)</li>
 *     <li>registerLocal: クライアント内だけで使うキー(画面操作など。サーバーへは送らない)</li>
 * </ul>
 */
@OnlyIn(Dist.CLIENT)
public class KeyMappingRegister {
    private final String MOD_ID;
    private final String KEY_CATEGORIES;
    private final List<Entry> entries = new ArrayList<>();

    public KeyMappingRegister(String modId) {
        this.MOD_ID = modId;
        this.KEY_CATEGORIES = "key." + modId + ".categories";
    }

    public static KeyMappingRegister create(String modId) {
        return new KeyMappingRegister(modId);
    }

    /** 押されたらサーバーへ送るキーを登録します */
    public KeyMapping register(@NotNull String keyName, int key) {
        return register(keyName, key, true);
    }

    /** クライアント内だけで使うキーを登録します */
    public KeyMapping registerLocal(@NotNull String keyName, int key) {
        return register(keyName, key, false);
    }

    private KeyMapping register(String keyName, int key, boolean sendToServer) {
        String KEY_NAME = "key." + MOD_ID + "." + keyName;
        KeyMapping keyMapping = new KeyMapping(KEY_NAME, key, KEY_CATEGORIES);
        entries.add(new Entry(keyMapping, MTKKeyAction.of(MOD_ID, keyName), sendToServer));
        MTKKeys.MAPPINGS.add(keyMapping);
        return keyMapping;
    }

    /** 押されたキーに対応する登録を探します。該当が無ければ null */
    @Nullable
    public Entry find(int key, int scanCode) {
        for (Entry entry : entries) {
            if (entry.keyMapping().matches(key, scanCode)) {
                return entry;
            }
        }
        return null;
    }

    /** KeyMapping に対応する操作。このレジスタで登録したものでなければ null */
    @Nullable
    public MTKKeyAction getAction(KeyMapping keyMapping) {
        for (Entry entry : entries) {
            if (entry.keyMapping() == keyMapping) {
                return entry.action();
            }
        }
        return null;
    }

    /** 登録したすべてのキー(RegisterKeyMappingsEvent での登録に使う) */
    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public String getCategories() {
        return KEY_CATEGORIES;
    }

    /**
     * @param sendToServer 押されたときにサーバーへ送るか
     */
    public record Entry(KeyMapping keyMapping, MTKKeyAction action, boolean sendToServer) {
    }
}
