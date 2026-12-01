package com.takoy3466.manaitamtk.authority;

import com.mojang.logging.LogUtils;
import com.takoy3466.manaitamtk.mixin.authority.accessor.*;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.slf4j.Logger;

/**
 * ワールドの管理構造からエンティティを直接外す/戻す処理です。
 * 相手の remove() / discard() を呼ばないので、そこに仕込まれた守りは発動しません。
 */
public final class MTKWorldSurgery {
    private static final Logger LOGGER = LogUtils.getLogger();

    private MTKWorldSurgery() {
    }

    /**
     * 即死させた個体をワールドから完全に除去します(プレイヤーは対象外)。
     */
    public static void purge(ServerLevel level, Entity entity) {
        if (entity instanceof Player) {
            return;
        }
        MTKAuthority.bypass(() -> {
            MTKAuthority.setFlag(entity, IMTKEntity.FLAG_PURGED, true);
            ((EntityAccessor) (Object) entity).manaitamtk$setRemovalReason(Entity.RemovalReason.KILLED);

            try {
                entity.ejectPassengers();
                entity.stopRiding();
            } catch (Throwable ignored) {
            }

            // 1. 正規の経路(セクション・tickリスト・追跡の解除をまとめて行う)
            try {
                EntityInLevelCallback callback = ((EntityAccessor) (Object) entity).manaitamtk$getLevelCallback();
                callback.onRemove(Entity.RemovalReason.KILLED);
            } catch (Throwable throwable) {
                LOGGER.debug("[ManaitaMTK] levelCallback.onRemove failed for {}", entity, throwable);
            }

            // 2. 正規の経路を止められていても、管理リストから直接外す
            removeDirectly(level, entity);

            try {
                entity.invalidateCaps();
            } catch (Throwable ignored) {
            }
        });
    }

    /**
     * tickリスト・検索用の一覧・チャンクのセクション・追跡情報から直接外し、クライアントにも除去を通知します。
     */
    public static void removeDirectly(ServerLevel level, Entity entity) {
        ServerLevelAccessor levelAccessor = (ServerLevelAccessor) (Object) level;

        try {
            ((EntityTickListInvoker) (Object) levelAccessor.manaitamtk$getEntityTickList()).manaitamtk$invokeRemove(entity);
        } catch (Throwable ignored) {
        }

        PersistentEntitySectionManager<Entity> manager = levelAccessor.manaitamtk$getEntityManager();
        PersistentEntitySectionManagerAccessor managerAccessor = (PersistentEntitySectionManagerAccessor) (Object) manager;
        try {
            EntityLookupInvoker lookup = (EntityLookupInvoker) (Object) managerAccessor.manaitamtk$getVisibleEntityStorage();
            if (lookup.manaitamtk$invokeGetEntity(entity.getId()) == entity) {
                lookup.manaitamtk$invokeRemove(entity);
            }
        } catch (Throwable ignored) {
        }
        try {
            EntitySection<?> section = ((EntitySectionStorageInvoker) (Object) managerAccessor.manaitamtk$getSectionStorage())
                    .manaitamtk$invokeGetSection(SectionPos.asLong(entity.blockPosition()));
            if (section != null) {
                ((EntitySectionInvoker) (Object) section).manaitamtk$invokeRemove(entity);
            }
        } catch (Throwable ignored) {
        }

        if (!(entity instanceof Player)) {
            try {
                ((ServerChunkCacheInvoker) (Object) level.getChunkSource()).manaitamtk$invokeRemoveEntity(entity);
            } catch (Throwable ignored) {
            }

            ClientboundRemoveEntitiesPacket packet = new ClientboundRemoveEntitiesPacket(entity.getId());
            for (ServerPlayer player : level.players()) {
                player.connection.send(packet);
            }
        }
    }

    /** まだワールドの管理構造に残っているか(他Modに戻されていないか) */
    public static boolean isStillPresent(ServerLevel level, Entity entity) {
        ServerLevelAccessor levelAccessor = (ServerLevelAccessor) (Object) level;
        try {
            if (((EntityTickListInvoker) (Object) levelAccessor.manaitamtk$getEntityTickList()).manaitamtk$invokeContains(entity)) {
                return true;
            }
            EntityLookupInvoker lookup = (EntityLookupInvoker) (Object) ((PersistentEntitySectionManagerAccessor) (Object) levelAccessor.manaitamtk$getEntityManager()).manaitamtk$getVisibleEntityStorage();
            return lookup.manaitamtk$invokeGetEntity(entity.getId()) == entity;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 不死の個体がワールドの管理構造から外されていたら戻します(正規のアンロード中は何もしない)。
     * <p>
     * 一部だけ外されている(tickリストからだけ外された等)なら、その部分を戻します。
     * 登録の根元(levelCallback)ごと外されている場合は、チャンクの区画・クライアントとの同期まで含めて
     * 中途半端に戻すことはできないので、残骸を片付けてからバニラ本来の手順で丸ごと登録し直します。
     *
     * @return 何か直したら true
     */
    public static boolean ensurePresent(ServerLevel level, Entity entity) {
        if (((IMTKEntity) entity).manaitamtk$getRawRemovalReason() != null) {
            return false;
        }
        if (entity instanceof ServerPlayer player && player.hasDisconnected()) {
            return false;
        }
        if (isDetached(level, entity)) {
            reattach(level, entity);
            return true;
        }

        boolean repaired = false;
        ServerLevelAccessor levelAccessor = (ServerLevelAccessor) (Object) level;
        try {
            EntityTickListInvoker tickList = (EntityTickListInvoker) (Object) levelAccessor.manaitamtk$getEntityTickList();
            if (!tickList.manaitamtk$invokeContains(entity) && levelAccessor.manaitamtk$invokeIsPositionEntityTicking(entity.blockPosition())) {
                tickList.manaitamtk$invokeAdd(entity);
                repaired = true;
            }
        } catch (Throwable ignored) {
        }
        try {
            EntityLookupInvoker lookup = (EntityLookupInvoker) (Object) ((PersistentEntitySectionManagerAccessor) (Object) levelAccessor.manaitamtk$getEntityManager()).manaitamtk$getVisibleEntityStorage();
            EntityAccess existing = lookup.manaitamtk$invokeGetEntity(entity.getId());
            if (existing == null) {
                lookup.manaitamtk$invokeAdd(entity);
                repaired = true;
            }
        } catch (Throwable ignored) {
        }
        return repaired;
    }

    /** 登録の根元ごとワールドから外されているか */
    private static boolean isDetached(ServerLevel level, Entity entity) {
        if (!((IMTKEntity) entity).manaitamtk$wasInWorld()) {
            return false;
        }
        if (((EntityAccessor) (Object) entity).manaitamtk$getLevelCallback() == EntityInLevelCallback.NULL) {
            return true;
        }
        return entity instanceof ServerPlayer player && !level.players().contains(player);
    }

    /**
     * 残骸を片付けてから、バニラ本来の手順(PersistentEntitySectionManager#addNewEntity)で登録し直します。
     * チャンクの区画・tickリスト・検索用の一覧・クライアントとの同期(新しく出現したものとして全データを送る)が揃います。
     */
    private static void reattach(ServerLevel level, Entity entity) {
        ServerLevelAccessor levelAccessor = (ServerLevelAccessor) (Object) level;
        PersistentEntitySectionManager<Entity> manager = levelAccessor.manaitamtk$getEntityManager();
        PersistentEntitySectionManagerAccessor managerAccessor = (PersistentEntitySectionManagerAccessor) (Object) manager;

        // 1. 残骸を片付ける(二重登録を防ぐ)
        try {
            ((EntityTickListInvoker) (Object) levelAccessor.manaitamtk$getEntityTickList()).manaitamtk$invokeRemove(entity);
        } catch (Throwable ignored) {
        }
        try {
            EntityLookupInvoker lookup = (EntityLookupInvoker) (Object) managerAccessor.manaitamtk$getVisibleEntityStorage();
            if (lookup.manaitamtk$invokeGetEntity(entity.getId()) == entity) {
                lookup.manaitamtk$invokeRemove(entity);
            }
        } catch (Throwable ignored) {
        }
        try {
            EntitySection<?> section = ((EntitySectionStorageInvoker) (Object) managerAccessor.manaitamtk$getSectionStorage())
                    .manaitamtk$invokeGetSection(SectionPos.asLong(entity.blockPosition()));
            if (section != null) {
                ((EntitySectionInvoker) (Object) section).manaitamtk$invokeRemove(entity);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (((ChunkMapAccessor) (Object) level.getChunkSource().chunkMap).manaitamtk$getEntityMap().containsKey(entity.getId())) {
                ((ServerChunkCacheInvoker) (Object) level.getChunkSource()).manaitamtk$invokeRemoveEntity(entity);
            }
        } catch (Throwable ignored) {
        }
        if (entity instanceof ServerPlayer player) {
            level.players().remove(player);
        }
        managerAccessor.manaitamtk$getKnownUuids().remove(entity.getUUID());
        entity.setLevelCallback(EntityInLevelCallback.NULL);

        // 2. 本来の手順で登録し直す
        try {
            if (!manager.addNewEntity(entity)) {
                LOGGER.warn("[ManaitaMTK] could not re-attach {} to the world", entity);
            }
        } catch (Throwable throwable) {
            LOGGER.warn("[ManaitaMTK] could not re-attach {} to the world", entity, throwable);
        }
    }
}
