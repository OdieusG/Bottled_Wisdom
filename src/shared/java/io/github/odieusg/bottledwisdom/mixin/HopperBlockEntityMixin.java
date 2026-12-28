package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.XpTransfers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stored XP moves down hopper chains together with the items. */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {
    @Inject(method = "ejectItems", at = @At("RETURN"))
    private static void bottledwisdom$pushXp(Level level, BlockPos pos, HopperBlockEntity hopper,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && level instanceof ServerLevel serverLevel) {
            XpTransfers.afterHopperPush(serverLevel, pos, hopper);
        }
    }

    @Inject(method = "suckInItems", at = @At("RETURN"))
    private static void bottledwisdom$pullXp(Level level, Hopper hopper, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && level instanceof ServerLevel serverLevel
                && hopper instanceof HopperBlockEntity blockHopper) {
            XpTransfers.afterHopperPull(serverLevel, blockHopper);
        }
    }
}
