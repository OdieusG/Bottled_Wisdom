package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.XpSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/** XP moving between blocks: hopper chains and dispensers filling bottles. */
public final class PaperTransferListener implements Listener {
    private final Plugin plugin;
    private final PaperXp xp;
    private final PaperBottles bottles;

    public PaperTransferListener(Plugin plugin, PaperXp xp, PaperBottles bottles) {
        this.plugin = plugin;
        this.xp = xp;
        this.bottles = bottles;
    }

    /** When a hopper moves items, the XP follows from the source block to the destination. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHopperMove(InventoryMoveItemEvent event) {
        XpSettings settings = xp.settings();
        if (!settings.enabled() || !settings.hopperChains()) {
            return;
        }
        Block from = blockOf(event.getSource());
        Block to = blockOf(event.getDestination());
        if (from == null || to == null || !xp.canStore(from) || !xp.canStore(to)) {
            return;
        }
        int available = xp.stored(from);
        int limit = settings.hopperXpPerMove() > 0 ? settings.hopperXpPerMove() : Integer.MAX_VALUE;
        int room = Math.max(0, xp.capacity(to) - xp.stored(to));
        int amount = Math.min(Math.min(available, limit), room);
        if (amount <= 0) {
            return;
        }
        int taken = xp.take(from, amount);
        int added = xp.add(to, taken);
        if (added < taken) {
            xp.add(from, taken - added);
        }
    }

    /**
     * A dispenser holding glass bottles and facing a container with XP fills a bottle
     * instead of dispensing, whichever slot it picked (same as Fabric and NeoForge).
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent event) {
        XpSettings settings = xp.settings();
        Block block = event.getBlock();
        if (!settings.enabled() || !settings.dispensersFillBottles()
                || block.getType() != Material.DISPENSER
                || !(block.getBlockData() instanceof Directional directional)
                || !(block.getState(false) instanceof Dispenser dispenser)) {
            return;
        }
        Block target = block.getRelative(directional.getFacing());
        if (!xp.canStore(target) || xp.stored(target) < 1) {
            return;
        }
        if (dispenser.getInventory().first(Material.GLASS_BOTTLE) < 0) {
            return;
        }
        int amount = xp.take(target, settings.maxPerBottle());
        if (amount <= 0) {
            return;
        }
        event.setCancelled(true);
        // Swap the bottle on the next tick: some Paper builds rewrite the dispenser's slots after a
        // cancelled dispense, which lost a bottle added during the event.
        plugin.getServer().getScheduler().runTask(plugin, () -> fillBottle(block, target, amount));
    }

    private void fillBottle(Block block, Block target, int amount) {
        if (!(block.getState(false) instanceof Dispenser dispenser)) {
            xp.add(target, amount);
            return;
        }
        Inventory inventory = dispenser.getInventory();
        int slot = inventory.first(Material.GLASS_BOTTLE);
        if (slot < 0) {
            xp.add(target, amount);
            return;
        }
        ItemStack glass = inventory.getItem(slot);
        glass.setAmount(glass.getAmount() - 1);
        inventory.setItem(slot, glass.getAmount() > 0 ? glass : null);
        for (ItemStack leftover : inventory.addItem(bottles.create(amount)).values()) {
            target.getWorld().dropItemNaturally(target.getLocation().add(0.5, 0.5, 0.5), leftover);
        }
    }

    private static Block blockOf(Inventory inventory) {
        Location location = inventory.getLocation();
        return location == null ? null : location.getBlock();
    }
}
