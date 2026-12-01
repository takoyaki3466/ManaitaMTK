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
     * 不死の個体が管理リストから外されていたら戻します(正規のアンロード中は何もしない)。
     */
    public static void ensurePresent(ServerLevel level, Entity entity) {
        if (((IMTKEntity) entity).manaitamtk$getRawRemovalReason() != null) {
            return;
        }
        if (entity instanceof ServerPlayer player && player.hasDisconnected()) {
            return;
        }
        ServerLevelAccessor levelAccessor = (ServerLevelAccessor) (Object) level;
        try {
            EntityTickListInvoker tickList = (EntityTickListInvoker) (Object) levelAccessor.manaitamtk$getEntityTickList();
            if (!tickList.manaitamtk$invokeContains(entity)) {
                tickList.manaitamtk$invokeAdd(entity);
            }
        } catch (Throwable ignored) {
        }
        try {
            EntityLookupInvoker lookup = (EntityLookupInvoker) (Object) ((PersistentEntitySectionManagerAccessor) (Object) levelAccessor.manaitamtk$getEntityManager()).manaitamtk$getVisibleEntityStorage();
            EntityAccess existing = lookup.manaitamtk$invokeGetEntity(entity.getId());
            if (existing == null) {
                lookup.manaitamtk$invokeAdd(entity);
            }
        } catch (Throwable ignored) {
        }
    }
}
