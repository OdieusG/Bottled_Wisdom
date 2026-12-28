package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.compat.BottleCompat;
import io.github.odieusg.bottledwisdom.compat.Compat;
import net.minecraft.server.level.ServerPlayer;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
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
 * Filled XP bottles: drinkable potions that look like a Bottle o' Enchanting and carry an exact XP
 * amount. The amount is hidden item data the server reads; the lore line is what vanilla clients
 * show in the tooltip. Drinking one gives that much XP.
 */
public final class XpBottles {
    /** Item data key, e.g. "bottledwisdom_xp". */
    public static final String TAG = BottledWisdom.MOD_ID + "_xp";

    private XpBottles() {
    }

    public static ItemStack create(int xp) {
        // A potion, so vanilla clients drink it (a Bottle o' Enchanting can only be thrown).
        ItemStack bottle = new ItemStack(Items.POTION);
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG, xp);
        bottle.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        bottle.set(DataComponents.CUSTOM_NAME, Component.translatable("item.minecraft.experience_bottle")
                .withStyle(style -> style.withItalic(false)));
        bottle.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        BottleCompat.style(bottle);
        bottle.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("Holds " + xp + " XP")
                        .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY))
        )));
        return bottle;
    }

    /** The exact XP a bottle carries, or -1 for an ordinary bottle. */
    public static int amount(ItemStack stack) {
        // Bottles filled before they became drinkable are Bottles o' Enchanting and are still thrown.
        if (stack == null || !(stack.is(Items.POTION) || stack.is(Items.EXPERIENCE_BOTTLE))) {
            return -1;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return -1;
        }
        int xp = Compat.getInt(data.copyTag(), TAG, -1);
        return xp > 0 ? xp : -1;
    }

    /** Called when a player finishes drinking: a filled bottle gives its exact amount. */
    public static void drink(ServerPlayer player, ItemStack stack) {
        if (stack.is(Items.POTION)) {
            int xp = amount(stack);
            if (xp > 0) {
                player.giveExperiencePoints(xp);
            }
        }
    }
}
