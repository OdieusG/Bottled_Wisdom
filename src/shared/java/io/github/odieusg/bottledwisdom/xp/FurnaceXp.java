package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.compat.FurnaceCompat;
import io.github.odieusg.bottledwisdom.core.XpMath;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Reads the XP a vanilla furnace is already holding for its smelted items.
 * Vanilla pays it out when a player takes the output or breaks the furnace;
 * BottledWisdom reads the same tally and moves it into its own store on fill.
 */
public final class FurnaceXp {
    /** While set, the furnace's XP payout is added up here instead of spawning orbs. */
    public static final ThreadLocal<double[]> CAPTURE = new ThreadLocal<>();

    private FurnaceXp() {
    }

    /** The furnace's vanilla XP tally, as a decimal amount. */
    public static double tally(AbstractFurnaceBlockEntity furnace, ServerLevel level) {
        double[] total = {0};
        CAPTURE.set(total);
        try {
            furnace.getRecipesToAwardAndPopExperience(level, Vec3.ZERO);
        } finally {
            CAPTURE.remove();
        }
        return total[0];
    }

    /** Moves the vanilla tally into BottledWisdom's store, rounding the way vanilla does. */
    public static void absorbTally(AbstractFurnaceBlockEntity furnace, ServerLevel level) {
        double tally = tally(furnace, level);
        if (tally <= 0) {
            return;
        }
        int whole = XpMath.roundLikeVanilla(tally, level.getRandom().nextDouble());
        XpStore store = BottledWisdomRuntime.store();
        store.set(furnace, XpMath.add(store.get(furnace), whole));
        FurnaceCompat.clearRecipesUsed(furnace);
        furnace.setChanged();
    }
}
