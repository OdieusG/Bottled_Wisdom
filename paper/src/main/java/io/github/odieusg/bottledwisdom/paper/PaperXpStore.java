package io.github.odieusg.bottledwisdom.paper;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Stored XP saved in the block's or entity's persistent data. */
public final class PaperXpStore {
    private final NamespacedKey key;

    public PaperXpStore(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "xp");
    }

    public int get(Block block) {
        BlockState state = block.getState(false);
        if (!(state instanceof TileState tile)) {
            return 0;
        }
        return tile.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    public void set(Block block, int xp) {
        BlockState state = block.getState(false);
        if (state instanceof TileState tile) {
            write(tile.getPersistentDataContainer(), xp);
        }
    }

    public int get(Entity entity) {
        return entity.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    public void set(Entity entity, int xp) {
        write(entity.getPersistentDataContainer(), xp);
    }

    private void write(PersistentDataContainer data, int xp) {
        if (xp <= 0) {
            data.remove(key);
        } else {
            data.set(key, PersistentDataType.INTEGER, xp);
        }
    }
}
