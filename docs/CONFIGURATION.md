# UnstableMC 1.21.11 Configuration (`config/unstablemc.yml`)

All vanilla-parity fixes and safe performance optimizations are **enabled by default** so servers get full vanilla behavior and maximum speed on first boot with zero manual edits. Only **Servux / Litematica protocol support** defaults to `false` (opt-in). Every toggle below is directly wired into active server execution paths.

Use `/unstablemc reload` in-game or from console to reload safe runtime settings without restarting.

```yaml
config-version: 2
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
