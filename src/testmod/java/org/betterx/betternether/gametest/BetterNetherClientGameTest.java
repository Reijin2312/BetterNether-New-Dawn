package org.betterx.betternether.gametest;

import net.minecraft.world.item.CreativeModeTabs;
import org.betterx.bclib.config.Configs;
import org.betterx.betternether.config.FarmersDelightConfig;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.betternether.blocks.BlockStatueRespawner;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.item.Items;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.LoggerFactory;

public final class BetterNetherClientGameTest implements FabricClientGameTest {
    private static final BlockPos WORKBENCH = new BlockPos(0, 100, 0);

    @Override
    public void runTest(ClientGameTestContext test) {
        try (var world = test.worldBuilder().setUseConsistentSettings(true).create()) {
            var server = world.getServer();
            server.runCommand("fill -10 99 -10 10 99 10 minecraft:stone");
            server.runCommand("tp @a 0.5 100 2.5");
            test.waitFor(client -> client.player != null && client.player.getY() == 100);
            repairAtAnvil(test, server);
            server.runCommand("setblock 0 100 0 minecraft:smithing_table");
            test.waitFor(client -> client.level.getBlockState(WORKBENCH).is(Blocks.SMITHING_TABLE));
            ClientScenario.smith(test, server, WORKBENCH, "betternether:cincinnasite_diamond_upgrade_smithing_template",
                    "betternether:cincinnasite_axe", "minecraft:diamond", "betternether:cincinnasite_axe_diamond");
            ClientScenario.smith(test, server, WORKBENCH, "betternether:flaming_ruby_upgrade_smithing_template",
                    "betternether:nether_ruby_axe", "betternether:gloomsculk_crystal", "betternether:flaming_ruby_axe");
            ClientScenario.smith(test, server, WORKBENCH, "betternether:bowl_upgrade_smithing_template",
                    "betternether:cincinnasite_fire_bowl", "minecraft:netherite_ingot", "betternether:netherite_fire_bowl");
            LoggerFactory.getLogger(getClass()).info("BetterNether anvil and three smithing template families passed");
            checkEntityRenderers(test);
            checkRespawnStatue(test, server);
            BetterNetherWorkshopClientTest.run(test, server, WORKBENCH);
            checkWoodenContentTabs(test);
            checkWoodenChest(test, server, "betternether:stalagnate_chest");
            if (FarmersDelightConfig.isEnabled() && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("farmersdelight")) {
                checkWoodenChest(test, server, "betternether:stalagnate_cabinet");
            }
            checkPortal(test, server);
        }
    }

    private static void repairAtAnvil(ClientGameTestContext test, TestServerContext server) {
        server.runCommand("setblock 0 100 0 betternether:cincinnasite_anvil");
        server.runCommand("experience set @a 30 levels");
        server.runCommand("item replace entity @a hotbar.0 with minecraft:iron_sword[minecraft:damage=40]");
        server.runCommand("item replace entity @a hotbar.1 with minecraft:iron_ingot");
        test.waitFor(client -> ClientScenario.itemId(client.player.getInventory().getItem(1)).equals("minecraft:iron_ingot"));
        ClientScenario.useBlock(test, WORKBENCH, Direction.UP);
        test.waitForScreen(AnvilScreen.class);
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.SWAP);
        ClientScenario.clickSlot(test, 1, 1, ContainerInput.SWAP);
        test.waitFor(client -> {
            var output = client.player.containerMenu.getSlot(2).getItem();
            return !output.isEmpty() && output.getDamageValue() == 0;
        });
        ClientScenario.clickSlot(test, 2, 0, ContainerInput.QUICK_MOVE);
        test.waitFor(client -> client.player.getInventory().contains(stack ->
                ClientScenario.itemId(stack).equals("minecraft:iron_sword") && stack.getDamageValue() == 0));
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
    }

    private static void checkWoodenContentTabs(ClientGameTestContext test) {
        test.runOnClient(client -> {
            CreativeModeTabs.tryRebuildTabContents(client.player.connection.enabledFeatures(), false,
                    client.player.connection.registryAccess());
            var visible = CreativeModeTabs.allTabs().stream().flatMap(tab -> tab.getDisplayItems().stream())
                    .map(ClientScenario::itemId).collect(java.util.stream.Collectors.toSet());
            var config = Configs.MAIN_CONFIG;
            if (visible.contains("betternether:stalagnate_chair") != config.woodenFurniture()
                    || visible.contains("betternether:stalagnate_chest") != config.woodenUtilityBlocks()
                    || !visible.contains("betternether:stalagnate_planks")) {
                throw new AssertionError("Creative tabs did not respect the wooden content settings");
            }
        });
    }

    private static void checkWoodenChest(ClientGameTestContext test, TestServerContext server, String blockId) {
        server.runCommand("tp @a 0.5 100 2.5");
        server.runCommand("setblock 0 100 0 " + blockId);
        ClientScenario.prepareHotbar(test, server, "minecraft:diamond");
        test.waitFor(client -> BuiltInRegistries.BLOCK.getKey(client.level.getBlockState(WORKBENCH).getBlock())
                .toString().equals(blockId));
        ClientScenario.useBlock(test, WORKBENCH, Direction.UP);
        test.waitForScreen(ContainerScreen.class);
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.SWAP);
        server.waitFor(game -> game.getPlayerList().getPlayers().getFirst().containerMenu.getSlot(0).getItem()
                .is(Items.DIAMOND), 100);
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
        ClientScenario.useBlock(test, WORKBENCH, Direction.UP);
        test.waitForScreen(ContainerScreen.class);
        test.waitFor(client -> client.player.containerMenu.getSlot(0).getItem().is(Items.DIAMOND));
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.QUICK_MOVE);
        server.waitFor(game -> game.getPlayerList().getPlayers().getFirst().getInventory()
                .contains(stack -> stack.is(Items.DIAMOND)), 100);
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
        LoggerFactory.getLogger(BetterNetherClientGameTest.class).info("{} retained its inventory after closing and reopening", blockId);
    }

    private static void checkPortal(ClientGameTestContext test, TestServerContext server) {
        server.runCommand("fill -2 100 0 2 104 0 minecraft:obsidian");
        server.runCommand("fill -1 101 0 0 103 0 minecraft:air");
        server.runCommand("setblock 1 102 0 minecraft:air");
        ClientScenario.prepareHotbar(test, server, "minecraft:flint_and_steel");
        test.waitFor(client -> ClientScenario.itemId(client.player.getMainHandItem()).equals("minecraft:flint_and_steel")
                && client.level.getBlockState(new BlockPos(0, 100, 0)).is(Blocks.OBSIDIAN));
        ClientScenario.useBlock(test, new BlockPos(0, 100, 0), Direction.UP);
        test.waitFor(client -> client.level.getBlockState(new BlockPos(1, 102, 0)).is(Blocks.NETHER_PORTAL));
        server.runCommand("tp @a 0.5 101 0.5");
        test.waitFor(client -> client.level != null && client.level.dimension().equals(Level.NETHER), 1200);
        ClientScenario.returnThroughPortal(test, server, Blocks.NETHER_PORTAL, Level.OVERWORLD);
        LoggerFactory.getLogger(BetterNetherClientGameTest.class).info("Custom Nether Portal ignition and round trip passed");
    }

    private static void checkEntityRenderers(ClientGameTestContext test) {
        test.runOnClient(client -> {
            int checked = 0;
            for (var type : BuiltInRegistries.ENTITY_TYPE) {
                var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                if (!id.getNamespace().equals("betternether")) continue;
                var entity = type.create(client.level, EntitySpawnReason.COMMAND);
                if (entity == null) throw new AssertionError("Cannot create client fixture for " + id);
                entity.setId(Integer.MAX_VALUE - checked);
                entity.setPos(client.player.position());
                var renderer = client.getEntityRenderDispatcher().getRenderer(entity);
                if (renderer == null || renderer.createRenderState(entity, 0).entityType != type) {
                    throw new AssertionError("Cannot extract a render state for " + id);
                }
                checked++;
            }
            if (checked == 0) throw new AssertionError("No BetterNether entity renderers checked");
            LoggerFactory.getLogger(BetterNetherClientGameTest.class).info("Extracted render states for {} BetterNether entity types", checked);
        });
    }

    private static void checkRespawnStatue(ClientGameTestContext test, TestServerContext server) {
        server.runCommand("setblock 0 100 0 minecraft:air");
        server.runCommand("tp @a 0.5 100 2.5 180 0");
        ClientScenario.prepareHotbar(test, server, "betternether:pig_statue_respawner");
        test.waitFor(client -> client.level.getBlockState(WORKBENCH).isAir());
        ClientScenario.useBlock(test, WORKBENCH.below(), Direction.UP);
        test.waitFor(client -> client.level.getBlockState(WORKBENCH).is(NetherBlocks.PIG_STATUE_RESPAWNER)
                && client.level.getBlockState(WORKBENCH.above()).is(NetherBlocks.PIG_STATUE_RESPAWNER)
                && client.level.getBlockState(WORKBENCH.above()).getValue(BlockStatueRespawner.TOP));
        server.runCommand("item replace entity @a hotbar.0 with minecraft:glowstone 5");
        test.waitFor(client -> client.player.getMainHandItem().is(Items.GLOWSTONE)
                && client.player.getMainHandItem().getCount() == 5);
        ClientScenario.useBlock(test, WORKBENCH, Direction.SOUTH);
        BlockPos front = server.computeOnServer(game -> {
            var state = game.overworld().getBlockState(WORKBENCH);
            return WORKBENCH.relative(state.getValue(BlockStatueRespawner.FACING));
        });
        server.waitFor(game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            var respawn = player.getRespawnConfig();
            return respawn != null && respawn.respawnData().pos().equals(WORKBENCH)
                    && player.getMainHandItem().is(Items.GLOWSTONE) && player.getMainHandItem().getCount() == 1;
        }, 100);
        server.runCommand("tp @a 8.5 100 8.5");
        server.runCommand("kill @a");
        test.waitForScreen(DeathScreen.class);
        String label = test.computeOnClient(client -> Component.translatable("deathScreen.respawn").getString());
        test.waitFor(client -> client.gui.screen() instanceof DeathScreen screen
                && screen.children().stream().anyMatch(widget -> widget instanceof Button button
                && button.active && button.getMessage().getString().equals(label)));
        test.clickScreenButton(label);
        server.waitFor(game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            return player.isAlive() && player.blockPosition().equals(front);
        }, 200);
        test.waitFor(client -> client.gui.screen() == null && client.player.isAlive()
                && client.player.blockPosition().equals(front));
        server.runCommand("setblock 0 101 0 minecraft:air");
        test.waitFor(client -> client.level.getBlockState(WORKBENCH).isAir());
        LoggerFactory.getLogger(BetterNetherClientGameTest.class).info("Respawn statue placement, charge, respawn and removal passed");
    }
}
