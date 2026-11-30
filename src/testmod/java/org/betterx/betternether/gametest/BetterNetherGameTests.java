package org.betterx.betternether.gametest;

import org.betterx.betternether.registry.NetherItems;
import org.betterx.wover.structure.api.structures.StructurePlacement;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseColumn;

import java.util.List;

public final class BetterNetherGameTests implements ModInitializer {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest
    public void structurePlacementDistinguishesSolidAirAndLava(GameTestHelper helper) {
        NoiseColumn column = new NoiseColumn(0, 8);
        column.setSolid(3);
        column.setFluid(4, Blocks.LAVA.defaultBlockState());

        helper.assertTrue(StructurePlacement.sampleBlock(column, 3).isSolid(), "Solid noise terrain was not recognized");
        helper.assertTrue(StructurePlacement.sampleBlock(column, 4).is(Blocks.LAVA), "Lava in the noise column was lost");
        helper.assertTrue(StructurePlacement.sampleBlock(column, 5).isAir(), "Empty noise terrain was not recognized");
        helper.assertTrue(StructurePlacement.sampleBlock(column, -1).isAir(), "Below-column samples must remain air");
        helper.succeed();
    }

    @GameTest
    public void novemberBalanceResourcesArePackaged(GameTestHelper helper) {
        assertPackagedResourceContains(helper, "/data/betternether/enchantment/ruby_fire.json", "\"duration\": 5");
        for (String loot : List.of("city_surprise", "library", "wither_tower_bonus")) {
            assertPackagedResourceContains(
                    helper,
                    "/data/betternether/loot_table/chests/" + loot + ".json",
                    "\"pools\""
            );
        }
        try {
            var height = org.betterx.betternether.world.structures.city.CityStructure.class
                    .getDeclaredField("DEFAULT_HEIGHT");
            height.setAccessible(true);
            helper.assertTrue(height.getInt(null) == 35, "Nether City default height is not 35");
        } catch (ReflectiveOperationException exception) {
            helper.fail("Could not verify Nether City height: " + exception);
            return;
        }
        helper.succeed();
    }

    private static void assertPackagedResourceContains(GameTestHelper helper, String path, String expected) {
        try (var stream = BetterNetherGameTests.class.getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing packaged resource " + path);
            if (stream != null) {
                String text = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                helper.assertTrue(text.contains(expected), path + " does not contain " + expected);
            }
        } catch (java.io.IOException exception) {
            helper.fail("Could not read " + path + ": " + exception);
        }
    }

    @Override
    public void onInitialize() {
        // The headless GameTest server enables every built-in pack, including optional compatibility
        // packs. Supply harmless stand-ins when their owning mods are absent so those packs can parse.
        registerOptionalItems("vanilla-hammers", List.of(
                "cincinnasite_hammer", "cincinnasite_hammer_diamond", "nether_ruby_hammer"
        ));
        registerOptionalItems("vanillaexcavators", List.of(
                "cincinnasite_excavator", "cincinnasite_excavator_diamond", "nether_ruby_excavator"
        ));
    }

    private static void registerOptionalItems(String modId, List<String> paths) {
        if (!FabricLoader.getInstance().isModLoaded(modId)) {
            paths.forEach(path -> NetherItems.registerItem(path, () -> new net.minecraft.world.item.Item(
                    NetherItems.defaultSettings()
            )));
        }
    }

    @GameTest
    public void correctedLootTablesProduceDrops(GameTestHelper helper) {
        List<String> vines = List.of("black_vine", "blooming_vine", "gloomsculk_vine");
        for (String id : List.of(
                "black_vine", "blooming_vine", "gloomsculk_vine", "bone_cincinnasite_door",
                "bone_reed_door", "gloomwood_transition_planks", "moss_cover",
                "soul_lily_sapling", "whispering_gourd_lantern"
        )) {
            Block block = block(id);
            helper.setBlock(POS.below(), Blocks.NETHERRACK);
            helper.setBlock(POS, block.defaultBlockState());
            List<ItemStack> drops = Block.getDrops(
                    block.defaultBlockState(), helper.getLevel(), helper.absolutePos(POS), null, null,
                    new ItemStack(vines.contains(id) ? Items.DIAMOND_HOE : Items.SHEARS)
            );
            helper.assertTrue(!drops.isEmpty(), id + " produced no drops through its live loot table");
        }
        helper.succeed();
    }

    @GameTest
    public void correctedVanillaAndModTagsAreLoaded(GameTestHelper helper) {
        assertTagged(helper, "brick_pot", "minecraft", "flower_pots");
        assertTagged(helper, "cincinnasite_pot", "minecraft", "flower_pots");
        assertTagged(helper, "bone_button", "minecraft", "stone_buttons");
        assertTagged(helper, "rubeus_bookshelf", "minecraft", "enchantment_power_provider");
        assertTagged(helper, "rubeus_sapling", "minecraft", "washed_away_by_fluids");
        assertTagged(helper, "blackstone_furnace", "c", "player_workstations/furnaces");
        assertTagged(helper, "basalt_furnace", "c", "player_workstations/furnaces");
        assertTagged(helper, "netherrack_furnace", "c", "player_workstations/furnaces");
        helper.assertTrue(Blocks.CRIMSON_NYLIUM.defaultBlockState().is(tag("betternether", "nether_nylium")),
                "vanilla crimson nylium is absent from BetterNether's soil tag");
        helper.succeed();
    }

    @GameTest
    public void rubeusLeavesUseVanillaDecayState(GameTestHelper helper) {
        BlockState state = block("rubeus_leaves").defaultBlockState();
        helper.assertTrue(state.hasProperty(LeavesBlock.DISTANCE), "Rubeus leaves have no vanilla distance property");
        helper.assertTrue(state.hasProperty(LeavesBlock.PERSISTENT), "Rubeus leaves have no vanilla persistent property");
        helper.assertTrue(state.isRandomlyTicking(), "Rubeus leaves cannot run vanilla decay ticks");
        helper.succeed();
    }

    @GameTest
    public void supportSensitivePlantsRejectAir(GameTestHelper helper) {
        for (String id : List.of("red_mold", "potted_plant")) {
            Block block = block(id);
            helper.setBlock(POS.below(), Blocks.AIR);
            helper.setBlock(POS, block.defaultBlockState());
            helper.assertTrue(!block.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(POS)),
                    id + " survives with no supporting block");
        }
        Block cone = block("rubeus_cone");
        helper.setBlock(POS.above(), Blocks.AIR);
        helper.setBlock(POS, cone.defaultBlockState());
        helper.assertTrue(!cone.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(POS)),
                "rubeus_cone survives with no ceiling support");
        helper.succeed();
    }

    @GameTest
    public void armorKeepsConfiguredDurability(GameTestHelper helper) {
        assertMaxDamage(helper, "cincinnasite_helmet", 176);
        assertMaxDamage(helper, "cincinnasite_chestplate", 256);
        assertMaxDamage(helper, "cincinnasite_leggings", 240);
        assertMaxDamage(helper, "cincinnasite_boots", 208);
        assertMaxDamage(helper, "nether_ruby_helmet", 396);
        assertMaxDamage(helper, "nether_ruby_chestplate", 576);
        assertMaxDamage(helper, "nether_ruby_leggings", 540);
        assertMaxDamage(helper, "nether_ruby_boots", 468);
        assertMaxDamage(helper, "flaming_ruby_helmet", 462);
        assertMaxDamage(helper, "flaming_ruby_chestplate", 672);
        assertMaxDamage(helper, "flaming_ruby_leggings", 630);
        assertMaxDamage(helper, "flaming_ruby_boots", 546);
        helper.succeed();
    }

    private static void assertMaxDamage(GameTestHelper helper, String path, int expected) {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("betternether", path));
        helper.assertTrue(item != Items.AIR, "Missing BetterNether item: " + path);
        int actual = new ItemStack(item).getMaxDamage();
        helper.assertTrue(actual == expected, path + " has durability " + actual + ", expected " + expected);
    }

    private static void assertTagged(GameTestHelper helper, String blockId, String namespace, String path) {
        helper.assertTrue(block(blockId).defaultBlockState().is(tag(namespace, path)),
                blockId + " is absent from #" + namespace + ":" + path);
    }

    private static TagKey<Block> tag(String namespace, String path) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, path));
    }

    private static Block block(String path) {
        Block block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("betternether", path));
        if (block == Blocks.AIR) throw new IllegalStateException("Missing BetterNether block: " + path);
        return block;
    }
}
