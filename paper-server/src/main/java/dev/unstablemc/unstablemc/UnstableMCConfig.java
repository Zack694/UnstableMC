package dev.unstablemc.unstablemc;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Central configuration for UnstableMC (Paper 1.21.11 vanilla-parity fork).
 * All vanilla-parity fixes and safe optimizations default to ON.
 * Only Servux / Litematica protocol support defaults to OFF (opt-in).
 */
public final class UnstableMCConfig {

    private static final Logger LOGGER = Logger.getLogger("UnstableMC");
    private static File configFile = new File("config", "unstablemc.yml");
    private static YamlConfiguration config;
    private static volatile boolean initialized = false;

    // 1. Vanilla & War-Machine Parity (ALL ON by default)
    public static volatile boolean disableEntityActivationRange = true;
    public static volatile boolean fixMoonriseDelayedChunkUnload = true;
    public static volatile boolean unlimitedTntPerTick = true;
    public static volatile boolean preserveProjectileSaveLimits = true;
    public static volatile boolean vanillaExplosionRaycasting = true;
    public static volatile int watchdogSpikeGraceSeconds = 180;

    // 2. Lithium-Style Redstone Optimizations (ALL ON by default, 100% vanilla order)
    public static volatile boolean fastWirePowerLookup = true;
    public static volatile boolean blockStateSupportCache = true;
    public static volatile boolean smartHopperFastPath = true;
    public static volatile boolean lowAllocNeighborUpdater = true;

    // 3. RAM, CPU & Safe Async Optimizations (ALL ON by default)
    public static volatile boolean zeroAllocExplosionBuffers = true;
    public static volatile boolean airOnlyEntityMovementFastPath = true;
    public static volatile boolean dirtyFlaggedAttributeCache = true;
    public static volatile boolean lazyEntityBrainAllocation = true;
    public static volatile boolean asyncPathfinding = true;
    public static volatile int asyncPathfindingThreads = 2;
    public static volatile boolean asyncEntityTracking = true;
    public static volatile int asyncEntityTrackingThreads = 2;
    public static volatile boolean asyncMobcapCounting = true;
    public static volatile boolean clientExplosionPacketThrottling = true;
    public static volatile int clientExplosionPacketCapPerTick = 96;
    public static volatile boolean lz4RegionCompressionDefault = true;
    public static volatile boolean eventFastPaths = true;
    public static volatile boolean zeroAllocVisibilityChecks = true;
    public static volatile boolean lazyEntityEffectBuffers = true;
    public static volatile boolean zeroAllocInactiveProfiler = true;
    public static volatile boolean compactNbtInitialCapacity = true;

    // 4. Gated Servux / Litematica Protocol Support (OFF by default)
    public static volatile boolean servuxEnabled = false;
    public static volatile boolean servuxStrictNativeProtocolOnly = true;
    public static volatile boolean servuxEnableLitematicaEasyPlace = true;
    public static volatile boolean servuxEnableStructuresProtocol = true;
    public static volatile boolean servuxEnableEntityDataProtocol = true;
    public static volatile boolean servuxEnableHudMetadataProtocol = true;

    private UnstableMCConfig() {
    }

    public static synchronized void init(final File baseDir) {
        final File configDir = new File(baseDir, "config");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        configFile = new File(configDir, "unstablemc.yml");
        reload();
        initialized = true;
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static synchronized void reload() {
        if (configFile.getParentFile() != null && !configFile.getParentFile().exists()) {
            configFile.getParentFile().mkdirs();
        }

        config = YamlConfiguration.loadConfiguration(configFile);
        config.options().header(
            "UnstableMC 1.21.11 Configuration\n" +
            "All vanilla-parity fixes and safe optimizations are enabled by default.\n" +
            "Only Servux / Litematica protocol support defaults to false (opt-in).\n" +
            "Use '/unstablemc reload' to reload safe runtime settings without restarting."
        );

        setDefault("config-version", 1);

        // Vanilla parity
        disableEntityActivationRange = getBoolean("vanilla-parity.disable-entity-activation-range", true);
        fixMoonriseDelayedChunkUnload = getBoolean("vanilla-parity.fix-moonrise-delayed-chunk-unload", true);
        unlimitedTntPerTick = getBoolean("vanilla-parity.unlimited-tnt-per-tick", true);
        preserveProjectileSaveLimits = getBoolean("vanilla-parity.preserve-projectile-save-limits", true);
        vanillaExplosionRaycasting = getBoolean("vanilla-parity.vanilla-explosion-raycasting", true);
        watchdogSpikeGraceSeconds = Math.max(60, getInt("vanilla-parity.watchdog-spike-grace-seconds", 180));

        // Lithium redstone
        fastWirePowerLookup = getBoolean("lithium-redstone.fast-wire-power-lookup", true);
        blockStateSupportCache = getBoolean("lithium-redstone.blockstate-support-cache", true);
        smartHopperFastPath = getBoolean("lithium-redstone.smart-hopper-fast-path", true);
        lowAllocNeighborUpdater = getBoolean("lithium-redstone.low-alloc-neighbor-updater", true);

        // Safe performance & async
        zeroAllocExplosionBuffers = getBoolean("performance.zero-alloc-explosion-buffers", true);
        airOnlyEntityMovementFastPath = getBoolean("performance.air-only-entity-movement-fast-path", true);
        dirtyFlaggedAttributeCache = getBoolean("performance.dirty-flagged-attribute-cache", true);
        lazyEntityBrainAllocation = getBoolean("performance.lazy-entity-brain-allocation", true);
        asyncPathfinding = getBoolean("performance.async-pathfinding", true);
        asyncPathfindingThreads = clamp(getInt("performance.async-pathfinding-threads", 2), 1, 8);
        asyncEntityTracking = getBoolean("performance.async-entity-tracking", true);
        asyncEntityTrackingThreads = clamp(getInt("performance.async-entity-tracking-threads", 2), 1, 8);
        asyncMobcapCounting = getBoolean("performance.async-mobcap-counting", true);
        clientExplosionPacketThrottling = getBoolean("performance.client-explosion-packet-throttling", true);
        clientExplosionPacketCapPerTick = Math.max(8, getInt("performance.client-explosion-packet-cap-per-tick", 96));
        lz4RegionCompressionDefault = getBoolean("performance.lz4-region-compression-default", true);
        eventFastPaths = getBoolean("performance.event-fast-paths", true);
        zeroAllocVisibilityChecks = getBoolean("performance.zero-alloc-visibility-checks", true);
        lazyEntityEffectBuffers = getBoolean("performance.lazy-entity-effect-buffers", true);
        zeroAllocInactiveProfiler = getBoolean("performance.zero-alloc-inactive-profiler", true);
        compactNbtInitialCapacity = getBoolean("performance.compact-nbt-initial-capacity", true);

        // Servux / Litematica (OFF by default)
        servuxEnabled = getBoolean("servux.enabled", false);
        servuxStrictNativeProtocolOnly = getBoolean("servux.strict-native-protocol-only", true);
        servuxEnableLitematicaEasyPlace = getBoolean("servux.enable-litematica-easy-place", true);
        servuxEnableStructuresProtocol = getBoolean("servux.enable-structures-protocol", true);
        servuxEnableEntityDataProtocol = getBoolean("servux.enable-entity-data-protocol", true);
        servuxEnableHudMetadataProtocol = getBoolean("servux.enable-hud-metadata-protocol", true);

        try {
            config.save(configFile);
        } catch (final IOException ex) {
            LOGGER.log(Level.SEVERE, "Failed to save config/unstablemc.yml", ex);
        }

        dev.unstablemc.unstablemc.async.UnstableMCAsyncExecutors.ensureInitialized();
        dev.unstablemc.unstablemc.perf.UnstableMCBlockStateCache.clear();
        LOGGER.info("Loaded UnstableMC config (vanilla-parity=ON, lithium-redstone=ON, servux=" + (servuxEnabled ? "ON" : "OFF") + ")");
    }

    private static void setDefault(final String path, final Object val) {
        if (!config.contains(path)) {
            config.set(path, val);
        }
    }

    private static boolean getBoolean(final String path, final boolean def) {
        setDefault(path, def);
        return config.getBoolean(path, def);
    }

    private static int getInt(final String path, final int def) {
        setDefault(path, def);
        return config.getInt(path, def);
    }

    private static int clamp(final int value, final int min, final int max) {
        return Math.max(min, Math.min(max, value));
    }
}
