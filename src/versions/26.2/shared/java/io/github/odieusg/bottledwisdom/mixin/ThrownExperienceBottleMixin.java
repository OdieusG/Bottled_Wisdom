package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.XpBottles;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A bottle filled by BottledWisdom gives exactly the XP written on it instead of 3 to 11. */
@Mixin(ThrownExperienceBottle.class)
public abstract class ThrownExperienceBottleMixin {
    @ModifyVariable(method = "onHit", at = @At("STORE"), ordinal = 0)
    private int bottledwisdom$exactAmount(int vanillaAmount) {
        int stored = XpBottles.amount(((ThrowableItemProjectile) (Object) this).getItem());
        return stored > 0 ? stored : vanillaAmount;
    }
}
