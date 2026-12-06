package org.betterx.betternether.integration;

import org.betterx.betternether.items.materials.BNToolMaterial;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherItems;

import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;

import java.util.ArrayList;
import java.util.List;

public final class FarmersDelightCompat {
    private static final List<Block> CABINETS = new ArrayList<>();
    private static final List<String> WOODS = List.of("anchor_tree", "gloomwood", "gloomwood_dark", "gloomwood_transition", "mushroom_fir", "nether_mushroom", "nether_reed", "nether_sakura", "rubeus", "stalagnate", "wart", "willow");

    private FarmersDelightCompat() {
    }

    public static void registerCabinets() {
        for (String wood : WOODS) {
            String name = wood + "_cabinet";
            Block cabinet = new CabinetBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
            CABINETS.add(NetherBlocks.registerBlock(name, cabinet));
        }
    }

    public static void addCabinetsToBlockEntityType(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ModBlockEntityTypes.CABINET.get(), CABINETS.toArray(Block[]::new));
    }

    public static void registerKnives() {
        NetherItems.registerTool("cincinnasite_knife", knife(BNToolMaterial.CINCINNASITE, false));
        NetherItems.registerTool("nether_ruby_knife", knife(BNToolMaterial.NETHER_RUBY, false));
        NetherItems.registerTool("flaming_ruby_knife", knife(BNToolMaterial.FLAMING_RUBY, true));
    }

    private static KnifeItem knife(Tier tier, boolean fireResistant) {
        var properties = new Item.Properties().attributes(DiggerItem.createAttributes(tier, 0.5F, -2.0F));
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(tier, properties);
    }
}
