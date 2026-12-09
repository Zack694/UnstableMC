package dev.unstablemc.unstablemc.perf;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/**
 * Reusable primitive raycast buffers and client-only explosion packet throttling.
 *
 * Keeps server-side explosion raycasting and entity impulse vectors 100% bit-for-bit identical
 * to Vanilla while reducing GC allocation churn and protecting client FPS during 1,000+ TNT ticks.
 */
public final class UnstableMCExplosionBuffers {

    private static final ThreadLocal<LongOpenHashSet> PACKED_BLOCK_SET =
        ThreadLocal.withInitial(() -> new LongOpenHashSet(256));

    private static final ThreadLocal<BlockPos.MutableBlockPos> MUTABLE_POS =
        ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private static final Int2IntOpenHashMap PACKETS_SENT_THIS_TICK = new Int2IntOpenHashMap(64);
    public static final AtomicLong TOTAL_THROTTLED_CLIENT_PACKETS = new AtomicLong();

    private UnstableMCExplosionBuffers() {
    }

    public static LongOpenHashSet acquirePackedBlockSet() {
        final LongOpenHashSet set = PACKED_BLOCK_SET.get();
        set.clear();
        return set;
    }

    public static BlockPos.MutableBlockPos acquireMutablePos() {
        return MUTABLE_POS.get();
    }

    public static void onTickStart() {
        if (!PACKETS_SENT_THIS_TICK.isEmpty()) {
            PACKETS_SENT_THIS_TICK.clear();
        }
    }

    /**
     * Client-only explosion packet cap.
     * Always permits packets carrying player knockback so movement/physics stay 100% Vanilla.
     */
    public static boolean shouldSendExplosionPacket(final ServerPlayer player, final boolean hasPlayerKnockback) {
        if (hasPlayerKnockback || !UnstableMCConfig.clientExplosionPacketThrottling) {
            return true;
        }
        final int cap = UnstableMCConfig.clientExplosionPacketCapPerTick;
        final int entityId = player.getId();
        final int count = PACKETS_SENT_THIS_TICK.addTo(entityId, 1);
        if (count >= cap) {
            TOTAL_THROTTLED_CLIENT_PACKETS.incrementAndGet();
            return false;
        }
        return true;
    }
}
