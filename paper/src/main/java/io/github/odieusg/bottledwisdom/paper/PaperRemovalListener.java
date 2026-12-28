package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.XpMath;
import com.destroystokyo.paper.event.block.BlockDestroyEvent;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Stored XP drops as orbs when its block or vehicle is destroyed; explosions drop only
 * explosion_keep_percent of it.
 */
public final class PaperRemovalListener implements Listener {
    private final PaperXp xp;
    /** Vehicles caught in an explosion, with the server tick it happened on. */
    private final Map<Entity, Integer> explodedVehicles = new WeakHashMap<>();

    public PaperRemovalListener(PaperXp xp) {
        this.xp = xp;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        dropBroken(event.getBlock());
    }

    /** Blocks the game itself destroys, such as /setblock ... destroy. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDestroy(BlockDestroyEvent event) {
        dropBroken(event.getBlock());
    }

    private void dropBroken(Block block) {
        int stored = xp.store().get(block);
        if (stored <= 0) {
            return;
        }
        xp.store().set(block, 0);
        if (xp.settings().breakDropsOrbs()) {
            spawnOrbs(block.getLocation().add(0.5, 0.5, 0.5), stored);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        explode(event.blockList(), event.getBlock().getLocation(), event.getYield());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        explode(event.blockList(), event.getLocation(), event.getYield());
    }

    /** Fires before TNT or a creeper explodes, before nearby vehicles take damage. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        markVehicles(event.getEntity().getLocation(), event.getRadius());
    }

    /** A minecart or boat with a chest that is destroyed or killed. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRemove(EntityRemoveEvent event) {
        if (event.getCause() != EntityRemoveEvent.Cause.DEATH) {
            return;
        }
        Entity vehicle = event.getEntity();
        int stored = xp.store().get(vehicle);
        if (stored <= 0) {
            return;
        }
        xp.store().set(vehicle, 0);
        Integer explodedAt = explodedVehicles.remove(vehicle);
        int amount;
        if (explodedAt != null && explodedAt == xp.server().getCurrentTick()) {
            amount = XpMath.explosionDrop(stored, xp.settings().explosionKeepPercent());
        } else {
            amount = xp.settings().breakDropsOrbs() ? stored : 0;
        }
        spawnOrbs(vehicle.getLocation(), amount);
    }

    private void explode(List<Block> blocks, Location center, float yield) {
        int keep = xp.settings().explosionKeepPercent();
        for (Block block : blocks) {
            int stored = xp.store().get(block);
            if (block.getState(false) instanceof Furnace furnace && xp.settings().furnacesStoreSmeltingXp()) {
                double tally = PaperXp.furnaceTally(furnace);
                if (tally > 0) {
                    stored = XpMath.add(stored, XpMath.roundLikeVanilla(tally, ThreadLocalRandom.current().nextDouble()));
                    furnace.setRecipesUsed(Map.of());
                }
            }
            if (stored <= 0) {
                continue;
            }
            xp.store().set(block, 0);
            spawnOrbs(block.getLocation().add(0.5, 0.5, 0.5), XpMath.explosionDrop(stored, keep));
        }
        markVehicles(center, Math.max(4.0F, yield * 8.0F));
    }

    /** Remembers vehicles near a blast, so their destruction this tick counts as an explosion. */
    private void markVehicles(Location center, float power) {
        double radius = power * 2.0;
        int tick = xp.server().getCurrentTick();
        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (xp.store().get(entity) > 0) {
                explodedVehicles.put(entity, tick);
            }
        }
    }

    private static void spawnOrbs(Location at, int amount) {
        if (amount <= 0) {
            return;
        }
        at.getWorld().spawn(at, ExperienceOrb.class, orb -> orb.setExperience(amount));
    }
}
