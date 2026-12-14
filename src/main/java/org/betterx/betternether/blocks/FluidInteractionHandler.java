package org.betterx.betternether.blocks;

import org.betterx.betternether.BetterNether;
import org.betterx.betternether.advancements.BNCriterion;
import org.betterx.betternether.registry.NetherBlocks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = BetterNether.MOD_ID)
public final class FluidInteractionHandler {
    private FluidInteractionHandler() {}

    @SubscribeEvent
    public static void onFluidPlaceBlock(BlockEvent.FluidPlaceBlockEvent event) {
        var lava = event.getOriginalState().getFluidState();
        if (!event.getNewState().is(Blocks.OBSIDIAN) || !lava.is(FluidTags.LAVA) || !lava.isSource()) {
            return;
        }

        var below = event.getLevel().getBlockState(event.getPos().below());
        if (!below.is(Blocks.SOUL_SOIL) && !below.is(Blocks.SOUL_SAND)) {
            return;
        }

        event.setNewState(NetherBlocks.BLUE_OBSIDIAN.defaultBlockState());
        if (event.getLevel() instanceof ServerLevel level) {
            for (var player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(event.getPos()).inflate(10, 5, 10))) {
                BNCriterion.BREW_BLUE.trigger(player);
            }
        }
    }
}
