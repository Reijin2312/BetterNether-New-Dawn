package org.betterx.betternether.interfaces;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public interface LavaBoat {
    TagKey<Item> BOATS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("betternether", "lava_boats"));

    boolean bn_canTravelOnLava();
}
