package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.XpSettings;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * While a player sneaks and looks at a container that holds XP, its stored amount shows on the
 * action bar, refreshed every few ticks and cleared when they stop.
 */
final class PaperLookPopupTask implements Runnable {
    /** Survival block reach, rounded up. */
    private static final int REACH = 5;

    private final PaperXp xp;
    private final Server server;
    private final Set<UUID> showing = new HashSet<>();

    PaperLookPopupTask(PaperXp xp, Server server) {
        this.xp = xp;
        this.server = server;
    }

    @Override
    public void run() {
        XpSettings settings = xp.settings();
        boolean on = settings.enabled() && settings.sneakLookPopup();
        for (Player player : server.getOnlinePlayers()) {
            Block target = on && player.isSneaking() ? player.getTargetBlockExact(REACH) : null;
            if (target != null && xp.canStore(target)) {
                player.sendActionBar(Component.text(xp.amountMessage(xp.stored(target), xp.capacity(target))));
                showing.add(player.getUniqueId());
            } else if (showing.remove(player.getUniqueId())) {
                player.sendActionBar(Component.empty());
            }
        }
    }
}
