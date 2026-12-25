package dev.unstablemc.unstablemc;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * UnstableMC configuration (`config/unstablemc.yml`).
 *
 * Every option listed here is directly wired into active server execution paths.
 * Core Vanilla-parity fixes and safe zero-alloc optimizations are enabled by default;
 * high-velocity anti-rubberband, LeavesMC-style optional vanilla restorations, and
 * Servux / Litematica protocol support default to false (opt-in).
 */
public final class UnstableMCConfig {

    private static final Logger LOGGER = Logger.getLogger("UnstableMC");
    private static File configFile;
    private static YamlConfiguration config;
    private static volatile boolean initialized = false;

    // 1. Vanilla Parity & High-Yield Engine (ALL ON by default)
    public static volatile boolean disableEntityActivationRange = true;
    public static volatile boolean fixMoonriseDelayedChunkUnload = true;
    public static volatile boolean unlimitedTntPerTick = true;
    public static volatile int watchdogSpikeGraceSeconds = 180;

    // 2. Lithium-Style Redstone & Hopper Optimizations (ALL ON by default, 100% vanilla order)
    public static volatile boolean fastWirePowerLookup = true;
    public static volatile boolean smartHopperFastPath = true;

    // 3. RAM, GC & CPU Hot-Path Optimizations (ALL ON by default, zero-fake)
    public static volatile boolean zeroAllocFluidPushChecks = true;
    public static volatile boolean compactEntityMovementBuffers = true;
    public static volatile boolean clientExplosionPacketThrottling = true;
    public static volatile int clientExplosionPacketCapPerTick = 96;
    public static volatile boolean eventFastPaths = true;
    public static volatile boolean zeroAllocVisibilityChecks = true;
    public static volatile boolean lazyEntityEffectBuffers = true;
    public static volatile boolean zeroAllocInactiveProfiler = true;
    public static volatile boolean compactNbtInitialCapacity = true;

    // 4. High-Velocity / Hard-Knockback Movement Anti-Rubberband (OFF by default)
    public static volatile boolean disableVanillaRubberband = false;

    // 5. LeavesMC-Style Optional Vanilla Restorations (ALL OFF by default)
    public static volatile boolean allowHopperChunkLoading = false;
    public static volatile boolean allowVoidTrading = false;
    public static volatile boolean legacyRailStateUpdates = false;
    public static volatile boolean allowEntityAabbDesync = false;
    public static volatile boolean vanillaBoatWaterSetPos = false;
    public static volatile boolean allowInvulnerableEndCrystals = false;
    public static volatile boolean allowBeaconSecondaryExploit = false;
    public static volatile boolean instantBlockUpdaterReintroduced = false;

    // 6. Gated Servux / Litematica Protocol Support (OFF by default)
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
            "Core vanilla-parity fixes and safe optimizations are enabled by default.\n" +
            "High-velocity anti-rubberband (movement.*), LeavesMC-style vanilla restorations (vanilla-restorations.*),\n" +
            "and Servux / Litematica protocol support (servux.enabled) default to false (opt-in).\n" +
            "Use '/unstablemc reload' to reload live or '/unstablemc apply-parity' to update existing Paper/Spigot configs."
        );

        setDefault("config-version", 3);
        config.set("config-version", 3);

        // Vanilla parity
        disableEntityActivationRange = getBoolean("vanilla-parity.disable-entity-activation-range", true);
        fixMoonriseDelayedChunkUnload = getBoolean("vanilla-parity.fix-moonrise-delayed-chunk-unload", true);
        unlimitedTntPerTick = getBoolean("vanilla-parity.unlimited-tnt-per-tick", true);
        watchdogSpikeGraceSeconds = Math.max(60, getInt("vanilla-parity.watchdog-spike-grace-seconds", 180));

        // Lithium-style redstone & hoppers
        fastWirePowerLookup = getBoolean("lithium-redstone.fast-wire-power-lookup", true);
        smartHopperFastPath = getBoolean("lithium-redstone.smart-hopper-fast-path", true);

        // Safe performance & allocation reduction
        zeroAllocFluidPushChecks = getBoolean("performance.zero-alloc-fluid-push-checks", true);
        compactEntityMovementBuffers = getBoolean("performance.compact-entity-movement-buffers", true);
        clientExplosionPacketThrottling = getBoolean("performance.client-explosion-packet-throttling", true);
        clientExplosionPacketCapPerTick = Math.max(8, getInt("performance.client-explosion-packet-cap-per-tick", 96));
        eventFastPaths = getBoolean("performance.event-fast-paths", true);
        zeroAllocVisibilityChecks = getBoolean("performance.zero-alloc-visibility-checks", true);
        lazyEntityEffectBuffers = getBoolean("performance.lazy-entity-effect-buffers", true);
        zeroAllocInactiveProfiler = getBoolean("performance.zero-alloc-inactive-profiler", true);
        compactNbtInitialCapacity = getBoolean("performance.compact-nbt-initial-capacity", true);

        // High-velocity / hard-knockback anti-rubberband (OFF by default)
        disableVanillaRubberband = getBoolean("movement.disable-vanilla-rubberband", false);

        // LeavesMC-style optional vanilla restorations (ALL OFF by default)
        allowHopperChunkLoading = getBoolean("vanilla-restorations.allow-hopper-chunk-loading", false);
        allowVoidTrading = getBoolean("vanilla-restorations.allow-void-trading", false);
        legacyRailStateUpdates = getBoolean("vanilla-restorations.legacy-rail-state-updates", false);
        allowEntityAabbDesync = getBoolean("vanilla-restorations.allow-entity-aabb-desync", false);
        vanillaBoatWaterSetPos = getBoolean("vanilla-restorations.vanilla-boat-water-setpos", false);
        allowInvulnerableEndCrystals = getBoolean("vanilla-restorations.allow-invulnerable-end-crystals", false);
        allowBeaconSecondaryExploit = getBoolean("vanilla-restorations.allow-beacon-secondary-exploit", false);
        instantBlockUpdaterReintroduced = getBoolean("vanilla-restorations.instant-block-updater-reintroduced", false);

        // Servux / Litematica (OFF by default)
        servuxEnabled = getBoolean("servux.enabled", false);
        servuxStrictNativeProtocolOnly = getBoolean("servux.strict-native-protocol-only", true);
        servuxEnableLitematicaEasyPlace = getBoolean("servux.enable-litematica-easy-place", true);
        servuxEnableStructuresProtocol = getBoolean("servux.enable-structures-protocol", true);
        servuxEnableEntityDataProtocol = getBoolean("servux.enable-entity-data-protocol", true);
        servuxEnableHudMetadataProtocol = getBoolean("servux.enable-hud-metadata-protocol", true);

        // Prune deprecated unused keys from prior builds
        removeLegacyKey("vanilla-parity.preserve-projectile-save-limits");
        removeLegacyKey("vanilla-parity.vanilla-explosion-raycasting");
        removeLegacyKey("lithium-redstone.blockstate-support-cache");
        removeLegacyKey("lithium-redstone.low-alloc-neighbor-updater");
        removeLegacyKey("performance.zero-alloc-explosion-buffers");
        removeLegacyKey("performance.air-only-entity-movement-fast-path");
        removeLegacyKey("performance.dirty-flagged-attribute-cache");
        removeLegacyKey("performance.lazy-entity-brain-allocation");
        removeLegacyKey("performance.async-pathfinding");
        removeLegacyKey("performance.async-pathfinding-threads");
        removeLegacyKey("performance.async-entity-tracking");
        removeLegacyKey("performance.async-entity-tracking-threads");
        removeLegacyKey("performance.async-mobcap-counting");
        removeLegacyKey("performance.lz4-region-compression-default");

        save();

        LOGGER.info("Loaded UnstableMC config (vanilla-parity=ON, fast-wire=" + fastWirePowerLookup
            + ", zero-alloc-fluids=" + zeroAllocFluidPushChecks
            + ", hopper-fastpath=" + smartHopperFastPath
            + ", anti-rubberband=" + (disableVanillaRubberband ? "ON" : "OFF")
            + ", restorations=" + getActiveRestorationCount() + "/8"
            + ", servux=" + (servuxEnabled ? "ON" : "OFF") + ")");
    }

    public static int getActiveRestorationCount() {
        int count = 0;
        if (allowHopperChunkLoading) count++;
        if (allowVoidTrading) count++;
        if (legacyRailStateUpdates) count++;
        if (allowEntityAabbDesync) count++;
        if (vanillaBoatWaterSetPos) count++;
        if (allowInvulnerableEndCrystals) count++;
        if (allowBeaconSecondaryExploit) count++;
        if (instantBlockUpdaterReintroduced) count++;
        return count;
    }

    public static synchronized int applyVanillaParityDefaultsAndSave() {
        int changed = 0;
        if (!disableEntityActivationRange || !config.getBoolean("vanilla-parity.disable-entity-activation-range", false)) {
            disableEntityActivationRange = true;
            config.set("vanilla-parity.disable-entity-activation-range", true);
            changed++;
        }
        if (!fixMoonriseDelayedChunkUnload || !config.getBoolean("vanilla-parity.fix-moonrise-delayed-chunk-unload", false)) {
            fixMoonriseDelayedChunkUnload = true;
            config.set("vanilla-parity.fix-moonrise-delayed-chunk-unload", true);
            changed++;
        }
        if (!unlimitedTntPerTick || !config.getBoolean("vanilla-parity.unlimited-tnt-per-tick", false)) {
            unlimitedTntPerTick = true;
            config.set("vanilla-parity.unlimited-tnt-per-tick", true);
            changed++;
        }
        if (changed > 0) {
            save();
        }
        return changed;
    }

    private static void save() {
        if (configFile == null || config == null) {
            return;
        }
        try {
            config.save(configFile);
        } catch (final IOException ex) {
            LOGGER.log(Level.SEVERE, "Failed to save config/unstablemc.yml", ex);
        }
    }

    private static void removeLegacyKey(final String path) {
        if (config.contains(path)) {
            config.set(path, null);
        }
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
}
