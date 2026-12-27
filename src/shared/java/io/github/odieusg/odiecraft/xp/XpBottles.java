package io.github.odieusg.odiecraft.xp;

import io.github.odieusg.odiecraft.compat.Compat;
import io.github.odieusg.odiecraft.core.OdieCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

/**
 * Bottles o' Enchanting that carry an exact XP amount. The amount is hidden item data the
 * server reads; the lore line is what vanilla clients show in the tooltip.
 */
public final class XpBottles {
    /** Item data key, e.g. "odiecraft_xp". */
    public static final String TAG = OdieCraft.MOD_ID + "_xp";

    private XpBottles() {
    }

    public static ItemStack create(int xp) {
        ItemStack bottle = new ItemStack(Items.EXPERIENCE_BOTTLE);
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG, xp);
        bottle.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        bottle.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("Holds " + xp + " XP")
                        .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY))
        )));
        return bottle;
    }

    /** The exact XP a bottle carries, or -1 for an ordinary bottle. */
    public static int amount(ItemStack stack) {
        if (stack == null || !stack.is(Items.EXPERIENCE_BOTTLE)) {
            return -1;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return -1;
        }
        int xp = Compat.getInt(data.copyTag(), TAG, -1);
        return xp > 0 ? xp : -1;
    }
}
