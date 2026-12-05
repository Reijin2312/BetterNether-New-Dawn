package org.betterx.betternether.registry;

import org.betterx.betternether.BN;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;
import java.util.Optional;

public class BrewingRegistry {
    private static final ResourceLocation BARREL_CACTUS_ID = BN.id("barrel_cactus");
    private static final ResourceLocation HOOK_MUSHROOM_ID = BN.id("hook_mushroom");

    // Construct the stacks at the first brewing query, after item registration.
    private static final class Recipes {
        private static final List<BrewingRecipe> ALL = List.of(
                new BrewingRecipe(stackFromId(BARREL_CACTUS_ID), new ItemStack(Items.GLASS_BOTTLE),
                        makePotion(Potions.WATER)),
                new BrewingRecipe(stackFromId(HOOK_MUSHROOM_ID), makePotion(Potions.AWKWARD),
                        makePotion(Potions.HEALING))
        );
    }

    private static ItemStack stackFromId(ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) throw new IllegalStateException("Missing BetterNether brewing reagent " + id);
        return new ItemStack(item);
    }

    private static ItemStack makePotion(Holder<Potion> potion) {
        return PotionContents.createItemStack(Items.POTION, potion);
    }

    public static class BrewingRecipe {
        private final ItemStack source;
        private final ItemStack bottle;
        private final ItemStack result;

        public BrewingRecipe(ItemStack source, ItemStack bottle, ItemStack result) {
            this.source = source;
            this.bottle = bottle;
            this.result = result;
        }

        public boolean isValid(ItemStack source, ItemStack bottle) {
            return ItemStack.isSameItem(this.source, source) && matchesBottle(bottle);
        }

        private boolean matchesBottle(ItemStack bottle) {
            if (!ItemStack.isSameItem(this.bottle, bottle)) return false;

            final Optional<Holder<Potion>> expected = potionOf(this.bottle);
            if (expected.isEmpty()) return true;

            final Optional<Holder<Potion>> actual = potionOf(bottle);
            return actual.isPresent() && actual.get().is(expected.get());
        }

        private static Optional<Holder<Potion>> potionOf(ItemStack stack) {
            final PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return contents == null ? Optional.empty() : contents.potion();
        }

        public boolean isValid(ItemStack source) {
            return ItemStack.isSameItem(this.source, source);
        }

        public ItemStack getResult() {
            return result;
        }
    }

    public static ItemStack getResult(ItemStack source, ItemStack bottle) {
        for (BrewingRecipe recipe : Recipes.ALL)
            if (recipe.isValid(source, bottle))
                return recipe.getResult();
        return null;
    }

    public static boolean isValidIngridient(ItemStack source) {
        for (BrewingRecipe recipe : Recipes.ALL)
            if (recipe.isValid(source))
                return true;
        return false;
    }
}
