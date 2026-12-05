package org.betterx.betternether.gametest;

import net.minecraft.core.registries.Registries;
import org.betterx.betternether.registry.NetherEnchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.gametest.framework.GameTest;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.betterx.betternether.blocks.BlockFireBowl;
import org.betterx.betternether.blocks.BlockCommonPlant;
import org.betterx.betternether.blocks.BlockStalagnateBowl;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.registry.NetherItems;

import java.util.List;

@GameTestHolder("betternether")
@PrefixGameTestTemplate(false)
public final class BetterNetherSurvivalGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest(template = "altar_01")
    public static void allSixFireBowlsLightAndExtinguish(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.CREATIVE);
        for (Block bowl : List.of(NetherBlocks.CINCINNASITE_FIRE_BOWL, NetherBlocks.BRICKS_FIRE_BOWL,
                NetherBlocks.NETHERITE_FIRE_BOWL, NetherBlocks.CINCINNASITE_FIRE_BOWL_SOUL,
                NetherBlocks.BRICKS_FIRE_BOWL_SOUL, NetherBlocks.NETHERITE_FIRE_BOWL_SOUL)) {
            helper.setBlock(POS, bowl);
            helper.assertTrue(!helper.getBlockState(POS).getValue(BlockFireBowl.LIT), bowl + " starts lit");
            var flint = new ItemStack(Items.FLINT_AND_STEEL);
            player.setItemInHand(InteractionHand.MAIN_HAND, flint);
            helper.useBlock(POS, player, topFace(helper.absolutePos(POS)));
            var lit = helper.getBlockState(POS);
            helper.assertTrue(lit.getValue(BlockFireBowl.LIT) && lit.getLightEmission() > 0,
                    bowl + " must light up");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            helper.useBlock(POS, player, topFace(helper.absolutePos(POS)));
            var extinguished = helper.getBlockState(POS);
            helper.assertTrue(!extinguished.getValue(BlockFireBowl.LIT) && extinguished.getLightEmission() == 0,
                    bowl + " must extinguish by hand and stop emitting light");
        }
        helper.succeed();
    }

    @GameTest(template = "altar_01")
    public static void blackAppleAndSoulLilyGrowOnTheirOwnSoil(GameTestHelper helper) {
        growSapling(helper, Blocks.NETHERRACK, NetherBlocks.BLACK_APPLE_SEED, NetherBlocks.BLACK_APPLE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        var apple = (BonemealableBlock) NetherBlocks.BLACK_APPLE;
        for (int age = 1; age <= 3; age++) {
            var state = level.getBlockState(pos);
            helper.assertTrue(apple.isValidBonemealTarget(level, pos, state),
                    "Black Apple stopped growing before maturity");
            apple.performBonemeal(level, level.getRandom(), pos, state);
            helper.assertTrue(level.getBlockState(pos).getValue(BlockCommonPlant.AGE) == age,
                    "Black Apple did not advance to age " + age);
        }
        helper.assertTrue(Block.getDrops(level.getBlockState(pos), level, pos, null, null, ItemStack.EMPTY).stream()
                .anyMatch(stack -> stack.is(NetherItems.BLACK_APPLE)), "A ripe Black Apple plant must yield fruit");
        growSapling(helper, Blocks.SOUL_SAND, NetherBlocks.SOUL_LILY_SAPLING, NetherBlocks.SOUL_LILY);
        helper.succeed();
    }

    private static void growSapling(GameTestHelper helper, Block soil, Block seed, Block grown) {
        helper.setBlock(POS.below(), soil);
        helper.setBlock(POS, seed);
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        var state = level.getBlockState(pos);
        var sapling = (BonemealableBlock) seed;
        helper.assertTrue(state.is(seed) && state.canSurvive(level, pos)
                        && sapling.isValidBonemealTarget(level, pos, state),
                seed + " cannot grow on " + soil);
        sapling.performBonemeal(level, level.getRandom(), pos, state);
        helper.assertTrue(level.getBlockState(pos).is(grown), "Bone meal did not grow " + seed);
    }

    @GameTest(template = "altar_01")
    public static void allThreeStalagnateDishesCanBePlacedAndRecovered(GameTestHelper helper) {
        var bowl = NetherBlocks.MAT_STALAGNATE.getBowl();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        helper.setBlock(POS.below(), Blocks.STONE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        for (var food : List.of(NetherItems.STALAGNATE_BOWL_WART, NetherItems.STALAGNATE_BOWL_MUSHROOM,
                NetherItems.STALAGNATE_BOWL_APPLE)) {
            helper.setBlock(POS, Blocks.AIR);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(food));
            var result = food.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, topFace(pos.below())));
            var placed = level.getBlockState(pos);
            helper.assertTrue(result.consumesAction() && placed.is(bowl) && player.getMainHandItem().isEmpty()
                            && placed.getValue(BlockStalagnateBowl.FOOD).getItem() == food,
                    "Sneak placement must place and consume exactly one " + food);
            var drops = Block.getDrops(placed, level, pos, null, player, ItemStack.EMPTY);
            helper.assertTrue(drops.size() == 1 && drops.getFirst().is(food) && drops.getFirst().getCount() == 1,
                    "Breaking a Stalagnate bowl must drop the original meal: " + food);
        }
        helper.succeed();
    }

    @GameTest(template = "altar_01")
    public static void rubyFireSmeltsMinedIronOre(GameTestHelper helper) {
        breakIronOreWithRubyFire(helper, false, Items.IRON_INGOT);
    }

    @GameTest(template = "altar_01")
    public static void silkTouchTakesPriorityOverRubyFire(GameTestHelper helper) {
        breakIronOreWithRubyFire(helper, true, Items.IRON_ORE);
    }

    @GameTest(template = "altar_01")
    public static void blackAppleRestoresHungerAndGrantsRegeneration(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setGameMode(GameType.SURVIVAL);
            player.getFoodData().setFoodLevel(10);
            var apple = new ItemStack(NetherItems.BLACK_APPLE);
            var remainder = apple.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(remainder.isEmpty(), "Eating the black apple must consume it");
            helper.assertTrue(player.getFoodData().getFoodLevel() == 16,
                    "Black apple must restore exactly six food points");
            helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),
                    "Black apple must grant regeneration");
        } finally {
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    private static void breakIronOreWithRubyFire(GameTestHelper helper, boolean silkTouch, Item expected) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        var rubyFire = NetherEnchantments.RUBY_FIRE.getHolder(level.registryAccess());
        helper.assertTrue(rubyFire != null, "Ruby Fire is not registered");
        pickaxe.enchant(rubyFire, 1);
        if (silkTouch) {
            pickaxe.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.SILK_TOUCH), 1);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        helper.setBlock(POS, Blocks.IRON_ORE);
        var pos = helper.absolutePos(POS);
        Block.dropResources(level.getBlockState(pos), level, pos, null, player, pickaxe);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1), entity -> true);
        helper.assertTrue(drops.size() == 1 && drops.getFirst().getItem().is(expected)
                        && drops.getFirst().getItem().getCount() == 1,
                "Expected one " + expected + " after mining iron ore, got "
                        + drops.stream().map(ItemEntity::getItem).toList());
        helper.succeed();
    }

    private static BlockHitResult topFace(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).relative(Direction.UP, 0.5), Direction.UP, pos, false);
    }
}
