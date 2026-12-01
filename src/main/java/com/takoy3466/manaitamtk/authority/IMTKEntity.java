package com.takoy3466.manaitamtk.authority;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * ManaitaMTKが全エンティティに持たせる「独自の状態」です(EntityMixinで実装)。
 * 生死の最終判定はHPではなく、ここのフラグで決まります。
 * 他Modからは触られない場所なので、HPや除去フラグを書き換えられても判定はぶれません。
 */
public interface IMTKEntity {
    /** MTK装備による不死(装備から毎tick計算) */
    int FLAG_PROTECTED = 1;
    /** ManaitaGodSwordによる即死の宣告 */
    int FLAG_CONDEMNED = 1 << 1;
    /** 管理者コマンドによる不死の一時停止 */
    int FLAG_SUSPENDED = 1 << 2;
    /** ワールドからの除去が完了した */
    int FLAG_PURGED = 1 << 3;

    int manaitamtk$getFlags();

    void manaitamtk$setFlags(int flags);

    /** 不死中に最後に確認できた健全なHP。HPを壊されたときの復元値 */
    float manaitamtk$getGuardHealth();

    void manaitamtk$setGuardHealth(float health);

    /** 即死後の経過tick(死亡演出用) */
    int manaitamtk$getDeathTicks();

    void manaitamtk$setDeathTicks(int ticks);

    /** 即死演出を最後に進めたゲーム時間(1tickに2回進めないため) */
    long manaitamtk$getLastDeathTickTime();

    void manaitamtk$setLastDeathTickTime(long time);

    /** レベルtick開始時点のtickCount(tickを飛ばされたかの検出用) */
    int manaitamtk$getTickSnapshot();

    void manaitamtk$setTickSnapshot(int tickCount);

    /** 一度でもワールドに登録されたか(登録前・登録を取り消された個体を、勝手にワールドへ入れないため) */
    boolean manaitamtk$wasInWorld();

    void manaitamtk$setWasInWorld(boolean value);

    /** フックを通さない生の除去理由 */
    @Nullable
    Entity.RemovalReason manaitamtk$getRawRemovalReason();
}
