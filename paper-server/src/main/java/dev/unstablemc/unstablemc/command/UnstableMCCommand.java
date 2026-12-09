package dev.unstablemc.unstablemc.command;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import dev.unstablemc.unstablemc.perf.UnstableMCEventFastPath;
import dev.unstablemc.unstablemc.perf.UnstableMCExplosionBuffers;
import dev.unstablemc.unstablemc.protocol.UnstableMCServuxBridge;
import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.configuration.WorldConfiguration;
import java.util.ArrayList;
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
import org.jetbrains.annotations.NotNull;

public final class UnstableMCCommand extends Command {
    public UnstableMCCommand(final String name) {
        super(name);
        this.description = "UnstableMC server diagnostics, vanilla parity auditor, and config reload";
        this.usageMessage = "/unstablemc <status|parity|reload>";
        this.setPermission("unstablemc.command.admin");
    }

    @Override
    public boolean execute(final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("UnstableMC 1.21.11 — usage: /unstablemc <status|parity|reload>", NamedTextColor.LIGHT_PURPLE));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "status" -> handleStatus(sender);
            case "parity" -> handleParity(sender);
            case "reload" -> handleReload(sender);
            default -> sender.sendMessage(Component.text("Unknown subcommand. Use: /unstablemc <status|parity|reload>", NamedTextColor.RED));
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
            "Heap: " + usedMb + " MB / " + maxMb + " MB | Throttled blast pkts: "
                + UnstableMCExplosionBuffers.TOTAL_THROTTLED_CLIENT_PACKETS.get(),
            NamedTextColor.GRAY
        ));
        sender.sendMessage(Component.text(
            "Events: " + UnstableMCEventFastPath.getBypassedCount() + "/" + UnstableMCEventFastPath.getTotalCount()
                + " zero-alloc | Wire: " + onOff(UnstableMCConfig.fastWirePowerLookup)
                + " | Fluids: " + onOff(UnstableMCConfig.zeroAllocFluidPushChecks)
                + " | Hopper: " + onOff(UnstableMCConfig.smartHopperFastPath),
            NamedTextColor.GRAY
        ));
        sender.sendMessage(Component.text(
            "Vanish zero-alloc: " + onOff(UnstableMCConfig.zeroAllocVisibilityChecks)
                + " | Lazy effects: " + onOff(UnstableMCConfig.lazyEntityEffectBuffers)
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
                warnings.add(worldName + ": delay-chunk-unloads-by=" + wc.chunks.delayChunkUnloadsBy.ticks() + "t (expected 0s)");
            }
            if (wc.collisions.maxEntityCollisions > 0 && wc.collisions.maxEntityCollisions < 10000) {
                warnings.add(worldName + ": max-entity-collisions=" + wc.collisions.maxEntityCollisions + " (expected unlimited)");
            }
            final int tntSaveLimit = wc.chunks.entityPerChunkSaveLimit.getOrDefault(EntityType.TNT, -1);
            if (tntSaveLimit != -1) {
                warnings.add(worldName + ": entity-per-chunk-save-limit.tnt=" + tntSaveLimit + " (expected -1)");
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
        }
    }

    private static void handleReload(final CommandSender sender) {
        UnstableMCConfig.reload();
        sender.sendMessage(Component.text(
            "Reloaded config/unstablemc.yml (VanillaParity=ON, FastWire="
                + onOff(UnstableMCConfig.fastWirePowerLookup)
                + ", ZeroAllocFluids=" + onOff(UnstableMCConfig.zeroAllocFluidPushChecks)
                + ", HopperFastPath=" + onOff(UnstableMCConfig.smartHopperFastPath)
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
            for (final String opt : List.of("status", "parity", "reload")) {
                if (opt.startsWith(prefix)) {
                    out.add(opt);
                }
            }
            return out;
        }
        return List.of();
    }
}
