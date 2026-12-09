<p align="center">
  <img src="assets/logo.png" alt="UnstableMC Logo" width="160" />
</p>

<h1 align="center">UnstableMC (1.21.11)</h1>

<p align="center">
  <a href="https://github.com/Zack694/UnstableMC/actions/workflows/build-unstablemc.yml"><img src="https://github.com/Zack694/UnstableMC/actions/workflows/build-unstablemc.yml/badge.svg" alt="Build Status" /></a>
  <img src="https://img.shields.io/badge/Minecraft-1.21.11-8B5CF6?style=flat" alt="Minecraft 1.21.11" />
  <img src="https://img.shields.io/badge/Vanilla%20Parity-100%25-7C3AED?style=flat" alt="Vanilla Parity 100%" />
</p>

**UnstableMC** is a vanilla-parity fork of **PaperMC `ver/1.21.11`** engineered for technical Minecraft servers, high-precision redstone war machines, and smooth multiplayer performance—**without altering Vanilla mechanics or physics**.

Built from the ground up so **Cubicmetre Orbital Strike Cannons (MK5/MK6+)**, **OSC-style Orbital Arrow Cannons**, **WhiteMC Wither Cannons**, **Mob Cannons**, **Ender Pearl / Fishing Rod Stasis Chambers**, **World Eaters**, and **order-dependent redstone contraptions** work out of the box on first boot.

---

## Zero-Setup Defaults

- **All Vanilla-Parity fixes, Lithium-style redstone optimizations, and safe RAM/CPU/async optimizations are ON by default** on first boot. You do **not** need to hand-edit `paper-global.yml`, `paper-world-defaults.yml`, or `spigot.yml` and restart.
- **Only Servux / Litematica protocol support defaults to `false`** in `config/unstablemc.yml`—and can be toggled live without restarting via `/unstablemc reload`.

---

## Core Features

### 1. Vanilla & War-Machine Parity (100% On By Default)
- **Moonrise Whole-Block Collision Parity**: Inherits Paper 1.21.11 Build #116+ (`Paper#13579`), eliminating sub-block arrow/TNT/projectile clipping against whole blocks.
- **Moonrise Stasis Chamber Fix (`Paper#12056`)**: Fixes `PLAYER_TICKET_DELAYED` so `delay-chunk-unloads-by: 0s` actually unloads in 0 ticks (fixing ender pearl & fishing rod stasis chambers and WhiteMC Wither Cannon chunk-unloading relays).
- **Unlimited TNT Detonations Per Tick**: Removes Spigot's `max-tnt-per-tick: 100` cap so stacked orbital payloads detonate in one deterministic tick.
- **Entity Activation Range Bypass**: Prevents Spigot EAR from throttling flying TNT, arrows, wither skulls, items, or launched mobs outside player activation radii.
- **Technical Defaults Pre-Enabled**: `VANILLA` redstone, TNT/carpet/rail piston duplication, headless pistons, bedrock breaking, sand duping, unlimited entity collisions, global vanilla mobcaps (`per-player-mob-spawns: false`), and exact vanilla explosion raycasting (`optimize-explosions: false`).
- **Watchdog Artillery Grace Period**: Extends Watchdog spike timeout (`180s` default) so extreme deterministic TNT ticks never cause crash-restarts.

### 2. Lithium-Style Redstone & Zero-Parity-Loss Optimizations
- **Zero-Allocation Explosion Buffers**: Reuses thread-local primitive `LongOpenHashSet` and `BlockPos.MutableBlockPos` buffers during explosion raycasting to slash GC pressure under 2,000+ TNT payloads.
- **Client-Only Explosion Packet Cap**: Throttles redundant visual `ClientboundExplodePacket` spam per player per tick while keeping 100% of server-side explosion physics and player knockback intact.
- **BlockState Support Cache**: Static Lithium-style full-face support lookup cache for redstone components.
- **Bounded Async Worker Pools**: Offloads mob A* pathfinding, entity-tracking visibility checks, and mobcap counting to bounded daemon thread pools with graceful server shutdown.
- **LZ4 Region Autosave Compression**: Faster, lower-CPU chunk saves by default.

### 3. Plugin Compatibility & Opt-In Servux / Litematica
- **100% Paper Plugin Brand Compatibility**: Compatible with **ViaVersion**, **AuthMeReloaded**, **GrimAC**, and **Vulcan** (declares compatibility with both `unstablemc:unstablemc` and `papermc:paper`).
- **Gated Servux / Litematica EasyPlace v3 Bridge**: Strictly opt-in (`servux.enabled: false` by default). Verifies native 1.21.11 client protocol via ViaVersion before sending any `servux:*` payload so cross-version clients never disconnect.

### 4. Built-In Admin Commands (`unstablemc.command.admin`)
| Command | Description |
| --- | --- |
| `/unstablemc status` | Live 1m/5m/15m TPS, average MSPT, exact counts of Primed TNT, Arrows, Wither Skulls, Ender Pearls, Items, and Living Mobs, plus JVM heap and async worker counters. |
| `/unstablemc parity` | Audits live Paper, Spigot, and UnstableMC settings across every loaded world and flags anything that breaks vanilla contraptions. |
| `/unstablemc reload` | Live-reloads `config/unstablemc.yml` without restarting the server. |

---

## Documentation

- [Vanilla Parity & War Machines](docs/VANILLA_PARITY.md)
- [Performance, RAM & JVM Flags](docs/PERFORMANCE.md)
- [Configuration Reference (`config/unstablemc.yml`)](docs/CONFIGURATION.md)
- [Servux, Litematica & Plugin Compatibility](docs/SERVUX_LITEMATICA.md)
- [Building UnstableMC Locally & via GitHub Actions](docs/BUILDING.md)

---

## Quick Start

1. Download the compiled `unstablemc-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar` from **Actions -> Build UnstableMC 1.21.11 Paperclip JAR** (or build locally with `./scripts/build-unstablemc.sh`).
2. Start with Java 21 LTS (Generational ZGC recommended for high-TNT spikes):

```bash
java -Xms6G -Xmx6G -XX:+UseZGC -XX:+ZGenerational -XX:+AlwaysPreTouch -XX:+DisableExplicitGC \
  -jar unstablemc-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar --nogui
```

3. Run `/unstablemc parity` in console to verify 100% vanilla parity across all loaded worlds.

---

## Upstream Attribution

UnstableMC is forked from [PaperMC/Paper](https://github.com/PaperMC/Paper) (`ver/1.21.11`, base commit `c5eb079`). All upstream PaperMC licenses apply.
