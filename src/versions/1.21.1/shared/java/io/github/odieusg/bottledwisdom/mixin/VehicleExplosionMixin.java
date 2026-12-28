package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.XpRemoval;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marks a minecart or boat destroyed by an explosion. */
@Mixin(VehicleEntity.class)
public abstract class VehicleExplosionMixin {
    @Inject(method = "hurt", at = @At("HEAD"))
    private void bottledwisdom$begin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            XpRemoval.beginExplosion();
        }
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void bottledwisdom$end(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        XpRemoval.endExplosion();
    }
}
