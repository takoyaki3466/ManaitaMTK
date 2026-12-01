package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.IMTKEntity;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKReplacementGuard;
import com.takoy3466.manaitamtk.authority.MTKVitality;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 全エンティティに独自の状態(IMTKEntity)を持たせ、除去系の操作を守ります。
 */
@Mixin(value = Entity.class, priority = Integer.MAX_VALUE)
public abstract class EntityMixin implements IMTKEntity {
    @Unique
    private static final String manaitamtk$TAG_CONDEMNED = "manaitamtk:Condemned";
    @Unique
    private static final String manaitamtk$TAG_SUSPENDED = "manaitamtk:ProtectionSuspended";

    @Shadow
    @Nullable
    private Entity.RemovalReason removalReason;

    @Unique
    private int manaitamtk$flags;
    @Unique
    private float manaitamtk$guardHealth;
    @Unique
    private int manaitamtk$deathTicks;
    @Unique
    private long manaitamtk$lastDeathTickTime = Long.MIN_VALUE;
    @Unique
    private int manaitamtk$tickSnapshot = Integer.MIN_VALUE;
    @Unique
    private boolean manaitamtk$wasInWorld;

    @Override
    public int manaitamtk$getFlags() {
        return this.manaitamtk$flags;
    }

    @Override
    public void manaitamtk$setFlags(int flags) {
        this.manaitamtk$flags = flags;
    }

    @Override
    public float manaitamtk$getGuardHealth() {
        return this.manaitamtk$guardHealth;
    }

    @Override
    public void manaitamtk$setGuardHealth(float health) {
        this.manaitamtk$guardHealth = health;
    }

    @Override
    public int manaitamtk$getDeathTicks() {
        return this.manaitamtk$deathTicks;
    }

    @Override
    public void manaitamtk$setDeathTicks(int ticks) {
        this.manaitamtk$deathTicks = ticks;
    }

    @Override
    public long manaitamtk$getLastDeathTickTime() {
        return this.manaitamtk$lastDeathTickTime;
    }

    @Override
    public void manaitamtk$setLastDeathTickTime(long time) {
        this.manaitamtk$lastDeathTickTime = time;
    }

    @Override
    public int manaitamtk$getTickSnapshot() {
        return this.manaitamtk$tickSnapshot;
    }

    @Override
    public void manaitamtk$setTickSnapshot(int tickCount) {
        this.manaitamtk$tickSnapshot = tickCount;
    }

    @Override
    public boolean manaitamtk$wasInWorld() {
        return this.manaitamtk$wasInWorld;
    }

    @Override
    public void manaitamtk$setWasInWorld(boolean value) {
        this.manaitamtk$wasInWorld = value;
    }

    @Override
    public @Nullable Entity.RemovalReason manaitamtk$getRawRemovalReason() {
        return this.removalReason;
    }

    // ---------------------------------------------------------------- 観測(値を見るとき)

    @Inject(method = "isAlive", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$isAlive(CallbackInfoReturnable<Boolean> cir) {
        if (this.manaitamtk$flags == 0 || MTKAuthority.isProbing()) {
            return;
        }
        if (MTKAuthority.isCondemned(this)) {
            cir.setReturnValue(false);
        } else if (MTKAuthority.isProtected(this) && !this.manaitamtk$isLegitimatelyUnloaded()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isRemoved", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$isRemoved(CallbackInfoReturnable<Boolean> cir) {
        if (this.manaitamtk$flags == 0 || MTKAuthority.isProbing()) {
            return;
        }
        if (MTKAuthority.isPurged(this)) {
            cir.setReturnValue(true);
        } else if (MTKAuthority.isProtected(this) && !this.manaitamtk$isLegitimatelyUnloaded()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getRemovalReason", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$getRemovalReason(CallbackInfoReturnable<Entity.RemovalReason> cir) {
        if (this.manaitamtk$flags != 0 && !MTKAuthority.isProbing() && MTKAuthority.isProtected(this) && this.removalReason != null && this.removalReason.shouldDestroy()) {
            cir.setReturnValue(null);
        }
    }

    // ---------------------------------------------------------------- 書き換え(除去)の守り

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$remove(Entity.RemovalReason reason, CallbackInfo ci) {
        if (this.manaitamtk$shouldBlockRemoval(reason)) {
            ci.cancel();
        }
    }

    @Inject(method = "setRemoved", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$setRemoved(Entity.RemovalReason reason, CallbackInfo ci) {
        if (this.manaitamtk$shouldBlockRemoval(reason)) {
            ci.cancel();
        }
    }

    // ---------------------------------------------------------------- 保存

    @Inject(method = "saveWithoutId", at = @At("HEAD"))
    private void manaitamtk$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        // プレイヤーはリスポーンで新しいオブジェクトになるので、即死宣告は保存しない
        if ((this.manaitamtk$flags & FLAG_CONDEMNED) != 0 && !((Object) this instanceof Player)) {
            tag.putBoolean(manaitamtk$TAG_CONDEMNED, true);
        }
        if ((this.manaitamtk$flags & FLAG_SUSPENDED) != 0) {
            tag.putBoolean(manaitamtk$TAG_SUSPENDED, true);
        }
    }

    @Inject(method = "load", at = @At("HEAD"))
    private void manaitamtk$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.getBoolean(manaitamtk$TAG_CONDEMNED) && !((Object) this instanceof Player)) {
            this.manaitamtk$flags |= FLAG_CONDEMNED;
        }
        if (tag.getBoolean(manaitamtk$TAG_SUSPENDED)) {
            this.manaitamtk$flags |= FLAG_SUSPENDED;
        }
    }

    /**
     * 読み込んだ直後に不死の判定を計算します(装備は読み込みの中で復元される)。
     * tickの中だけで計算していると、読み込み直後にtickを止められたとき守りが無い状態になるため。
     */
    @Inject(method = "load", at = @At("TAIL"))
    private void manaitamtk$afterLoad(CompoundTag tag, CallbackInfo ci) {
        if ((Object) this instanceof LivingEntity living && living.level() != null) {
            MTKAuthority.refreshProtection(living);
        }
    }

    // ----------------------------------------------------------------

    @Unique
    private boolean manaitamtk$shouldBlockRemoval(@Nullable Entity.RemovalReason reason) {
        // 守るのはサーバーだけ。クライアントはサーバーの写しなので、サーバーからの除去や出し直しをそのまま受け入れる
        // (クライアントで止めると、消えたはずの古い姿が残り、出し直した新しい姿を受け取れなくなる)
        boolean block = this.manaitamtk$flags != 0
                && reason != null
                && reason.shouldDestroy()
                && !MTKAuthority.isBypassing()
                && !((Entity) (Object) this).level().isClientSide()
                && MTKAuthority.isProtected(this);
        if (block) {
            MTKVitality.markAttacked((Entity) (Object) this);
            // 「代わりを生成 → 元を消す」型の処理だった場合、代わりの方を取り消す(増殖防止)
            MTKReplacementGuard.onRemovalBlocked((Entity) (Object) this);
        }
        return block;
    }

    /** チャンクのアンロード・ログアウト・次元移動などの正規の除去中か */
    @Unique
    private boolean manaitamtk$isLegitimatelyUnloaded() {
        return this.removalReason != null && !this.removalReason.shouldDestroy();
    }
}
