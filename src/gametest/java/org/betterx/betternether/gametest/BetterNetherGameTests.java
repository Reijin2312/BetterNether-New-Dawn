package org.betterx.betternether.gametest;

import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherTags;
import org.betterx.wover.structure.api.structures.StructurePlacement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

@EventBusSubscriber(modid = "betternether")
public final class BetterNetherGameTests {
    private static final String TEMPLATE = "altar_01";

    private BetterNetherGameTests() {
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                id("upstream_regressions"), new TestEnvironmentDefinition.AllOf());
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, id(TEMPLATE), 200, 0, true);
        event.registerTest(id("november_balance_resources_are_packaged"),
                new DirectTestInstance(data, BetterNetherGameTests::novemberBalanceResourcesArePackaged));
        event.registerTest(id("furnaces_are_common_workstations"),
                new DirectTestInstance(data, BetterNetherGameTests::furnacesAreCommonWorkstations));
        event.registerTest(id("structure_placement_distinguishes_solid_air_and_lava"),
                new DirectTestInstance(data, BetterNetherGameTests::structurePlacementDistinguishesSolidAirAndLava));
    }

    private static void structurePlacementDistinguishesSolidAirAndLava(GameTestHelper helper) {
        NoiseColumn column = new NoiseColumn(0, 8);
        column.setSolid(3);
        column.setFluid(4, Blocks.LAVA.defaultBlockState());

        helper.assertTrue(StructurePlacement.sampleBlock(column, 3).isSolid(), "Solid noise terrain was not recognized");
        helper.assertTrue(StructurePlacement.sampleBlock(column, 4).is(Blocks.LAVA), "Lava in the noise column was lost");
        helper.assertTrue(StructurePlacement.sampleBlock(column, 5).isAir(), "Empty noise terrain was not recognized");
        helper.assertTrue(StructurePlacement.sampleBlock(column, -1).isAir(), "Below-column samples must remain air");
        helper.succeed();
    }

    private static void novemberBalanceResourcesArePackaged(GameTestHelper helper) {
        assertResource(helper, "/data/betternether/enchantment/ruby_fire.json", "\"duration\": 5");
        for (String loot : List.of("city_surprise", "library", "wither_tower_bonus")) {
            assertResource(helper, "/data/betternether/loot_table/chests/" + loot + ".json", "\"pools\"");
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

    private static void furnacesAreCommonWorkstations(GameTestHelper helper) {
        for (var furnace : List.of(
                NetherBlocks.BLACKSTONE_FURNACE,
                NetherBlocks.BASALT_FURNACE,
                NetherBlocks.NETHERRACK_FURNACE
        )) {
            helper.assertTrue(
                    furnace.defaultBlockState().is(NetherTags.FURNACES),
                    "Furnace is missing from c:player_workstations/furnaces: " + furnace
            );
        }
        helper.succeed();
    }

    private static void assertResource(GameTestHelper helper, String path, String expected) {
        try (var stream = BetterNetherGameTests.class.getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing packaged resource " + path);
            if (stream != null) {
                String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                helper.assertTrue(text.contains(expected), path + " does not contain " + expected);
            }
        } catch (java.io.IOException exception) {
            helper.fail("Could not read " + path + ": " + exception);
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("betternether", path);
    }

    private static final class DirectTestInstance extends GameTestInstance {
        private final Consumer<GameTestHelper> test;

        private DirectTestInstance(TestData<Holder<TestEnvironmentDefinition<?>>> data, Consumer<GameTestHelper> test) {
            super(data);
            this.test = test;
        }

        @Override
        public void run(GameTestHelper helper) {
            test.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("betternether upstream regression");
        }
    }
}
