package org.betterx.betternether.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.betterx.betternether.BN;
import org.betterx.betternether.blockentities.BNBrewingStandBlockEntity;

public final class NetherBrewingStandMenu extends BrewingStandMenu {
    public static final MenuType<NetherBrewingStandMenu> TYPE =
            new MenuType<>(NetherBrewingStandMenu::new, FeatureFlags.DEFAULT_FLAGS);

    private NetherBrewingStandMenu(int id, Inventory inventory) {
        super(id, inventory, new ClientInventory(), new SimpleContainerData(4));
    }

    public NetherBrewingStandMenu(int id, Inventory inventory, BNBrewingStandBlockEntity stand, ContainerData data) {
        super(id, inventory, stand, data);
    }

    @Override
    public MenuType<?> getType() {
        return TYPE;
    }

    public static void register(RegisterEvent event) {
        event.register(Registries.MENU, BN.id("nether_brewing_stand"), () -> TYPE);
    }

    public static final class ClientInventory extends SimpleContainer {
        private ClientInventory() {
            super(5);
        }
    }
}
