package dev.unstablemc.unstablemc.command;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import dev.unstablemc.unstablemc.perf.UnstableMCEventFastPath;
import dev.unstablemc.unstablemc.perf.UnstableMCExplosionBuffers;
import dev.unstablemc.unstablemc.protocol.UnstableMCServuxBridge;
import io.papermc.paper.configuration.ConfigurationLoaders;
import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.configuration.WorldConfiguration;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.spigotmc.SpigotConfig;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public final class UnstableMCCommand extends Command {

    private static final String[] SAVE_LIMIT_ENTITIES = {
        "ender_pearl", "arrow", "snowball", "fireball", "small_fireball", "experience_orb"
    };

    public UnstableMCCommand(final String name) {
        super(name);
        this.description = "UnstableMC server diagnostics, vanilla parity auditor/applier, and config reload";
        this.usageMessage = "/unstablemc <status|parity|apply-parity|reload>";
        this.setPermission("unstablemc.command.admin");
    }

    @Override
    public boolean execute(final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(Component.text("UnstableMC 1.21.11 — usage: /unstablemc <status|parity|apply-parity|reload>", NamedTextColor.LIGHT_PURPLE));
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "status" -> handleStatus(sender);
            case "parity" -> handleParity(sender);
            case "apply-parity" -> handleApplyParity(sender);
            case "reload" -> handleReload(sender);
            default -> sender.sendMessage(Component.text("Unknown subcommand. Use: /unstablemc <status|parity|apply-parity|reload>", NamedTextColor.RED));
        }
        return true;
    }

    private static void handleStatus(final CommandSender sender) {
        final MinecraftServer server = MinecraftServer.getServer();
        final double[] tps = server.getTPS();
        final double mspt = server.getAverageTickTimeNanos() / 1_000_000.0;

        int tntCount = 0;
        int arrowCount = 0;
        int witherSkullCount = 0;
        int pearlCount = 0;
        int itemCount = 0;
        int livingCount = 0;
        int totalEntities = 0;

        for (final ServerLevel level : server.getAllLevels()) {
            for (final Entity entity : level.getAllEntities()) {
                totalEntities++;
                if (entity instanceof PrimedTnt) {
                    tntCount++;
                } else if (entity instanceof AbstractArrow) {
                    arrowCount++;
                } else if (entity instanceof WitherSkull) {
                    witherSkullCount++;
                } else if (entity instanceof ThrownEnderpearl) {
                    pearlCount++;
                } else if (entity instanceof ItemEntity) {
                    itemCount++;
                } else if (entity instanceof LivingEntity) {
                    livingCount++;
                }
            }
        }

        final Runtime rt = Runtime.getRuntime();
        final long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        final long maxMb = rt.maxMemory() / (1024L * 1024L);

        sender.sendMessage(Component.text("=== UnstableMC 1.21.11 Status ===", NamedTextColor.LIGHT_PURPLE));
        sender.sendMessage(Component.text(String.format(
            Locale.ROOT,
            "TPS (1m/5m/15m): %.2f / %.2f / %.2f | Avg MSPT: %.2f ms",
            tps[0], tps[1], tps[2], mspt
        ), NamedTextColor.GREEN));
        sender.sendMessage(Component.text(
            "Entities (" + totalEntities + "): TNT=" + tntCount
                + " Arrows=" + arrowCount
                + " WitherSkulls=" + witherSkullCount
                + " Pearls=" + pearlCount
                + " Items=" + itemCount
                + " Living=" + livingCount,
            NamedTextColor.AQUA
        ));
        sender.sendMessage(Component.text(
            "Heap: " + usedMb + " MB / " + maxMb + " MB"
                + " | Throttled Blast Packets: " + UnstableMCExplosionBuffers.TOTAL_THROTTLED_CLIENT_PACKETS.get(),
            NamedTextColor.YELLOW
        ));
        sender.sendMessage(Component.text(
            "Events: " + UnstableMCEventFastPath.getBypassedEventCount() + "/" + UnstableMCEventFastPath.TOTAL_TRACKED_EVENTS + " zero-alloc"
                + " | Wire: " + onOff(UnstableMCConfig.fastWirePowerLookup)
                + " | Fluids: " + onOff(UnstableMCConfig.zeroAllocFluidPushChecks)
                + " | Hopper: " + onOff(UnstableMCConfig.smartHopperFastPath),
            NamedTextColor.GRAY
        ));
        sender.sendMessage(Component.text(
            "Anti-rubberband: " + onOff(UnstableMCConfig.disableVanillaRubberband)
                + " | Restorations: " + UnstableMCConfig.getActiveRestorationCount() + "/8"
                + " | Servux: " + (UnstableMCConfig.servuxEnabled ? "ON (" + UnstableMCServuxBridge.getActiveServuxClientCount() + " clients)" : "OFF"),
            NamedTextColor.GRAY
        ));
    }

    private static void handleParity(final CommandSender sender) {
        final GlobalConfiguration global = GlobalConfiguration.get();
        final List<String> warnings = new ArrayList<>();

        if (!global.unsupportedSettings.allowPistonDuplication) {
            warnings.add("paper-global.yml: allow-piston-duplication=false (breaks TNT dupers / OSC / World Eaters)");
        }
        if (!global.unsupportedSettings.allowHeadlessPistons) {
            warnings.add("paper-global.yml: allow-headless-pistons=false (breaks bedrock breakers)");
        }
        if (!global.unsupportedSettings.allowPermanentBlockBreakExploits) {
            warnings.add("paper-global.yml: allow-permanent-block-break-exploits=false");
        }
        if (!global.unsupportedSettings.allowUnsafeEndPortalTeleportation) {
            warnings.add("paper-global.yml: allow-unsafe-end-portal-teleportation=false (breaks sand/gravity dupers)");
        }
        if (!global.unsupportedSettings.skipTripwireHookPlacementValidation) {
            warnings.add("paper-global.yml: skip-tripwire-hook-placement-validation=false");
        }
        if (global.unsupportedSettings.compressionFormat != GlobalConfiguration.UnsupportedSettings.CompressionFormat.LZ4) {
            warnings.add("paper-global.yml: compression-format=" + global.unsupportedSettings.compressionFormat + " (recommended LZ4)");
        }
        if (!UnstableMCConfig.disableEntityActivationRange) {
            warnings.add("unstablemc.yml: disable-entity-activation-range=false (may freeze Mob/Wither/Arrow cannons)");
        }
        if (!UnstableMCConfig.fixMoonriseDelayedChunkUnload) {
            warnings.add("unstablemc.yml: fix-moonrise-delayed-chunk-unload=false (breaks pearl stasis chambers)");
        }
        if (!UnstableMCConfig.unlimitedTntPerTick) {
            warnings.add("unstablemc.yml: unlimited-tnt-per-tick=false (caps TNT per tick)");
        }

        for (final ServerLevel level : MinecraftServer.getServer().getAllLevels()) {
            final String worldName = level.serverLevelData.getLevelName();
            final WorldConfiguration wc = level.paperConfig();
            if (wc.misc.redstoneImplementation != WorldConfiguration.Misc.RedstoneImplementation.VANILLA) {
                warnings.add(worldName + ": redstone-implementation=" + wc.misc.redstoneImplementation + " (expected VANILLA)");
            }
            if (wc.environment.optimizeExplosions) {
                warnings.add(worldName + ": optimize-explosions=true (expected false for OSC/Wither cannons)");
            }
            if (wc.chunks.delayChunkUnloadsBy.ticks() > 0) {
                warnings.add(worldName + ": delay-chunk-unloads-by=" + wc.chunks.delayChunkUnloadsBy.ticks() + " ticks (expected 0s)");
            }
            if (wc.entities.spawning.perPlayerMobSpawns) {
                warnings.add(worldName + ": per-player-mob-spawns=true (expected false for vanilla mobcap/mob switches)");
            }
            if (wc.collisions.maxEntityCollisions < 100000) {
                warnings.add(worldName + ": max-entity-collisions=" + wc.collisions.maxEntityCollisions + " (expected 2147483647)");
            }
            if (!wc.tickRates.sensor.isEmpty()) {
                warnings.add(worldName + ": tick-rates.sensor is non-empty (throttles villager sensors)");
            }
            final int pearlSaveLimit = wc.chunks.entityPerChunkSaveLimit.getOrDefault(EntityType.ENDER_PEARL, -1);
            if (pearlSaveLimit != -1) {
                warnings.add(worldName + ": entity-per-chunk-save-limit.ender_pearl=" + pearlSaveLimit + " (expected -1)");
            }
            if (!UnstableMCConfig.unlimitedTntPerTick && level.spigotConfig.maxTntTicksPerTick > 0 && level.spigotConfig.maxTntTicksPerTick < 10000) {
                warnings.add(worldName + ": spigot max-tnt-per-tick=" + level.spigotConfig.maxTntTicksPerTick);
            }
        }

        sender.sendMessage(Component.text("=== UnstableMC Vanilla Parity Audit ===", NamedTextColor.LIGHT_PURPLE));
        if (warnings.isEmpty()) {
            sender.sendMessage(Component.text(
                "PASS — Full Vanilla parity active across all loaded worlds (OSC MK5/MK6+, OAC, Wither Cannon, Mob Cannons ready).",
                NamedTextColor.GREEN
            ));
        } else {
            for (final String warn : warnings) {
                sender.sendMessage(Component.text("WARN: " + warn, NamedTextColor.RED));
            }
            sender.sendMessage(Component.text(
                "Tip: Run '/unstablemc apply-parity' to apply all Vanilla parity fixes automatically and reload.",
                NamedTextColor.YELLOW
            ));
        }
    }

    private static void handleApplyParity(final CommandSender sender) {
        final MinecraftServer server = MinecraftServer.getServer();
        final List<String> applied = new ArrayList<>();

        try {
            final int unstableChanges = UnstableMCConfig.applyVanillaParityDefaultsAndSave();
            if (unstableChanges > 0) {
                applied.add("config/unstablemc.yml (" + unstableChanges + " parity toggle(s) enabled)");
            }

            final Path configDir = ((File) server.options.valueOf("paper-settings-directory")).toPath();
            final Path paperGlobalPath = configDir.resolve("paper-global.yml");
            if (Files.exists(paperGlobalPath)) {
                final YamlConfigurationLoader loader = ConfigurationLoaders.naturallySorted().path(paperGlobalPath).build();
                final CommentedConfigurationNode root = loader.load();
                int changed = 0;
                changed += setBoolIfDiff(root, true, "unsupported-settings", "allow-piston-duplication");
                changed += setBoolIfDiff(root, true, "unsupported-settings", "allow-headless-pistons");
                changed += setBoolIfDiff(root, true, "unsupported-settings", "allow-permanent-block-break-exploits");
                changed += setBoolIfDiff(root, true, "unsupported-settings", "allow-unsafe-end-portal-teleportation");
                changed += setBoolIfDiff(root, true, "unsupported-settings", "skip-tripwire-hook-placement-validation");
                changed += setStringIfDiff(root, "LZ4", "unsupported-settings", "compression-format");
                if (changed > 0) {
                    loader.save(root);
                    applied.add("config/paper-global.yml (" + changed + " setting(s) updated)");
                }
            }

            final Path paperWorldDefaultsPath = configDir.resolve("paper-world-defaults.yml");
            if (Files.exists(paperWorldDefaultsPath)) {
                final YamlConfigurationLoader loader = ConfigurationLoaders.naturallySorted().path(paperWorldDefaultsPath).build();
                final CommentedConfigurationNode root = loader.load();
                final int changed = applyWorldDefaultsParityNodes(root, false);
                if (changed > 0) {
                    loader.save(root);
                    applied.add("config/paper-world-defaults.yml (" + changed + " setting(s) updated)");
                }
            }

            for (final ServerLevel level : server.getAllLevels()) {
                final Path worldConfigPath = level.levelStorageAccess.levelDirectory.path().resolve("paper-world.yml");
                if (Files.exists(worldConfigPath)) {
                    final YamlConfigurationLoader loader = ConfigurationLoaders.naturallySorted().path(worldConfigPath).build();
                    final CommentedConfigurationNode root = loader.load();
                    final int changed = applyWorldDefaultsParityNodes(root, true);
                    if (changed > 0) {
                        loader.save(root);
                        applied.add(level.serverLevelData.getLevelName() + "/paper-world.yml (" + changed + " override(s) fixed)");
                    }
                }
            }

            final File spigotFile = (File) server.options.valueOf("spigot-settings");
            int spigotChanges = 0;
            if (SpigotConfig.config != null) {
                if (SpigotConfig.config.getInt("world-settings.default.max-tnt-per-tick", 100) != 0) {
                    SpigotConfig.config.set("world-settings.default.max-tnt-per-tick", 0);
                    spigotChanges++;
                }
                final ConfigurationSection ws = SpigotConfig.config.getConfigurationSection("world-settings");
                if (ws != null) {
                    for (final String key : ws.getKeys(false)) {
                        if ("default".equals(key)) {
                            continue;
                        }
                        final String path = "world-settings." + key + ".max-tnt-per-tick";
                        if (SpigotConfig.config.contains(path) && SpigotConfig.config.getInt(path, 0) > 0) {
                            SpigotConfig.config.set(path, 0);
                            spigotChanges++;
                        }
                    }
                }
                if (spigotChanges > 0 && spigotFile != null) {
                    SpigotConfig.config.save(spigotFile);
                    applied.add(spigotFile.getName() + " (" + spigotChanges + " max-tnt-per-tick cap(s) uncapped)");
                }
            }
            for (final ServerLevel level : server.getAllLevels()) {
                level.spigotConfig.maxTntTicksPerTick = 0;
            }

            server.paperConfigurations.reloadConfigs(server);

            sender.sendMessage(Component.text("=== UnstableMC Apply Vanilla Parity ===", NamedTextColor.LIGHT_PURPLE));
            if (applied.isEmpty()) {
                sender.sendMessage(Component.text(
                    "All Vanilla parity settings were already enabled across Paper, Spigot, and UnstableMC configs.",
                    NamedTextColor.GREEN
                ));
            } else {
                for (final String entry : applied) {
                    sender.sendMessage(Component.text("APPLIED: " + entry, NamedTextColor.GREEN));
                }
                sender.sendMessage(Component.text(
                    "Reloaded Paper/Spigot/UnstableMC configs live — no restart required.",
                    NamedTextColor.AQUA
                ));
            }
        } catch (final IOException ex) {
            sender.sendMessage(Component.text("Failed to save config files: " + ex.getMessage(), NamedTextColor.RED));
        } catch (final Exception ex) {
            sender.sendMessage(Component.text("Failed to apply Vanilla parity: " + ex.getMessage(), NamedTextColor.RED));
        }
    }

    private static int applyWorldDefaultsParityNodes(final CommentedConfigurationNode root, final boolean perWorldOverrideOnly) throws Exception {
        int changed = 0;
        changed += setWorldStringParity(root, "0s", perWorldOverrideOnly, "chunks", "delay-chunk-unloads-by");
        changed += setWorldIntParity(root, Integer.MAX_VALUE, perWorldOverrideOnly, "collisions", "max-entity-collisions");
        changed += setWorldBoolParity(root, false, perWorldOverrideOnly, "entities", "spawning", "per-player-mob-spawns");
        changed += setWorldStringParity(root, "VANILLA", perWorldOverrideOnly, "misc", "redstone-implementation");
        changed += setWorldBoolParity(root, false, perWorldOverrideOnly, "environment", "optimize-explosions");

        final CommentedConfigurationNode sensorNode = root.node("tick-rates", "sensor");
        if (!sensorNode.virtual() && !sensorNode.empty()) {
            if (!"default".equalsIgnoreCase(sensorNode.getString(""))) {
                sensorNode.set(perWorldOverrideOnly ? "default" : Collections.emptyMap());
                changed++;
            }
        }

        for (final String entityKey : SAVE_LIMIT_ENTITIES) {
            final CommentedConfigurationNode limitNode = root.node("chunks", "entity-per-chunk-save-limit", entityKey);
            if (perWorldOverrideOnly) {
                if (!limitNode.virtual() && !"default".equalsIgnoreCase(limitNode.getString("")) && limitNode.getInt(-1) != -1) {
                    limitNode.set("default");
                    changed++;
                }
            } else if (!limitNode.virtual() && limitNode.getInt(-1) != -1) {
                limitNode.set(-1);
                changed++;
            }
        }
        return changed;
    }

    private static int setBoolIfDiff(final CommentedConfigurationNode root, final boolean target, final Object... path) throws Exception {
        final CommentedConfigurationNode node = root.node(path);
        if (node.virtual() || node.getBoolean(!target) != target) {
            node.set(target);
            return 1;
        }
        return 0;
    }

    private static int setStringIfDiff(final CommentedConfigurationNode root, final String target, final Object... path) throws Exception {
        final CommentedConfigurationNode node = root.node(path);
        final String current = node.getString();
        if (current == null || !target.equalsIgnoreCase(current)) {
            node.set(target);
            return 1;
        }
        return 0;
    }

    private static int setWorldBoolParity(final CommentedConfigurationNode root, final boolean target, final boolean perWorldOverrideOnly, final Object... path) throws Exception {
        final CommentedConfigurationNode node = root.node(path);
        if (perWorldOverrideOnly) {
            if (node.virtual() || "default".equalsIgnoreCase(node.getString(""))) {
                return 0;
            }
            if (node.getBoolean(!target) != target) {
                node.set("default");
                return 1;
            }
            return 0;
        }
        return setBoolIfDiff(root, target, path);
    }

    private static int setWorldIntParity(final CommentedConfigurationNode root, final int target, final boolean perWorldOverrideOnly, final Object... path) throws Exception {
        final CommentedConfigurationNode node = root.node(path);
        if (perWorldOverrideOnly) {
            if (node.virtual() || "default".equalsIgnoreCase(node.getString(""))) {
                return 0;
            }
            if (node.getInt(0) < 100000) {
                node.set("default");
                return 1;
            }
            return 0;
        }
        if (node.virtual() || node.getInt(0) < 100000) {
            node.set(target);
            return 1;
        }
        return 0;
    }

    private static int setWorldStringParity(final CommentedConfigurationNode root, final String target, final boolean perWorldOverrideOnly, final Object... path) throws Exception {
        final CommentedConfigurationNode node = root.node(path);
        if (perWorldOverrideOnly) {
            if (node.virtual() || "default".equalsIgnoreCase(node.getString(""))) {
                return 0;
            }
            if (!target.equalsIgnoreCase(node.getString(""))) {
                node.set("default");
                return 1;
            }
            return 0;
        }
        return setStringIfDiff(root, target, path);
    }

    private static void handleReload(final CommandSender sender) {
        UnstableMCConfig.reload();
        sender.sendMessage(Component.text(
            "Reloaded config/unstablemc.yml (VanillaParity=ON, FastWire="
                + onOff(UnstableMCConfig.fastWirePowerLookup)
                + ", ZeroAllocFluids=" + onOff(UnstableMCConfig.zeroAllocFluidPushChecks)
                + ", HopperFastPath=" + onOff(UnstableMCConfig.smartHopperFastPath)
                + ", AntiRubberband=" + onOff(UnstableMCConfig.disableVanillaRubberband)
                + ", Restorations=" + UnstableMCConfig.getActiveRestorationCount() + "/8"
                + ", Servux=" + onOff(UnstableMCConfig.servuxEnabled) + ").",
            NamedTextColor.GREEN
        ));
    }

    private static String onOff(final boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    @Override
    public @NotNull List<String> tabComplete(final @NotNull CommandSender sender, final @NotNull String alias, final @NotNull String[] args) {
        if (args.length == 1) {
            final String prefix = args[0].toLowerCase(Locale.ROOT);
            final List<String> out = new ArrayList<>();
            for (final String opt : List.of("status", "parity", "apply-parity", "reload")) {
                if (opt.startsWith(prefix)) {
                    out.add(opt);
                }
            }
            return out;
        }
        return List.of();
    }
}
