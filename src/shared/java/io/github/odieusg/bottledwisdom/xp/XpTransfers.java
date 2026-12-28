package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.XpSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** XP moving between blocks: hopper chains and dispensers filling bottles. */
public final class XpTransfers {
    private XpTransfers() {
    }

    /** After a hopper pushed items into the container it faces, the XP follows. */
    public static void afterHopperPush(ServerLevel level, BlockPos pos, HopperBlockEntity hopper) {
        BlockState state = hopper.getBlockState();
        if (!state.hasProperty(HopperBlock.FACING)) {
            return;
        }
        BlockEntity target = level.getBlockEntity(pos.relative(state.getValue(HopperBlock.FACING)));
        move(level, hopper, target);
    }

    /** After a hopper pulled items from the container above it, the XP follows. */
    public static void afterHopperPull(ServerLevel level, HopperBlockEntity hopper) {
        move(level, level.getBlockEntity(hopper.getBlockPos().above()), hopper);
    }

    private static void move(ServerLevel level, BlockEntity from, BlockEntity to) {
        if (!BottledWisdomRuntime.ready() || from == null || to == null) {
            return;
        }
        XpSettings settings = BottledWisdomRuntime.settings();
        if (!settings.enabled() || !settings.hopperChains()
                || !XpTargets.canStore(from) || !XpTargets.canStore(to)) {
            return;
        }
        int available = XpAccess.stored(from, level);
        if (available <= 0) {
            return;
        }
        int limit = settings.hopperXpPerMove() > 0 ? settings.hopperXpPerMove() : Integer.MAX_VALUE;
        int room = XpAccess.capacity(to, level) - XpAccess.stored(to, level);
        int amount = Math.min(Math.min(available, limit), Math.max(0, room));
        if (amount <= 0) {
            return;
        }
        int taken = XpAccess.take(from, level, amount);
        int added = XpAccess.add(to, level, taken);
        if (added < taken) {
            XpAccess.add(from, level, taken - added);
        }
    }

    /**
     * A dispenser holding glass bottles and facing a container with XP fills a bottle
     * instead of dispensing. Returns true when it did, so the normal dispense is skipped.
     */
    public static boolean dispenserFill(ServerLevel level, BlockState state, BlockPos pos) {
        if (!BottledWisdomRuntime.ready()) {
            return false;
        }
        XpSettings settings = BottledWisdomRuntime.settings();
        if (!settings.enabled() || !settings.dispensersFillBottles()
                || !(level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser)
                || !state.hasProperty(DispenserBlock.FACING)) {
            return false;
        }
        Direction facing = state.getValue(DispenserBlock.FACING);
        BlockEntity target = level.getBlockEntity(pos.relative(facing));
        if (!XpTargets.canStore(target) || XpAccess.stored(target, level) < 1) {
            return false;
        }
        int slot = -1;
        for (int i = 0; i < dispenser.getContainerSize(); i++) {
            if (dispenser.getItem(i).is(Items.GLASS_BOTTLE)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) {
            return false;
        }
        int xp = XpAccess.take(target, level, settings.maxPerBottle());
        if (xp <= 0) {
            return false;
        }
        dispenser.getItem(slot).shrink(1);
        ItemStack leftover = dispenser.insertItem(XpBottles.create(xp));
        if (!leftover.isEmpty()) {
            Block.popResource(level, pos.relative(facing), leftover);
        }
        dispenser.setChanged();
        level.levelEvent(1000, pos, 0);
        return true;
    }
}
