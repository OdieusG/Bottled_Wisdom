package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.XpSettings;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;

/** Two filled bottles in an anvil combine into one holding both amounts, if it fits in one bottle. */
final class PaperAnvilListener implements Listener {
    private final PaperXp xp;
    private final PaperBottles bottles;

    PaperAnvilListener(PaperXp xp, PaperBottles bottles) {
        this.xp = xp;
        this.bottles = bottles;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepare(PrepareAnvilEvent event) {
        XpSettings settings = xp.settings();
        if (!settings.enabled() || !settings.anvilCombine()) {
            return;
        }
        AnvilInventory inventory = event.getInventory();
        ItemStack left = inventory.getItem(0);
        ItemStack right = inventory.getItem(1);
        if (left == null || right == null || left.getType() != Material.POTION || right.getType() != Material.POTION
                || left.getAmount() != 1 || right.getAmount() != 1) {
            return;
        }
        int a = bottles.amount(left);
        int b = bottles.amount(right);
        if (a <= 0 || b <= 0 || a + b > settings.maxPerBottle()) {
            return;
        }
        event.setResult(bottles.create(a + b));
        event.getView().setRepairCost(settings.anvilCombineCost());
        event.getView().setRepairItemCountCost(1);
    }
}
