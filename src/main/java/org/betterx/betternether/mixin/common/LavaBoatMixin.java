package org.betterx.betternether.mixin.common;

import org.betterx.betternether.interfaces.LavaBoat;

import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBoat.class, remap = false)
public abstract class LavaBoatMixin implements LavaBoat {
    @Shadow
    protected abstract Item getDropItem();

    @Override
    public boolean bn_canTravelOnLava() {
        return getDropItem().builtInRegistryHolder().is(BOATS);
    }

    @WrapOperation(method = {"getWaterLevelAbove", "checkInWater", "isUnderwater", "checkFallDamage"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean bn_acceptLava(FluidState fluid, TagKey<Fluid> tag, Operation<Boolean> original) {
        return original.call(fluid, tag) || tag == FluidTags.WATER && fluid.is(FluidTags.LAVA) && bn_canTravelOnLava();
    }

    @Inject(method = "canAddPassenger", at = @At("HEAD"), cancellable = true)
    private void bn_blockBoardingWhileSubmerged(Entity passenger, CallbackInfoReturnable<Boolean> info) {
        if (((Entity) (Object) this).isEyeInFluid(FluidTags.LAVA) && bn_canTravelOnLava()) {
            info.setReturnValue(false);
        }
    }
}
