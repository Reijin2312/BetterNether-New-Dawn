package org.betterx.betternether.mixin.common;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.betterx.betternether.blockentities.BNBrewingStandBlockEntity;
import org.betterx.betternether.menu.NetherBrewingStandMenu;
import org.betterx.betternether.registry.BrewingRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$IngredientsSlot")
public abstract class BrewingStandIngredientSlotMixin {
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void bn_allowNetherBrewingReagents(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        var inventory = ((Slot) (Object) this).container;
        if ((inventory instanceof BNBrewingStandBlockEntity || inventory instanceof NetherBrewingStandMenu.ClientInventory)
                && BrewingRegistry.isValidIngridient(stack)) {
            callback.setReturnValue(true);
        }
    }
}
