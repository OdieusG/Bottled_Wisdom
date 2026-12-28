package io.github.odieusg.bottledwisdom.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.Color;
import java.lang.reflect.Method;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

/**
 * Filled XP bottles: drinkable potions that look like a Bottle o' Enchanting, carrying an exact XP
 * amount, with a lore line vanilla clients show. Drinking one gives that much XP.
 */
public final class PaperBottles {
    private final NamespacedKey key;

    public PaperBottles(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "bottle_xp");
    }

    public ItemStack create(int xp) {
        // A potion, so vanilla clients drink it (a Bottle o' Enchanting can only be thrown).
        ItemStack bottle = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) bottle.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, xp);
        meta.displayName(Component.translatable("item.minecraft.experience_bottle")
                .decoration(TextDecoration.ITALIC, false));
        // Yellow-green, like the liquid in a Bottle o' Enchanting (shown where the model below isn't available).
        meta.setColor(Color.fromRGB(0xA6E03C));
        meta.setEnchantmentGlintOverride(true);
        hidePotionTooltip(meta);
        useBottleModel(meta);
        meta.lore(List.of(Component.text("Holds " + xp + " XP", NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false)));
        bottle.setItemMeta(meta);
        return bottle;
    }

    /** The exact XP a bottle carries, or -1 for an ordinary bottle. */
    public int amount(ItemStack stack) {
        // Bottles filled before they became drinkable are Bottles o' Enchanting and are still thrown.
        if (stack == null || !(stack.getType() == Material.POTION || stack.getType() == Material.EXPERIENCE_BOTTLE)
                || !stack.hasItemMeta()) {
            return -1;
        }
        Integer xp = stack.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        return xp == null || xp <= 0 ? -1 : xp;
    }

    /** Hides the potion's "No Effects" line. */
    private static void hidePotionTooltip(ItemMeta meta) {
        try {
            meta.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        } catch (RuntimeException | LinkageError unsupported) {
            // not on this server version; the line just shows
        }
    }

    /** On 1.21.4 and later, draws the potion with the Bottle o' Enchanting model. */
    private static void useBottleModel(ItemMeta meta) {
        try {
            Method setItemModel = ItemMeta.class.getMethod("setItemModel", NamespacedKey.class);
            setItemModel.invoke(meta, NamespacedKey.minecraft("experience_bottle"));
        } catch (ReflectiveOperationException olderServer) {
            // 1.21.1 to 1.21.3: the tinted potion stays
        }
    }
}
