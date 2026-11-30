package org.betterx.betternether.blocks.materials;

import org.betterx.bclib.behaviours.BehaviourBuilders;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class Materials {
    public static final BlockBehaviour.Properties NETHER_GRASS = BehaviourBuilders.createGrass(MapColor.GRASS);
    public static final BlockBehaviour.Properties NETHER_SAPLING = BehaviourBuilders.createPlant().randomTicks()
                                                                                    .sound(BlockSoundSets.CROP)
                                                                                    .noCollision()
                                                                                    .noOcclusion();

    public static final BlockBehaviour.Properties NETHER_PLANT = BehaviourBuilders
            .createPlant()
            .sound(BlockSoundSets.CROP)
            .noOcclusion()
            .noCollision();

    public static BlockBehaviour.Properties makeNetherWood(MapColor color) {
        return BehaviourBuilders.createWood(color, false)
                                .requiresCorrectToolForDrops();
    }

    public static BlockBehaviour.Properties makeNetherGrass(MapColor color) {
        return BehaviourBuilders.createGrass(color)
                                .isValidSpawn((state, world, pos, type) -> true);
    }
}
