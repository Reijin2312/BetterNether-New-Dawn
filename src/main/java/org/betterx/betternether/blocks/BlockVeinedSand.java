package org.betterx.betternether.blocks;

import org.betterx.bclib.behaviours.interfaces.BehaviourSand;
import org.betterx.betternether.registry.NetherBlocks;
import org.betterx.wover.block.api.BlockTagProvider;
import org.betterx.wover.tag.api.event.context.TagBootstrapContext;
import org.betterx.wover.tag.api.predefined.CommonBlockTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;

public class BlockVeinedSand extends BlockBase implements BlockTagProvider, BehaviourSand {
    public BlockVeinedSand() {
        super(BlockBehaviour.Properties
                .ofFullCopy(Blocks.SAND)
                .mapColor(MapColor.COLOR_BROWN)
                .sound(BlockSoundSets.SAND)
                .strength(0.5F, 0.5F)
        );
        this.setDropItself(false);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            LevelReader world,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction facing,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (world.getBlockState(pos.above()).getBlock() == NetherBlocks.SOUL_VEIN)
            return state;
        else
            return Blocks.SOUL_SAND.defaultBlockState();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Blocks.SOUL_SAND);
    }

    @Override
    public void registerBlockTags(Identifier location, TagBootstrapContext<Block> context) {
        context.add(this, CommonBlockTags.SOUL_GROUND);
    }
}
