package io.github.odieusg.odiecraft.xp;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Player clicks on containers. Each loader calls these from its own "use block" and
 * "use entity" events and cancels the vanilla action when they return true.
 */
public final class XpInteractions {
    private XpInteractions() {
    }

    public static boolean useBlock(ServerPlayer player, ServerLevel level, InteractionHand hand, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!XpTargets.canStore(blockEntity)) {
            return false;
        }
        if (isShowAmountClick(player, hand)) {
            player.sendSystemMessage(amountMessage(XpAccess.stored(blockEntity, level)), true);
            return true;
        }
        return false;
    }

    public static boolean useEntity(ServerPlayer player, InteractionHand hand, Entity entity) {
        if (!XpTargets.canStore(entity)) {
            return false;
        }
        if (isShowAmountClick(player, hand)) {
            player.sendSystemMessage(amountMessage(XpAccess.stored(entity)), true);
            return true;
        }
        return false;
    }

    /** Sneak right-click with both hands empty shows the amount on the action bar. */
    private static boolean isShowAmountClick(ServerPlayer player, InteractionHand hand) {
        return OdieCraftRuntime.settings().actionBar()
                && hand == InteractionHand.MAIN_HAND
                && player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty()
                && player.getOffhandItem().isEmpty();
    }

    public static Component amountMessage(int stored) {
        return Component.literal("Stored XP: " + stored + " / " + OdieCraftRuntime.settings().maxStoredPerBlock());
    }
}
