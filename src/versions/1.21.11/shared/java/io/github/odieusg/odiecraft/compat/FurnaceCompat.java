package io.github.odieusg.odiecraft.compat;

import io.github.odieusg.odiecraft.mixin.FurnaceRecipesAccessor;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public final class FurnaceCompat {
    private FurnaceCompat() {
    }

    public static void clearRecipesUsed(AbstractFurnaceBlockEntity furnace) {
        ((FurnaceRecipesAccessor) furnace).odiecraft$getRecipesUsed().clear();
    }
}
