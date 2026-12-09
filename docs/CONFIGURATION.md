# Configuration Reference (`config/unstablemc.yml`)

UnstableMC generates `config/unstablemc.yml` automatically on first startup.

- **All Vanilla-Parity & Performance toggles default to `true`.**
- **Only `servux.enabled` defaults to `false`.**
- Apply changes live without restarting via `/unstablemc reload`.

## Default `config/unstablemc.yml`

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

servux:
  enabled: false
  strict-native-protocol-only: true
  enable-litematica-easy-place: true
  enable-structures-protocol: true
  enable-entity-data-protocol: true
  enable-hud-metadata-protocol: true
```

## Pre-Configured Upstream Defaults

On a fresh server, UnstableMC automatically sets these upstream Paper/Spigot defaults so you do not need to edit them manually:

- `paper-global.yml`: `allow-piston-duplication: true`, `allow-headless-pistons: true`, `allow-permanent-block-break-exploits: true`, `allow-unsafe-end-portal-teleportation: true`, `skip-tripwire-hook-placement-validation: true`, `region-file-compression: LZ4`
- `paper-world-defaults.yml`: `redstone-implementation: VANILLA`, `optimize-explosions: false`, `delay-chunk-unloads-by: 0s`, `max-entity-collisions: 2147483647`, `per-player-mob-spawns: false`
- `spigot.yml`: `max-tnt-per-tick: 0` (unlimited)
