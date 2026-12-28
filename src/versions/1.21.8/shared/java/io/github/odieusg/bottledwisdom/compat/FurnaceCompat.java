package io.github.odieusg.bottledwisdom.compat;

import io.github.odieusg.bottledwisdom.mixin.FurnaceRecipesAccessor;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public final class FurnaceCompat {
    private FurnaceCompat() {
    }

    public static void clearRecipesUsed(AbstractFurnaceBlockEntity furnace) {
        ((FurnaceRecipesAccessor) furnace).bottledwisdom$getRecipesUsed().clear();
    }
}
