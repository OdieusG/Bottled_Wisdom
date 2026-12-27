package io.github.odieusg.odiecraft.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

/** Bottles o' Enchanting carrying an exact XP amount, with a lore line vanilla clients show. */
public final class PaperBottles {
    private final NamespacedKey key;

    public PaperBottles(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "bottle_xp");
    }

    public ItemStack create(int xp) {
        ItemStack bottle = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta meta = bottle.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, xp);
        meta.lore(List.of(Component.text("Holds " + xp + " XP", NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false)));
        bottle.setItemMeta(meta);
        return bottle;
    }

    /** The exact XP a bottle carries, or -1 for an ordinary bottle. */
    public int amount(ItemStack stack) {
        if (stack == null || stack.getType() != Material.EXPERIENCE_BOTTLE || !stack.hasItemMeta()) {
            return -1;
        }
        Integer xp = stack.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        return xp == null || xp <= 0 ? -1 : xp;
    }
}
