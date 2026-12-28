package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.XpSettings;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Two filled bottles in an anvil combine into one holding both amounts, if it fits in one bottle. */
public final class XpAnvil {
    private XpAnvil() {
    }

    /** The combined bottle, or null when these two inputs don't combine. */
    public static ItemStack combine(ItemStack left, ItemStack right) {
        if (!BottledWisdomRuntime.ready()) {
            return null;
        }
        XpSettings settings = BottledWisdomRuntime.settings();
        if (!settings.enabled() || !settings.anvilCombine()) {
            return null;
        }
        if (!left.is(Items.POTION) || !right.is(Items.POTION) || left.getCount() != 1 || right.getCount() != 1) {
            return null;
        }
        int a = XpBottles.amount(left);
        int b = XpBottles.amount(right);
        if (a <= 0 || b <= 0 || a + b > settings.maxPerBottle()) {
            return null;
        }
        return XpBottles.create(a + b);
    }
}
