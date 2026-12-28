package io.github.odieusg.bottledwisdom.forge;

import io.github.odieusg.bottledwisdom.compat.Compat;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.XpStore;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Stored XP on Forge: a capability on container blocks, and the entity's own persistent data on
 * minecarts and boats. Both are saved with the world.
 */
public final class ForgeXpStore implements XpStore {
    private static final String ENTITY_KEY = BottledWisdom.MOD_ID + ":xp";

    @Override
    public int get(BlockEntity blockEntity) {
        return blockEntity.getCapability(XpHolder.CAPABILITY).map(holder -> holder.xp).orElse(0);
    }

    @Override
    public void set(BlockEntity blockEntity, int xp) {
        blockEntity.getCapability(XpHolder.CAPABILITY).ifPresent(holder -> holder.xp = Math.max(0, xp));
        blockEntity.setChanged();
    }

    @Override
    public int get(Entity entity) {
        return Compat.getInt(entity.getPersistentData(), ENTITY_KEY, 0);
    }

    @Override
    public void set(Entity entity, int xp) {
        CompoundTag data = entity.getPersistentData();
        if (xp <= 0) {
            data.remove(ENTITY_KEY);
        } else {
            data.putInt(ENTITY_KEY, xp);
        }
    }
}
