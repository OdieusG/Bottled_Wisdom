package io.github.odieusg.bottledwisdom.fabric;

import io.github.odieusg.bottledwisdom.xp.XpInteractions;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;

/** Refuses the item use a vanilla client sends right after a fill, so the new bottle isn't drunk. */
final class FabricUseGuard {
    private FabricUseGuard() {
    }

    static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> player instanceof ServerPlayer serverPlayer
                && XpInteractions.blocksItemUse(serverPlayer)
                ? InteractionResultHolder.fail(player.getItemInHand(hand))
                : InteractionResultHolder.pass(player.getItemInHand(hand)));
    }
}
