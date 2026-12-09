package dev.unstablemc.unstablemc.perf;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lithium-style per-BlockState static support cache for redstone components
 * (dust, repeaters, comparators, torches) without changing Vanilla update order.
 */
public final class UnstableMCBlockStateCache {

    private static final byte UNKNOWN = 0;
    private static final byte FULL_FACE = 1;
    private static final byte NOT_FULL_FACE = 2;

    private static final Reference2ByteOpenHashMap<BlockState> TOP_FULL_FACE_CACHE = new Reference2ByteOpenHashMap<>(512);

    static {
        TOP_FULL_FACE_CACHE.defaultReturnValue(UNKNOWN);
    }

    private UnstableMCBlockStateCache() {
    }

    public static boolean isFaceFullUp(final BlockState state, final BlockGetter level, final BlockPos pos) {
        if (!UnstableMCConfig.blockStateSupportCache || state.getBlock().hasDynamicShape()) {
            return Block.isFaceFull(state.getCollisionShape(level, pos), Direction.UP);
        }
        final byte cached = TOP_FULL_FACE_CACHE.getByte(state);
        if (cached != UNKNOWN) {
            return cached == FULL_FACE;
        }
        final boolean full = Block.isFaceFull(state.getCollisionShape(level, pos), Direction.UP);
        if (TOP_FULL_FACE_CACHE.size() < 8192) {
            TOP_FULL_FACE_CACHE.put(state, full ? FULL_FACE : NOT_FULL_FACE);
        }
        return full;
    }

    public static void clear() {
        TOP_FULL_FACE_CACHE.clear();
    }
}
