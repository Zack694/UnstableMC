package dev.unstablemc.unstablemc.async;

import dev.unstablemc.unstablemc.UnstableMCConfig;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Bounded, daemon-threaded background executors for non-physics work:
 * - Mob A* pathfinding
 * - Entity tracking visibility distance pre-passes
 * - Read-only natural-spawn mobcap snapshot counting
 *
 * World tick physics, redstone, and explosions remain 100% single-threaded and deterministic.
 */
public final class UnstableMCAsyncExecutors {

    private static volatile ThreadPoolExecutor pathfindingPool;
    private static volatile ThreadPoolExecutor trackingPool;
    private static volatile ThreadPoolExecutor mobcapPool;

    public static final AtomicLong PATHFINDING_TASKS = new AtomicLong();
    public static final AtomicLong TRACKING_TASKS = new AtomicLong();
    public static final AtomicLong MOBCAP_TASKS = new AtomicLong();
    public static final AtomicLong SYNC_FALLBACKS = new AtomicLong();

    private UnstableMCAsyncExecutors() {
    }

    public static synchronized void ensureInitialized() {
        if (UnstableMCConfig.asyncPathfinding && (pathfindingPool == null || pathfindingPool.isShutdown())) {
            pathfindingPool = createBoundedPool("UnstableMC-Pathfinding", UnstableMCConfig.asyncPathfindingThreads, 512);
        }
        if (UnstableMCConfig.asyncEntityTracking && (trackingPool == null || trackingPool.isShutdown())) {
            trackingPool = createBoundedPool("UnstableMC-Tracker", UnstableMCConfig.asyncEntityTrackingThreads, 256);
        }
        if (UnstableMCConfig.asyncMobcapCounting && (mobcapPool == null || mobcapPool.isShutdown())) {
            mobcapPool = createBoundedPool("UnstableMC-Mobcap", 1, 64);
        }
    }

    private static ThreadPoolExecutor createBoundedPool(final String prefix, final int threads, final int queueCapacity) {
        final AtomicInteger id = new AtomicInteger(1);
        final ThreadFactory factory = runnable -> {
            final Thread thread = new Thread(runnable, prefix + "-" + id.getAndIncrement());
            thread.setDaemon(true);
            thread.setPriority(Math.max(Thread.MIN_PRIORITY, Thread.NORM_PRIORITY - 1));
            return thread;
        };
        return new ThreadPoolExecutor(
            threads,
            threads,
            60L,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(queueCapacity),
            factory,
            new ThreadPoolExecutor.AbortPolicy()
        );
    }

    public static <T> CompletableFuture<T> submitPathfinding(final Supplier<T> task) {
        if (!UnstableMCConfig.asyncPathfinding || pathfindingPool == null || pathfindingPool.isShutdown()) {
            return CompletableFuture.completedFuture(task.get());
        }
        try {
            PATHFINDING_TASKS.incrementAndGet();
            return CompletableFuture.supplyAsync(task, pathfindingPool);
        } catch (final RejectedExecutionException ex) {
            SYNC_FALLBACKS.incrementAndGet();
            return CompletableFuture.completedFuture(task.get());
        }
    }

    public static void submitTrackingTask(final Runnable task) {
        if (!UnstableMCConfig.asyncEntityTracking || trackingPool == null || trackingPool.isShutdown()) {
            task.run();
            return;
        }
        try {
            TRACKING_TASKS.incrementAndGet();
            trackingPool.execute(task);
        } catch (final RejectedExecutionException ex) {
            SYNC_FALLBACKS.incrementAndGet();
            task.run();
        }
    }

    public static <T> CompletableFuture<T> submitMobcapSnapshot(final Supplier<T> task) {
        if (!UnstableMCConfig.asyncMobcapCounting || mobcapPool == null || mobcapPool.isShutdown()) {
            return CompletableFuture.completedFuture(task.get());
        }
        try {
            MOBCAP_TASKS.incrementAndGet();
            return CompletableFuture.supplyAsync(task, mobcapPool);
        } catch (final RejectedExecutionException ex) {
            SYNC_FALLBACKS.incrementAndGet();
            return CompletableFuture.completedFuture(task.get());
        }
    }

    public static synchronized void shutdown() {
        shutdownPool(pathfindingPool);
        shutdownPool(trackingPool);
        shutdownPool(mobcapPool);
        pathfindingPool = null;
        trackingPool = null;
        mobcapPool = null;
    }

    private static void shutdownPool(final ExecutorService pool) {
        if (pool == null) {
            return;
        }
        pool.shutdown();
        try {
            if (!pool.awaitTermination(3L, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (final InterruptedException ex) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public static String getPoolSummary() {
        return "path=" + PATHFINDING_TASKS.get()
            + ", track=" + TRACKING_TASKS.get()
            + ", mobcap=" + MOBCAP_TASKS.get()
            + ", fallbacks=" + SYNC_FALLBACKS.get();
    }
}
