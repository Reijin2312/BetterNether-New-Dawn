package org.betterx.betternether.blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import de.ambertation.wunderlib.math.Float3;
import org.betterx.bclib.behaviours.interfaces.BehaviourMetal;
import org.betterx.betternether.BlocksHelper;
import org.betterx.betternether.registry.NetherBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;


public class BlockStatueRespawner extends BlockBaseNotFull implements BehaviourMetal {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);
    private static final VoxelShape CULL_SHAPE = Shapes.or(
            box(9, 0, 4, 13, 12, 8),
            box(5, 0, 8, 7, 6, 10),
            box(9, 0, 8, 13, 12, 122),
            box(5, 0, 6, 7, 6, 8)
    );
    private static final DustParticleOptions EFFECT = new DustParticleOptions(Float3.X_AXIS.toVector3(), 1.0F);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    private final ItemStack requiredItem;
    private final Component requiredItemCountText;
    private final Component requiredItemNameText;

    public BlockStatueRespawner() {
        super(BlockBehaviour.Properties.ofFullCopy(NetherBlocks.CINCINNASITE_BLOCK).lightLevel(state -> 15).noOcclusion());
        this.setRenderLayer(BNRenderLayer.CUTOUT);
        this.registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(TOP, false));
        this.setDropItself(false);

        Item item = BuiltInRegistries.ITEM.get(BuiltInRegistries.ITEM.getKey(Items.GLOWSTONE));
        if (item == Items.AIR)
            item = Items.GLOWSTONE;
        int count = 4;
        requiredItem = new ItemStack(item, count);
        requiredItemCountText = Component.literal(Integer.toString(count));
        requiredItemNameText = requiredItem.getHoverName();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
        stateManager.add(FACING, TOP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
        return SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return CULL_SHAPE;
    }


    @Override
    public InteractionResult useWithoutItem(
            BlockState state,
            Level world,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() == requiredItem.getItem() && stack.getCount() >= requiredItem.getCount()) {
            float y = state.getValue(TOP) ? 0.4F : 1.4F;
            if (!player.isCreative()) {
                player.getMainHandItem().shrink(requiredItem.getCount());
            }
            for (int i = 0; i < 50; i++)
                world.addParticle(EFFECT,
                        pos.getX() + world.random.nextFloat(),
                        pos.getY() + y + world.random.nextFloat() * 0.2,
                        pos.getZ() + world.random.nextFloat(), 0, 0, 0
                );
            if (!world.isClientSide) {
                player.displayClientMessage(Component.translatable("message.spawn_set", new Object[0]), true);
                BlockPos spawnPos = state.getValue(TOP) ? pos.below() : pos;
                ((ServerPlayer) player).setRespawnPosition(
                        world.dimension(),
                        spawnPos,
                        player.getYHeadRot(),
                        false,
                        false
                );
            }
            player.playSound(SoundEvents.TOTEM_USE, 0.7F, 1.0F);
            return InteractionResult.SUCCESS;
        } else if (!world.isClientSide) {
            player.displayClientMessage(
                    Component.translatable("message.spawn_help", requiredItemCountText, requiredItemNameText),
                    true
            );
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        if (state.getValue(TOP))
            return true;
        BlockState up = world.getBlockState(pos.above());
        return up.isAir() || (up.getBlock() == this && up.getValue(TOP));
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
        if (!world.isClientSide())
            BlocksHelper.setWithUpdate(world, pos.above(), state.setValue(TOP, true));
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction facing,
            BlockState neighborState,
            LevelAccessor world,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (state.getValue(TOP)) {
            return world.getBlockState(pos.below()).getBlock() == this ? state : Blocks.AIR.defaultBlockState();
        } else {
            return world.getBlockState(pos.above()).getBlock() == this ? state : Blocks.AIR.defaultBlockState();
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return BlocksHelper.rotateHorizontal(state, rotation, FACING);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return BlocksHelper.mirrorHorizontal(state, mirror, FACING);
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        if (player.isCreative() && state.getValue(TOP) && world.getBlockState(pos.below()).getBlock() == this) {
            world.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    @Override
    public Optional<ServerPlayer.RespawnPosAngle> getRespawnPosition(
            BlockState state,
            EntityType<?> type,
            LevelReader level,
            BlockPos pos,
            float orientation
    ) {
        BlockPos basePos = state.getValue(TOP) ? pos.below() : pos;
        BlockState baseState = level.getBlockState(basePos);
        if (!(baseState.getBlock() instanceof BlockStatueRespawner)) {
            return Optional.empty();
        }

        Direction facing = baseState.getValue(FACING);
        Direction right = facing.getClockWise();
        Direction left = right.getOpposite();
        Direction back = facing.getOpposite();
        int[] yOffsets = new int[]{0, -1, 1};
        int[][] xzOffsets = new int[][]{
                {facing.getStepX(), facing.getStepZ()},
                {right.getStepX(), right.getStepZ()},
                {left.getStepX(), left.getStepZ()},
                {back.getStepX(), back.getStepZ()},
                {facing.getStepX() + right.getStepX(), facing.getStepZ() + right.getStepZ()},
                {facing.getStepX() + left.getStepX(), facing.getStepZ() + left.getStepZ()},
                {back.getStepX() + right.getStepX(), back.getStepZ() + right.getStepZ()},
                {back.getStepX() + left.getStepX(), back.getStepZ() + left.getStepZ()}
        };

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (boolean onlySafePositions : new boolean[]{true, false}) {
            for (int[] xzOffset : xzOffsets) {
                for (int yOffset : yOffsets) {
                    mutable.set(basePos.getX() + xzOffset[0], basePos.getY() + yOffset, basePos.getZ() + xzOffset[1]);
                    Vec3 spawnPos = DismountHelper.findSafeDismountLocation(type, level, mutable, onlySafePositions);
                    if (spawnPos != null) {
                        return Optional.of(ServerPlayer.RespawnPosAngle.of(spawnPos, basePos));
                    }
                }
            }
        }

        return Optional.empty();
    }
}



