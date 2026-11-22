package org.betterx.betternether.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder("betternether")
@PrefixGameTestTemplate(false)
public final class BetterNetherGameTests {
    private static final String TEMPLATE = "altar_01";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    private BetterNetherGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void novemberBalanceResourcesArePackaged(GameTestHelper helper) {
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

    @GameTest(template = TEMPLATE)
    public static void correctedLootTablesProduceDrops(GameTestHelper helper) {
        List<String> vines = List.of("black_vine", "blooming_vine", "gloomsculk_vine");
        for (String id : List.of(
                "black_vine", "blooming_vine", "gloomsculk_vine", "bone_cincinnasite_door",
                "bone_reed_door", "gloomwood_transition_planks", "moss_cover",
                "soul_lily_sapling", "whispering_gourd_lantern"
        )) {
            Block block = block(id);
            helper.setBlock(POS, block.defaultBlockState());
            List<ItemStack> drops = Block.getDrops(
                    block.defaultBlockState(), helper.getLevel(), helper.absolutePos(POS), null, null,
                    new ItemStack(vines.contains(id) ? Items.DIAMOND_HOE : Items.SHEARS)
            );
            helper.assertTrue(!drops.isEmpty(), id + " produced no drops through its live loot table");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void correctedVanillaAndModTagsAreLoaded(GameTestHelper helper) {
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

    @GameTest(template = TEMPLATE)
    public static void rubeusLeavesUseVanillaDecayState(GameTestHelper helper) {
        BlockState state = block("rubeus_leaves").defaultBlockState();
        helper.assertTrue(state.hasProperty(LeavesBlock.DISTANCE), "Rubeus leaves have no vanilla distance property");
        helper.assertTrue(state.hasProperty(LeavesBlock.PERSISTENT), "Rubeus leaves have no vanilla persistent property");
        helper.assertTrue(state.isRandomlyTicking(), "Rubeus leaves cannot run vanilla decay ticks");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void supportSensitivePlantsRejectAir(GameTestHelper helper) {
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

    private static void assertTagged(GameTestHelper helper, String blockId, String namespace, String path) {
        helper.assertTrue(block(blockId).defaultBlockState().is(tag(namespace, path)),
                blockId + " is absent from #" + namespace + ":" + path);
    }

    private static TagKey<Block> tag(String namespace, String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    private static Block block(String path) {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("betternether", path));
        if (block == Blocks.AIR) throw new IllegalStateException("Missing BetterNether block: " + path);
        return block;
    }
}
