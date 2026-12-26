package org.betterx.betternether.gametest;

import net.minecraft.world.item.TieredItem;
import org.betterx.bclib.config.WoodenContent;
import net.minecraft.world.item.BlockItem;
import org.betterx.bclib.config.Configs;
import net.neoforged.fml.ModList;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;
import org.betterx.betternether.blocks.BlockLucisMushroom;
import org.betterx.betternether.blocks.BNRenderLayer;
import org.betterx.betternether.config.FarmersDelightConfig;
import org.betterx.betternether.registry.NetherBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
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
    public static void lavaAndWaterMakeBlueObsidianOnSoulBlocks(GameTestHelper helper) {
        var level = helper.getLevel();
        var lava = helper.absolutePos(new BlockPos(1, 3, 1));
        var water = lava.east();
        for (var base : List.of(Blocks.SOUL_SAND, Blocks.SOUL_SOIL, Blocks.STONE)) {
            for (boolean waterFirst : new boolean[]{true, false}) {
                level.setBlockAndUpdate(lava, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(water, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(lava.below(), base.defaultBlockState());
                if (waterFirst) {
                    level.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
                    level.setBlockAndUpdate(lava, Blocks.LAVA.defaultBlockState());
                } else {
                    level.setBlockAndUpdate(lava, Blocks.LAVA.defaultBlockState());
                    level.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
                }
                var expected = base == Blocks.STONE ? Blocks.OBSIDIAN : NetherBlocks.BLUE_OBSIDIAN;
                helper.assertTrue(level.getBlockState(lava).is(expected),
                        "Lava source on " + base + " must become " + expected + ", water first: " + waterFirst);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void tallMushroomsGrowFromBonemealOnNetherMycelium(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 3, 1));
        level.setBlockAndUpdate(pos.below(), NetherBlocks.NETHER_MYCELIUM.defaultBlockState());
        for (var small : List.of(Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM)) {
            for (var clear : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 12, 1))) {
                level.setBlockAndUpdate(clear, Blocks.AIR.defaultBlockState());
            }
            var large = small == Blocks.RED_MUSHROOM
                    ? NetherBlocks.RED_LARGE_MUSHROOM : NetherBlocks.BROWN_LARGE_MUSHROOM;
            var state = small.defaultBlockState();
            level.setBlockAndUpdate(pos, state);
            var mushroom = (net.minecraft.world.level.block.MushroomBlock) small;
            helper.assertTrue(state.canSurvive(level, pos) && mushroom.isValidBonemealTarget(level, pos, state),
                    small + " must accept bonemeal on Nether Mycelium");
            level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
            mushroom.performBonemeal(level, net.minecraft.util.RandomSource.create(0), pos, state);
            helper.assertTrue(level.getBlockState(pos).is(small),
                    small + " must remain planted when there is no room to grow");
            level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            for (int attempt = 0; attempt < 16 && level.getBlockState(pos).is(small); attempt++) {
                mushroom.performBonemeal(level, net.minecraft.util.RandomSource.create(attempt), pos, state);
            }
            helper.assertTrue(level.getBlockState(pos).is(large) && level.getBlockState(pos.above()).is(large),
                    small + " must grow its tall BetterNether variant at the planted position");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fourSoulSandCraftOneSoulSandstone(GameTestHelper helper) {
        var level = helper.getLevel();
        var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 2,
                List.of(new ItemStack(Items.SOUL_SAND), new ItemStack(Items.SOUL_SAND),
                        new ItemStack(Items.SOUL_SAND), new ItemStack(Items.SOUL_SAND)));
        var recipe = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,
                input, level);
        var result = recipe.map(value -> value.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(NetherBlocks.SOUL_SANDSTONE.asItem()) && result.getCount() == 1,
                "Four soul sand must craft one soul sandstone, got " + result);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void woodenVariantsFollowLoadedQuarkAndWoodworksRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = level.getRecipeManager();
        var expectedNamespace = System.getProperty("betterx.gametest.woodenRecipeOwner");
        for (String material : new String[]{"crimson", "warped"}) {
            var planks = material.equals("crimson") ? Items.CRIMSON_PLANKS : Items.WARPED_PLANKS;
            for (String kind : new String[]{"chest", "bookshelf", "ladder"}) {
                var name = material + "_" + kind;
                var nativeId = ResourceLocation.tryParse("betternether:" + name);
                var input = woodenCraftingInput(kind, planks);
                var selected = manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
                boolean nativeEnabled = Configs.MAIN_CONFIG.woodenUtilityBlocks()
                        && Configs.MAIN_CONFIG.vanillaWoodenUtilityBlocks();
                boolean externalRecipe = hasExternalWoodenVariant(manager, level.registryAccess(), nativeId);
                helper.assertTrue(manager.byKey(nativeId).isPresent() == (nativeEnabled && !externalRecipe),
                        "Unexpected BetterNether recipe availability for " + nativeId);
                helper.assertTrue(BuiltInRegistries.BLOCK.getOptional(nativeId).isPresent(),
                        "Existing worlds must retain " + nativeId);
                var output = selected.map(recipe -> BuiltInRegistries.ITEM.getKey(
                        recipe.value().assemble(input, level.registryAccess()).getItem()));
                if (expectedNamespace != null) {
                    var expected = ResourceLocation.tryParse(expectedNamespace + ":" + name);
                    helper.assertTrue(output.filter(expected::equals).isPresent(),
                            "Expected " + expected + " from crafting, got " + output);
                } else if (externalRecipe) {
                    helper.assertTrue(output.filter(id -> id.getPath().equals(name)
                                    && (id.getNamespace().equals("woodworks") || id.getNamespace().equals("quark"))).isPresent(),
                            "Crafting must produce the active compatibility variant of " + name + ", got " + output);
                } else if (nativeEnabled) {
                    helper.assertTrue(output.filter(nativeId::equals).isPresent(), "Crafting must produce " + nativeId);
                }
            }
        }
        helper.succeed();
    }

    private static boolean hasExternalWoodenVariant(
            net.minecraft.world.item.crafting.RecipeManager manager,
            net.minecraft.core.RegistryAccess registries, ResourceLocation nativeId
    ) {
        var name = nativeId.getPath();
        if (!(name.startsWith("crimson_") || name.startsWith("warped_"))
                || !(name.endsWith("_chest") || name.endsWith("_bookshelf") || name.endsWith("_ladder"))) return false;
        return manager.getRecipes().stream().anyMatch(recipe -> {
            if (recipe.value().getType() != net.minecraft.world.item.crafting.RecipeType.CRAFTING) return false;
            var id = recipe.id();
            if (!id.getNamespace().equals("woodworks") && !id.getNamespace().equals("quark")) return false;
            if (!id.getPath().substring(id.getPath().lastIndexOf('/') + 1).equals(name)) return false;
            var item = BuiltInRegistries.ITEM.getKey(recipe.value().getResultItem(registries).getItem());
            return item.getNamespace().equals(id.getNamespace()) && item.getPath().equals(name);
        });
    }

    private static net.minecraft.world.item.crafting.CraftingInput woodenCraftingInput(
            String kind, net.minecraft.world.item.Item planks
    ) {
        var stacks = new java.util.ArrayList<ItemStack>(java.util.Collections.nCopies(9, ItemStack.EMPTY));
        var rows = switch (kind) {
            case "chest" -> "#### ####";
            case "bookshelf" -> "###BBB###";
            case "ladder" -> "S SS#SS S";
            default -> throw new IllegalArgumentException(kind);
        };
        for (int i = 0; i < rows.length(); i++) {
            var item = switch (rows.charAt(i)) {
                case '#' -> planks;
                case 'B' -> Items.BOOK;
                case 'S' -> Items.STICK;
                default -> Items.AIR;
            };
            if (item != Items.AIR) stacks.set(i, new ItemStack(item));
        }
        return net.minecraft.world.item.crafting.CraftingInput.of(3, 3, stacks);
    }

    @GameTest(template = TEMPLATE)
    public static void farmersDelightCabinetsAndKnivesLoadInGame(GameTestHelper helper) {
        var level = helper.getLevel();
        var cabinetId = ResourceLocation.tryParse("betternether:stalagnate_cabinet");
        var knifeId = ResourceLocation.tryParse("betternether:cincinnasite_knife");
        boolean installed = (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight"));
        var cabinet = BuiltInRegistries.BLOCK.getOptional(cabinetId);
        var knife = BuiltInRegistries.ITEM.getOptional(knifeId);
        helper.assertTrue(cabinet.isPresent() == installed && knife.isPresent() == installed,
                "Farmer's Delight entries must follow the installed mod");
        for (var itemId : java.util.List.of(cabinetId, knifeId)) {
            var recipeId = itemId.withPath("compat/farmersdelight/" + itemId.getPath());
            helper.assertTrue(level.getServer().getRecipeManager().byKey(recipeId).isPresent() == installed,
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
            var stack = new ItemStack(knife.orElseThrow());
            var knives = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("c:tools/knife"));
            helper.assertTrue(stack.is(knives) && stack.isDamageableItem(), "The knife must support durability and cutting recipes");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void vanillaBackportSpearsAreOptional(GameTestHelper helper) {
        var level = helper.getLevel();
        var id = ResourceLocation.tryParse("betternether:cincinnasite_spear");
        boolean installed = ModList.get().isLoaded("vanillabackport");
        var spear = BuiltInRegistries.ITEM.getOptional(id);
        var recipeId = ResourceLocation.tryParse("betternether:compat/vanillabackport/cincinnasite_spear");
        var recipe = level.getRecipeManager().byKey(recipeId);
        helper.assertTrue(spear.isPresent() == installed, "Spear must be registered only with Vanilla Backport");
        helper.assertTrue(recipe.isPresent() == installed, "Spear recipe must load only with Vanilla Backport");
        if (installed) {
            var stack = new ItemStack(spear.orElseThrow());
            var spearTag = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("minecraft:spears"));
            helper.assertTrue(stack.is(spearTag) && stack.getItem() instanceof TieredItem,
                    "The new item must be a tiered spear");
            var stockSpear = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse("minecraft:iron_spear"));
            helper.assertTrue(stockSpear.isPresent() && stack.getUseAnimation() == new ItemStack(stockSpear.orElseThrow()).getUseAnimation(),
                    "The new item must use the same charging animation as Vanilla Backport's iron spear");
            var result = recipe.orElseThrow().value().getResultItem(level.registryAccess());
            helper.assertTrue(result.is(stack.getItem()), "The recipe must produce the new spear");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void woodenLaddersIntegrateWithWoodworksAndQuark(GameTestHelper helper) {
        var level = helper.getLevel();
        var ladderId = ResourceLocation.tryParse("betternether:stalagnate_ladder");
        var ladder = BuiltInRegistries.ITEM.get(ladderId);
        var quarkLadders = ResourceLocation.tryParse("quark:ladders");
        helper.assertTrue(new ItemStack(ladder).is(TagKey.create(Registries.ITEM, quarkLadders)),
                "Quark's item tag must include the wooden ladder");
        helper.assertTrue(BuiltInRegistries.BLOCK.get(ladderId).defaultBlockState().is(TagKey.create(Registries.BLOCK, quarkLadders)),
                "Quark's block tag must include the wooden ladder");

        var recipeId = ResourceLocation.tryParse("betternether:compat/woodworks/stalagnate_ladder");
        var recipe = level.getRecipeManager().byKey(recipeId);
        var shouldBeLoaded = ModList.get().isLoaded("woodworks") && Configs.MAIN_CONFIG.woodenUtilityBlocks();
        helper.assertTrue(recipe.isPresent() == shouldBeLoaded, "Wrong presence of the optional Woodworks recipe");
        if (shouldBeLoaded) {
            var sawmillRecipe = recipe.orElseThrow().value();
            var serializer = BuiltInRegistries.RECIPE_SERIALIZER.getKey(sawmillRecipe.getSerializer());
            helper.assertTrue(ResourceLocation.tryParse("woodworks:sawmill").equals(serializer),
                    "The ladder recipe must use the Woodworks sawmill");
            var planks = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse("betternether:stalagnate_planks"));
            helper.assertTrue(sawmillRecipe.getIngredients().size() == 1
                            && sawmillRecipe.getIngredients().get(0).test(new ItemStack(planks)),
                    "The sawmill must accept planks of the matching wood");
            helper.assertTrue(sawmillRecipe.getResultItem(level.registryAccess()).is(ladder),
                    "The sawmill must produce the wooden ladder");
        }
        helper.succeed();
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

    @GameTest(template = TEMPLATE)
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
            var id = ResourceLocation.tryParse("betternether:" + name);
            var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
            helper.assertTrue(item instanceof BlockItem, "Saved block item was unregistered: " + id);
            helper.assertTrue(WoodenContent.visibleInCreative(item) == enabled, "Wrong creative visibility: " + id);
            boolean available = enabled && !hasExternalWoodenVariant(recipes, helper.getLevel().registryAccess(), id);
            helper.assertTrue(recipes.byKey(id).isPresent() == available,
                    "Wrong availability in the live recipe manager: " + id);
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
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

    @GameTest(template = "altar_01", timeoutTicks = 200)
    public static void wartedFlyingPigDropsWartOnce(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        var type = org.betterx.betternether.registry.NetherEntities.FLYING_PIG.type();
        var pig = helper.spawn(type, pos);
        pig.setWarted(true);
        pig.setNoAi(true);
        pig.hurt(helper.getLevel().damageSources().genericKill(), 1000);
        helper.succeedWhen(() -> {
            var area = new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(3);
            var wartStacks = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    area, item -> item.getItem().is(Items.NETHER_WART));
            helper.assertTrue(wartStacks.size() == 1, "Expected one wart item entity, got " + wartStacks.size());
            int wartCount = wartStacks.getFirst().getItem().getCount();
            helper.assertTrue(wartCount > 0 && wartCount <= 3, "Expected 1–3 nether wart, got " + wartCount);
        });
    }

    @GameTest(template = "altar_01", timeoutTicks = 200)
    public static void dimensionUsesMultipleModBiomes(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        helper.assertTrue(level != null, "Missing Nether dimension");
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        var observed = new java.util.TreeSet<net.minecraft.resources.ResourceLocation>();
        for (int quartX = -512; quartX <= 512; quartX += 32) {
            for (int quartZ = -512; quartZ <= 512; quartZ += 32) {
                source.getNoiseBiome(quartX, 16, quartZ, sampler).unwrapKey().map(net.minecraft.resources.ResourceKey::location)
                        .filter(id -> id.getNamespace().equals("betternether")).ifPresent(observed::add);
            }
        }
        helper.assertTrue(observed.size() >= 3, "Expected distinct BetterNether biomes from the active generator, got " + observed);
        org.slf4j.LoggerFactory.getLogger(BetterNetherGameTests.class).info("Active Nether biome resolver selected {} mod biomes", observed.size());
        helper.succeed();
    }

    @GameTest(template = "altar_01", timeoutTicks = 200)
    public static void packagedRecipesAndLootTablesLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var recipes = net.minecraft.resources.FileToIdConverter.json("recipe");
        var recipeIds = recipes.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betternether"))
                .map(recipes::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight")) || !id.getPath().startsWith("compat/farmersdelight/"))
                .filter(id -> ModList.get().isLoaded("vanillabackport") || !id.getPath().startsWith("compat/vanillabackport/"))
                .filter(WoodenContent::generatedRecipeEnabled)
                .filter(id -> !hasExternalWoodenVariant(server.getRecipeManager(), helper.getLevel().registryAccess(), id))
                .filter(id -> ModList.get().isLoaded("woodworks") || !id.getPath().startsWith("compat/woodworks/"))
                .sorted()
                .toList();
        var lootTables = net.minecraft.resources.FileToIdConverter.json("loot_table");
        var lootIds = lootTables.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betternether"))
                .map(lootTables::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight")) || !id.getPath().endsWith("_cabinet"))
                .sorted()
                .toList();
        if (recipeIds.isEmpty() || lootIds.isEmpty()) {
            throw new AssertionError("Expected the mod's recipes and loot tables in the active data packs");
        }
        var loadedLoot = server.reloadableRegistries().lookup().lookupOrThrow(net.minecraft.core.registries.Registries.LOOT_TABLE);
        var missingRecipes = recipeIds.stream().filter(id -> server.getRecipeManager().byKey(id).isEmpty()).toList();
        var missingLoot = lootIds.stream().filter(id -> loadedLoot.get(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, id)).isEmpty()).toList();
        if (!missingRecipes.isEmpty() || !missingLoot.isEmpty()) {
            throw new AssertionError("Packaged data failed to load. Recipes: " + missingRecipes + ", loot tables: " + missingLoot);
        }
        org.slf4j.LoggerFactory.getLogger(BetterNetherGameTests.class).info("Loaded all {} mod recipes and {} loot tables", recipeIds.size(), lootIds.size());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void onlyBedHeadsAreVillagerHomes(GameTestHelper helper) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (boolean occupied : new boolean[]{false, true}) {
                var bed = Blocks.RED_BED.defaultBlockState()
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
        var state = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, direction);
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

    @GameTest(template = TEMPLATE)
    public static void lucisMushroomUsesCutout(GameTestHelper helper) {
        var mushroom = (BlockLucisMushroom) NetherBlocks.LUCIS_MUSHROOM;
        helper.assertTrue(mushroom.getRenderLayer() == BNRenderLayer.CUTOUT,
                "Transparent Lucis Mushroom textures must use the cutout layer");
        helper.assertTrue(!mushroom.defaultBlockState().canOcclude(), "Lucis Mushroom must not cull supporting faces");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void thirdPartyNetherBiomesRemainLocatable(GameTestHelper helper) {
        if (Boolean.getBoolean("betterx.test.thirdPartyNetherBiomes")) {
            var nether = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            var biomes = nether.registryAccess().registryOrThrow(Registries.BIOME);
            for (String id : List.of("netherexp:black_ice_glaciers", "biomesoplenty:crystalline_chasm")) {
                var biome = ResourceLocation.parse(id);
                helper.assertTrue(biomes.containsKey(biome), "Missing fixture biome " + id);
                helper.assertTrue(nether.findClosestBiome3d(
                        holder -> holder.is(biome), new BlockPos(0, 64, 0), 6400, 32, 64) != null,
                        "The active Nether generator did not place " + id);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void biomeConfigKeepsDisabledBiomes(GameTestHelper helper) {
        try {
            org.betterx.betternether.config.BiomeConfigMigrationTest.run();
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
        helper.succeed();
    }
}
