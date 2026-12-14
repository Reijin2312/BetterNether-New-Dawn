package org.betterx.betternether.mixin.common;

import org.betterx.betternether.interfaces.LavaBoat;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, remap = false)
public abstract class LavaBoatEntityMixin {
    @Shadow public abstract Entity getVehicle();

    @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
    private void bn_keepLavaBoatsFromBurning(CallbackInfoReturnable<Boolean> info) {
        if (this instanceof LavaBoat boat && boat.bn_canTravelOnLava()) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = {"lavaHurt", "lavaIgnite"}, at = @At("HEAD"), cancellable = true)
    private void bn_protectLavaBoatPassenger(CallbackInfo info) {
        if (getVehicle() instanceof LavaBoat boat && boat.bn_canTravelOnLava()) {
            info.cancel();
        }
    }
}
