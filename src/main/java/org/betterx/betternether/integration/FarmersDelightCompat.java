package org.betterx.betternether.integration;

import org.betterx.betternether.items.materials.BNToolMaterial;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherItems;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.ArrayList;
import java.util.List;

public final class FarmersDelightCompat {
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
        BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(CABINET_TYPE).ifPresentOrElse(
                FarmersDelightCompat::addCabinetsToBlockEntityType,
                () -> RegistryEntryAddedCallback.event(BuiltInRegistries.BLOCK_ENTITY_TYPE).register((rawId, id, type) -> {
                    if (CABINET_TYPE.equals(id)) addCabinetsToBlockEntityType(type);
                })
        );
    }

    private static void addCabinetsToBlockEntityType(BlockEntityType<?> type) {
        CABINETS.forEach(((FabricBlockEntityType) type)::addValidBlock);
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
        var id = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("betternether", name));
        var properties = ModItems.knifeItem(tier).setId(id);
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(properties);
    }
}
