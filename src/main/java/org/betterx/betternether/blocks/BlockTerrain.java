package org.betterx.betternether.blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import org.betterx.bclib.api.v3.bonemeal.BonemealAPI;
import org.betterx.bclib.api.v3.bonemeal.BonemealNyliumLike;
import org.betterx.bclib.behaviours.interfaces.BehaviourStone;
import org.betterx.wover.block.api.BlockTagProvider;
import org.betterx.wover.loot.api.BlockLootProvider;
import org.betterx.wover.loot.api.LootLookupProvider;
import org.betterx.wover.tag.api.event.context.TagBootstrapContext;
import org.betterx.wover.tag.api.predefined.CommonBlockTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;


import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockTerrain extends BlockBase implements BlockTagProvider, BonemealNyliumLike, BehaviourStone, BlockLootProvider {
    protected BonemealAPI.FeatureProvider vegetationFeature;
    public static final ResourceKey<BlockSoundSet> TERRAIN_SOUND = ResourceKey.create(
            Registries.BLOCK_SOUND_SET,
            Identifier.fromNamespaceAndPath("betternether", "terrain")
    );

    public BlockTerrain() {
        this(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERRACK).sound(TERRAIN_SOUND).requiresCorrectToolForDrops());
    }

    public BlockTerrain(BlockBehaviour.Properties properties) {
        super(properties);
        this.setDropItself(false);
    }

    public void setVegetationFeature(BonemealAPI.FeatureProvider vegetationFeature) {
        this.vegetationFeature = vegetationFeature;
    }

    @Override
    public boolean isValidBonemealTarget(
            LevelReader blockGetter,
            BlockPos blockPos,
            BlockState blockState,
            BonemealSource source
    ) {
        return vegetationFeature != null && BonemealNyliumLike.super.isValidBonemealTarget(
                blockGetter,
                blockPos,
                blockState,
                source
        );
    }

    @Override
    public Block getHostBlock() {
        return this;
    }

    @Override
    public @Nullable Holder<Feature> getCoverFeature() {
        return vegetationFeature.getFeature();
    }

    @Override
    public @Nullable LootTable.Builder registerBlockLoot(
            @NotNull Identifier location,
            @NotNull LootLookupProvider provider,
            @NotNull ResourceKey<LootTable> tableKey
    ) {
        return provider.dropWithSilkTouch(this, Blocks.NETHERRACK, ContextIntProviders.exactly(1));
    }

    @Override
    public void registerBlockTags(Identifier location, TagBootstrapContext<Block> context) {
        context.add(this, CommonBlockTags.NETHERRACK, CommonBlockTags.NETHER_STONES, CommonBlockTags.NETHER_TERRAIN);
    }
}
