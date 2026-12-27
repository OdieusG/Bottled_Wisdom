package io.github.odieusg.odiecraft.paper;

import io.github.odieusg.odiecraft.core.XpMath;
import io.github.odieusg.odiecraft.core.XpSettings;
import org.bukkit.Server;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Furnace;
import org.bukkit.block.Lectern;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Vehicle;
import org.bukkit.inventory.CookingRecipe;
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

    public int stored(Block block) {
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

    public String amountMessage(int stored) {
        return "Stored XP: " + stored + " / " + settings.maxStoredPerBlock();
    }
}
