package io.github.odieusg.odiecraft.xp;

import io.github.odieusg.odiecraft.core.XpMath;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Reads and takes stored XP, including a furnace's vanilla tally. */
public final class XpAccess {
    private XpAccess() {
    }

    /** Whole XP a block holds right now: OdieCraft's store plus a furnace's vanilla tally. */
    public static int stored(BlockEntity blockEntity, ServerLevel level) {
        int own = OdieCraftRuntime.store().get(blockEntity);
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace
                && OdieCraftRuntime.settings().furnacesStoreSmeltingXp()) {
            own = XpMath.add(own, (int) Math.floor(FurnaceXp.tally(furnace, level)));
        }
        return own;
    }

    public static int stored(Entity entity) {
        return OdieCraftRuntime.store().get(entity);
    }

    /** Takes up to {@code max} XP and returns how much was taken. */
    public static int take(BlockEntity blockEntity, ServerLevel level, int max) {
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace
                && OdieCraftRuntime.settings().furnacesStoreSmeltingXp()) {
            FurnaceXp.absorbTally(furnace, level);
        }
        XpStore store = OdieCraftRuntime.store();
        int taken = XpMath.bottleTake(store.get(blockEntity), max);
        if (taken > 0) {
            store.set(blockEntity, store.get(blockEntity) - taken);
            blockEntity.setChanged();
        }
        return taken;
    }

    public static int take(Entity entity, int max) {
        XpStore store = OdieCraftRuntime.store();
        int taken = XpMath.bottleTake(store.get(entity), max);
        if (taken > 0) {
            store.set(entity, store.get(entity) - taken);
        }
        return taken;
    }
}
