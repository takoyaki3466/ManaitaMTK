package com.takoy3466.manaitamtk.mixin.authority;

import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.authority.MTKVitality;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * setHealth を通さずにHPの同期データを直接書き換える攻撃を止めます。
 */
@Mixin(value = SynchedEntityData.class, priority = Integer.MAX_VALUE)
public abstract class SynchedEntityDataMixin {
    @Shadow
    @Final
    private Entity entity;

    @Shadow
    protected abstract <T> SynchedEntityData.DataItem<T> getItem(EntityDataAccessor<T> key);

    @Inject(method = "set(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;Z)V", at = @At("HEAD"), cancellable = true)
    private <T> void manaitamtk$set(EntityDataAccessor<T> key, T value, boolean force, CallbackInfo ci) {
        if (!(this.entity instanceof LivingEntity) || !(value instanceof Float health)) {
            return;
        }
        if (MTKAuthority.flags(this.entity) == 0 || MTKAuthority.isBypassing() || key != MTKAuthority.healthKey()) {
            return;
        }

        Object current = this.getItem(key).getValue();
        float raw = current instanceof Float f ? f : 0f;

        if (MTKAuthority.isCondemned(this.entity)) {
            if (health > 0f) {
                ci.cancel();
            }
        } else if (MTKAuthority.isProtected(this.entity) && !(health >= raw)) {
            MTKVitality.markAttacked(this.entity);
            ci.cancel();
        }
    }

    /** 同期データの鍵が作られるたびに、バニラのものか他Mod(Mixinを含む)のものかを記録します(MTKVitality) */
    @Inject(method = "defineId", at = @At("RETURN"))
    private static <T> void manaitamtk$defineId(Class<? extends Entity> clazz, EntityDataSerializer<T> serializer, CallbackInfoReturnable<EntityDataAccessor<T>> cir) {
        MTKVitality.onDefine(cir.getReturnValue());
    }
}
