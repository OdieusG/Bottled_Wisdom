package io.github.odieusg.odiecraft.paper;

import net.kyori.adventure.text.Component;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

/**
 * Player clicks on containers. Runs at HIGH priority and skips events another plugin
 * (land claims, protection) has already cancelled.
 */
public final class PaperXpListener implements Listener {
    private final PaperXp xp;

    public PaperXpListener(PaperXp xp) {
        this.xp = xp;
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
            player.sendActionBar(Component.text(xp.amountMessage(xp.stored(block))));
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
            player.sendActionBar(Component.text(xp.amountMessage(xp.stored(event.getRightClicked()))));
            event.setCancelled(true);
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
