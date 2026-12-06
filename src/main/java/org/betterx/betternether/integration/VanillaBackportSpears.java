package org.betterx.betternether.integration;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import org.betterx.betternether.items.materials.BNToolMaterial;
import org.betterx.betternether.registry.NetherItems;
import org.betterx.betternether.registry.NetherEnchantments;
import net.minecraft.world.item.ItemStack;

import org.betterx.wover.common.item.api.ItemWithCustomStack;
import org.betterx.wover.enchantment.api.EnchantmentUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;

public final class VanillaBackportSpears {
    private VanillaBackportSpears() {
    }

    public static void register() {
        NetherItems.registerTool("cincinnasite_spear", new SpearItem(BNToolMaterial.CINCINNASITE,
                0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F, new Item.Properties()));
        NetherItems.registerTool("cincinnasite_spear_diamond", new SpearItem(BNToolMaterial.CINCINNASITE_DIAMOND,
                1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F, new Item.Properties()));
        NetherItems.registerTool("nether_ruby_spear", new SpearItem(BNToolMaterial.NETHER_RUBY,
                1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F, new Item.Properties()));
        NetherItems.registerTool("flaming_ruby_spear", new FirerubySpear());
    }

    private static final class FirerubySpear extends SpearItem implements ItemWithCustomStack {
        private FirerubySpear() {
            super(BNToolMaterial.FLAMING_RUBY, 1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F,
                    8.75F, 4.6F, new Item.Properties().fireResistant());
        }

        @Override
        public void setupItemStack(ItemStack stack, HolderLookup.Provider provider) {
            EnchantmentUtils.enchantInWorld(stack, NetherEnchantments.RUBY_FIRE.key(), 1, provider);
        }
    }
}
