package io.github.odieusg.bottledwisdom.compat;

import net.minecraft.util.Unit;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.List;
import java.util.Optional;

/** Makes a drinkable potion look like a Bottle o' Enchanting on vanilla clients (1.21.1). */
public final class BottleCompat {
    /** Yellow-green, like the liquid in a Bottle o' Enchanting. */
    private static final int COLOR = 0xA6E03C;

    private BottleCompat() {
    }

    public static void style(ItemStack bottle) {
        // No item model component before 1.21.4: tint the potion like a Bottle o' Enchanting instead.
        bottle.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(COLOR), List.of()));
        bottle.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
    }
}
