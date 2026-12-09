# UnstableMC 1.21.11 Performance Engineering

Every optimization in UnstableMC is designed to reduce **CPU tick time (MSPT)**, **heap RAM usage**, and **garbage-collector allocation pressure** while keeping **100% mathematical Vanilla parity** (identical tick order, redstone update order, RNG sequence, explosion raycasting, mob AI, and Bukkit/Paper plugin compatibility).

## 1. Zero-Allocation Per-Tick Event Fast-Paths (`UnstableMCEventFastPath`)
Once per tick on the main server thread (`MinecraftServer#tickServer`), UnstableMC refreshes simple boolean flags indicating whether any installed plugin listens to 19 ultra-high-frequency Bukkit/Paper events. When zero plugins listen to an event, UnstableMC skips allocating `CraftBlock`, `CraftBlockData.clone()`, `CraftBlockState` snapshots, `CraftLocation`, `CraftEntity`, and `Event` objects:

- **Block & Redstone Updates:** `BlockPhysicsEvent` (`NeighborUpdater#executeUpdate`), `BlockRedstoneEvent` (`DefaultRedstoneWireEvaluator`, `ExperimentalRedstoneWireEvaluator`, `DiodeBlock`, `ComparatorBlock`, `RedstoneTorchBlock`, `CraftEventFactory#callBinaryRedstoneChange`).
- **Explosions & Cannons:** `EntityExplodeEvent`, `BlockExplodeEvent`, `TNTPrimeEvent`, `BlockIgniteEvent` (`ServerExplosion#interactWithBlocks` & `#createFire`) — also removes the duplicate `getBlockState` lookup per destroyed block, adds fast `state.isAir()` short-circuiting, and precomputes `CacheKey.hashCode`.
- **Fluids & World Growth:** `BlockFromToEvent`, `FluidLevelChangeEvent` (`FlowingFluid`), `BlockGrowEvent`, `BlockSpreadEvent`, `BlockFormEvent`/`EntityBlockFormEvent`, `MoistureChangeEvent` (`CraftEventFactory`), `LeavesDecayEvent` (`LeavesBlock`).
- **Entities & Players:** `PreCreatureSpawnEvent` (`NaturalSpawner`), `EntityPathfindEvent` (`PathNavigation`), `EntityAirChangeEvent` (`Entity#setAirSupply`), `EntityTargetEvent` (`ExperienceOrb`), `PlayerMoveEvent` (`ServerGamePacketListenerImpl` — also removes redundant `Location.clone()` even when listeners exist), `PlayerVelocityEvent` (`ServerEntity`).

The instant any plugin registers a listener for any of these events, the corresponding flag flips to `true` on the next tick and the event fires identically.

## 2. Zero-Allocation Entity Visibility Checks (`CraftPlayer#canSee(Entity)`)
Paper's entity tracker (`ChunkMap.TrackedEntity#updatePlayer`), `LivingEntity#checkAutoSpinAttack`, and `Entity` data sync previously called `entity.getBukkitEntity()`, acquiring a `synchronized (this)` lock and permanently allocating a `CraftEntity` wrapper on the heap for every TNT, Arrow, Item, XP Orb, FallingBlock, and Mob tracked by any player just to check visibility. UnstableMC adds a zero-allocation NMS `CraftPlayer#canSee(net.minecraft.world.entity.Entity)` fast path that reads `entity.visibleByDefault` directly and skips `invertedVisibilityEntities` lookup when empty.

## 3. Entity & NBT Memory Optimizations
- **Lazy `LivingEntity.effectsToProcess` & Zero-Effect Fast Path:** Eliminates allocating an `ArrayList` on every living entity unless a plugin mutates potion effects mid-tick, and skips `HashMap$KeyIterator` allocation in `LivingEntity#tickEffects` for the 95%+ of living entities with zero active potion effects.
- **Zero-Allocation Inactive Profiler (`ServerLevel#tickNonPassenger`):** Avoids allocating a capturing lambda (`() -> BuiltInRegistries.ENTITY_TYPE.getKey(...)`) per entity per tick whenever the server profiler is inactive.
- **Compact `CompoundTag` Initial Capacity:** Uses initial map size `4` instead of `8` in `CompoundTag`'s fastutil `Object2ObjectOpenHashMap`, cutting heap overhead in half for small item/entity/chunk NBT tags.
- **C2 JIT Devirtualization (`BlockBehaviour.BlockStateBase`):** Marks `isSolid()`, `isSolidRender()`, and `getPistonPushReaction()` as `final` so HotSpot C2 devirtualizes and inlines them on hot collision, lighting, and explosion paths.

## 4. Client Explosion Packet Throttling & Bounded Async Pools
- **Client-Only Explosion Packet Cap (`96/tick`):** Keeps client FPS smooth during 1,000+ TNT cannon bursts while always preserving server-side raycasting and player knockback packets.
- **Bounded Async Worker Pools (`UnstableMCAsyncExecutors`):** Daemon-threaded pools for non-physics background work (`UnstableMC-Pathfinding`, `UnstableMC-Tracker`, `UnstableMC-Mobcap`) with clean shutdown on `/stop`.
- **LZ4 Region Compression Default:** Fast region-file compression for low chunk-save I/O latency.
