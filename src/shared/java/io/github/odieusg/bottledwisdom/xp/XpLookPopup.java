package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.XpSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * While a player sneaks and looks at a container that holds XP, its stored amount shows on the
 * action bar, refreshed every few ticks and cleared when they stop.
 */
public final class XpLookPopup {
    private static final int INTERVAL_TICKS = 5;
    private static final Set<UUID> SHOWING = ConcurrentHashMap.newKeySet();

    private XpLookPopup() {
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % INTERVAL_TICKS != 0 || !BottledWisdomRuntime.ready()) {
            return;
        }
        XpSettings settings = BottledWisdomRuntime.settings();
        boolean on = settings.enabled() && settings.sneakLookPopup();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Component message = on && player.isShiftKeyDown() ? lookedAtAmount(player) : null;
            if (message != null) {
                player.sendSystemMessage(message, true);
                SHOWING.add(player.getUUID());
            } else if (SHOWING.remove(player.getUUID())) {
                player.sendSystemMessage(Component.empty(), true);
            }
        }
    }

    private static Component lookedAtAmount(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK || !(hit instanceof BlockHitResult blockHit)) {
            return null;
        }
        BlockEntity blockEntity = level.getBlockEntity(blockHit.getBlockPos());
        if (!XpTargets.canStore(blockEntity)) {
            return null;
        }
        return XpInteractions.amountMessage(XpAccess.stored(blockEntity, level), XpAccess.capacity(blockEntity, level));
    }
}
