package org.betterx.betternether.integration;

import org.betterx.betternether.BetterNether;
import org.betterx.betternether.items.materials.BNToolMaterial;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherItems;

import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

public final class FarmersDelightCompat {
    private static final Constructor<KnifeItem> NEO_VER_KNIFE = findNeoVerKnife();
    private static final Identifier CABINET_TYPE = Identifier.fromNamespaceAndPath("farmersdelight", "cabinet");
    private static final List<Block> CABINETS = new ArrayList<>();
    private static final List<String> WOODS = List.of("anchor_tree", "gloomwood", "gloomwood_dark", "gloomwood_transition", "mushroom_fir", "nether_mushroom", "nether_reed", "nether_sakura", "rubeus", "stalagnate", "wart", "willow");

    private FarmersDelightCompat() {
    }

    public static void registerCabinets() {
        for (String wood : WOODS) {
            String name = wood + "_cabinet";
            CABINETS.add(NetherBlocks.registerBlock(name, () -> new CabinetBlock(
                    BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD))));
        }
    }

    public static void addCabinetsToBlockEntityType(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, CABINET_TYPE), CABINETS.toArray(Block[]::new));
    }

    public static void registerKnives() {
        registerKnife("cincinnasite_knife", BNToolMaterial.CINCINNASITE.toolMaterial(), false);
        registerKnife("nether_ruby_knife", BNToolMaterial.NETHER_RUBY.toolMaterial(), false);
        registerKnife("flaming_ruby_knife", BNToolMaterial.FLAMING_RUBY.toolMaterial(), true);
    }

    private static void registerKnife(String name, ToolMaterial tier, boolean fireResistant) {
        var item = knife(name, tier, fireResistant);
        NetherItems.getItemRegistry().registerAsTool(name, item);
    }

    private static KnifeItem knife(String name, ToolMaterial tier, boolean fireResistant) {
        var id = ResourceKey.create(Registries.ITEM, BetterNether.C.mk(name));
        if (NEO_VER_KNIFE == null) {
            var properties = ModItems.knifeItem(tier).setId(id);
            if (fireResistant) properties.fireResistant();
            return new KnifeItem(properties);
        }

        var properties = tier.applyToolProperties(
                new Item.Properties().setId(id).useItemDescriptionPrefix(),
                ModTags.Blocks.MINEABLE_WITH_KNIFE,
                0.5F, -2.0F, 0.0F
        ).component(DataComponents.WEAPON, new Weapon(1));
        if (fireResistant) properties.fireResistant();
        try {
            return NEO_VER_KNIFE.newInstance(tier, properties);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not create Farmer's Delight knife " + id, e);
        }
    }

    private static Constructor<KnifeItem> findNeoVerKnife() {
        // Neo Ver has a different constructor and its properties helper only works for its own items.
        try {
            return KnifeItem.class.getConstructor(ToolMaterial.class, Item.Properties.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
