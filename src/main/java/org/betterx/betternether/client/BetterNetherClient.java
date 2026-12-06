package org.betterx.betternether.client;

import org.betterx.bclib.integration.modmenu.ModMenu;
import org.betterx.betternether.BetterNether;
import org.betterx.betternether.config.screen.ConfigScreen;
import org.betterx.betternether.menu.NetherBrewingStandMenu;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import org.betterx.betternether.registry.EntityRenderRegistry;
import org.betterx.betternether.registry.NetherParticles;

import net.fabricmc.api.ClientModInitializer;

public class BetterNetherClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerRenderLayers();
        EntityRenderRegistry.register();
        MenuScreens.ScreenConstructor<BrewingStandMenu, BrewingStandScreen> brewingScreen = BrewingStandScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                BuiltInRegistries.MENU.getKey(NetherBrewingStandMenu.TYPE), brewingScreen);

        NetherParticles.register();
        ModMenu.addModMenuScreen(BetterNether.C.modId, ConfigScreen::new);
    }

    private void registerRenderLayers() {
        // Block render layers are resolved by the Minecraft 26.x render pipeline.
    }
}
