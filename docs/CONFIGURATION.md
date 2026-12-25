# UnstableMC 1.21.11 Configuration (`config/unstablemc.yml`)

All vanilla-parity fixes and safe performance optimizations are **enabled by default** so servers get full vanilla behavior and maximum speed on first boot with zero manual edits. Only **Servux / Litematica protocol support** defaults to `false` (opt-in). Every toggle below is directly wired into active server execution paths.

Use `/unstablemc reload` in-game or from console to reload safe runtime settings without restarting.

```yaml
config-version: 3
vanilla-parity:
  disable-entity-activation-range: true
  fix-moonrise-delayed-chunk-unload: true
  unlimited-tnt-per-tick: true
  watchdog-spike-grace-seconds: 180
lithium-redstone:
  fast-wire-power-lookup: true
  smart-hopper-fast-path: true
performance:
  zero-alloc-fluid-push-checks: true
  compact-entity-movement-buffers: true
  client-explosion-packet-throttling: true
  client-explosion-packet-cap-per-tick: 96
  event-fast-paths: true
  zero-alloc-visibility-checks: true
  lazy-entity-effect-buffers: true
  zero-alloc-inactive-profiler: true
  compact-nbt-initial-capacity: true
movement:
  disable-vanilla-rubberband: false

vanilla-restorations:
  allow-hopper-chunk-loading: false
  allow-void-trading: false
  legacy-rail-state-updates: false
  allow-entity-aabb-desync: false
  vanilla-boat-water-setpos: false
  allow-invulnerable-end-crystals: false
  allow-beacon-secondary-exploit: false
  instant-block-updater-reintroduced: false

servux:
  enabled: false
  strict-native-protocol-only: true
  enable-litematica-easy-place: true
  enable-structures-protocol: true
  enable-entity-data-protocol: true
  enable-hud-metadata-protocol: true
```

## Out-of-the-Box Paper & Spigot Defaults
UnstableMC also pre-configures Paper and Spigot defaults on brand-new servers so technical contraptions work immediately:
- `paper-global.yml`: `allow-piston-duplication: true`, `allow-headless-pistons: true`, `allow-permanent-block-break-exploits: true`, `compression-format: LZ4`
- `paper-world-defaults.yml`: `delay-chunk-unloads-by: 0s`, `redstone-implementation: VANILLA`, `optimize-explosions: false`, `per-player-mob-spawns: false`, `update-pathfinding-on-block-update: true`, `max-entity-collisions: -1`, `tnt: -1` & `ender_pearl: -1` save limits
- `spigot.yml`: `max-tnt-per-tick: 0` (unlimited)

## High-Velocity / Hard-Knockback Anti-Rubberband (`movement.disable-vanilla-rubberband`)
Defaults to **`false` (OFF)**. Toggle on + run `/unstablemc reload` to disable Vanilla/Spigot `moved too quickly!`, `moved wrongly!`, vehicle speed snaps, and mid-air floating flight kicks for 100+ Wind Charge launches, Lunge 255, Mace slams, and TNT launchers while keeping Moonrise wall-collision checks (`hasNewCollision`) intact.

## LeavesMC-Style Optional Vanilla Restorations (`vanilla-restorations.*`)
All 8 toggles default to **`false` (OFF)** and bypass hardcoded Paper fixes when opted in:
- `allow-hopper-chunk-loading`: Lets double chests & hoppers across chunk borders load the neighboring chunk like Vanilla (`DoubleBlockCombiner`).
- `allow-void-trading`: Preserves villager trading across boat unloads and unloaded chunks (`PlayerList`, `MerchantMenu`).
- `legacy-rail-state-updates`: Bypasses Paper's `isValid()` rail-state patch (`BaseRailBlock`, `RailState`, `DetectorRailBlock`).
- `allow-entity-aabb-desync`: Skips Paper's forced `setBoundingBox(makeBoundingBox())` sync (`Entity`).
- `vanilla-boat-water-setpos`: Uses Vanilla `setPos` instead of collision-checked `move` on water-surface boat snapping (`AbstractBoat`).
- `allow-invulnerable-end-crystals`: Prevents Paper from stripping invulnerability from player-moved dragon-respawn crystals (`EndCrystal`).
- `allow-beacon-secondary-exploit`: Bypasses Paper's hardcoded `MC-174630` beacon secondary-power validation (`BeaconMenu`).
- `instant-block-updater-reintroduced`: Uses Vanilla `InstantNeighborUpdater` (`maxChainedNeighborUpdates = -1`) for classic pre-1.19 recursive block updates & update suppression (`ServerLevel`, requires restart/world reload).

## Migrating Existing Paper Servers (`/unstablemc apply-parity`)
Run `/unstablemc apply-parity` to automatically update `config/paper-global.yml`, `config/paper-world-defaults.yml`, per-world `paper-world.yml`, `spigot.yml`, and `config/unstablemc.yml` on disk and reload them live with zero restart required.
