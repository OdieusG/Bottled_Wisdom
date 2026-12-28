package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.compat.Compat;
import io.github.odieusg.bottledwisdom.core.XpSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Player clicks on containers. Each loader calls these from its own "use block" and
 * "use entity" events and cancels the vanilla action when they return true.
 */
public final class XpInteractions {
    /** How long after a fill the follow-up item use is refused. */
    private static final long FILL_GUARD_TICKS = 4;
    private static final Map<UUID, Long> JUST_FILLED = new ConcurrentHashMap<>();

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
            int xp = XpAccess.take(blockEntity, level, BottledWisdomRuntime.settings().maxPerBottle());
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
                    BottledWisdomRuntime.settings().maxStoredPerBlock()), true);
            return true;
        }
        if (isFillClick(player, hand)) {
            if (XpAccess.stored(entity) < 1) {
                return false;
            }
            int xp = XpAccess.take(entity, BottledWisdomRuntime.settings().maxPerBottle());
            giveBottle(player, hand, xp);
            return xp > 0;
        }
        return false;
    }

    /** Glass bottle in this hand, sneaking if the config asks for it, and allowed to fill. */
    private static boolean isFillClick(ServerPlayer player, InteractionHand hand) {
        XpSettings settings = BottledWisdomRuntime.settings();
        if (!player.getItemInHand(hand).is(Items.GLASS_BOTTLE)) {
            return false;
        }
        if (settings.fillNeedsSneak() && !player.isShiftKeyDown()) {
            return false;
        }
        return !settings.fillNeedsPermission() || Compat.isOperator(player);
    }

    /**
     * Turns one glass bottle into a filled bottle and plays the fill sound. The filled bottle always
     * reaches the player: in the hand, else the inventory, else dropped at their feet.
     * (Vanilla's filled-bottle helper skips the new bottle in creative when an identical one is
     * already in the inventory, which lost the XP.)
     */
    private static void giveBottle(ServerPlayer player, InteractionHand hand, int xp) {
        if (xp <= 0) {
            return;
        }
        ItemStack filled = XpBottles.create(xp);
        ItemStack held = player.getItemInHand(hand);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        if (held.isEmpty()) {
            player.setItemInHand(hand, filled);
        } else if (!player.getInventory().add(filled)) {
            player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), filled));
        }
        JUST_FILLED.put(player.getUUID(), player.level().getGameTime());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /**
     * True right after a fill. A vanilla client sends an item use straight after the block click,
     * and on the server that would start drinking the bottle that was just filled, emptying it a
     * moment later. The platform hooks refuse that item use.
     */
    public static boolean blocksItemUse(ServerPlayer player) {
        Long filledAt = JUST_FILLED.get(player.getUUID());
        if (filledAt == null) {
            return false;
        }
        if (player.level().getGameTime() - filledAt > FILL_GUARD_TICKS) {
            JUST_FILLED.remove(player.getUUID());
            return false;
        }
        return true;
    }

    /** Sneak right-click with both hands empty shows the amount on the action bar. */
    private static boolean isShowAmountClick(ServerPlayer player, InteractionHand hand) {
        return BottledWisdomRuntime.settings().actionBar()
                && hand == InteractionHand.MAIN_HAND
                && player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty()
                && player.getOffhandItem().isEmpty();
    }

    public static Component amountMessage(int stored, int capacity) {
        return Component.literal("Stored XP: " + stored + " / " + capacity);
    }
}
