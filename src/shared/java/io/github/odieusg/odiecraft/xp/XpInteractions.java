package io.github.odieusg.odiecraft.xp;

import io.github.odieusg.odiecraft.compat.Compat;
import io.github.odieusg.odiecraft.core.XpSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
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
            player.sendSystemMessage(amountMessage(XpAccess.stored(blockEntity, level),
                    XpAccess.capacity(blockEntity, level)), true);
            return true;
        }
        if (isFillClick(player, hand)) {
            if (XpAccess.stored(blockEntity, level) < 1) {
                return false;
            }
            int xp = XpAccess.take(blockEntity, level, OdieCraftRuntime.settings().maxPerBottle());
            giveBottle(player, hand, xp);
            return xp > 0;
        }
        return false;
    }

    public static boolean useEntity(ServerPlayer player, InteractionHand hand, Entity entity) {
        if (!XpTargets.canStore(entity)) {
            return false;
        }
        if (isShowAmountClick(player, hand)) {
            player.sendSystemMessage(amountMessage(XpAccess.stored(entity),
                    OdieCraftRuntime.settings().maxStoredPerBlock()), true);
            return true;
        }
        if (isFillClick(player, hand)) {
            if (XpAccess.stored(entity) < 1) {
                return false;
            }
            int xp = XpAccess.take(entity, OdieCraftRuntime.settings().maxPerBottle());
            giveBottle(player, hand, xp);
            return xp > 0;
        }
        return false;
    }

    /** Glass bottle in this hand, sneaking if the config asks for it, and allowed to fill. */
    private static boolean isFillClick(ServerPlayer player, InteractionHand hand) {
        XpSettings settings = OdieCraftRuntime.settings();
        if (!player.getItemInHand(hand).is(Items.GLASS_BOTTLE)) {
            return false;
        }
        if (settings.fillNeedsSneak() && !player.isShiftKeyDown()) {
            return false;
        }
        return !settings.fillNeedsPermission() || Compat.isOperator(player);
    }

    /** Swaps one glass bottle in the hand for a filled bottle and plays the fill sound. */
    private static void giveBottle(ServerPlayer player, InteractionHand hand, int xp) {
        if (xp <= 0) {
            return;
        }
        ItemStack held = player.getItemInHand(hand);
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, XpBottles.create(xp)));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Sneak right-click with both hands empty shows the amount on the action bar. */
    private static boolean isShowAmountClick(ServerPlayer player, InteractionHand hand) {
        return OdieCraftRuntime.settings().actionBar()
                && hand == InteractionHand.MAIN_HAND
                && player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty()
                && player.getOffhandItem().isEmpty();
    }

    public static Component amountMessage(int stored, int capacity) {
        return Component.literal("Stored XP: " + stored + " / " + capacity);
    }
}
