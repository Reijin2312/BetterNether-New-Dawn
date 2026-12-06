package org.betterx.betternether.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.item.alchemy.Potions;
import org.betterx.betternether.menu.NetherBrewingStandMenu;
import org.slf4j.LoggerFactory;

final class BetterNetherWorkshopClientTest {
    private BetterNetherWorkshopClientTest() {}

    static void run(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        brew(test, server, bench, new ItemStack(Items.GLASS_BOTTLE), "betternether:barrel_cactus", Potions.WATER);
        brew(test, server, bench, PotionContents.createItemStack(Items.POTION, Potions.AWKWARD),
                "betternether:hook_mushroom", Potions.HEALING);
        vanillaStandRejectsNetherReagent(test, server, bench);
        for (String material : new String[]{"blackstone", "basalt", "netherrack"}) {
            fireFurnace(test, server, bench, material + "_furnace");
        }
        LoggerFactory.getLogger(BetterNetherWorkshopClientTest.class).info("BetterNether brewing and all three furnace variants passed");
        checkFood(test, server, bench);
    }

    private static void checkFood(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        server.runCommand("tp @a " + (bench.getX() + 0.5) + " " + bench.getY() + " "
                + (bench.getZ() + 1.5) + " 0 -80");
        test.waitFor(client -> client.player.getXRot() == -80.0F);

        for (String food : new String[]{"wart", "mushroom", "apple"}) {
            prepareFood(test, server, "betternether:stalagnate_bowl_" + food);
            test.getInput().holdKeyFor(options -> options.keyUse, 36);
            ClientScenario.waitForServer(test, server, game -> {
                var player = game.getPlayerList().getPlayers().getFirst();
                return player.getFoodData().getFoodLevel() > 10
                        && ClientScenario.itemId(player.getMainHandItem()).equals("betternether:stalagnate_bowl");
            }, 100);
            test.waitFor(client -> ClientScenario.itemId(client.player.getMainHandItem()).equals("betternether:stalagnate_bowl"));
        }

        prepareFood(test, server, "betternether:black_apple");
        test.getInput().holdKeyFor(options -> options.keyUse, 36);
        ClientScenario.waitForServer(test, server, game -> game.getPlayerList().getPlayers().getFirst().getMainHandItem().isEmpty(), 100);
        server.runOnServer(game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            int hunger = player.getFoodData().getFoodLevel();
            if (hunger != 16 || !player.hasEffect(MobEffects.REGENERATION)) {
                throw new AssertionError("Black Apple must restore six food points and grant Regeneration, got food level " + hunger);
            }
        });
        LoggerFactory.getLogger(BetterNetherWorkshopClientTest.class).info("Black Apple and all three Stalagnate foods passed");
    }

    private static void prepareFood(ClientGameTestContext test, TestServerContext server, String item) {
        server.runOnServer(game -> game.getPlayerList().getPlayers().getFirst().getFoodData().setFoodLevel(10));
        ClientScenario.prepareHotbar(test, server, item);
        test.waitFor(client -> client.player.getFoodData().getFoodLevel() == 10);
    }

    private static void brew(ClientGameTestContext test, TestServerContext server, BlockPos bench,
                             ItemStack bottle, String reagent, Holder<Potion> result) {
        place(test, server, bench, "nether_brewing_stand");
        ClientScenario.prepareHotbar(test, server, new ItemStack[] {bottle, ClientScenario.stack(reagent), new ItemStack(Items.BLAZE_POWDER)});
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitForScreen(BrewingStandScreen.class);
        test.waitFor(client -> client.player.containerMenu instanceof NetherBrewingStandMenu);
        if (!test.computeOnClient(client -> client.player.containerMenu.getSlot(3).mayPlace(ClientScenario.stack(reagent)))) {
            throw new AssertionError("Nether Brewing Stand rejected " + reagent + " on the client");
        }
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.SWAP);
        ClientScenario.clickSlot(test, 3, 1, ContainerInput.SWAP);
        ClientScenario.clickSlot(test, 4, 2, ContainerInput.SWAP);
        ClientScenario.waitForServer(test, server, game -> {
            var menu = game.getPlayerList().getPlayers().getFirst().containerMenu;
            return menu instanceof NetherBrewingStandMenu
                    && ItemStack.isSameItemSameComponents(menu.getSlot(0).getItem(), bottle)
                    && ClientScenario.itemId(menu.getSlot(3).getItem()).equals(reagent);
        }, 100);
        ClientScenario.takeResult(test, server, 0, stack -> {
            var contents = stack.get(DataComponents.POTION_CONTENTS);
            return stack.is(Items.POTION) && contents != null && contents.is(result);
        }, 600);
        ClientScenario.closeMenu(test);
    }

    private static void vanillaStandRejectsNetherReagent(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        server.runCommand("setblock " + bench.getX() + " " + bench.getY() + " " + bench.getZ() + " minecraft:brewing_stand");
        ClientScenario.prepareHotbar(test, server, "betternether:barrel_cactus");
        test.waitFor(client -> client.level.getBlockState(bench).is(net.minecraft.world.level.block.Blocks.BREWING_STAND));
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitForScreen(BrewingStandScreen.class);
        test.waitFor(client -> client.player.containerMenu.getClass() == BrewingStandMenu.class);
        boolean accepted = server.computeOnServer(game -> game.getPlayerList().getPlayers().getFirst().containerMenu.getSlot(3)
                .mayPlace(ClientScenario.stack("betternether:barrel_cactus")));
        if (accepted) throw new AssertionError("Vanilla Brewing Stand accepted the BetterNether-only reagent");
        ClientScenario.closeMenu(test);
    }

    private static void fireFurnace(ClientGameTestContext test, TestServerContext server, BlockPos bench, String furnace) {
        place(test, server, bench, furnace);
        ClientScenario.prepareHotbar(test, server, "minecraft:raw_iron", "minecraft:coal");
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitForScreen(FurnaceScreen.class);
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.SWAP);
        ClientScenario.clickSlot(test, 1, 1, ContainerInput.SWAP);
        ClientScenario.takeResult(test, server, 2, stack -> stack.is(Items.IRON_INGOT), 400);
        ClientScenario.closeMenu(test);
    }

    private static void place(ClientGameTestContext test, TestServerContext server, BlockPos bench, String path) {
        String id = "betternether:" + path;
        server.runCommand("setblock " + bench.getX() + " " + bench.getY() + " " + bench.getZ() + " " + id);
        test.waitFor(client -> net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(client.level.getBlockState(bench).getBlock()).toString().equals(id));
    }
}
