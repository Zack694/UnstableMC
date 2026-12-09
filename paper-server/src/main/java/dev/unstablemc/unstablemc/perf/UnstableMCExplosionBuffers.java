package dev.unstablemc.unstablemc.perf;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.level.ServerPlayer;

/**
 * Client-only explosion packet throttling.
 *
 * Keeps server-side explosion raycasting and entity impulse vectors 100% bit-for-bit identical
 * to Vanilla while protecting client FPS during 1,000+ TNT ticks.
 */
public final class UnstableMCExplosionBuffers {
    private static final Int2IntOpenHashMap PACKETS_SENT_THIS_TICK = new Int2IntOpenHashMap(64);
    public static final AtomicLong TOTAL_THROTTLED_CLIENT_PACKETS = new AtomicLong();

    private UnstableMCExplosionBuffers() {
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
