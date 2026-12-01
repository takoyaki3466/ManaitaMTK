package com.takoy3466.manaitamtk.authority;

import com.takoy3466.manaitamtk.ManaitaMTK;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.ref.WeakReference;
import java.util.*;

/**
 * 「置き換え」による増殖を防ぎます。
 * <p>
 * Minecraftや多くのModは、エンティティの変換(村人→ウィッチ、ゾンビ→ドラウンド、豚→ゾンビピグリン等)を
 * 「代わりの個体を生成・追加 → 元の個体を discard()」で行います。
 * 元の個体がMTK装備で守られていると discard() だけが止まり、代わりの個体だけが増えてしまいます。
 * <p>
 * そこで、守られた個体を置き換える処理は「取引」として扱い、元の個体を消せなかった場合は置き換え先も取り消します。
 * <ol>
 *     <li>正規の経路: Forgeの変換イベント(Pre)をキャンセルし、変換そのものを起こさない。Postが来たら置き換え先を取り消す</li>
 *     <li>保険(イベントを使わない処理向け): 除去を止めたとき、同じtickに同じ位置へ追加された生き物を置き換え先とみなして取り消す。
 *         除去を止めた後に同じ位置へ追加されようとした生き物は、追加を拒否する</li>
 * </ol>
 */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MTKReplacementGuard {
    /** 置き換えの位置一致とみなす距離(の2乗)。変換は元の座標をそのまま写すのが普通 */
    private static final double SAME_POSITION_SQR = 1.0e-6;
    private static final int MAX_RECORDS = 256;

    private static final Set<Entity> REJECTED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final List<Record> RECENTLY_ADDED = new ArrayList<>();
    private static final List<Record> BLOCKED_REMOVALS = new ArrayList<>();

    private MTKReplacementGuard() {
    }

    // ---------------------------------------------------------------- 1. 正規の経路(Forgeの変換イベント)

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onConversionPre(LivingConversionEvent.Pre event) {
        if (MTKAuthority.isProtected(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onConversionPost(LivingConversionEvent.Post event) {
        LivingEntity original = event.getEntity();
        LivingEntity outcome = event.getOutcome();
        if (outcome != null && outcome != original && MTKAuthority.isProtected(original)) {
            reject(outcome);
        }
    }

    // ---------------------------------------------------------------- 2. 保険(位置と時間による取引の検出)

    /**
     * 守られた個体の除去を止めたときに呼ばれます(EntityMixin)。
     */
    public static void onRemovalBlocked(Entity protectedEntity) {
        Level level = protectedEntity.level();
        if (level.isClientSide()) {
            return;
        }
        long time = level.getGameTime();
        List<Entity> replacements = new ArrayList<>();
        synchronized (RECENTLY_ADDED) {
            prune(time);
            BLOCKED_REMOVALS.add(new Record(protectedEntity, level, time));
            trim(BLOCKED_REMOVALS);
            for (Record record : RECENTLY_ADDED) {
                Entity added = record.entity.get();
                if (added != null && record.matches(protectedEntity, level, time) && isReplacementCandidate(added, protectedEntity)) {
                    replacements.add(added);
                }
            }
        }
        replacements.forEach(MTKReplacementGuard::reject);
    }

    /**
     * ワールドへの追加の直前に呼ばれます(PersistentEntitySectionManagerMixin)。
     * @return true なら追加を拒否する
     */
    public static boolean shouldReject(Entity entity) {
        if (REJECTED.isEmpty() && BLOCKED_REMOVALS.isEmpty()) {
            return false;
        }
        synchronized (RECENTLY_ADDED) {
            if (REJECTED.contains(entity)) {
                return true;
            }
            Level level = entity.level();
            if (level == null || level.isClientSide()) {
                return false;
            }
            long time = level.getGameTime();
            prune(time);
            for (Record record : BLOCKED_REMOVALS) {
                Entity original = record.entity.get();
                if (original != null && record.matches(entity, level, time) && isReplacementCandidate(entity, original)) {
                    REJECTED.add(entity);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * ワールドへの追加が成功した直後に呼ばれます(PersistentEntitySectionManagerMixin)。
     */
    public static void recordAdded(Entity entity) {
        Level level = entity.level();
        if (level == null || level.isClientSide() || !(entity instanceof LivingEntity) || entity instanceof Player) {
            return;
        }
        synchronized (RECENTLY_ADDED) {
            long time = level.getGameTime();
            prune(time);
            RECENTLY_ADDED.add(new Record(entity, level, time));
            trim(RECENTLY_ADDED);
        }
    }

    // ----------------------------------------------------------------

    /**
     * 置き換え先になりうるか。
     * 生き物(変換の結果は生き物)で、プレイヤーではなく、元の個体そのものでもなく、自身も守られていないもの。
     */
    private static boolean isReplacementCandidate(Entity candidate, Entity original) {
        return candidate != original
                && candidate instanceof LivingEntity
                && !(candidate instanceof Player)
                && !MTKAuthority.isProtected(candidate);
    }

    /** 置き換え先を取り消す(まだ追加前なら追加を拒否、追加済みならワールドから外す) */
    private static void reject(Entity entity) {
        synchronized (RECENTLY_ADDED) {
            REJECTED.add(entity);
        }
        if (entity.level() instanceof ServerLevel level && MTKWorldSurgery.isStillPresent(level, entity)) {
            MTKAuthority.bypass(entity::discard);
        }
    }

    /** 前のtickの記録を捨てる(取引は同じtick内でしか成立しない) */
    private static void prune(long time) {
        RECENTLY_ADDED.removeIf(record -> record.time != time || record.entity.get() == null);
        BLOCKED_REMOVALS.removeIf(record -> record.time != time || record.entity.get() == null);
    }

    private static void trim(List<Record> records) {
        while (records.size() > MAX_RECORDS) {
            records.remove(0);
        }
    }

    private static final class Record {
        private final WeakReference<Entity> entity;
        private final WeakReference<Level> level;
        private final long time;
        private final double x;
        private final double y;
        private final double z;

        private Record(Entity entity, Level level, long time) {
            this.entity = new WeakReference<>(entity);
            this.level = new WeakReference<>(level);
            this.time = time;
            this.x = entity.getX();
            this.y = entity.getY();
            this.z = entity.getZ();
        }

        /** 同じtick・同じレベル・同じ位置か */
        private boolean matches(Entity other, Level otherLevel, long otherTime) {
            if (time != otherTime || level.get() != otherLevel) {
                return false;
            }
            double dx = other.getX() - x;
            double dy = other.getY() - y;
            double dz = other.getZ() - z;
            return dx * dx + dy * dy + dz * dz <= SAME_POSITION_SQR;
        }
    }
}
