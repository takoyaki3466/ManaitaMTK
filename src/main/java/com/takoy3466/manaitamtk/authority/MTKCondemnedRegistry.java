package com.takoy3466.manaitamtk.authority;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * ManaitaGodSwordで倒した個体のUUID台帳です(ワールドに保存されます)。
 * <p>
 * 記録するのは「その個体」だけなので、同じ種類の別個体は普通に召喚できます。
 * 肥大化しないよう上限(MAX_ENTRIES)を設け、超えたら最も長く復活を試みられていない記録から消します。
 * 個体側のNBTにも宣告フラグが残るため、台帳から消えた古い記録でも、保存データ経由の復活は防げます。
 */
public class MTKCondemnedRegistry extends SavedData {
    public static final String NAME = "manaitamtk_condemned";
    public static final int MAX_ENTRIES = 8192;

    /** UUID → 最後に記録・復活阻止したゲーム時間。アクセス順(LRU)で並ぶ */
    private final LinkedHashMap<UUID, Long> entries = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, Long> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    @Nullable
    public static MTKCondemnedRegistry get(@Nullable MinecraftServer server) {
        if (server == null) {
            return null;
        }
        try {
            return server.overworld().getDataStorage().computeIfAbsent(MTKCondemnedRegistry::load, MTKCondemnedRegistry::new, NAME);
        } catch (Throwable e) {
            return null;
        }
    }

    @Nullable
    public static MTKCondemnedRegistry get() {
        return get(ServerLifecycleHooks.getCurrentServer());
    }

    public static boolean isRegistered(Entity entity) {
        if (entity.level().isClientSide()) {
            return false;
        }
        MTKCondemnedRegistry registry = get(entity.getServer());
        if (registry == null || !registry.entries.containsKey(entity.getUUID())) {
            return false;
        }
        // 復活を試みられた記録は新しく保つ(LRUで消されにくくする)
        registry.entries.put(entity.getUUID(), entity.level().getGameTime());
        registry.setDirty();
        return true;
    }

    public void add(UUID uuid, long gameTime) {
        entries.put(uuid, gameTime);
        setDirty();
    }

    public boolean remove(UUID uuid) {
        boolean removed = entries.remove(uuid) != null;
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public int clear() {
        int size = entries.size();
        entries.clear();
        setDirty();
        return size;
    }

    public int size() {
        return entries.size();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        entries.forEach((uuid, time) -> {
            CompoundTag entry = new CompoundTag();
            entry.put("U", NbtUtils.createUUID(uuid));
            entry.putLong("T", time);
            list.add(entry);
        });
        tag.put("Entries", list);
        return tag;
    }

    public static MTKCondemnedRegistry load(CompoundTag tag) {
        MTKCondemnedRegistry registry = new MTKCondemnedRegistry();
        ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.contains("U")) {
                registry.entries.put(NbtUtils.loadUUID(entry.get("U")), entry.getLong("T"));
            }
        }
        return registry;
    }
}
