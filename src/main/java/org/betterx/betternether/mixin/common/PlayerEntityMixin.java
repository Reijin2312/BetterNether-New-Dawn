package org.betterx.betternether.mixin.common;

import org.betterx.betternether.blocks.BlockStatueRespawner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ServerPlayer.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "findRespawnAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
    private static void bn_findStatueRespawnPosition(
            ServerLevel level,
            BlockPos pos,
            float orientation,
            boolean forced,
            boolean alive,
            CallbackInfoReturnable<Optional<ServerPlayer.RespawnPosAngle>> info
    ) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BlockStatueRespawner) {
            info.setReturnValue(bn_findSafeRespawnPosition(level, pos, state));
        }
    }

    @Unique
    private static Optional<ServerPlayer.RespawnPosAngle> bn_findSafeRespawnPosition(
            ServerLevel level,
            BlockPos pos,
            BlockState state
    ) {
        BlockPos basePos = state.getValue(BlockStatueRespawner.TOP) ? pos.below() : pos;
        BlockState baseState = level.getBlockState(basePos);
        if (!(baseState.getBlock() instanceof BlockStatueRespawner)) {
            return Optional.empty();
        }

        Direction facing = baseState.getValue(BlockStatueRespawner.FACING);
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
                    Vec3 spawnPos = DismountHelper.findSafeDismountLocation(
                            EntityType.PLAYER,
                            level,
                            mutable,
                            onlySafePositions
                    );
                    if (spawnPos != null) {
                        return Optional.of(ServerPlayer.RespawnPosAngle.of(spawnPos, basePos));
                    }
                }
            }
        }

        return Optional.empty();
    }
}
