package dev.unstablemc.unstablemc.protocol;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Strictly opt-in, native-protocol-gated Servux & Litematica EasyPlace v3 bridge.
 *
 * Design guarantees:
 * 1. Disabled by default (servux.enabled: false in config/unstablemc.yml).
 * 2. Only responds to players whose client explicitly registered a servux:* channel.
 * 3. When strictNativeProtocolOnly is enabled, checks ViaVersion via reflection and refuses
 *    to emit Servux packets to cross-version clients so ViaVersion never kicks them.
 * 4. Never injects fake players or alters Bukkit login events (AuthMe/GrimAC/Vulcan safe).
 */
public final class UnstableMCServuxBridge {

    private static final Logger LOGGER = Logger.getLogger("UnstableMC-Servux");
    private static final String SERVUX_PREFIX = "servux:";
    public static final String CHANNEL_LITEMATICS = "servux:litematics";
    public static final String CHANNEL_STRUCTURES = "servux:structures";
    public static final String CHANNEL_ENTITY_DATA = "servux:entity_data";
    public static final String CHANNEL_HUD_METADATA = "servux:hud_metadata";

    private static final ConcurrentHashMap<UUID, Set<String>> REGISTERED_CHANNELS = new ConcurrentHashMap<>();
    private static volatile boolean viaLookupAttempted = false;
    private static volatile Method viaGetApiMethod;
    private static volatile Method viaGetPlayerVersionMethod;

    private UnstableMCServuxBridge() {
    }

    public static void onChannelRegister(final ServerPlayer player, final String channel) {
        if (!UnstableMCConfig.servuxEnabled || channel == null || !channel.startsWith(SERVUX_PREFIX)) {
            return;
        }
        if (!isChannelAllowedByConfig(channel) || !isNativeProtocolSafe(player)) {
            return;
        }
        REGISTERED_CHANNELS.computeIfAbsent(player.getUUID(), ignored -> ConcurrentHashMap.newKeySet()).add(channel);
        sendMetadataResponse(player, channel);
    }

    public static void onChannelUnregister(final ServerPlayer player, final String channel) {
        if (channel == null || !channel.startsWith(SERVUX_PREFIX)) {
            return;
        }
        final Set<String> set = REGISTERED_CHANNELS.get(player.getUUID());
        if (set != null) {
            set.remove(channel);
            if (set.isEmpty()) {
                REGISTERED_CHANNELS.remove(player.getUUID());
            }
        }
    }

    public static void onPlayerQuit(final UUID uuid) {
        REGISTERED_CHANNELS.remove(uuid);
    }

    public static boolean handleIncomingPayload(final ServerPlayer player, final Identifier channelId, final byte[] payload) {
        if (!UnstableMCConfig.servuxEnabled) {
            return false;
        }
        final String channel = channelId.toString();
        if (!channel.startsWith(SERVUX_PREFIX)) {
            return false;
        }
        if (!isChannelAllowedByConfig(channel) || !isNativeProtocolSafe(player)) {
            return false;
        }
        REGISTERED_CHANNELS.computeIfAbsent(player.getUUID(), ignored -> ConcurrentHashMap.newKeySet()).add(channel);
        sendMetadataResponse(player, channel);
        return true;
    }

    public static int getActiveServuxClientCount() {
        return REGISTERED_CHANNELS.size();
    }

    private static boolean isChannelAllowedByConfig(final String channel) {
        return switch (channel) {
            case CHANNEL_LITEMATICS -> UnstableMCConfig.servuxEnableLitematicaEasyPlace;
            case CHANNEL_STRUCTURES -> UnstableMCConfig.servuxEnableStructuresProtocol;
            case CHANNEL_ENTITY_DATA -> UnstableMCConfig.servuxEnableEntityDataProtocol;
            case CHANNEL_HUD_METADATA -> UnstableMCConfig.servuxEnableHudMetadataProtocol;
            default -> false;
        };
    }

    private static boolean isNativeProtocolSafe(final ServerPlayer player) {
        if (!UnstableMCConfig.servuxStrictNativeProtocolOnly) {
            return true;
        }
        final int serverProtocol = SharedConstants.getProtocolVersion();
        final int viaProtocol = queryViaVersionProtocol(player.getUUID());
        return viaProtocol < 0 || viaProtocol == serverProtocol;
    }

    private static int queryViaVersionProtocol(final UUID uuid) {
        if (!viaLookupAttempted) {
            viaLookupAttempted = true;
            try {
                final Class<?> viaClass = Class.forName("com.viaversion.viaversion.api.Via");
                viaGetApiMethod = viaClass.getMethod("getAPI");
                final Object api = viaGetApiMethod.invoke(null);
                if (api != null) {
                    viaGetPlayerVersionMethod = api.getClass().getMethod("getPlayerVersion", UUID.class);
                }
            } catch (final Throwable ignored) {
                viaGetApiMethod = null;
                viaGetPlayerVersionMethod = null;
            }
        }
        if (viaGetApiMethod == null || viaGetPlayerVersionMethod == null) {
            return -1;
        }
        try {
            final Object api = viaGetApiMethod.invoke(null);
            if (api == null) {
                return -1;
            }
            final Object result = viaGetPlayerVersionMethod.invoke(api, uuid);
            return result instanceof Integer i ? i : -1;
        } catch (final Throwable ignored) {
            return -1;
        }
    }

    private static void sendMetadataResponse(final ServerPlayer player, final String channel) {
        try {
            final CompoundTag meta = new CompoundTag();
            meta.putString("name", "UnstableMC-Servux");
            meta.putString("id", channel);
            meta.putString("servux", "unstablemc-1.21.11");
            meta.putInt("version", 2);
            if (CHANNEL_LITEMATICS.equals(channel)) {
                meta.putBoolean("easyPlaceProtocolV3", UnstableMCConfig.servuxEnableLitematicaEasyPlace);
            }

            final FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            buf.writeVarInt(1); // Servux metadata packet ID
            buf.writeNbt(meta);
            final byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            buf.release();

            final Identifier id = Identifier.parse(channel);
            player.connection.send(new ClientboundCustomPayloadPacket(new DiscardedPayload(id, bytes)));
        } catch (final Throwable ex) {
            LOGGER.log(Level.FINE, "Skipped Servux metadata packet for " + player.getScoreboardName(), ex);
        }
    }
}
