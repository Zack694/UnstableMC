# Vanilla Parity & War-Machine Compatibility

Stock PaperMC disables or alters several vanilla behaviors for generic survival servers. Those defaults break technical contraptions—especially long-range TNT/arrow/wither/mob cannons and chunk-unloading stasis relays.

UnstableMC restores exact Vanilla 1.21.11 mechanics **by default on first boot**.

## Verified Contraption Support

| Contraption | Stock Paper Failure Mode | UnstableMC Fix (ON by default) |
| --- | --- | --- |
| **Cubicmetre OSC (MK5 / MK6+)** | `max-tnt-per-tick: 100`, `allow-piston-duplication: false`, `entity-activation-range`, `optimize-explosions: true` | Unlimited TNT/tick, piston duping enabled, EAR bypassed, exact vanilla explosion raycasting |
| **Orbital Arrow Cannons (OSC-style)** | `max-entity-collisions: 8`, EAR throttling airborne arrows, Moonrise AABB epsilon | Unlimited entity collisions, EAR bypassed, Build #116+ Moonrise AABB fix (`Paper#13579`) |
| **WhiteMC Wither Cannon** | `PLAYER_TICKET_DELAYED` chunk-unload bug (`Paper#12056`), EAR throttling skulls, `max-tnt-per-tick` | Moonrise `0s` immediate chunk-unload patch, EAR bypassed, unlimited TNT/tick |
| **Mob Cannons** | `max-entity-collisions: 8`, EAR freezing launched mobs mid-flight | Unlimited collisions + full-range ticking across loaded chunks |
| **Ender Pearl / Fishing Rod Stasis** | `delay-chunk-unloads-by: 10s` + Moonrise `Math.max(1, ticks)` clamp | `delay-chunk-unloads-by: 0s` + Moonrise immediate unload fix |
| **World Eaters & Bedrock Breakers** | `allow-piston-duplication: false`, `allow-headless-pistons: false`, `allow-permanent-block-break-exploits: false` | All 3 pre-enabled in `GlobalConfiguration` |
| **Mob Switches & Perimeter Farms** | `per-player-mob-spawns: true` overrides global mobcap | `per-player-mob-spawns: false` (Vanilla global mobcap) |
| **Order-Dependent Redstone Computers** | `ALTERNATE_CURRENT` / `EIGENCRAFT` alters wire update order | `redstone-implementation: VANILLA` + zero-order-change Lithium fast paths |

## Live Parity Verification

Run `/unstablemc parity` in-game or from the server console at any time. UnstableMC checks every loaded world's active Paper, Spigot, and UnstableMC configuration and warns if any manual config edit re-introduces a parity-breaking cap.
