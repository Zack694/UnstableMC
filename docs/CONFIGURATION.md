# UnstableMC 1.21.11 Configuration (`config/unstablemc.yml`)

All vanilla-parity fixes and safe performance optimizations are **enabled by default** so servers get full vanilla behavior and maximum speed on first boot with zero manual edits. Only **Servux / Litematica protocol support** defaults to `false` (opt-in).

Use `/unstablemc reload` in-game or from console to reload safe runtime settings without restarting.

```yaml
config-version: 1

vanilla-parity:
  disable-entity-activation-range: true
  fix-moonrise-delayed-chunk-unload: true
  unlimited-tnt-per-tick: true
  preserve-projectile-save-limits: true
  vanilla-explosion-raycasting: true
  watchdog-spike-grace-seconds: 180

lithium-redstone:
  fast-wire-power-lookup: true
  blockstate-support-cache: true
  smart-hopper-fast-path: true
  low-alloc-neighbor-updater: true

performance:
  zero-alloc-explosion-buffers: true
  air-only-entity-movement-fast-path: true
  dirty-flagged-attribute-cache: true
  lazy-entity-brain-allocation: true
  async-pathfinding: true
  async-pathfinding-threads: 2
  async-entity-tracking: true
  async-entity-tracking-threads: 2
  async-mobcap-counting: true
  client-explosion-packet-throttling: true
  client-explosion-packet-cap-per-tick: 96
  lz4-region-compression-default: true
  event-fast-paths: true
  zero-alloc-visibility-checks: true
  lazy-entity-effect-buffers: true
  zero-alloc-inactive-profiler: true
  compact-nbt-initial-capacity: true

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
- `paper-global.yml`: `allow-piston-duplication: true`, `allow-headless-pistons: true`, `allow-permanent-block-break-exploits: true`, `region-file-compression: LZ4`
- `paper-world-defaults.yml`: `delay-chunk-unloads-by: 0s`, `redstone-implementation: VANILLA`, `optimize-explosions: false`, `per-player-mob-spawns: false`, `update-pathfinding-on-block-update: true`, `max-entity-collisions: -1`
- `spigot.yml`: `max-tnt-per-tick: 0` (unlimited)
