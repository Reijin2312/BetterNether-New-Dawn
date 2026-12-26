package org.betterx.betternether.gametest;

import org.betterx.betternether.config.FarmersDelightConfig;
import net.neoforged.fml.ModList;
import net.minecraft.core.component.DataComponents;
import org.betterx.bclib.config.Configs;
import org.betterx.bclib.config.WoodenContent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.betterx.wover.structure.api.structures.StructurePlacement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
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
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    private BetterNetherGameTests() {
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        if (System.getProperty("betterx.clientGameTest.result") != null) return;
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                id("upstream_regressions"), new TestEnvironmentDefinition.AllOf());
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, id(TEMPLATE), 200, 0, true);
        event.registerTest(id("farmers_delight_cabinets_and_knives_load_in_game"),
                new DirectTestInstance(data, BetterNetherGameTests::farmersDelightCabinetsAndKnivesLoadInGame));
        event.registerTest(id("biome_config_keeps_disabled_biomes"),
                new DirectTestInstance(data, BetterNetherGameTests::biomeConfigKeepsDisabledBiomes));
        event.registerTest(id("only_bed_heads_are_villager_homes"),
                new DirectTestInstance(data, BetterNetherGameTests::onlyBedHeadsAreVillagerHomes));
        event.registerTest(id("black_apple_restores_hunger_and_grants_regeneration"),
                new DirectTestInstance(data, BetterNetherSurvivalGameTests::blackAppleRestoresHungerAndGrantsRegeneration));
        event.registerTest(id("november_balance_resources_are_packaged"),
                new DirectTestInstance(data, BetterNetherGameTests::novemberBalanceResourcesArePackaged));
        event.registerTest(id("corrected_loot_tables_produce_drops"),
                new DirectTestInstance(data, BetterNetherGameTests::correctedLootTablesProduceDrops));
        event.registerTest(id("corrected_vanilla_and_mod_tags_are_loaded"),
                new DirectTestInstance(data, BetterNetherGameTests::correctedVanillaAndModTagsAreLoaded));
        event.registerTest(id("rubeus_leaves_use_vanilla_decay_state"),
                new DirectTestInstance(data, BetterNetherGameTests::rubeusLeavesUseVanillaDecayState));
        event.registerTest(id("support_sensitive_plants_reject_air"),
                new DirectTestInstance(data, BetterNetherGameTests::supportSensitivePlantsRejectAir));
        event.registerTest(id("armor_keeps_configured_durability"),
                new DirectTestInstance(data, BetterNetherGameTests::armorKeepsConfiguredDurability));
        event.registerTest(id("structure_placement_distinguishes_solid_air_and_lava"),
                new DirectTestInstance(data, BetterNetherGameTests::structurePlacementDistinguishesSolidAirAndLava));
        event.registerTest(id("wooden_content_configuration_applies_to_loaded_recipes"),
                new DirectTestInstance(data, BetterNetherGameTests::woodenContentConfigurationAppliesToLoadedRecipes));
        event.registerTest(id("wooden_chests_transfer_items_through_hoppers"),
                new DirectTestInstance(data, BetterNetherGameTests::woodenChestsTransferItemsThroughHoppers));
        event.registerTest(id("standard_recipes_match_and_produce_output"),
                new DirectTestInstance(data, BetterNetherContentGameTests::everyEnabledStandardRecipeMatchesAndProducesOutput));
        event.registerTest(id("packaged_structure_templates_load"),
                new DirectTestInstance(data, BetterNetherContentGameTests::everyPackagedStructureTemplateLoads));
        event.registerTest(id("all_six_fire_bowls_light_and_extinguish"),
                new DirectTestInstance(data, BetterNetherSurvivalGameTests::allSixFireBowlsLightAndExtinguish));
        event.registerTest(id("black_apple_and_soul_lily_grow_on_their_own_soil"),
                new DirectTestInstance(data, BetterNetherSurvivalGameTests::blackAppleAndSoulLilyGrowOnTheirOwnSoil));
        event.registerTest(id("all_three_stalagnate_dishes_can_be_placed_and_recovered"),
                new DirectTestInstance(data, BetterNetherSurvivalGameTests::allThreeStalagnateDishesCanBePlacedAndRecovered));
        event.registerTest(id("ruby_fire_smelts_mined_iron_ore"),
                new DirectTestInstance(data, BetterNetherSurvivalGameTests::rubyFireSmeltsMinedIronOre));
        event.registerTest(id("silk_touch_takes_priority_over_ruby_fire"),
                new DirectTestInstance(data, BetterNetherSurvivalGameTests::silkTouchTakesPriorityOverRubyFire));
        event.registerTest(id("warted_flying_pig_drops_wart_once"),
                new DirectTestInstance(data, BetterNetherGameTests::wartedFlyingPigDropsWartOnce));
        event.registerTest(id("dimension_selects_all_mod_biomes"),
                new DirectTestInstance(data, BetterNetherGameTests::dimensionSelectsAllModBiomes));
        event.registerTest(id("packaged_recipes_and_loot_tables_load"),
                new DirectTestInstance(data, BetterNetherGameTests::packagedRecipesAndLootTablesLoad));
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

    private static void correctedLootTablesProduceDrops(GameTestHelper helper) {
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

    private static void correctedVanillaAndModTagsAreLoaded(GameTestHelper helper) {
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

    private static void rubeusLeavesUseVanillaDecayState(GameTestHelper helper) {
        BlockState state = block("rubeus_leaves").defaultBlockState();
        helper.assertTrue(state.hasProperty(LeavesBlock.DISTANCE), "Rubeus leaves have no vanilla distance property");
        helper.assertTrue(state.hasProperty(LeavesBlock.PERSISTENT), "Rubeus leaves have no vanilla persistent property");
        helper.assertTrue(state.isRandomlyTicking(), "Rubeus leaves cannot run vanilla decay ticks");
        helper.succeed();
    }

    private static void supportSensitivePlantsRejectAir(GameTestHelper helper) {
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

    private static void armorKeepsConfiguredDurability(GameTestHelper helper) {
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

    public static void woodenContentConfigurationAppliesToLoadedRecipes(GameTestHelper helper) {
        var config = Configs.MAIN_CONFIG;
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var checks = java.util.Map.of(
                "stalagnate_chair", config.woodenFurniture(),
                "stalagnate_chest", config.woodenUtilityBlocks(),
                "warped_chest", config.woodenUtilityBlocks() && config.vanillaWoodenUtilityBlocks(),
                "stalagnate_planks", true
        );
        checks.forEach((name, enabled) -> {
            var id = Identifier.tryParse("betternether:" + name);
            var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
            helper.assertTrue(item instanceof BlockItem, "Saved block item was unregistered: " + id);
            helper.assertTrue(WoodenContent.visibleInCreative(item) == enabled, "Wrong creative visibility: " + id);
            helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, id)).isPresent() == enabled,
                    "Wrong availability in the live recipe manager: " + id);
        });
        helper.succeed();
    }

    public static void woodenChestsTransferItemsThroughHoppers(GameTestHelper helper) {
        var chest = BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).toString().equals("betternether:stalagnate_chest"))
                .findFirst().orElseThrow(() -> new AssertionError("Missing stalagnate_chest"));
        var hopperPos = new BlockPos(1, 1, 1);
        var sourcePos = hopperPos.above();
        var destinationPos = hopperPos.below();
        helper.setBlock(destinationPos, chest);
        helper.setBlock(hopperPos, Blocks.HOPPER);
        helper.setBlock(sourcePos, chest);
        var level = helper.getLevel();
        var source = level.getBlockEntity(helper.absolutePos(sourcePos));
        var destination = level.getBlockEntity(helper.absolutePos(destinationPos));
        helper.assertTrue(source instanceof Container && destination instanceof Container,
                "Both wooden chests must have a container block entity");
        var input = (Container) source;
        var output = (Container) destination;
        input.setItem(0, new ItemStack(Items.STICK, 3));
        helper.succeedWhen(() -> {
            helper.assertTrue(input.isEmpty(), "Hopper did not extract all items from the wooden chest");
            var stack = output.getItem(0);
            helper.assertTrue(stack.is(Items.STICK) && stack.getCount() == 3,
                    "Hopper did not insert exactly three sticks into the wooden chest");
            var pos = helper.absolutePos(destinationPos);
            var restored = BlockEntity.loadStatic(pos, level.getBlockState(pos),
                    destination.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
            helper.assertTrue(restored instanceof Container, "Saved wooden chest did not load as a container");
            var savedStack = ((Container) restored).getItem(0);
            helper.assertTrue(savedStack.is(Items.STICK) && savedStack.getCount() == 3,
                    "Wooden chest lost its inventory after saving and loading");
        });
    }

    public static void wartedFlyingPigDropsWartOnce(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        var type = org.betterx.betternether.registry.NetherEntities.FLYING_PIG.type();
        var pig = helper.spawn(type, pos);
        pig.setWarted(true);
        pig.setNoAi(true);
        helper.hurt(pig, helper.getLevel().damageSources().genericKill(), 1000);
        helper.succeedWhen(() -> {
            var area = new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(3);
            var wartStacks = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    area, item -> item.getItem().is(Items.NETHER_WART));
            helper.assertTrue(wartStacks.size() == 1, "Expected one wart item entity, got " + wartStacks.size());
            int wartCount = wartStacks.getFirst().getItem().getCount();
            helper.assertTrue(wartCount > 0 && wartCount <= 3, "Expected 1–3 nether wart, got " + wartCount);
        });
    }

    public static void dimensionSelectsAllModBiomes(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        helper.assertTrue(level != null, "Missing Nether dimension");
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var resolver = source.createUncachedResolver(level.getChunkSource().randomState());
        var expected = new java.util.TreeSet<Identifier>();
        level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).listElements()
                .map(biome -> biome.key().identifier())
                .filter(id -> id.getNamespace().equals("betternether")).forEach(expected::add);
        var remaining = new java.util.TreeSet<>(expected);
        var checkedChunks = new java.util.HashSet<Long>();
        for (int radius = 512; radius <= 4096 && !remaining.isEmpty(); radius *= 2) {
            for (int quartX = -radius + 7; quartX <= radius && !remaining.isEmpty(); quartX += 37) {
                for (int quartZ = -radius + 11; quartZ <= radius && !remaining.isEmpty(); quartZ += 39) {
                    for (int quartY = 4; quartY < 32; quartY += 7) {
                        var sampled = resolver.getNoiseBiome(quartX, quartY, quartZ).unwrapKey()
                                .map(ResourceKey::identifier).orElseThrow();
                        int chunkX = quartX >> 2;
                        int chunkZ = quartZ >> 2;
                        if (remaining.contains(sampled)
                                && checkedChunks.add(((long) chunkX << 32) | Integer.toUnsignedLong(chunkZ))) {
                            // The block biome can be assigned from a neighboring noise sample.
                            // Check the generated palettes across all vertical sections.
                            var chunk = level.getChunk(chunkX, chunkZ,
                                    net.minecraft.world.level.chunk.status.ChunkStatus.BIOMES, true);
                            chunk.collectBiomesInPalette(new java.util.HashSet<>()).stream()
                                    .flatMap(biome -> biome.unwrapKey().stream())
                                    .map(ResourceKey::identifier).forEach(remaining::remove);
                        }
                    }
                }
            }
        }
        helper.assertTrue(expected.size() >= 23, "Incomplete Nether biome pool: " + expected);
        helper.assertTrue(remaining.isEmpty(), "Generated Nether chunks never contained " + remaining);
        org.slf4j.LoggerFactory.getLogger(BetterNetherGameTests.class).info("Active Nether generation verified all {} mod biomes: {}",
                expected.size(), expected);
        helper.succeed();
    }

    public static void packagedRecipesAndLootTablesLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var recipes = net.minecraft.resources.FileToIdConverter.json("recipe");
        var recipeIds = recipes.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betternether"))
                .map(recipes::fileToId)
                .filter(WoodenContent::generatedRecipeEnabled)
                .sorted()
                .toList();
        var lootTables = net.minecraft.resources.FileToIdConverter.registry(net.minecraft.core.registries.Registries.LOOT_TABLE);
        var lootIds = lootTables.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betternether"))
                .map(lootTables::fileToId)
                .sorted()
                .toList();
        if (recipeIds.isEmpty() || lootIds.isEmpty()) {
            throw new AssertionError("Expected the mod's recipes and loot tables in the active data packs");
        }
        var loadedLoot = server.reloadableRegistries().lookup().lookupOrThrow(net.minecraft.core.registries.Registries.LOOT_TABLE);
        var missingRecipes = recipeIds.stream().filter(id -> server.getRecipeManager().byKey(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, id)).isEmpty()).toList();
        var missingLoot = lootIds.stream().filter(id -> loadedLoot.get(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, id)).isEmpty()).toList();
        if (!missingRecipes.isEmpty() || !missingLoot.isEmpty()) {
            throw new AssertionError("Packaged data failed to load. Recipes: " + missingRecipes + ", loot tables: " + missingLoot);
        }
        org.slf4j.LoggerFactory.getLogger(BetterNetherGameTests.class).info("Loaded all {} mod recipes and {} loot tables", recipeIds.size(), lootIds.size());
        helper.succeed();
    }

    public static void onlyBedHeadsAreVillagerHomes(GameTestHelper helper) {
        var redBed = BuiltInRegistries.BLOCK.getOptional(Identifier.parse("minecraft:red_bed")).orElseThrow();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (boolean occupied : new boolean[]{false, true}) {
                var bed = redBed.defaultBlockState()
                        .setValue(BedBlock.FACING, direction)
                        .setValue(BedBlock.OCCUPIED, occupied);
                var head = bed.setValue(BedBlock.PART, BedPart.HEAD);
                var foot = bed.setValue(BedBlock.PART, BedPart.FOOT);
                helper.assertTrue(PoiTypes.forState(head).filter(type -> type.is(PoiTypes.HOME)).isPresent(),
                        "Villagers must be able to claim the head of the bed");
                helper.assertTrue(PoiTypes.forState(foot).filter(type -> type.is(PoiTypes.HOME)).isEmpty(),
                        "Villagers must never claim the foot of the bed");
            }
        }
        var level = helper.getLevel();
        var footPos = helper.absolutePos(new BlockPos(1, 2, 1));
        var direction = (footPos.getX() & 15) == 15 ? Direction.WEST : Direction.EAST;
        var headPos = footPos.relative(direction);
        var sectionPos = net.minecraft.core.SectionPos.of(footPos);
        var chunk = level.getChunkAt(footPos);
        var section = chunk.getSection(chunk.getSectionIndex(footPos.getY()));
        var state = redBed.defaultBlockState().setValue(BedBlock.FACING, direction);
        section.setBlockState(footPos.getX() & 15, footPos.getY() & 15, footPos.getZ() & 15,
                state.setValue(BedBlock.PART, BedPart.FOOT));
        section.setBlockState(headPos.getX() & 15, headPos.getY() & 15, headPos.getZ() & 15,
                state.setValue(BedBlock.PART, BedPart.HEAD));
        var poi = level.getPoiManager();
        var home = PoiTypes.forState(state.setValue(BedBlock.PART, BedPart.HEAD)).orElseThrow();
        poi.add(footPos, home);
        poi.add(headPos, home);
        helper.assertTrue(poi.getType(footPos).isPresent(), "Expected a legacy home POI at the foot");
        poi.checkConsistencyWithBlocks(sectionPos, section);
        helper.assertTrue(poi.getType(footPos).isEmpty(), "Legacy home POI at the foot must be removed on chunk load");
        helper.assertTrue(poi.getType(headPos).filter(type -> type.is(PoiTypes.HOME)).isPresent(),
                "Loading a chunk must preserve the correct home POI at the head");
        helper.succeed();
    }

    public static void biomeConfigKeepsDisabledBiomes(GameTestHelper helper) {
        try {
            org.betterx.betternether.config.BiomeConfigMigrationTest.run();
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
        helper.succeed();
    }

    public static void farmersDelightCabinetsAndKnivesLoadInGame(GameTestHelper helper) {
        var level = helper.getLevel();
        var cabinetId = Identifier.tryParse("betternether:stalagnate_cabinet");
        var knifeId = Identifier.tryParse("betternether:cincinnasite_knife");
        boolean installed = (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight"));
        var cabinet = BuiltInRegistries.BLOCK.getOptional(cabinetId);
        var knife = BuiltInRegistries.ITEM.getOptional(knifeId);
        helper.assertTrue(cabinet.isPresent() == installed && knife.isPresent() == installed,
                "Farmer's Delight entries must follow the installed mod");
        for (var itemId : java.util.List.of(cabinetId, knifeId)) {
            var recipeId = itemId.withPath("compat/farmersdelight/" + itemId.getPath());
            helper.assertTrue(level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, recipeId)).isPresent() == installed,
                    "Wrong availability of " + recipeId);
        }
        if (installed) {
            var pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, cabinet.orElseThrow());
            helper.assertTrue(level.getBlockState(helper.absolutePos(pos)).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE),
                    "The Farmer's Delight cabinet must be mineable with an axe");
            var blockEntity = level.getBlockEntity(helper.absolutePos(pos));
            helper.assertTrue(blockEntity instanceof Container && blockEntity.getType().isValid(level.getBlockState(helper.absolutePos(pos))),
                    "The Farmer's Delight cabinet block entity must support the new block");
            var storage = (Container) blockEntity;
            storage.setItem(0, new ItemStack(net.minecraft.world.item.Items.STICK, 3));
            helper.assertTrue(storage.getItem(0).getCount() == 3, "Cabinet must store its inventory");
            var stoveId = Identifier.tryParse("farmersdelight:stove");
            var stove = BuiltInRegistries.ITEM.getOptional(stoveId).orElseThrow().getDefaultInstance();
            helper.assertTrue(stoveId.equals(stove.get(DataComponents.ITEM_MODEL)),
                    "Farmer's Delight stove must keep its own item model when knives are registered");
            var stack = new ItemStack(knife.orElseThrow());
            helper.assertTrue(knifeId.equals(stack.get(DataComponents.ITEM_MODEL)),
                    "The knife must keep its own item model");
            var attributes = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            helper.assertTrue(attributes != null && !attributes.modifiers().isEmpty(),
                    "The knife must keep its attack attributes");
            var knives = TagKey.create(Registries.ITEM, Identifier.tryParse("c:tools/knife"));
            helper.assertTrue(stack.is(knives) && stack.isDamageableItem(), "The knife must support durability and cutting recipes");
            var ironKnife = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse("farmersdelight:iron_knife")).orElseThrow();
            helper.assertTrue(stack.getItem().getClass() == ironKnife.getClass(),
                    "The knife must use the installed Farmer's Delight implementation");
            helper.assertTrue(stack.getMaxDamage() == org.betterx.betternether.items.materials.BNToolMaterial.CINCINNASITE.toolMaterial().durability(),
                    "The knife must keep the durability of its BetterX material");
            var referenceWeapon = ironKnife.getDefaultInstance().get(DataComponents.WEAPON);
            helper.assertTrue(referenceWeapon != null && referenceWeapon.equals(stack.get(DataComponents.WEAPON)),
                    "The knife must take the same durability loss on attack as Farmer's Delight knives");
            cutBeefOnFarmersDelightBoard(helper, stack);
        }
        helper.succeed();
    }

    private static void cutBeefOnFarmersDelightBoard(GameTestHelper helper, ItemStack knife) {
        var level = helper.getLevel();
        var boardId = Identifier.fromNamespaceAndPath("farmersdelight", "cutting_board");
        var boardBlock = BuiltInRegistries.BLOCK.getOptional(boardId).orElseThrow();
        var boardPos = new BlockPos(2, 1, 1);
        helper.setBlock(boardPos.below(), net.minecraft.world.level.block.Blocks.STONE);
        helper.setBlock(boardPos, boardBlock);
        var board = (vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity)
                level.getBlockEntity(helper.absolutePos(boardPos));
        helper.assertTrue(board != null, "Missing Farmer's Delight cutting board entity");
        var leftover = board.addItem(new ItemStack(net.minecraft.world.item.Items.BEEF));
        helper.assertTrue(leftover.isEmpty(), "The cutting board must accept the test ingredient");
        helper.assertTrue(board.processStoredItemUsingTool(knife, null), "The cutting board rejected the mod's knife");
        helper.assertTrue(board.isEmpty() && knife.getDamageValue() == 1,
                "A cut must consume the ingredient and use one point of durability");
        var mincedBeef = BuiltInRegistries.ITEM.getOptional(
                Identifier.fromNamespaceAndPath("farmersdelight", "minced_beef")).orElseThrow();
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(boardPos)).inflate(1.0),
                item -> item.getItem().is(mincedBeef));
        helper.assertTrue(drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum() == 2,
                "The actual Farmer's Delight recipe must drop two pieces of minced beef");
    }
}
