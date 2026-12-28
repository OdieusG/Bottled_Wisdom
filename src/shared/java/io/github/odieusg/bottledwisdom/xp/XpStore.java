package io.github.odieusg.bottledwisdom.xp;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Where BottledWisdom keeps stored XP. Each loader provides it with its own data attachments. */
public interface XpStore {
    int get(BlockEntity blockEntity);

    void set(BlockEntity blockEntity, int xp);

    int get(Entity entity);

    void set(Entity entity, int xp);
}
