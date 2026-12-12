package org.betterx.betternether.gametest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.slf4j.LoggerFactory;

public final class FiguraStartupTest implements ClientModInitializer {
    private boolean passed;
    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("betterx.test.figuraStartup")) return;
        if (!FabricLoader.getInstance().isModLoaded("figura")) {
            throw new IllegalStateException("The startup regression requires Figura");
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (passed || !client.isGameLoadFinished()) return;
            if (client.screen instanceof AccessibilityOnboardingScreen) {
                client.setScreen(new TitleScreen());
            } else if (client.screen instanceof TitleScreen) {
                passed = true;
                LoggerFactory.getLogger(FiguraStartupTest.class).info("BetterNether and Figura reached the title screen");
                client.stop();
            }
        });
    }
}
