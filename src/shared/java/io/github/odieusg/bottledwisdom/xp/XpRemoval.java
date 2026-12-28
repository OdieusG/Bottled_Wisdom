package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.XpMath;
import io.github.odieusg.bottledwisdom.core.XpSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * What happens to stored XP when its block or entity goes away: it drops as orbs,
 * and an explosion drops only explosion_keep_percent of it.
 */
public final class XpRemoval {
    private static final ThreadLocal<Boolean> EXPLODING = ThreadLocal.withInitial(() -> false);

    private XpRemoval() {
    }

    /** Called just before an explosion destroys the block at {@code pos}. */
    public static void beginExplosion(ServerLevel level, BlockPos pos) {
        EXPLODING.set(true);
        if (!BottledWisdomRuntime.ready() || !BottledWisdomRuntime.settings().enabled()) {
            return;
        }
        // Move a furnace's vanilla XP into the store so the explosion rule covers it too.
        if (level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace
                && BottledWisdomRuntime.settings().furnacesStoreSmeltingXp()) {
            FurnaceXp.absorbTally(furnace, level);
        }
    }

    public static void beginExplosion() {
        EXPLODING.set(true);
    }

    public static void endExplosion() {
        EXPLODING.set(false);
    }

    public static void blockEntityRemoved(ServerLevel level, BlockEntity blockEntity) {
        if (blockEntity == null || !BottledWisdomRuntime.ready()) {
            return;
        }
        XpStore store = BottledWisdomRuntime.store();
        int stored = store.get(blockEntity);
        if (stored <= 0) {
            return;
        }
        store.set(blockEntity, 0);
        drop(level, Vec3.atCenterOf(blockEntity.getBlockPos()), stored);
    }

    public static void entityKilled(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level) || !BottledWisdomRuntime.ready()) {
            return;
        }
        XpStore store = BottledWisdomRuntime.store();
        int stored = store.get(entity);
        if (stored <= 0) {
            return;
        }
        store.set(entity, 0);
        drop(level, entity.position(), stored);
    }

    private static void drop(ServerLevel level, Vec3 at, int stored) {
        XpSettings settings = BottledWisdomRuntime.settings();
        int amount;
        if (EXPLODING.get()) {
            amount = XpMath.explosionDrop(stored, settings.explosionKeepPercent());
        } else {
            amount = settings.breakDropsOrbs() ? stored : 0;
        }
        if (amount > 0) {
            ExperienceOrb.award(level, at, amount);
        }
    }
}
