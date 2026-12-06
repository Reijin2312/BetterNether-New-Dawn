package org.betterx.betternether.integration;

import org.betterx.betternether.items.materials.BNToolMaterial;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherItems;

import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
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
                    BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD))));
        }
    }

    public static void addCabinetsToBlockEntityType(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, CABINET_TYPE), CABINETS.toArray(Block[]::new));
    }

    public static void registerKnives() {
        NetherItems.registerTool("cincinnasite_knife", () -> knife(BNToolMaterial.CINCINNASITE.toolMaterial(), false));
        NetherItems.registerTool("nether_ruby_knife", () -> knife(BNToolMaterial.NETHER_RUBY.toolMaterial(), false));
        NetherItems.registerTool("flaming_ruby_knife", () -> knife(BNToolMaterial.FLAMING_RUBY.toolMaterial(), true));
    }

    private static KnifeItem knife(ToolMaterial tier, boolean fireResistant) {
        var properties = ModItems.knifeItem(tier);
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(properties);
    }
}
