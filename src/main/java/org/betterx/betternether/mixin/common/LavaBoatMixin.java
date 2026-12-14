package org.betterx.betternether.mixin.common;

import org.betterx.betternether.interfaces.LavaBoat;

import net.minecraft.core.Holder;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBoat.class, remap = false)
public abstract class LavaBoatMixin implements LavaBoat {
    @Shadow
    protected abstract Item getDropItem();

    @Override
    public boolean bn_canTravelOnLava() {
        return getDropItem().builtInRegistryHolder().is(BOATS);
    }

    @ModifyArg(method = {"getWaterLevelAbove", "checkInWater", "isUnderwater"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;canBoatInFluid(Lnet/minecraft/core/Holder;)Z",
                    remap = false))
    private Holder<Fluid> bn_acceptLava(Holder<Fluid> fluid) {
        return fluid.is(FluidTags.LAVA) && bn_canTravelOnLava() ? Fluids.WATER.builtInRegistryHolder() : fluid;
    }

    @Inject(method = "canAddPassenger", at = @At("HEAD"), cancellable = true)
    private void bn_blockBoardingWhileSubmerged(Entity passenger, CallbackInfoReturnable<Boolean> info) {
        if (((Entity) (Object) this).isEyeInFluid(FluidTags.LAVA) && bn_canTravelOnLava()) {
            info.setReturnValue(false);
        }
    }
}
