package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.XpMath;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Reads and takes stored XP, including a furnace's vanilla tally. */
public final class XpAccess {
    private XpAccess() {
    }

    /**
     * The other half of a double chest when the halves share one pool, otherwise null.
     */
    public static BlockEntity pooledPartner(BlockEntity blockEntity, ServerLevel level) {
        if (!(blockEntity instanceof ChestBlockEntity) || !BottledWisdomRuntime.settings().doubleChestSharedPool()) {
            return null;
        }
        BlockState state = blockEntity.getBlockState();
        if (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
            return null;
        }
        BlockPos partnerPos = blockEntity.getBlockPos().relative(ChestBlock.getConnectedDirection(state));
        BlockEntity partner = level.getBlockEntity(partnerPos);
        return partner instanceof ChestBlockEntity ? partner : null;
    }

    /** The most this block (or its double chest pool) can hold. */
    public static int capacity(BlockEntity blockEntity, ServerLevel level) {
        int cap = BottledWisdomRuntime.settings().maxStoredPerBlock();
        return pooledPartner(blockEntity, level) != null ? XpMath.add(cap, cap) : cap;
    }

    /** Whole XP a block holds right now: BottledWisdom's store plus a furnace's vanilla tally. */
    public static int stored(BlockEntity blockEntity, ServerLevel level) {
        BlockEntity partner = pooledPartner(blockEntity, level);
        if (partner != null) {
            return XpMath.add(BottledWisdomRuntime.store().get(blockEntity), BottledWisdomRuntime.store().get(partner));
        }
        int own = BottledWisdomRuntime.store().get(blockEntity);
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace
                && BottledWisdomRuntime.settings().furnacesStoreSmeltingXp()) {
            own = XpMath.add(own, (int) Math.floor(FurnaceXp.tally(furnace, level)));
        }
        return own;
    }

    public static int stored(Entity entity) {
        return BottledWisdomRuntime.store().get(entity);
    }

    /** Takes up to {@code max} XP and returns how much was taken. */
    public static int take(BlockEntity blockEntity, ServerLevel level, int max) {
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace
                && BottledWisdomRuntime.settings().furnacesStoreSmeltingXp()) {
            FurnaceXp.absorbTally(furnace, level);
        }
        XpStore store = BottledWisdomRuntime.store();
        int taken = XpMath.bottleTake(store.get(blockEntity), max);
        if (taken > 0) {
            store.set(blockEntity, store.get(blockEntity) - taken);
        }
        BlockEntity partner = pooledPartner(blockEntity, level);
        if (partner != null && taken < max) {
            int more = XpMath.bottleTake(store.get(partner), max - taken);
            if (more > 0) {
                store.set(partner, store.get(partner) - more);
                taken += more;
            }
        }
        return taken;
    }

    /** Adds up to {@code amount} XP, filling a double chest's other half when this one is full. */
    public static int add(BlockEntity blockEntity, ServerLevel level, int amount) {
        XpStore store = BottledWisdomRuntime.store();
        int cap = BottledWisdomRuntime.settings().maxStoredPerBlock();
        int added = Math.min(amount, XpMath.room(store.get(blockEntity), cap));
        if (added > 0) {
            store.set(blockEntity, store.get(blockEntity) + added);
        }
        BlockEntity partner = pooledPartner(blockEntity, level);
        if (partner != null && added < amount) {
            int more = Math.min(amount - added, XpMath.room(store.get(partner), cap));
            if (more > 0) {
                store.set(partner, store.get(partner) + more);
                added += more;
            }
        }
        return added;
    }

    public static int take(Entity entity, int max) {
        XpStore store = BottledWisdomRuntime.store();
        int taken = XpMath.bottleTake(store.get(entity), max);
        if (taken > 0) {
            store.set(entity, store.get(entity) - taken);
        }
        return taken;
    }
}
