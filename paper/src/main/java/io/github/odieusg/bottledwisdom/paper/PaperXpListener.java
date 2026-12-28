package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Player clicks on containers. Runs at HIGH priority and skips events another plugin
 * (land claims, protection) has already cancelled.
 */
public final class PaperXpListener implements Listener {
    /** How long after a fill the follow-up item use is refused. */
    private static final long FILL_GUARD_TICKS = 4;
    private final java.util.Map<java.util.UUID, Long> justFilled = new java.util.HashMap<>();

    private final PaperXp xp;
    private final PaperBottles bottles;

    public PaperXpListener(PaperXp xp, PaperBottles bottles) {
        this.xp = xp;
        this.bottles = bottles;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractBlock(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Block block = event.getClickedBlock();
        if (!xp.canStore(block)) {
            return;
        }
        Player player = event.getPlayer();
        if (isShowAmountClick(player, event.getHand())) {
            player.sendActionBar(Component.text(xp.amountMessage(xp.stored(block), xp.capacity(block))));
            event.setCancelled(true);
            return;
        }
        if (isFillClick(player, event.getHand()) && xp.stored(block) >= 1) {
            giveBottle(player, event.getHand(), xp.take(block, xp.settings().maxPerBottle()));
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (!xp.canStore(event.getRightClicked())) {
            return;
        }
        Player player = event.getPlayer();
        if (isShowAmountClick(player, event.getHand())) {
            player.sendActionBar(Component.text(xp.amountMessage(xp.stored(event.getRightClicked()), xp.settings().maxStoredPerBlock())));
            event.setCancelled(true);
            return;
        }
        if (isFillClick(player, event.getHand()) && xp.stored(event.getRightClicked()) >= 1) {
            giveBottle(player, event.getHand(), xp.take(event.getRightClicked(), xp.settings().maxPerBottle()));
            event.setCancelled(true);
        }
    }

    /** A bottle filled by BottledWisdom gives exactly the XP written on it. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onBottleBreak(ExpBottleEvent event) {
        int stored = bottles.amount(event.getEntity().getItem());
        if (stored > 0) {
            event.setExperience(stored);
        }
    }

    /** Drinking a filled bottle gives its exact stored amount. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrink(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item.getType() != Material.POTION) {
            return;
        }
        int stored = bottles.amount(item);
        if (stored > 0) {
            event.getPlayer().giveExp(stored);
        }
    }

    /** Glass bottle in this hand, sneaking if the config asks for it, and allowed to fill. */
    private boolean isFillClick(Player player, EquipmentSlot hand) {
        if (hand == null || player.getInventory().getItem(hand).getType() != Material.GLASS_BOTTLE) {
            return false;
        }
        if (xp.settings().fillNeedsSneak() && !player.isSneaking()) {
            return false;
        }
        return !xp.settings().fillNeedsPermission() || player.hasPermission(BottledWisdom.MOD_ID + ".fill");
    }

    /** Swaps one glass bottle in the hand for a filled bottle and plays the fill sound. */
    private void giveBottle(Player player, EquipmentSlot hand, int amount) {
        if (amount <= 0) {
            return;
        }
        ItemStack held = player.getInventory().getItem(hand);
        ItemStack filled = bottles.create(amount);
        if (held.getAmount() <= 1) {
            player.getInventory().setItem(hand, filled);
        } else {
            held.setAmount(held.getAmount() - 1);
            player.getInventory().addItem(filled).values()
                    .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        }
        justFilled.put(player.getUniqueId(), player.getWorld().getGameTime());
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_BOTTLE_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    /**
     * A vanilla client sends an item use right after the click that filled a bottle; on the server
     * that would start drinking the new bottle and empty it a moment later. Refuse that use.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onUseRightAfterFill(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        Long filledAt = justFilled.get(player.getUniqueId());
        if (filledAt == null) {
            return;
        }
        if (player.getWorld().getGameTime() - filledAt > FILL_GUARD_TICKS) {
            justFilled.remove(player.getUniqueId());
            return;
        }
        if (bottles.amount(event.getItem()) > 0) {
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
        }
    }

    private boolean isShowAmountClick(Player player, EquipmentSlot hand) {
        return xp.settings().actionBar()
                && hand == EquipmentSlot.HAND
                && player.isSneaking()
                && player.getInventory().getItemInMainHand().getType().isAir()
                && player.getInventory().getItemInOffHand().getType().isAir();
    }
}
