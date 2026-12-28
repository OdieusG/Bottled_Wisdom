package io.github.odieusg.bottledwisdom.compat;

import net.minecraft.util.Unit;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.List;
import java.util.Optional;

/** Makes a drinkable potion look like a Bottle o' Enchanting on vanilla clients (1.21.4). */
public final class BottleCompat {
    /** Yellow-green, like the liquid in a Bottle o' Enchanting. */
    private static final int COLOR = 0xA6E03C;

    private BottleCompat() {
    }

    public static void style(ItemStack bottle) {
        bottle.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(COLOR), List.of(), Optional.empty()));
        bottle.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        try {
            // 1.21.4 and later draw it with the Bottle o' Enchanting model; 1.21.2 and 1.21.3 keep the tinted potion.
            bottle.set(DataComponents.ITEM_MODEL, ResourceLocation.withDefaultNamespace("experience_bottle"));
        } catch (NoSuchFieldError olderThan1214) {
            // no item model component on this version
        }
    }
}
