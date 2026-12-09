package dev.unstablemc.unstablemc.perf;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lithium-style zero-allocation redstone wire signal lookup.
 *
 * Produces bit-for-bit identical signal strength and Vanilla evaluation order while eliminating
 * the 9-13 BlockPos heap allocations, Direction.Plane iterator allocation, duplicate
 * sideState.isRedstoneConductor(...) checks, and up to 4x redundant above-block conductivity
 * lookups performed by Vanilla RedstoneWireEvaluator#getIncomingWireSignal.
 */
public final class UnstableMCRedstoneFastPath {
    private static final Direction[] HORIZONTAL_DIRS = {
        Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };

    private UnstableMCRedstoneFastPath() {
    }

    public static int calculateTargetStrength(final RedStoneWireBlock wireBlock, final Level level, final BlockPos pos) {
        final int blockSignal = wireBlock.getBlockSignal(level, pos);
        return blockSignal == 15 ? 15 : Math.max(blockSignal, getIncomingWireSignal(wireBlock, level, pos));
    }

    public static int getIncomingWireSignal(final RedStoneWireBlock wireBlock, final Level level, final BlockPos pos) {
        final int px = pos.getX();
        final int py = pos.getY();
        final int pz = pos.getZ();
        final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        int maxPower = 0;
        // -1 = unchecked, 0 = not conductor (can transmit up), 1 = conductor (blocks up)
        int aboveConductor = -1;

        for (final Direction direction : HORIZONTAL_DIRS) {
            final int sx = px + direction.getStepX();
            final int sz = pz + direction.getStepZ();
            mutablePos.set(sx, py, sz);

            final BlockState sideState = level.getBlockState(mutablePos);
            if (sideState.is(wireBlock)) {
                final int power = sideState.getValue(RedStoneWireBlock.POWER);
                if (power > maxPower) {
                    maxPower = power;
                }
            }

            if (sideState.isRedstoneConductor(level, mutablePos)) {
                if (aboveConductor < 0) {
                    mutablePos.set(px, py + 1, pz);
                    aboveConductor = level.getBlockState(mutablePos).isRedstoneConductor(level, mutablePos) ? 1 : 0;
                }
                if (aboveConductor == 0) {
                    mutablePos.set(sx, py + 1, sz);
                    final BlockState sideAbove = level.getBlockState(mutablePos);
                    if (sideAbove.is(wireBlock)) {
                        final int power = sideAbove.getValue(RedStoneWireBlock.POWER);
                        if (power > maxPower) {
                            maxPower = power;
                        }
                    }
                }
            } else {
                mutablePos.set(sx, py - 1, sz);
                final BlockState sideBelow = level.getBlockState(mutablePos);
                if (sideBelow.is(wireBlock)) {
                    final int power = sideBelow.getValue(RedStoneWireBlock.POWER);
                    if (power > maxPower) {
                        maxPower = power;
                    }
                }
            }
        }

        return Math.max(0, maxPower - 1);
    }
}
