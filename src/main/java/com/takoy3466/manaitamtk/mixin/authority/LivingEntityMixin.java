package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.IMTKEntity;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKHooks;
import com.takoy3466.manaitamtk.authority.MTKVitality;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MTK装備の不死と、ManaitaGodSwordの即死宣告を LivingEntity に反映します。
 * (旧 mixin/LivingEntityMixin を置き換え。以前はクライアント側にしか適用されていなかった)
 */
@Mixin(value = LivingEntity.class, priority = Integer.MAX_VALUE)
public abstract class LivingEntityMixin {

    @Unique
    private LivingEntity manaitamtk$self() {
        return (LivingEntity) (Object) this;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void manaitamtk$refresh(CallbackInfo ci) {
        MTKAuthority.refreshProtection(this.manaitamtk$self());
    }

    // ---------------------------------------------------------------- 観測

    @Inject(method = "getHealth", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$getHealth(CallbackInfoReturnable<Float> cir) {
        if (MTKAuthority.flags(this) == 0) {
            return;
        }
        LivingEntity self = this.manaitamtk$self();
        float raw = MTKAuthority.rawHealth(self);
        float value = MTKHooks.health(raw, self);
        if (value != raw) {
            cir.setReturnValue(value);
        }
    }

    @Inject(method = "getMaxHealth", at = @At("RETURN"), cancellable = true)
    private void manaitamtk$getMaxHealth(CallbackInfoReturnable<Float> cir) {
        if (MTKAuthority.flags(this) != 0) {
            cir.setReturnValue(MTKHooks.maxHealth(cir.getReturnValueF(), this));
        }
    }

    @Inject(method = "isDeadOrDying", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$isDeadOrDying(CallbackInfoReturnable<Boolean> cir) {
        if (MTKAuthority.isProbing()) {
            return;
        }
        if (MTKAuthority.isCondemned(this)) {
            cir.setReturnValue(true);
        } else if (MTKAuthority.isProtected(this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isAlive", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$isAlive(CallbackInfoReturnable<Boolean> cir) {
        if (MTKAuthority.flags(this) == 0 || MTKAuthority.isProbing()) {
            return;
        }
        if (MTKAuthority.isCondemned(this)) {
            cir.setReturnValue(false);
        } else if (MTKAuthority.isProtected(this)) {
            // チャンクのアンロード等の正規の除去中は邪魔しない
            Entity.RemovalReason raw = ((IMTKEntity) (Object) this).manaitamtk$getRawRemovalReason();
            if (raw == null || raw.shouldDestroy()) {
                cir.setReturnValue(true);
            }
        }
    }

    // ---------------------------------------------------------------- 書き換えの守り

    @Inject(method = "setHealth", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$setHealth(float health, CallbackInfo ci) {
        if (MTKAuthority.flags(this) == 0 || MTKAuthority.isBypassing()) {
            return;
        }
        float raw = MTKAuthority.rawHealth(this.manaitamtk$self());
        if (MTKAuthority.isCondemned(this)) {
            if (health > 0f) {
                ci.cancel();
            }
        } else if (MTKAuthority.isProtected(this) && !(health >= raw)) {
            MTKVitality.markAttacked(this.manaitamtk$self());
            ci.cancel();
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (MTKAuthority.isBypassing()) {
            return;
        }
        if (MTKAuthority.isProtected(this) || MTKAuthority.isCondemned(this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$actuallyHurt(DamageSource source, float amount, CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this)) {
            ci.cancel();
        }
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$die(DamageSource source, CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this)) {
            MTKVitality.markAttacked(this.manaitamtk$self());
            ci.cancel();
        }
    }

    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$kill(CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this)) {
            MTKVitality.markAttacked(this.manaitamtk$self());
            ci.cancel();
        }
    }

    @Inject(method = "tickDeath", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$tickDeath(CallbackInfo ci) {
        if (MTKAuthority.isProtected(this)) {
            LivingEntity self = this.manaitamtk$self();
            self.deathTime = 0;
            MTKVitality.markAttacked(self);
            ci.cancel();
        }
    }

    // ---------------------------------------------------------------- 死んでいないのに死亡時の処理だけ動かす攻撃

    /** 死亡時のドロップ(アイテム・装備)。死なない個体は落とさない */
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$dropAllDeathLoot(DamageSource source, CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this) && !this.manaitamtk$self().level().isClientSide()) {
            MTKVitality.markAttacked(this.manaitamtk$self());
            ci.cancel();
        }
    }

    /** 死亡時の経験値。死なない個体は落とさない */
    @Inject(method = "dropExperience", at = @At("HEAD"), cancellable = true)
    private void manaitamtk$dropExperience(CallbackInfo ci) {
        if (!MTKAuthority.isBypassing() && MTKAuthority.isProtected(this) && !this.manaitamtk$self().level().isClientSide()) {
            MTKVitality.markAttacked(this.manaitamtk$self());
            ci.cancel();
        }
    }
}
