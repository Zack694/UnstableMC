package dev.unstablemc.unstablemc.perf;

import com.destroystokyo.paper.event.entity.EntityPathfindEvent;
import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import dev.unstablemc.unstablemc.UnstableMCConfig;
import io.papermc.paper.event.block.BlockBreakBlockEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.block.FluidLevelChangeEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.block.MoistureChangeEvent;
import org.bukkit.event.block.TNTPrimeEvent;
import org.bukkit.event.entity.EntityAirChangeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.inventory.HopperInventorySearchEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerVelocityEvent;

/**
 * Per-tick Bukkit/Paper listener presence cache.
 *
 * Lets ultra-hot server paths (redstone, pistons, hoppers, block drops, item merging,
 * explosions, fluid flow, natural mob spawning, mob pathfinding, entity air ticks,
 * crop growth, leaf decay, player movement) avoid allocating CraftBlock, CraftBlockData,
 * CraftBlockState, CraftLocation, CraftEntity, and Event objects whenever zero plugins
 * are listening to the corresponding event.
 *
 * 100% Bukkit/Paper plugin compatible: the instant any plugin registers a listener,
 * the corresponding flag flips to true on the next tick and events fire identically.
 */
public final class UnstableMCEventFastPath {
    public static boolean hasBlockPhysicsListeners = true;
    public static boolean hasBlockRedstoneListeners = true;
    public static boolean hasBlockFromToListeners = true;
    public static boolean hasFluidLevelChangeListeners = true;
    public static boolean hasBlockGrowListeners = true;
    public static boolean hasBlockSpreadListeners = true;
    public static boolean hasBlockFormListeners = true;
    public static boolean hasMoistureChangeListeners = true;
    public static boolean hasLeavesDecayListeners = true;
    public static boolean hasEntityExplodeListeners = true;
    public static boolean hasBlockExplodeListeners = true;
    public static boolean hasTntPrimeListeners = true;
    public static boolean hasBlockIgniteListeners = true;
    public static boolean hasPreCreatureSpawnListeners = true;
    public static boolean hasEntityPathfindListeners = true;
    public static boolean hasEntityAirChangeListeners = true;
    public static boolean hasEntityTargetListeners = true;
    public static boolean hasPlayerMoveListeners = true;
    public static boolean hasPlayerVelocityListeners = true;
    public static boolean hasPlayerNaturallySpawnCreaturesListeners = true;
    public static boolean hasBlockBreakBlockListeners = true;
    public static boolean hasBlockPistonExtendListeners = true;
    public static boolean hasBlockPistonRetractListeners = true;
    public static boolean hasItemMergeListeners = true;
    public static boolean hasItemDespawnListeners = true;
    public static boolean hasHopperInventorySearchListeners = true;
    public static boolean hasInventoryPickupItemListeners = true;

    private UnstableMCEventFastPath() {
    }

    /**
     * Called once per tick on the main server thread in MinecraftServer#tickServer.
     */
    public static void refreshPerTick() {
        if (!UnstableMCConfig.eventFastPaths) {
            hasBlockPhysicsListeners = true;
            hasBlockRedstoneListeners = true;
            hasBlockFromToListeners = true;
            hasFluidLevelChangeListeners = true;
            hasBlockGrowListeners = true;
            hasBlockSpreadListeners = true;
            hasBlockFormListeners = true;
            hasMoistureChangeListeners = true;
            hasLeavesDecayListeners = true;
            hasEntityExplodeListeners = true;
            hasBlockExplodeListeners = true;
            hasTntPrimeListeners = true;
            hasBlockIgniteListeners = true;
            hasPreCreatureSpawnListeners = true;
            hasEntityPathfindListeners = true;
            hasEntityAirChangeListeners = true;
            hasEntityTargetListeners = true;
            hasPlayerMoveListeners = true;
            hasPlayerVelocityListeners = true;
            hasPlayerNaturallySpawnCreaturesListeners = true;
            hasBlockBreakBlockListeners = true;
            hasBlockPistonExtendListeners = true;
            hasBlockPistonRetractListeners = true;
            hasItemMergeListeners = true;
            hasItemDespawnListeners = true;
            hasHopperInventorySearchListeners = true;
            hasInventoryPickupItemListeners = true;
            return;
        }
        hasBlockPhysicsListeners = BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockRedstoneListeners = BlockRedstoneEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockFromToListeners = BlockFromToEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasFluidLevelChangeListeners = FluidLevelChangeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockGrowListeners = BlockGrowEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockSpreadListeners = BlockSpreadEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockFormListeners = org.bukkit.event.block.BlockFormEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasMoistureChangeListeners = MoistureChangeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasLeavesDecayListeners = LeavesDecayEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasEntityExplodeListeners = EntityExplodeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockExplodeListeners = BlockExplodeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasTntPrimeListeners = TNTPrimeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockIgniteListeners = BlockIgniteEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasPreCreatureSpawnListeners = PreCreatureSpawnEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasEntityPathfindListeners = EntityPathfindEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasEntityAirChangeListeners = EntityAirChangeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasEntityTargetListeners = EntityTargetEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasPlayerMoveListeners = PlayerMoveEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasPlayerVelocityListeners = PlayerVelocityEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasPlayerNaturallySpawnCreaturesListeners = PlayerNaturallySpawnCreaturesEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockBreakBlockListeners = BlockBreakBlockEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockPistonExtendListeners = BlockPistonExtendEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasBlockPistonRetractListeners = BlockPistonRetractEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasItemMergeListeners = ItemMergeEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasItemDespawnListeners = ItemDespawnEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasHopperInventorySearchListeners = HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length > 0;
        hasInventoryPickupItemListeners = InventoryPickupItemEvent.getHandlerList().getRegisteredListeners().length > 0;
    }

    public static int getBypassedCount() {
        if (!UnstableMCConfig.eventFastPaths) {
            return 0;
        }
        int count = 0;
        if (!hasBlockPhysicsListeners) count++;
        if (!hasBlockRedstoneListeners) count++;
        if (!hasBlockFromToListeners) count++;
        if (!hasFluidLevelChangeListeners) count++;
        if (!hasBlockGrowListeners) count++;
        if (!hasBlockSpreadListeners) count++;
        if (!hasBlockFormListeners) count++;
        if (!hasMoistureChangeListeners) count++;
        if (!hasLeavesDecayListeners) count++;
        if (!hasEntityExplodeListeners) count++;
        if (!hasBlockExplodeListeners) count++;
        if (!hasTntPrimeListeners) count++;
        if (!hasBlockIgniteListeners) count++;
        if (!hasPreCreatureSpawnListeners) count++;
        if (!hasEntityPathfindListeners) count++;
        if (!hasEntityAirChangeListeners) count++;
        if (!hasEntityTargetListeners) count++;
        if (!hasPlayerMoveListeners) count++;
        if (!hasPlayerVelocityListeners) count++;
        if (!hasPlayerNaturallySpawnCreaturesListeners) count++;
        if (!hasBlockBreakBlockListeners) count++;
        if (!hasBlockPistonExtendListeners) count++;
        if (!hasBlockPistonRetractListeners) count++;
        if (!hasItemMergeListeners) count++;
        if (!hasItemDespawnListeners) count++;
        if (!hasHopperInventorySearchListeners) count++;
        if (!hasInventoryPickupItemListeners) count++;
        return count;
    }

    public static int getTotalCount() {
        return 27;
    }
}
