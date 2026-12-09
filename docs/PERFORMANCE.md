# Performance, RAM & JVM Tuning

UnstableMC targets lower RAM allocations, lower CPU overhead, and rock-solid tick stability **without changing Vanilla entity physics, movement, or redstone update order**.

## Built-In Zero-Parity-Loss Optimizations

1. **Zero-Allocation Explosion Buffers (`UnstableMCExplosionBuffers`)**
   - Reuses thread-local primitive `LongOpenHashSet` and `BlockPos.MutableBlockPos` buffers during `ServerExplosion` raycasting, converting to `.immutable()` only when a block is actually hit.
   - Eliminates millions of short-lived `BlockPos` allocations during 1,000+ TNT orbital cannon volleys.
2. **Client-Only Explosion Packet Cap (`client-explosion-packet-cap-per-tick: 96`)**
   - Caps redundant visual `ClientboundExplodePacket` spam per player per tick.
   - **Never** drops packets carrying player knockback (`playerKnockback.isPresent()`), and **never** alters server-side explosion physics or block destruction.
3. **Static BlockState Support Cache (`UnstableMCBlockStateCache`)**
   - Lithium-style static lookup cache for full-face block support checks used by redstone components.
4. **Bounded Async Worker Pools (`UnstableMCAsyncExecutors`)**
   - Dedicated daemon worker pools for mob A* pathfinding, entity-tracking visibility checks, and mobcap counting with clean shutdown on server stop.
5. **LZ4 Region Autosave Compression**
   - Switches default region file compression from ZLIB to LZ4 for faster chunk autosaves and lower CPU spikes.
6. **Watchdog Artillery Grace Period (`watchdog-spike-grace-seconds: 180`)**
   - Prevents Spigot's Watchdog thread from killing the server during legitimate multi-second deterministic artillery ticks.

## Recommended Java 21 Startup Flags

### Generational ZGC (6 GB+ RAM — Recommended for Heavy Artillery)
Provides sub-millisecond GC pauses even during massive TNT detonation spikes:
```bash
java -Xms6G -Xmx6G \
  -XX:+UseZGC -XX:+ZGenerational \
  -XX:+AlwaysPreTouch -XX:+DisableExplicitGC \
  -jar unstablemc-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar --nogui
```

### Aikar G1GC (4 GB–8 GB Low-RAM Servers)
```bash
java -Xms4G -Xmx4G \
  -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=100 \
  -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch \
  -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M \
  -jar unstablemc-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar --nogui
```
