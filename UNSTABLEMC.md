# UnstableMC (PaperMC 1.21.11 Vanilla-Parity Fork)

UnstableMC is a Paper `ver/1.21.11` fork built for technical Minecraft, high-precision redstone war machines (Cubicmetre Orbital Strike Cannons MK5/MK6+, Orbital Arrow Cannons, WhiteMC Wither Cannons, Mob Cannons, World Eaters), and stable multiplayer performance without altering Vanilla mechanics.

## Defaults Out of the Box
- **All Vanilla-Parity fixes & safe optimizations are ON by default** on first boot (no editing `paper-global.yml`, `paper-world-defaults.yml`, or `spigot.yml` required).
- **Only Servux / Litematica protocol support defaults to `false`** in `config/unstablemc.yml` (enable anytime + `/unstablemc reload`).

## Key Features
1. **Vanilla & War-Machine Parity**
   - Inherits Paper 1.21.11 Build #116+'s Moonrise whole-block collision parity fix (`Paper#13579`).
   - Fixes Moonrise `PLAYER_TICKET_DELAYED` stasis-chamber / fishing-rod chunk-unload bug (`Paper#12056`).
   - Removes Spigot's `max-tnt-per-tick: 100` cap (`unlimited-tnt-per-tick: true`).
   - Bypasses Spigot's `entity-activation-range` throttling so flying TNT, arrows, wither skulls, items, and launched mobs tick identically to Vanilla.
   - Pre-enables `VANILLA` redstone, TNT/piston duping, headless pistons, bedrock breaking, sand duping, unlimited entity collisions, `delay-chunk-unloads-by: 0s`, and vanilla global mobcaps (`per-player-mob-spawns: false`).
   - Extends Watchdog spike grace period (`180s`) so heavy deterministic artillery ticks never trigger crash-restarts.
2. **Lithium-Style Redstone & Zero-Parity-Loss Optimizations**
   - Reusable primitive raycast buffers (`UnstableMCExplosionBuffers`) + client-only explosion packet throttling (server physics & player knockback 100% untouched).
   - Static `BlockState` support cache (`UnstableMCBlockStateCache`).
   - Bounded async worker pools (`UnstableMCAsyncExecutors`) for mob pathfinding, entity tracking visibility, and mobcap counting with graceful shutdown.
   - LZ4 region autosave compression enabled by default.
3. **Plugin & Client Mod Compatibility**
   - `ServerBuildInfoImpl.isBrandCompatible` matches both `unstablemc:unstablemc` and `papermc:paper` — full compatibility with **ViaVersion**, **AuthMeReloaded**, **GrimAC**, and **Vulcan**.
   - Strictly opt-in, native-protocol-gated **Servux / Litematica EasyPlace v3** bridge (`servux:*`) that verifies client protocol via ViaVersion before emitting packets.
4. **Built-In Admin CLI**
   - `/unstablemc status` — live TPS, MSPT, TNT/arrow/wither-skull/pearl/mob counts, heap usage, and async worker metrics.
   - `/unstablemc parity` — live audit of Paper/Spigot/UnstableMC settings across every loaded world.
   - `/unstablemc reload` — live reload of `config/unstablemc.yml`.

## Building the Runnable JAR
Requires **JDK 21+** and **6+ GB RAM**:
```bash
./scripts/build-unstablemc.sh
```
Or push this repository to GitHub and run the included **Actions -> Build UnstableMC 1.21.11 Paperclip JAR** workflow (builds for free on GitHub's 16 GB runners in ~5 minutes).
