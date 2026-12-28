package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.XpMath;
import io.github.odieusg.bottledwisdom.core.XpSettings;
import org.bukkit.Server;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.BlockState;
import org.bukkit.block.Furnace;
import org.bukkit.block.Lectern;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Vehicle;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.DoubleChestInventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Paper version of the shared XP rules: which blocks count, reading and taking XP. */
public final class PaperXp {
    private final XpSettings settings;
    private final PaperXpStore store;
    private final Server server;

    public PaperXp(XpSettings settings, PaperXpStore store, Server server) {
        this.settings = settings;
        this.store = store;
        this.server = server;
    }

    public Server server() {
        return server;
    }

    public XpSettings settings() {
        return settings;
    }

    public PaperXpStore store() {
        return store;
    }

    /** Any block that holds items, except lecterns (not a container in the game's own code). */
    public boolean canStore(Block block) {
        if (!settings.enabled()) {
            return false;
        }
        BlockState state = block.getState(false);
        if (!(state instanceof TileState) || !(state instanceof InventoryHolder) || state instanceof Lectern) {
            return false;
        }
        return !settings.isExcluded(block.getType().getKey().toString());
    }

    public boolean canStore(Entity entity) {
        if (!settings.enabled() || !settings.containerEntities()) {
            return false;
        }
        if (!(entity instanceof Vehicle) || !(entity instanceof InventoryHolder)) {
            return false;
        }
        return !settings.isExcluded(entity.getType().getKey().toString());
    }

    /** The other half of a double chest when the halves share one pool, otherwise null. */
    public Block pooledPartner(Block block) {
        if (!settings.doubleChestSharedPool() || !(block.getState(false) instanceof Chest chest)) {
            return null;
        }
        if (!(chest.getInventory() instanceof DoubleChestInventory inventory)) {
            return null;
        }
        Location left = inventory.getLeftSide().getLocation();
        Location right = inventory.getRightSide().getLocation();
        if (left == null || right == null) {
            return null;
        }
        Block other = left.getBlock().equals(block) ? right.getBlock() : left.getBlock();
        return other.equals(block) ? null : other;
    }

    public int capacity(Block block) {
        int cap = settings.maxStoredPerBlock();
        return pooledPartner(block) != null ? XpMath.add(cap, cap) : cap;
    }

    /** Adds up to {@code amount} XP, filling a double chest's other half when this one is full. */
    public int add(Block block, int amount) {
        int cap = settings.maxStoredPerBlock();
        int added = Math.min(amount, XpMath.room(store.get(block), cap));
        if (added > 0) {
            store.set(block, store.get(block) + added);
        }
        Block partner = pooledPartner(block);
        if (partner != null && added < amount) {
            int more = Math.min(amount - added, XpMath.room(store.get(partner), cap));
            if (more > 0) {
                store.set(partner, store.get(partner) + more);
                added += more;
            }
        }
        return added;
    }

    public int stored(Block block) {
        Block partner = pooledPartner(block);
        if (partner != null) {
            return XpMath.add(store.get(block), store.get(partner));
        }
        int own = store.get(block);
        if (block.getState(false) instanceof Furnace furnace && settings.furnacesStoreSmeltingXp()) {
            own = XpMath.add(own, (int) Math.floor(furnaceTally(furnace)));
        }
        return own;
    }

    public int stored(Entity entity) {
        return store.get(entity);
    }

    public int take(Block block, int max) {
        if (block.getState(false) instanceof Furnace furnace && settings.furnacesStoreSmeltingXp()) {
            double tally = furnaceTally(furnace);
            if (tally > 0) {
                int whole = XpMath.roundLikeVanilla(tally, ThreadLocalRandom.current().nextDouble());
                store.set(block, XpMath.add(store.get(block), whole));
                furnace.setRecipesUsed(Map.of());
            }
        }
        int taken = XpMath.bottleTake(store.get(block), max);
        if (taken > 0) {
            store.set(block, store.get(block) - taken);
        }
        Block partner = pooledPartner(block);
        if (partner != null && taken < max) {
            int more = XpMath.bottleTake(store.get(partner), max - taken);
            if (more > 0) {
                store.set(partner, store.get(partner) - more);
                taken += more;
            }
        }
        return taken;
    }

    public int take(Entity entity, int max) {
        int taken = XpMath.bottleTake(store.get(entity), max);
        if (taken > 0) {
            store.set(entity, store.get(entity) - taken);
        }
        return taken;
    }

    /** The furnace's vanilla XP tally for what it smelted. */
    public static double furnaceTally(Furnace furnace) {
        double total = 0;
        for (Map.Entry<CookingRecipe<?>, Integer> entry : furnace.getRecipesUsed().entrySet()) {
            total += entry.getValue() * entry.getKey().getExperience(); // float math, like vanilla
        }
        return total;
    }

    public String amountMessage(int stored, int capacity) {
        return "Stored XP: " + stored + " / " + capacity;
    }
}
