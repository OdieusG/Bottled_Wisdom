package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.FurnaceXp;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets BottledWisdom add up a furnace's XP payout without spawning orbs. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Inject(method = "createExperience", at = @At("HEAD"), cancellable = true)
    private static void bottledwisdom$captureExperience(
            ServerLevel level, Vec3 position, int amount, float value, CallbackInfo ci
    ) {
        double[] capture = FurnaceXp.CAPTURE.get();
        if (capture != null) {
            capture[0] += amount * value; // float math, like vanilla
            ci.cancel();
        }
    }
}
