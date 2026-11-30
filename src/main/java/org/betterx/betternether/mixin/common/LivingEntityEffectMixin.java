package org.betterx.betternether.mixin.common;

import org.betterx.betternether.entity.EntityNagaProjectile;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityEffectMixin {
    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void betternether$protectProjectile(MobEffectInstance effect, CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof EntityNagaProjectile) {
            result.setReturnValue(false);
        }
    }
}
